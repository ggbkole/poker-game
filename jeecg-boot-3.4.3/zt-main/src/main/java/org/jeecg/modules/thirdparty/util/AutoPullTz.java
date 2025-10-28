package org.jeecg.modules.thirdparty.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.service.IZtFileUploadService;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.thirdparty.entity.ErpTzInfo;
import org.jeecg.modules.thirdparty.mapper.ErpTzInfoMapper;
import org.jeecg.modules.thirdparty.vo.QrResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.jeecg.modules.erpPullRecord.service.IZtErpPullRecordService;
import org.jeecg.modules.erpPullRecord.entity.ZtErpPullRecord;
import org.springframework.beans.BeanUtils;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 自动拉取图纸
 */
@Component
@Slf4j
public class AutoPullTz {

    /**
     * 上传的文件路径
     */
    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    @Autowired
    private ErpTzInfoMapper erpTzInfoMapper;

    @Autowired
    private IZtKhBjService ztKhBjService;

    @Autowired
    private IZtLjbjService ztLjbjService;
    @Autowired
    private IZtFileUploadService ztFileUploadService;


    @Autowired
    private IZtErpPullRecordService ztErpPullRecordService;




    /**
     * 拉取图纸
     */
    public void pullTz(){
        // 获取当前日期的 Calendar 实例
        Calendar calendar = Calendar.getInstance();
        // 设置 startTime 为当天 00:00:00
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startTime = calendar.getTime();
        // 设置 endTime 为明天 00:00:00（当前日期 + 1 天）
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Date endTime = calendar.getTime();

        this.pullTz(startTime,endTime);
    }

    /**
     *
     * @param startTime
     * @param endTime
     */
    public void pullTz(Date startTime, Date endTime) {
        log.info("核心拉取逻辑 pullTz 开始执行，时间范围: {} 至 {}", startTime, endTime);
        try {
            // 1. 从数据库查询原始数据
            log.info("步骤1: 开始从数据库查询 ErpTzInfo 数据...");
            QueryWrapper<ErpTzInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().between(ErpTzInfo::getCreateTime, startTime, endTime).orderByAsc(ErpTzInfo::getFh);
            List<ErpTzInfo> erpTzInfoList = Optional.ofNullable(erpTzInfoMapper.selectList(queryWrapper)).orElse(new ArrayList<>());
            erpTzInfoList = erpTzInfoList.stream().limit(50).collect(Collectors.toList());
            log.info("步骤1完成: 查询到原始数据 {} 条 (已限制为10条)", erpTzInfoList.size());

            if (erpTzInfoList.isEmpty()) {
                log.info("原始数据为空，任务结束。");
                return;
            }

            // 2. 根据番号分组
            log.info("步骤2: 开始根据番号(fh)进行分组...");
            Map<String, List<ErpTzInfo>> fhTzMap = erpTzInfoList.stream().collect(Collectors.groupingBy(ErpTzInfo::getFh));
            log.info("步骤2完成: 共分为 {} 个番号组", fhTzMap.size());

            // 3. 遍历每个番号组进行处理
            for (String fhKey : fhTzMap.keySet()) {
                log.info("步骤3: 开始处理番号组: {}", fhKey);
                try {
                    List<ErpTzInfo> erpTzInfos = fhTzMap.get(fhKey);
                    if (erpTzInfos == null || erpTzInfos.isEmpty()) {
                        log.warn("番号组 {} 的数据为空，跳过。", fhKey);
                        continue;
                    }

                    // 3.1 过滤数据
                    log.info("步骤3.1: 开始过滤番号组 {} 的数据，原始数量: {}", fhKey, erpTzInfos.size());
                    erpTzInfos = erpTzInfos.stream().filter(item -> {
                        Boolean flag = this.ignoreCl(item.getCl());
                        if (flag) return false;
                        String pdfId = item.getPdfStorageId();
                        String stpId = item.getDocStorageId();
                        return StringUtils.isNotBlank(pdfId) && StringUtils.isNotBlank(stpId);
                    }).collect(Collectors.toList());
                    log.info("步骤3.1完成: 过滤后剩余 {} 条", erpTzInfos.size());

                    // 3.2 去重
                    erpTzInfos = new ArrayList<>(erpTzInfos.stream().collect(Collectors.toMap(ErpTzInfo::getYmt, item -> item, (existing, replacement) -> replacement)).values());
                    log.info("步骤3.2完成: 根据一码通(ymt)去重后剩余 {} 条", erpTzInfos.size());

                    if (erpTzInfos.isEmpty()) {
                        log.info("番号组 {} 过滤后无有效数据，跳过。", fhKey);
                        continue;
                    }

                    ErpTzInfo tempItem = erpTzInfos.get(0);
                    String kh = tempItem.getKh();

                    // 3.3 查询或保存客户信息
                    log.info("步骤3.3: 为番号 {} 查询或保存客户信息: {}", fhKey, kh);
                    ZtKhBj ztKhBj = ztKhBjService.queryOrSave(fhKey, kh);
                    if (ztKhBj == null) {
                        log.error("步骤3.3失败: 无法为番号 {} 和客户 {} 创建或查询到客户信息，跳过该组。", fhKey, kh);
                        continue;
                    }
                    String pid = ztKhBj.getId();
                    log.info("步骤3.3完成: 客户信息ID为 {}", pid);

                    // 3.4 获取已上传的一码通列表
                    log.info("步骤3.4: 获取PID {} 下已上传的一码通列表...", pid);
                    List<TaskData> aiZipUploadList = Optional.ofNullable(ztLjbjService.getAiZipUploadList(pid)).orElse(new ArrayList<>());
                    Set<String> ymtSet = aiZipUploadList.stream().map(TaskData::getYmt).collect(Collectors.toSet());
                    log.info("步骤3.4完成: 已存在 {} 个一码通", ymtSet.size());

                    // 3.5 循环处理每个ERP数据项
                    log.info("步骤3.5: 开始循环处理 {} 条ERP数据项...", erpTzInfos.size());
                    for (ErpTzInfo erpTzInfo : erpTzInfos) {
                        boolean bool = ymtSet.contains(erpTzInfo.getYmt());
                        if (bool) {
                            log.debug("一码通 {} 已存在，跳过。", erpTzInfo.getYmt());
                            continue;
                        }
                        // 【核心】调用 add 方法
                        log.info("正在为番号 {}, 一码通 {} 调用 add 方法...", fhKey, erpTzInfo.getYmt());
                        this.add(erpTzInfo, pid);
                    }
                    log.info("步骤3.5完成: 番号组 {} 处理完毕。", fhKey);

                } catch (Exception e) {
                    // 捕获单个番号组处理中的异常，避免影响其他组
                    log.error("处理番号组 {} 时发生错误，将跳过该组并继续处理下一组。错误信息: ", fhKey, e);
                }
            }
            log.info("核心拉取逻辑 pullTz 成功完成。");

        } catch (Exception e) {
            // 捕获整个方法级别的严重异常
            log.error("核心拉取逻辑 pullTz 执行时发生严重错误！任务中断。", e);
        }
    }

