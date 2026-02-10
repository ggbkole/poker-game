package org.jeecg.modules.quote.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.util.RestUtil;
import org.jeecg.modules.ZtKhBj.util.TuNoUtil;
import org.jeecg.modules.quote.service.IQuoteService;
import org.jeecg.modules.quote.util.PartTypeChecker;
import org.jeecg.modules.quote.vo.QuoteRequest;
import org.jeecg.modules.quote.vo.QuoteResponse;
import org.jeecg.modules.quote.vo.QuoteResultResponse;
import org.jeecg.modules.vlChat.util.BjZipUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.StpData;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.jeecg.modules.vlChat.vo.TuZhi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.alibaba.fastjson.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
/**
 * 机加件报价外部服务实现
 */
@Slf4j
@Service
public class QuoteServiceImpl implements IQuoteService {

    @Autowired
    private BjZipUtil bjZipUtil;

    @Autowired
    private TuNoUtil tuNoUtil;

    // 结果缓存：quoteId -> QuoteResultResponse
    private final ConcurrentHashMap<String, QuoteResultResponse> resultCache = new ConcurrentHashMap<>();

    // client_id映射：client_id -> quoteId （支持幂等性）
    private final ConcurrentHashMap<String, String> clientIdMap = new ConcurrentHashMap<>();

    // 异步处理线程池
    private final ExecutorService executorService = Executors.newFixedThreadPool(20);

    // 缓存过期时间：24小时（毫秒）
    private static final long CACHE_EXPIRE_TIME = 24 * 3600 * 1000L;

    // 临时文件目录
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + File.separator + "quote-processing";
    
    // 是否在处理完成后删除临时文件（对接阶段可设为false以便分析）
    private static final boolean DELETE_TEMP_FILES = false;
    
    // 【新增】任务超时控制
    // 单个任务最大处理时间：50分钟（UG服务标准40分钟 + 预留10分钟缓冲）
    private static final long TASK_TIMEOUT_MINUTES = 50;
    // UG服务调用超时：45分钟（UG标准40分钟 + 预留5分钟网络缓冲）
    private static final long UG_SERVICE_TIMEOUT_SECONDS = 45 * 60;  // 2700秒
    // AI服务调用超时：120秒
    private static final long AI_SERVICE_TIMEOUT_SECONDS = 120;
    // 定时清理超时任务的线程池
    private final ScheduledExecutorService timeoutScheduler = Executors.newScheduledThreadPool(2, r -> {
        Thread t = new Thread(r, "QuoteService-TimeoutChecker");
        t.setDaemon(true);
        return t;
    });
    // 记录任务开始时间
    private final ConcurrentHashMap<String, Long> taskStartTime = new ConcurrentHashMap<>();

    @Override
    public QuoteResponse submitQuote(QuoteRequest request) {
        log.info("收到报价请求: client_id={}, 3d_file_url={}, 2d_file_url={}", 
            request.getClient_id(), request.getFile_3d_url(), request.getFile_2d_url());

        // 1. 参数校验 - 至少提供2D或3D文件中的一个
        boolean has3D = request.getFile_3d_url() != null && !request.getFile_3d_url().isEmpty();
        boolean has2D = request.getFile_2d_url() != null && !request.getFile_2d_url().isEmpty();
        
        if (!has3D && !has2D) {
            throw new IllegalArgumentException("至少需要提供 file_3d_url 或 file_2d_url 中的一个");
        }
        
        // 【新增】检查队列是否满载，实现反压
        ThreadPoolExecutor executor = (ThreadPoolExecutor) executorService;
        int queueSize = executor.getQueue().size();
        int maxQueueSize = 200;  // 队列容量
        
        if (queueSize >= maxQueueSize) {
            // 队列已满，拒绝新请求
            QuoteResponse response = new QuoteResponse();
            response.setStatus("queue_full");
            response.setClient_id(request.getClient_id());
            response.setMessage("系统繁忙（队列已满），当前待处理任务: " + queueSize + "，请稍后重试");
            log.warn("报价请求被拒绝，队列已满: queueSize={}, client_id={}", queueSize, request.getClient_id());
            return response;
        }

        // 2. 检查幂等性：同一 client_id 返回同一 quoteId
        String quoteId = null;
        if (request.getClient_id() != null && !request.getClient_id().isEmpty()) {
            quoteId = clientIdMap.get(request.getClient_id());
            if (quoteId != null) {
                log.info("幂等请求:client_id={} 已存在 quoteId={}", request.getClient_id(), quoteId);
                QuoteResponse response = new QuoteResponse();
                response.setQuoteId(quoteId);
                response.setClient_id(request.getClient_id());
                QuoteResultResponse cached = resultCache.get(quoteId);
                response.setStatus(cached != null ? cached.getStatus() : "queued");
                return response;
            }
        }

        // 3. 生成新的 quoteId
        quoteId = generateQuoteId();
        final String finalQuoteId = quoteId;  // 为lambda表达式创建final变量
        if (request.getClient_id() != null && !request.getClient_id().isEmpty()) {
            clientIdMap.put(request.getClient_id(), quoteId);
        }

        // 4. 初始化缓存记录（status=queued）
        QuoteResultResponse result = new QuoteResultResponse();
        result.setQuoteId(quoteId);
        result.setClient_id(request.getClient_id());
        result.setStatus("queued");
        resultCache.put(quoteId, result);

        // 5. 异步处理报价请求
        final QuoteRequest finalRequest = request;  // 为lambda表达式创建final变量
        // 记录任务开始时间
        taskStartTime.put(finalQuoteId, System.currentTimeMillis());
        
        executorService.submit(() -> {
            try {
                processQuoteAsync(finalQuoteId, finalRequest);
            } catch (Exception e) {
                log.error("报价处理异常: quoteId={}", finalQuoteId, e);
                // 标记为失败
                QuoteResultResponse failResult = resultCache.get(finalQuoteId);
                if (failResult != null) {
                    failResult.setStatus("failed");
                    QuoteResultResponse.ErrorInfo error = new QuoteResultResponse.ErrorInfo(
                            "INTERNAL_ERROR",
                            "处理过程中发生内部错误：" + e.getMessage()
                    );
                    failResult.setErrors(Arrays.asList(error));
                }
            } finally {
                // 移除任务时间记录
                taskStartTime.remove(finalQuoteId);
            }
        });

        // 6. 返回响应
        QuoteResponse response = new QuoteResponse();
        response.setQuoteId(finalQuoteId);
        response.setClient_id(finalRequest.getClient_id());
        response.setStatus("queued");
        response.setMessage("请求已排队,请使用quoteId查询进度");
        return response;
    }

    @Override
    public QuoteResultResponse getQuoteResult(String quoteId) {
        log.info("查询报价结果: quoteId={}", quoteId);
        QuoteResultResponse result = resultCache.get(quoteId);
        if (result == null) {
            QuoteResultResponse notFound = new QuoteResultResponse();
            notFound.setStatus("not_found");
            notFound.setQuoteId(quoteId);
            return notFound;
        }
        // 【新增】检查是否超时
        checkAndMarkTimeoutTask(quoteId, result);
        return result;
    }

    @Override
    public QuoteResultResponse getQuoteResultByClientId(String client_id) {
        log.info("根据client_id查询报价结果: client_id={}", client_id);
        String quoteId = clientIdMap.get(client_id);
        if (quoteId == null) {
            QuoteResultResponse notFound = new QuoteResultResponse();
            notFound.setStatus("not_found");
            notFound.setClient_id(client_id);
            return notFound;
        }
        return getQuoteResult(quoteId);
    }