    /**
     * 查找是否是忽略的材料
     * @param cl
     * @return
     */
    private Boolean ignoreCl(String cl) {
        // 如果材料是空 就直接忽略
        if (StringUtils.isBlank(cl)){
            return true;
        }
        // 如果包含 + 就认为是组合材料
        if (cl.contains("+")){
            return true;
        }

        String[] hsClList = StringUtils.split("虚拟原材料,绒布，标签，泡棉，硅胶皮,棒",",");
        if (StringUtils.isNotBlank(cl)){
            for (String hsCl : hsClList) {
                if (cl.contains(hsCl)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 填加一个
     * @param erpTzInfo
     * @param pid
     */
    private void add(ErpTzInfo erpTzInfo,String pid){
        String pdfId = erpTzInfo.getPdfStorageId();
        String stpId = erpTzInfo.getDocStorageId();
        if (StringUtils.isBlank(pdfId) || StringUtils.isBlank(stpId)) {
            return;
        }
        Boolean bool = ztLjbjService.checkCzByYmt(erpTzInfo.getYmt());
        if (bool){
            return;
        }
        File zipfile = getZip(pdfId, stpId, pid);
        // 文件绝对路径
        String absolutePath = zipfile.getAbsolutePath();
        TaskData taskData =new TaskData();
        // 等待识别
        taskData.setStatus(TaskEnum.DDSB.getValue());
        taskData.setAbsolutePath(absolutePath);
        taskData.setId(pid);
        // 将一码通 作为消息id
        taskData.setMsgId(erpTzInfo.getYmt());
        taskData.setYmt(erpTzInfo.getYmt());
        taskData.setName(zipfile.getName());
        ztLjbjService.addSbZipData(taskData);
        // 增加拉取记录
        ztFileUploadService.add(taskData);
        // 创建一条新的拉取记录
        try {
            // 创建一条新的拉取记录
            ZtErpPullRecord pullRecord = new ZtErpPullRecord();

            // 手动映射字段，处理名称不一致的情况
            pullRecord.setOriginalCreateTime(erpTzInfo.getCreateTime());
            pullRecord.setDjlbmc(erpTzInfo.getDjlbmc());
            pullRecord.setGg(erpTzInfo.getGg());
            pullRecord.setLl(erpTzInfo.getLh());
            pullRecord.setItemName(erpTzInfo.getName());
            pullRecord.setCl(erpTzInfo.getCl());
            pullRecord.setNum(erpTzInfo.getNum());
            pullRecord.setFh(erpTzInfo.getFh());
            pullRecord.setKh(erpTzInfo.getKh());
            pullRecord.setPdfStorageId(erpTzInfo.getPdfStorageId());
            pullRecord.setDocStorageId(erpTzInfo.getDocStorageId());
            pullRecord.setYmt(erpTzInfo.getYmt());

            // 保存到数据库
            ztErpPullRecordService.save(pullRecord);
            log.info("成功为ERP数据创建拉取记录，一码通: {}, 番号: {}", erpTzInfo.getYmt(), erpTzInfo.getFh());

        } catch (Exception e) {
            // 捕获异常并打印详细的错误日志，包含一码通方便排查
            log.error("创建ERP拉取记录时发生异常，一码通: {}, 异常信息: ", erpTzInfo.getYmt(), e);
        }
    }

//    /**
//     * 初始化/同步所有ERP数据到系统中
//     * 该方法会查询ERP视图中的所有数据，并进行去重后导入。
//     */
//    public void initializeAllErpData() {
//        log.info("开始执行ERP数据全量初始化任务...");
//
//        // 1. 查询ERP视图中的所有数据
//        QueryWrapper<ErpTzInfo> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().orderByAsc(ErpTzInfo::getFh);
//        List<ErpTzInfo> allErpTzInfoList = erpTzInfoMapper.selectList(queryWrapper);
//
//        if (allErpTzInfoList == null || allErpTzInfoList.isEmpty()) {
//            log.info("ERP视图中未查询到任何数据，初始化任务结束。");
//            return;
//        }
//        log.info("从ERP视图查询到总数据量: {}", allErpTzInfoList.size());
//
//        // 【关键修改点】
//        // 不再查询所有字段，只查询 ymt 字段，利用索引，高效且内存占用小
//        Set<String> existingYmtSet = ztErpPullRecordService.listObjs(
//                new QueryWrapper<ZtErpPullRecord>().select("ymt"), // 只查询 ymt 这一列
//                obj -> (String) obj // 将查询结果（Object）转换为 String
//        ).stream().filter(StringUtils::isNotBlank).collect(Collectors.toSet());
//
//        log.info("系统中已存在的一码通数量: {}", existingYmtSet.size());
//
//        // 3. 过滤掉ERP数据中已存在的记录
//        List<ErpTzInfo> newRecordsToImport = allErpTzInfoList.stream()
//                .filter(erp -> StringUtils.isNotBlank(erp.getYmt())) // 确保一码通不为空
//                .filter(erp -> !existingYmtSet.contains(erp.getYmt())) // 过滤掉已存在的
//                .collect(Collectors.toList());
//
//        log.info("过滤后待导入的新数据量: {}", newRecordsToImport.size());
//
//        if (newRecordsToImport.isEmpty()) {
//            log.info("没有新的数据需要导入，初始化任务结束。");
//            return;
//        }
//
//        // 4. 批量转换并保存新数据
//        List<ZtErpPullRecord> recordsToSave = newRecordsToImport.stream()
//                .map(this::convertToPullRecord) // 使用转换方法
//                .collect(Collectors.toList());
//
//        // 【关键修改】使用 try-catch 捕获批量异常，并逐条处理以跳过重复数据
//        try {
//            // 先尝试高效的批量保存
//            boolean success = ztErpPullRecordService.saveBatch(recordsToSave);
//            if (success) {
//                log.info("ERP数据全量初始化成功！本次共导入新记录 {} 条。", recordsToSave.size());
//            } else {
//                log.error("ERP数据全量初始化失败！");
//            }
//        } catch (Exception e) {
//            // 如果批量保存失败（大概率是唯一键冲突），则降级为逐条保存
//            log.error("批量保存时发生异常（可能是唯一键冲突），开始尝试逐条保存以跳过重复数据。错误信息: {}", e.getMessage());
//            int successCount = 0;
//            int skipCount = 0;
//            for (ZtErpPullRecord record : recordsToSave) {
//                try {
//                    ztErpPullRecordService.save(record);
//                    successCount++;
//                } catch (Exception ex) {
//                    // 如果是唯一键冲突错误，则跳过这条记录
//                    if (ex.getMessage().contains("Duplicate entry")) {
//                        log.warn("跳过重复的一码通: {}", record.getYmt());
//                        skipCount++;
//                    } else {
//                        // 如果是其他未知错误，记录并重新抛出，终止任务
//                        log.error("保存记录时发生未知错误，ymt: {}", record.getYmt(), ex);
//                        throw ex;
//                    }
//                }
//            }
//            log.info("逐条保存完成。成功保存 {} 条，跳过重复 {} 条。", successCount, skipCount);
//        }
//    }
//
//    /**
//     * 辅助方法：将 ErpTzInfo 转换为 ZtErpPullRecord
//     * @param erpTzInfo 源对象
//     * @return 目标对象
//     */
//    private ZtErpPullRecord convertToPullRecord(ErpTzInfo erpTzInfo) {
//        ZtErpPullRecord pullRecord = new ZtErpPullRecord();
//        // 使用BeanUtils复制同名属性，再手动处理特殊字段
//        BeanUtils.copyProperties(erpTzInfo, pullRecord, "originalCreateTime", "itemName", "ll");
//        pullRecord.setOriginalCreateTime(erpTzInfo.getCreateTime());
//        pullRecord.setItemName(erpTzInfo.getName());
//        pullRecord.setLl(erpTzInfo.getLh());
//        return pullRecord;
//    }

    /**
     * 根据自定义时间范围拉取并处理ERP数据（供前端手动触发）
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    public void pullTzByCustomRange(Date startTime, Date endTime) {
        log.info("接收到前端请求，开始执行自定义时间范围的ERP数据拉取任务，时间范围: {} 至 {}", startTime, endTime);

        try {
            // 【核心】调用已有的核心业务逻辑方法，并用 try-catch 包裹
            this.pullTz(startTime, endTime);
            log.info("自定义时间范围的ERP数据拉取任务已成功完成。");
        } catch (Exception e) {
            log.error("执行自定义时间范围ERP数据拉取任务时发生严重错误！任务中断。", e);
        }
    }

    /**
     * 通pdfId 和stpId 文件的id获取文件并且打成一个压缩包
     * @param pdfId
     * @param stpId
     * @param directoryPath
     * @return
     */
    private File getZip(String pdfId,String stpId,String directoryPath){
        String path = upLoadPath+File.separator+directoryPath+File.separator+"temp";
        QrResult<String> pdfResult = QrXtHttp.downloadFile(pdfId, path+File.separator);
        QrResult<String> stpResult = QrXtHttp.downloadFile(stpId, path+File.separator);
        File pdfFile = new File(pdfResult.getData());
        File stpFile = new File(stpResult.getData());
        List<File> fileList = new ArrayList<>();
        fileList.add(pdfFile);
        fileList.add(stpFile);
        String name = pdfFile.getName();
        // 找到最后一个点的位置（区分扩展名）
        int lastDotIndex = name.lastIndexOf(".");
        // 截取从开头到最后一个点之前的部分（无扩展名）
        name = lastDotIndex > 0 ? name.substring(0, lastDotIndex) : name;

        try {
            return  ShpFileUtil.zipFiles(fileList, name, directoryPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            // 删除path目录下的所有文件及目录本身
            deleteDir(new File(path));
        }
    }
    /**
     * 递归删除目录及目录下的所有文件
     * @param dir 要删除的目录
     * @return 删除成功返回true，否则返回false
     */
    private boolean deleteDir(File dir) {
        if (dir == null || !dir.exists()) {
            return true; // 目录不存在视为删除成功
        }
        // 如果是文件直接删除
        if (dir.isFile()) {
            return dir.delete();
        }
        // 递归删除子目录和文件
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteDir(file);
            }
        }
        // 最后删除空目录
        return dir.delete();
    }

}