    /**
     * 异步处理报价请求
     */
    private void processQuoteAsync(String quoteId, QuoteRequest request) {
        QuoteResultResponse result = resultCache.get(quoteId);
        if (result == null) {
            return;
        }

        try {
            // 更新状态为 in_progress
            result.setStatus("in_progress");
            
            boolean has3D = request.getFile_3d_url() != null && !request.getFile_3d_url().isEmpty();
            boolean has2D = request.getFile_2d_url() != null && !request.getFile_2d_url().isEmpty();

            // ========== 优先处理2D文件（120秒，快速返回基础信息） ==========
            if (has2D) {
                try {
                    log.info("【优先】开始处理2D文件: quoteId={}", quoteId);
                    process2DFile(quoteId, request, result, null);
                    log.info("2D文件识别完成: quoteId={}, material={}, tolerance={}", 
                        quoteId, result.getMaterial(), result.getTolerance());
                    
                    // 【新增】如果同时有了3D文件，2D识别完成后先返回部分数据
                    if (has3D && request.getCallback_url() != null && !request.getCallback_url().isEmpty()) {
                        result.setStatus("2d_completed");
                        log.info("推送2D识别结果: quoteId={}, status=2d_completed", quoteId);
                        sendCallback(request.getCallback_url(), result);
                        // 【优化】保持2d_completed状态，不恢复为in_progress，让查询接口也能看到此状态
                    } else if (has3D) {
                        // 没有callback_url时，标记为2d_completed供查询接口使用
                        result.setStatus("2d_completed");
                        log.info("2D识别完成: quoteId={}, status=2d_completed（无回调）", quoteId);
                    }
                } catch (Exception e) {
                    log.warn("2D文件处理失败,跳过该步骤: quoteId={}", quoteId, e);
                    // 2D识别失败不阻止整个请求
                }
            }
            
            // ========== 如果没有3D文件，直接返回2D结果 ==========
            if (!has3D) {
                result.setStatus("succeeded");
                log.info("仅2D文件处理完成: quoteId={}", quoteId);
                if (request.getCallback_url() != null && !request.getCallback_url().isEmpty()) {
                    sendCallback(request.getCallback_url(), result);
                }
                return;
            }

            // ========== 处理3D文件（45分钟，返回工时等核心数据） ==========
            // 1. 下载3D文件
            String file3dPath = downloadFile(request.getFile_3d_url(), quoteId, "3d");
            if (file3dPath == null) {
                throw new Exception("3D文件下载失败");
            }

            // 2. 解析STP文件获取3D信息
            log.info("开始解析STP文件: quoteId={}, path={}", quoteId, file3dPath);
            // 【新增】UG服务标准40分钟超时需求，设置45分钟超时
            StpData stpData = null;
            try {
                // 使用 CompletableFuture 带超时控制的UG服务调用
                final String finalFile3dPath = file3dPath; // 为lambda创建final变量
                CompletableFuture<StpData> future = CompletableFuture.supplyAsync(() -> bjZipUtil.getStpData(finalFile3dPath));
                stpData = future.get(UG_SERVICE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                log.error("UG服务解析STP文件超时(>45分钟): quoteId={}", quoteId);
                throw new Exception("UG服务超时（超过45分钟），可能是较复杂零件或UG服务嵌异常");
            } catch (Exception e) {
                // ExecutionException 或其他异常
                if (e instanceof ExecutionException) {
                    throw new Exception("UG服务错误: " + e.getCause().getMessage());
                }
                throw e;
            }
            log.info("STP解析结果: quoteId={}, stpData={}", quoteId, stpData);
            if (stpData == null) {
                log.error("STP文件解析返回null: quoteId={}", quoteId);
                throw new Exception("STP文件解析失败: 返回数据为null");
            }
            if ((stpData.getTime() == null || stpData.getTime() <= 0) && 
                (stpData.getSjTj() == null || stpData.getSjTj() <= 0)) {
                log.warn("STP文件解析结果为空数据，可能UG服务解析失败: quoteId={}, time={}, sjTj={}", 
                    quoteId, stpData.getTime(), stpData.getSjTj());
            }
            
            // 3. 先检查是否为明确的异常数据（UG服务失败）
            if (PartTypeChecker.isUnprocessablePart(stpData)) {
                String unprocessReason = PartTypeChecker.getUnprocessReason(stpData, null, null);
                log.error("检测到UG服务解析异常: quoteId={}, reason={}", quoteId, unprocessReason);
                throw new Exception(unprocessReason);
            }

            // 4. 初始化结果 (加工时长改为分钟，保留两位小数)
            result.setCnc_machining_time(stpData.getTime() > 0 ? Math.round(stpData.getTime() / 60.0 * 100.0) / 100.0 : 0.0);
            result.setVolume(stpData.getSjTj() != null ? stpData.getSjTj() : 0.0);
            result.setSurface_area(stpData.getSjBmj() != null ? stpData.getSjBmj() * 100.0 : 0.0); // cm² -> mm²

            // 5. 处理尺寸信息
            List<Double> mpcc = stpData.getMpcc();
            if (mpcc != null && mpcc.size() >= 3) {
                result.setDimension(String.format("%.1f × %.1f × %.1f", mpcc.get(0), mpcc.get(1), mpcc.get(2)));
            }
            
            // 6. 如果之前没处理2D且有2D文件，现在处理（需要3D数据进行特殊零件检查）
            if (has2D && result.getMaterial() == null) {
                try {
                    log.info("补充处理2D文件（需3D数据验证）: quoteId={}", quoteId);
                    process2DFile(quoteId, request, result, stpData);
                } catch (Exception e) {
                    log.warn("2D文件处理失败,跳过该步骤: quoteId={}", quoteId, e);
                }
            }

            // 7. 标记为成功
            result.setStatus("succeeded");
            log.info("报价处理完成: quoteId={}, 加工时长={} 分钟", quoteId, result.getCnc_machining_time());
            
            // 8. 如果提供了回调地址，推送结果
            if (request.getCallback_url() != null && !request.getCallback_url().isEmpty()) {
                sendCallback(request.getCallback_url(), result);
            }

        } catch (Exception e) {
            log.error("报价处理异常: quoteId={}", quoteId, e);
            result.setStatus("failed");
            QuoteResultResponse.ErrorInfo error = new QuoteResultResponse.ErrorInfo(
                    "MODEL_PARSE_ERROR",
                    "文件解析失败: " + e.getMessage()
            );
            result.setErrors(Arrays.asList(error));
            
            // 如果提供了回调地址，推送失败结果
            if (request.getCallback_url() != null && !request.getCallback_url().isEmpty()) {
                sendCallback(request.getCallback_url(), result);
            }
        } finally {
            // 清理临时文件（对接阶段可保留文件以便分析）
            if (DELETE_TEMP_FILES) {
                cleanupTempFiles(quoteId);
            } else {
                log.info("临时文件保留用于分析: quoteId={}, tempDir={}", quoteId, TEMP_DIR + File.separator + quoteId);
            }
        }
    }

    /**
     * 处理2D文件并提取信息
     * @param quoteId 报价ID
     * @param request 请求对象
     * @param result 结果对象
     * @param stpData 3D数据（可选，用于特殊零件类型检查）
     */
    private void process2DFile(String quoteId, QuoteRequest request, QuoteResultResponse result, StpData stpData) throws Exception {
        String file2dPath = downloadFile(request.getFile_2d_url(), quoteId, "2d");
        if (file2dPath == null) {
            throw new Exception("2D文件下载失败");
        }
            
        String processedImgPath = file2dPath;
            
        // 如果是PDF文件，先转换为图片
        if (file2dPath.toLowerCase().endsWith(".pdf")) {
            log.info("检测到PDF文件,开始转换为图片: quoteId={}", quoteId);
            try {
                String outputDir = new File(file2dPath).getParent();
                List<String> imagePaths = ChatVoFactoryUtil.convertPdfToImages(file2dPath, outputDir);
                if (imagePaths != null && !imagePaths.isEmpty()) {
                    processedImgPath = imagePaths.get(0);
                    log.info("PDF转换完成: quoteId={}, imgPath={}", quoteId, processedImgPath);
                } else {
                    throw new Exception("PDF转换未产生图片");
                }
            } catch (Exception e) {
                log.error("PDF转换失败: quoteId={}", quoteId, e);
                throw new Exception("PDF转换失败: " + e.getMessage());
            }
        }
            
        // 识别图片内容
        log.info("开始识别2D文件: quoteId={}, path={}", quoteId, processedImgPath);
        TuzhiData tuzhiData = null;
        try {
            final String finalProcessedImgPath = processedImgPath; // 为lambda创建final变量
            CompletableFuture<TuzhiData> future = CompletableFuture.supplyAsync(() -> bjZipUtil.getImgData(finalProcessedImgPath));
            tuzhiData = future.get(AI_SERVICE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.error("AI服务识别2D文件超时(>120秒): quoteId={}", quoteId);
            throw new Exception("AI识别超时（超过120秒）");
        } catch (Exception e) {
            if (e instanceof ExecutionException) {
                throw new Exception("AI服务错误: " + e.getCause().getMessage());
            }
            throw e;
        }
            
        if (tuzhiData == null || tuzhiData.getTuZhi() == null) {
            log.warn("2D图纸识别返回空数据: quoteId={}", quoteId);
            throw new Exception("2D图纸识别失败：返回数据为空");
        }
            
        TuZhi tuZhi = tuzhiData.getTuZhi();
        log.info("2D图纸识别结果: quoteId={}, title={}, mat={}, jd={}, finish={}", 
            quoteId, tuZhi.getTitle(), tuZhi.getMat(), tuZhi.getJd(), tuZhi.getFinish());
            
        // 如果有3D数据，进行特殊零件类型检查
        if (stpData != null) {
            if (PartTypeChecker.isSpecialPartType(stpData, tuZhi.getTitle())) {
                String unprocessReason = PartTypeChecker.getUnprocessReason(stpData, tuZhi.getMat(), tuZhi.getTitle());
                log.warn("检测到特殊零件类型: quoteId={}, reason={}", quoteId, unprocessReason);
                throw new Exception(unprocessReason);
            }
                
            if (PartTypeChecker.isUnprocessableMaterial(tuZhi.getMat())) {
                String unprocessReason = PartTypeChecker.getUnprocessReason(stpData, tuZhi.getMat(), tuZhi.getTitle());
                log.warn("检测到无法处理的材料类型: quoteId={}, reason={}", quoteId, unprocessReason);
                throw new Exception(unprocessReason);
            }
                
            if (PartTypeChecker.isRepairPart(tuzhiData)) {
                log.warn("检测到返修件: quoteId={}", quoteId);
                throw new Exception("返修件无法自动计算报价");
            }
        }
            
        // 设置2D识别字段
        if (tuZhi.getTitle() != null) {
            result.setName(tuZhi.getTitle());
        }
        // 【新增】当没有二维码数据时，从图纸标题栏识别图号
        if (tuZhi.getTuNo() != null) {
            result.setDrawing_number(tuZhi.getTuNo());
        } else {
            // 没有二维码图号，尝试从图纸中直接识别
            log.info("图纸未包含二维码图号，尝试从标题栏识别: quoteId={}", quoteId);
            String recognizedTuNo = tuNoUtil.getTuNo(processedImgPath);
            if (StringUtils.isNotBlank(recognizedTuNo)) {
                result.setDrawing_number(recognizedTuNo);
                log.info("图号识别成功: quoteId={}, tuNo={}", quoteId, recognizedTuNo);
            } else {
                log.warn("图号识别失败或为空: quoteId={}", quoteId);
            }
        }
        if (tuZhi.getMat() != null) {
            result.setMaterial(tuZhi.getMat());
        }
        if (tuZhi.getJd() != null) {
            result.setTolerance("±" + String.format("%.2f", tuZhi.getJd()));
        }
        if (tuZhi.getFinish() != null) {
            result.setSurfaceFinish(tuZhi.getFinish());
        }
    }
        
    /**
     * 从 URL下载文件到临时目录
     * 支持二进制文件和STEP文本格式
     */
    private String downloadFile(String fileUrl, String quoteId, String type) {
        try {
            // 创建临时目录
            File tempDir = new File(TEMP_DIR + File.separator + quoteId);
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }

            // 确定文件扩展名
            String ext = fileUrl.contains(".") ? fileUrl.substring(fileUrl.lastIndexOf(".")) : ".tmp";
            if (ext.contains("?")) {
                ext = ext.substring(0, ext.indexOf("?"));
            }
            // 确保3D文件是STP格式
            if ("3d".equals(type) && !".stp".equalsIgnoreCase(ext)) {
                ext = ".stp";
            }

            // 下载文件
            URL url = new URL(fileUrl);
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(30 * 1000); // 30秒超时
            connection.setReadTimeout(30 * 1000);

            File outputFile = new File(tempDir, type + ext);
            try (InputStream in = connection.getInputStream();
                 FileOutputStream out = new FileOutputStream(outputFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }

            log.info("文件下载成功: quoteId={}, type={}, path={}", quoteId, type, outputFile.getAbsolutePath());
            return outputFile.getAbsolutePath();

        } catch (Exception e) {
            log.error("文件下载失败: quoteId={}, type={}, url={}", quoteId, type, fileUrl, e);
            return null;
        }
    }

    /**
     * 清理临时文件
     */
    private void cleanupTempFiles(String quoteId) {
        try {
            File tempDir = new File(TEMP_DIR + File.separator + quoteId);
            if (tempDir.exists()) {
                deleteDirectory(tempDir);
                log.info("临时文件清理完成: quoteId={}", quoteId);
            }
        } catch (Exception e) {
            log.warn("临时文件清理失败: quoteId={}", quoteId, e);
        }
    }

    /**
     * 递归删除目录
     */
    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        dir.delete();
    }

    /**
     * 生成唯一的报价ID
     */
    private String generateQuoteId() {
        return "Q-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    /**
     * 发送回调结果到指定URL
     * @param callbackUrl 回调地址
     * @param result 结果数据
     */
    private void sendCallback(String callbackUrl, QuoteResultResponse result) {
        // 使用指数退避策略进行重试，最多5次
        int maxRetries = 5;
        int retryDelay = 1000; // 初始延迟1秒
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                log.info("开始发送回调结果: quoteId={}, callbackUrl={}, attempt={}/{}", 
                    result.getQuoteId(), callbackUrl, attempt, maxRetries);
                
                // 使用RestUtil发送POST请求
                ResponseEntity<JSONObject> response = RestUtil.postNative(callbackUrl, null, 
                    (JSONObject) JSONObject.toJSON(result));
                
                if (response.getStatusCode().is2xxSuccessful()) {
                    log.info("回调发送成功: quoteId={}, statusCode={}", result.getQuoteId(), response.getStatusCode());
                    return; // 成功则退出重试循环
                } else {
                    log.warn("回调发送失败: quoteId={}, statusCode={}, response={}, attempt={}/{}", 
                        result.getQuoteId(), response.getStatusCode(), response.getBody(), attempt, maxRetries);
                }
            } catch (ResourceAccessException e) {
                log.error("回调网络异常: quoteId={}, url={}, attempt={}/{}", result.getQuoteId(), callbackUrl, attempt, maxRetries, e);
            } catch (Exception e) {
                log.error("回调发送异常: quoteId={}, url={}, attempt={}/{}", result.getQuoteId(), callbackUrl, attempt, maxRetries, e);
            }
            
            // 如果不是最后一次尝试，则等待后重试
            if (attempt < maxRetries) {
                try {
                    Thread.sleep(retryDelay);
                    retryDelay *= 2; // 指数退避
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        log.error("回调发送最终失败: quoteId={}, callbackUrl={}, 已重试{}次", result.getQuoteId(), callbackUrl, maxRetries);
    }
    
    /**
     * 【新增】检查任务是否超时，如果超时则标记为失败
     */
    private void checkAndMarkTimeoutTask(String quoteId, QuoteResultResponse result) {
        if (result == null || !"in_progress".equals(result.getStatus())) {
            return;  // 只检查处于in_progress的任务
        }
        
        Long startTime = taskStartTime.get(quoteId);
        if (startTime == null) {
            return;  // 任务已完成或不存在
        }
        
        long elapsedMinutes = (System.currentTimeMillis() - startTime) / (60 * 1000);
        if (elapsedMinutes > TASK_TIMEOUT_MINUTES) {
            // 任务超时，标记为失败
            log.warn("任务超时，标记为失败: quoteId={}, 耗时={}分钟, 超时限制={}分钟", 
                quoteId, elapsedMinutes, TASK_TIMEOUT_MINUTES);
            
            result.setStatus("failed");
            QuoteResultResponse.ErrorInfo error = new QuoteResultResponse.ErrorInfo(
                    "TASK_TIMEOUT",
                    String.format("任务处理超时（超过%d分钟）。可能原因：UG服务响应缓慢、AI服务识别耗时长或网络不稳定", TASK_TIMEOUT_MINUTES)
            );
            result.setErrors(Arrays.asList(error));
            taskStartTime.remove(quoteId);
        }
    }
}
