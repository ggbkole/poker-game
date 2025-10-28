package org.jeecg.modules.ZtKhBj.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.internal.concurrent.Task;
import org.apache.commons.io.FileUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.mapper.ZtLjbjMapper;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjJgccService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.ZtKhBj.util.FileProcessUtil;
import org.jeecg.modules.ZtKhBj.util.FileQueueUtil;
import org.jeecg.modules.ZtKhBj.util.ProcessData;
import org.jeecg.modules.ZtKhBj.util.RecognizeProcessUtil;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.ZtKhBj.vo.MsgJson;
import org.jeecg.modules.bjConfig.ZtKhxx.entity.ZtKhxx;
import org.jeecg.modules.bjConfig.ZtKhxx.service.IZtKhxxService;
import org.jeecg.modules.bjConfig.bjzcfy.entity.BjftType;
import org.jeecg.modules.bjConfig.bjzcfy.service.BjftTypeServiceImpl;
import org.jeecg.modules.bjConfig.rgcb.vo.Mpyl;
import org.jeecg.modules.bjConfig.rgcb.vo.Qtcb;
import org.jeecg.modules.bjConfig.rgcb.vo.Rgcb;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;
import org.jeecg.modules.bjConfig.util.CbMatchUtil;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.config.TaskRecognize;
import org.jeecg.modules.enums.SocketLinkTypeEnum;
import org.jeecg.modules.message.websocket.WebSocketSendUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.util.TableBeanUtil;
import org.jeecg.modules.vlChat.annotation.BjNotBlank;
import org.jeecg.modules.vlChat.util.BjZipUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.JcVo;
import org.jeecg.modules.vlChat.vo.StpData;
import org.jeecg.modules.vlChat.vo.TuZhi;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@Slf4j
@WebListener
public class ZtLjbjServiceImpl extends ServiceImpl<ZtLjbjMapper, ZtLjbj> implements IZtLjbjService, ServletContextListener {

    /**
     * 人工成本配置
     */
    @Autowired
    private Rgcb rgcbConfig;

    @Autowired
    private Qtcb qtcbConfig;

    @Autowired
    private Mpyl mpylConfig;

    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    @Autowired
    @Lazy
    private IZtKhBjService ztKhBjService;

    @Autowired
    private BjZipUtil bjZipUtil;

    @Value("${zt.ug.max}")
    private Integer max;

    @Autowired
    private CbMatchUtil cbMatchUtil;


    @Autowired
    private IZtFymxService ztFymxService;

    @Autowired
    private IZtKhxxService ztKhxxService;

    /**
     * 报价组成 配置
     */
    @Autowired
    private BjftTypeServiceImpl bjftTypeService;

    @Autowired
    private WebSocketSendUtil webSocketSendUtil;

    @Autowired
    private IZtLjJgccService ztLjJgccService;


    /**
     * 订单的零件
     */
    @Autowired
    private ZtLjbjMapper ztLjbjMapper;
    @Autowired
    private FileQueueUtil fileQueueUtil;



    /**
     * 执行
     */
    Consumer<TaskData> taskProcessor =taskData ->{
        String userId = taskData.getUserId();
        String msgId = taskData.getMsgId();
        String type = "aiZipUpload";
        List<String> userIds = Collections.singletonList(userId);
        Long time = 30L;
        try {
            MsgJson websocket = new MsgJson();
            websocket.setSuccess(true);
            websocket.setMsg("开始识别");
            websocket.setState(TaskEnum.SBZ.getValue());
            taskData.setStatus(TaskEnum.SBZ.getValue());
            websocket.setMsgId(msgId);
            String jsonString = JSONObject.toJSONString(websocket);
            webSocketSendUtil.relayMessageSend(jsonString,type , SocketLinkTypeEnum.HT,userIds ,time);
            this.sbZipData(taskData);
            MsgJson websocket2 = new MsgJson();
            websocket2.setSuccess(true);
            taskData.setSuccess(true);
            websocket2.setMsg("识别成功");
            websocket2.setState(TaskEnum.SBWC.getValue());
            websocket2.setMsgId(msgId);
            String jsonString2 = JSONObject.toJSONString(websocket2);
            webSocketSendUtil.relayMessageSend(jsonString2, type, SocketLinkTypeEnum.HT, userIds,time);
        }catch (Exception e){
            e.printStackTrace();
            log.error(e.getMessage());
            taskData.setSuccess(false);
            MsgJson websocket = new MsgJson();
            websocket.setSuccess(false);
            websocket.setMsg("识别错误");
            websocket.setState(TaskEnum.SBWC.getValue());
            websocket.setMsgId(msgId);
            String jsonString = JSONObject.toJSONString(websocket);
            webSocketSendUtil.relayMessageSend(jsonString, type, SocketLinkTypeEnum.HT, userIds,time);
        }
        taskData.setStatus(TaskEnum.SBWC.getValue());
    };

    /**
     * 重新识别的任务
     */
    Consumer<TaskRecognize> recognizeTaskProcessor = taskData ->{
        taskData.setStatus(TaskEnum.SBZ.getValue());
        try {
            // 1 只识别 stp 的数据
            if (taskData.getSbType()==1){
                this.recognizeStp(taskData.getLjId());
            }else {
                this.recognize(taskData.getLjId());
            }
        }catch (Exception e){
            log.error("重新识别出现错误，{}",e.getMessage());
        }
        taskData.setStatus(TaskEnum.SBWC.getValue());
    };


    //FileProcessUtil<TaskData> fileProcessUtil = null;
    RecognizeProcessUtil recognizeProcessUtil =null;

    /**
     * 初始化执行
     */
    @PostConstruct
    public void init() {
        //fileProcessUtil = new FileProcessUtil<>(taskProcessor,max);
        //log.info("最大识别数量：{}，重新识别数量：{}",max,max/2);
        recognizeProcessUtil = new RecognizeProcessUtil(recognizeTaskProcessor,20);
    }



    /**
     * 应用关闭时执行：调用shutdownAll()关闭所有管道，释放线程资源
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {

//        ServletContext servletContext = sce.getServletContext();
//        // 2. 调用shutdownAll()关闭所有管道
//        if (fileProcessUtil != null) {
//            log.info("开始关闭所有FileProcessPipeline管道...");
//            fileProcessUtil.shutdownAll();
//            recognizeProcessUtil.shutdownAll();
//            log.info("所有FileProcessPipeline管道已关闭");
//        } else {
//            log.warn("未找到FileProcessUtil实例，无需关闭管道");
//        }

        if (recognizeProcessUtil != null) {
            log.info("开始关闭所有recognizeProcessUtil管道...");
            recognizeProcessUtil.shutdownAll();
        }
    }






    /**
     * 执行线程池
     */
    private final ExecutorService executorList  = Executors.newFixedThreadPool(2);


    /**
     * 获取包含订单状态的列表
     * @param queryWrapper
     * @return
     */
    @Override
    public IPage<ZtLjbj> getLjbjHasOrderList(IPage<ZtLjbj> page, QueryWrapper<ZtLjbj> queryWrapper) {
        return ztLjbjMapper.getHasOrderPageList(page,queryWrapper);
    }

    @Override
    public List<ZtLjbj>getLjbjHasOrderList(QueryWrapper<ZtLjbj> queryWrapper) {
        return ztLjbjMapper.getHasOrderList(queryWrapper);
    }

    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getMainId,id);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.size()==0){
            return;
        }
        List<String> ids = list.stream().map(ZtLjbj::getId).collect(Collectors.toList());
        this.myRemoveByIds(ids);
    }

    @Override
    public void removeByMainIds(List<String> mainIds) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtLjbj::getMainId,mainIds);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.size()==0){
            return;
        }
        List<String> ids = list.stream().map(ZtLjbj::getId).collect(Collectors.toList());
        this.myRemoveByIds(ids);
    }

    /**
     * 匹配识别的数据
     * @param file
     * @param id
     */
    @Override
    public void sbZipData(MultipartFile file,String id) {
        File zipfile = null;
        try {
            zipfile = ShpFileUtil.convert(file,id);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        sbZipData(zipfile,id);
    }
    /**
     * 识别的数据
     * @param zipFile
     * @param id
     */
    @Override
    public void sbZipData(File zipFile, String id) {
        ZtLjbj ljbj = this.getSbZipData(zipFile, id);
        this.save(ljbj);
        // 判断是否 可以进行自动报价
        Boolean flag = hasWs(ljbj);
        if (flag){
            updateBjById(ljbj.getId(),BJStateEnum.WBJ);
        }else {
            // 开始报价
            updateBjById(ljbj.getId(),BJStateEnum.ZDBJWC);
        }
    }

    @Override
    public void sbZipData(TaskData taskData) {
        String id = taskData.getId();
        File zipFile = new File(taskData.getAbsolutePath());
       ZtLjbj ljbj = this.getSbZipData(zipFile, id);
        // TODO 测试设置
//        String uid= IdWorker.getIdStr();
//        ZtLjbj ljbj = new ZtLjbj();
//        ljbj.setId(uid);
//        ljbj.setMainId(id);
//        String fileName = zipFile.getName();
//        int dotIndex = fileName.lastIndexOf('.');
//        fileName =  (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
//        ljbj.setName(fileName);
        // TODO 测试设置
        if (taskData.getStop() != null &&  taskData.getStop()){
            return;
        }

        // 保存材料表 和  零件加工时长 列表 A面和B面 等等
        this.mySave(ljbj);
        // 判断是否 可以进行自动报价
        Boolean flag = hasWs(ljbj);
        if (flag){
            updateBjById(ljbj.getId(),BJStateEnum.WBJ);
        }else {
            // 开始报价
            updateBjById(ljbj.getId(),BJStateEnum.ZDBJWC);
        }
    }

    /**
     * 增加数据并且增加 A面 B面
     * @param ljbj
     */
    private void mySave(ZtLjbj ljbj) {
        this.save(ljbj);
        String id = ljbj.getId();
        List<ZtLjJgcc> ljJgccList = ljbj.getLjJgccList();
        if (ljJgccList==null || ljJgccList.isEmpty()){
            return;
        }
        for (ZtLjJgcc jgcc : ljJgccList) {
            jgcc.setMainId(id);
        }
        ztLjJgccService.saveBatch(ljJgccList);
    }

    /**
     * 更新数据同时更新 A面 B 面的数据
     * @param item
     */
    private void myUpdateById(ZtLjbj item) {
        this.updateById(item);
        String id = item.getId();
        //删除原本的数据
        ztLjJgccService.removeByMainId(id);
        List<ZtLjJgcc> ljJgccList = item.getLjJgccList();
        for (ZtLjJgcc jgcc : ljJgccList) {
            jgcc.setMainId(id);
        }
        // 增加新数据
        ztLjJgccService.saveBatch(ljJgccList);
    }


    /**
     * 通过压缩文件 获取并设置匹配零件信息
     * @param zipFile
     * @param id
     * @return
     */
    @Override
    public ZtLjbj getSbZipData(File zipFile, String id) {
        ZtKhBj byId = ztKhBjService.getById(id);
        if (byId==null){
            throw new JeecgBootException("错误不存在该id");
        }
        // 解压获取数据
        String uid= IdWorker.getIdStr();
        TuzhiData tuzhiData = bjZipUtil.getTuzhiDataByZip(zipFile, id+File.separator+uid);
        // 添加数据
        ZtLjbj ljbj = new ZtLjbj();
        ljbj.setId(uid);
        ljbj.setMainId(id);
        ljbj.setName(tuzhiData.getFileName());
        setLjBjData(ljbj,tuzhiData);
        return ljbj;
    }

    /**
     * 设置 ljbj 的信息
     * @param ljbj
     * @param tuzhiData
     */
    private void setLjBjData(ZtLjbj ljbj, TuzhiData tuzhiData) {
        StpData stpData = tuzhiData.getStpData();
        TuZhi tuZhi = tuzhiData.getTuZhi();

        ljbj.setYmt(tuZhi.getYmt());

        // 实际的体积
        ljbj.setSjtj(stpData.getSjTj());
        // 表面积单位转换：cm² 转 dm²
        Double sjBmjCm2 = stpData.getSjBmj(); // 获取平方厘米单位的表面积
        Double sjBmjDm2 = 0.0;
        if (sjBmjCm2 != null) {
            sjBmjDm2 = sjBmjCm2 / 100.0; // 进行单位转换
            sjBmjDm2 = BigDecimal.valueOf(sjBmjDm2).setScale(4, RoundingMode.HALF_UP).doubleValue();
        }
        ljbj.setBmj(sjBmjDm2);
        // 取出旧的加工时长  获取新的加工时长 对比加工时长的变化
        Integer jgTime = ljbj.getJgTime();
        ljbj.setLastJgTime(jgTime);
        // 加入新的加工时长
        ljbj.setJgTime(stpData.getTime() > 0 ? stpData.getTime() : 0);
        List<Double> mpcc = stpData.getMpcc();
        // 使用 BigDecimal 进行精确四舍五入
        // 设置毛坯尺寸
        Mpyl.Flyl flyl =  mpylConfig.getFlyl();
        Double c = BigDecimal.valueOf(mpcc.get(0)+flyl.getLength()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        Double k = BigDecimal.valueOf(mpcc.get(1)+flyl.getWidth()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        Double g = BigDecimal.valueOf(mpcc.get(2)+flyl.getHeight()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        g = processDouble(g);

        ljbj.setMpcc(c+"x"+k+"x"+g);
        // 设置件数
        ljbj.setNum(tuZhi.getPcs());
        //  TODO 设置文件列表
        String pdf2dPath = getPathStr(tuzhiData.getFile2DPath());
        String img2dPath = getPathStr(tuzhiData.getFileImgPath());

        String stp3dPath = getPathStr(tuzhiData.getFile3DPath());
        String stl3dPath = getPathStr(tuzhiData.getStpData().getStl());
        String img3dPath = getPathStr(tuzhiData.getStpData().getImg());


        String file2dPaths = StrCommonUtil.stringSplitAdd(pdf2dPath, img2dPath);
        String file3dPaths = StrCommonUtil.stringSplitAdd(stp3dPath, stl3dPath,img3dPath);
        ljbj.setFiles(file3dPaths);
        ljbj.setTuzFile(file2dPaths);

        // 设置零件名称 和试制号
        ljbj.setTitle(tuZhi.getTitle());
        ljbj.setPm(tuZhi.getPm());

        // 检查试制号是否存在，如果不存在则 错误
        ljbj.setSzh(tuZhi.getIdCode());

        // 匹配识别到的数据 并填加数据
        List<CbMatchInterface> cbMatchList = cbMatchUtil.getSortedByCustomPriority();
        for (CbMatchInterface cbMatchItem : cbMatchList) {
            // TODO 内部方法增加 匹配的日志  输出的图纸--> 匹配的数据
            cbMatchItem.matchExecute(ljbj,tuzhiData);
        }
//        ljbj.setSjtj()
        log.info("识别的图纸数据：{}",tuzhiData.toString());
        ljbj.setState(BJStateEnum.WBJ.getValue());
        String tuzhiJson = JSONObject.toJSONString(tuzhiData);
        ljbj.setSbJson(tuzhiJson);
        // 设置零件加工时长  IdWorker.getIdStr()
        List<ZtLjJgcc> jgccList = new ArrayList<>();
        Integer totalTime = ljbj.getJgTime();
        List<JcVo> jc = stpData.getJc();
        Double yuDoule = 1.0;
        for (int i = 0; i < jc.size(); i++) {
            JcVo jcVo = jc.get(i);
            ZtLjJgcc jgcc = new ZtLjJgcc();
            jgcc.setName(jcVo.getName());
            jgcc.setJgTime(jcVo.getTime());
            if (totalTime<0){
                continue;
            }
            Double zd = 0.0;
            if (i != jc.size()-1){
                zd = Math.round( (jcVo.getTime() * 100.0 / totalTime) ) / 100.0;
                jgcc.setScZb(zd);
                yuDoule = yuDoule - zd;
            }else {
                jgcc.setScZb(yuDoule);
            }

            jgccList.add(jgcc);
        }
        ljbj.setLjJgccList(jgccList);
    }

    /**
     * 如果尺寸是 奇数需要加1
     * @param g
     * @return
     */
    public static double processDouble(double g) {
        // 处理小数部分：如果有小数，向上进一
        double ceilValue = Math.ceil(g);
        // 判断进一后的整数部分是否为奇数
        if ((int) ceilValue % 2 != 0) {
            // 如果是奇数，再加1
            return ceilValue + 1.0;
        } else {
            // 如果是偶数，保持不变
            return ceilValue;
        }
    }



    @Override
    public void sbZipDataAsyncExecutor(File file, String id,Runnable startHandler,BiConsumer<Boolean, String> resultHandler) {
        // 异步执行
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
            startHandler.run();
            this.sbZipData(file, id);
        }, executorList);

        // 异常处理
        future.exceptionally(ex -> {
            resultHandler.accept(false,ex.getMessage());
            log.error(ex.getMessage(),ex);
            return null;
        });
        // 仅在成功时执行的操作
        future.thenAccept((v) -> {
            resultHandler.accept(true,"");
        });
    }

    @Override
    public void sbZipDataAsyncExecutor(String filePath, String id,Runnable startHandler,BiConsumer<Boolean, String> resultHandler) {
        File file = new File(filePath);
        this.sbZipDataAsyncExecutor(file,id,startHandler,resultHandler);
    }


    /**
     * 判断是否需要 待完善
     * @param ljbj
     * @return
     */
    private Boolean hasWs(ZtLjbj ljbj) {
        // 如果加工时间小于0 那不能报价的
        if (ljbj.getJgTime()<=0){
            return true;
        }
        // 获取实体类的所有的表字段
        Field[] allFields = TableBeanUtil.getAllFields(ljbj.getClass());
        for (Field  item : allFields) {
            BjNotBlank annotation = item.getAnnotation(BjNotBlank.class);
            if (annotation==null){
                continue;
            }
            // 如果不为空
            Object value=null;
            try {
                item.setAccessible(true);
                value  = item.get(ljbj);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (value == null){
                return true;
            }
            // 如果是字符串类型
            if(value instanceof String){
                String valueItem = (String)value;
                if (StringUtils.isBlank(valueItem)){
                    return true;
                }
            }

        }
        if (ljbj.getNum()==null || ljbj.getNum()<=0){
            return true;
        }

        return false;
    }

    /**
     * 开始报价
     * @param id
     */
    @Override
    public void updateBjById(String id,BJStateEnum type) {
        ZtLjbj ljItem = this.getById(id);
        if (ljItem==null){
            throw new JeecgBootException("错误！，该数据不存在。");
        }
        // 计算报价列表
        ZtLjbj ztLjbj = computeBj(ljItem);
        List<ZtFymx> openFymxList = ztLjbj.getFymxList();
        if (!BJStateEnum.RGSHWC.equals(type)){
            // 默认先把总费用 给最终成交价
            Double dj  = 0.0;
            try {
                dj = ztLjbj.getZfy()/ztLjbj.getNum();
            }catch (Exception e){
                e.printStackTrace();
            }
            ljItem.setZzJg(dj);
        }
        // 获取并添加 费用明细
        ljItem.setState(type.getValue());
        // 如果存在历史报价明细，就将其删除
        ztFymxService.removeByMainId(id);
        ztFymxService.saveBatch(openFymxList);
        // 根据零件主表获取数据
        List<ZtLjJgcc> jgccList = ztLjJgccService.getListByMainid(ztLjbj.getId());
        // 获取
        Double jjfMoney = 0.0;
        for (ZtFymx ztFymx : openFymxList) {
             if (FyTypeEnum.JJF.getValue().equals(ztFymx.getType())){
                 jjfMoney = ztFymx.getFy();
                 break;
             }
        }
        // 变成单价
        jjfMoney = ChatVoFactoryUtil.roundHalfUpDecimals(jjfMoney/ztLjbj.getNum(),2);

        Double yuMoney = jjfMoney;
        Integer yuJgTime = ljItem.getJgTime();
        for (int i = 0; i < jgccList.size(); i++) {
            ZtLjJgcc jgcc = jgccList.get(i);
            Double scZb = jgcc.getScZb();
            if (i < jgccList.size()-1){
                Double fy = jjfMoney * scZb;
                Double jgTimeDb = ljItem.getJgTime() * scZb;
                jgcc.setMoney(fy);
                int jgTime = jgTimeDb.intValue();
                jgcc.setJgTime(jgTime);
                yuMoney = yuMoney - fy;
                yuJgTime = yuJgTime - jgTime;
            }else {
                jgcc.setMoney(yuMoney);
                jgcc.setJgTime(yuJgTime);
            }
        }
        ztLjJgccService.updateBatchById(jgccList);
        this.updateById(ljItem);
    }

    /**
     * 计算报价信息
     * @param ljItem
     * @return
     */
    @Override
    public ZtLjbj computeBj(ZtLjbj ljItem) {
        // 是否需要完善
        Boolean aBoolean = hasWs(ljItem);
        if (aBoolean){
            ljItem.setState(BJStateEnum.WBJ.getValue());
        }
        List<CbMatchInterface> cbMatchInterfaceList = cbMatchUtil.getSortedByCustomPriority();
        List<BjftType> list = bjftTypeService.getList();
        BjAllDataVo bjAllDataVo = new BjAllDataVo(list);
        // 获取配置的
        for (CbMatchInterface item : cbMatchInterfaceList) {
            item.computeBj(ljItem,bjAllDataVo);
        }
        // 计算人工成本  和 其他费用  、 管理费和利润费
        computeRgfBj(ljItem,bjAllDataVo);
        computeQtfBj(ljItem,bjAllDataVo);
        computeGllrBj(ljItem,bjAllDataVo);
        List<ZtFymx> openFymxList = bjAllDataVo.getOpenFymxList();
        // 排序
        openFymxList.sort(Comparator.comparingInt(ZtFymx::getPx));
        ljItem.setFymxList(openFymxList);
        Double sum = 0.0;
        for (ZtFymx ztFymx : openFymxList) {
            String name = FyTypeEnum.getTextByValue(ztFymx.getType());
            ztFymx.setName(name);
            sum += ztFymx.getFy();
        }
        // 计算总费用
        ljItem.setZfy(sum);
        return ljItem;
    }

    @Override
    public void addSbZipData(TaskData taskData) {
//        fileProcessUtil.add(taskData.getId(),taskData);
        fileQueueUtil.add(taskData);
    }

    /**
     * TODO 需修改 获取正在上传的解析的列表
     * @param id
     * @return
     */
    @Override
    public List<TaskData> getAiZipUploadList(String id) {
//        ProcessData<TaskData> idleProcessDataId = fileProcessUtil.getProcessLineId(id);
//        if (idleProcessDataId==null){
//            return new ArrayList<>();
//        }
//        return idleProcessDataId.getTaskData();
        return fileQueueUtil.getTaskListLineId(id);
    }

    @Override
    public Map<String, List<TaskData>> getMapProgressList() {
        return fileQueueUtil.getTaskDataMap();
    }

    /**
     * 零件报价附表-停止识别列表
     * @param id
     * @param msgId
     */
    @Override
    public void stopAiZipUpload(String id, String msgId) {
        // 停止一整个通道的任务
        if (StringUtils.isBlank(msgId)){
            //fileProcessUtil.stopLine(id);
            fileQueueUtil.stopLine(id);
            return;
        }
       // fileProcessUtil.stop(id,msgId);
        fileQueueUtil.stop(id,msgId);
    }

    /**
     * 重新识别
     * @param id
     */
    @Override
    public Boolean recognize(String id) {
        log.info("数据id为{}，重新识别开始",id);
        ZtLjbj item = this.getById(id);
        if (item==null){
            return false;
        }
        List<String> fileList = StrCommonUtil.split(item.getFiles());
        List<String> tzList = StrCommonUtil.split(item.getTuzFile());
        // 校验并提取文件路径
        Optional<String> pngFileOpt = tzList.stream().filter(path -> path.toLowerCase().endsWith(".png")).findFirst();
        Optional<String> pdfFileOpt = tzList.stream().filter(path -> path.toLowerCase().endsWith(".pdf")).findFirst();
        Optional<String> stpFileOpt = fileList.stream().filter(path -> path.toLowerCase().endsWith(".stp") || path.toLowerCase().endsWith(".step") || path.toLowerCase().endsWith(".prt") ).findFirst() ;
        // 验证必要文件是否存在
        String imgFilePath = pngFileOpt.orElse(null);
        String stpFilePath = stpFileOpt.orElse( null);
        String pdfFilePath = pdfFileOpt.orElse( null);
        if (imgFilePath==null || stpFilePath==null){
            return false;
        }
        imgFilePath = bjZipUtil.getPath(imgFilePath);
        stpFilePath = bjZipUtil.getPath(stpFilePath);
        // 开始重新识别

        // 异步执行第一个个任务
        String finalImgFilePath = imgFilePath;
        CompletableFuture<TuzhiData> tuzhiDataFuture = CompletableFuture.supplyAsync(() ->
                bjZipUtil.getImgData(finalImgFilePath)
        );
        // 异步执行第二个任务
        String finalStpFilePath = stpFilePath;
        CompletableFuture<StpData> stpDataFuture = CompletableFuture.supplyAsync(() ->
                 bjZipUtil.getStpData(finalStpFilePath)
        );
        // 等待所有任务完成并获取结果
        CompletableFuture<Void> allOf = CompletableFuture.allOf(tuzhiDataFuture, stpDataFuture);

        // 阻塞等待所有任务完成
        TuzhiData tuzhiData = null;
        StpData stpData =null;
        try {
            allOf.get();
            // 获取每个任务的结果
            tuzhiData = tuzhiDataFuture.get();
            stpData = stpDataFuture.get();
        } catch (Exception e) {
            // 提取图片数据
            log.error("异步执行异常：{}",e.getMessage());
            tuzhiData =  bjZipUtil.getImgData(finalImgFilePath);
            stpData = bjZipUtil.getStpData(finalStpFilePath);
        }

        tuzhiData.setFile3DPath(stpFilePath);
        tuzhiData.setFile2DPath(pdfFilePath);
        tuzhiData.setStpData(stpData);
        // 设置信息
        setLjBjData(item, tuzhiData);

        this.myUpdateById(item);
        // 判断是否 可以进行自动报价
        Boolean flag = hasWs(item);
        if (flag){
            updateBjById(item.getId(),BJStateEnum.WBJ);
        }else {
            // 开始报价
            updateBjById(item.getId(),BJStateEnum.ZDBJWC);
        }
        log.info("数据id为{}，重新识别结束",id);
        return true;
    }

    /**
     * 重新识别 stp数据
     * @param id
     * @return
     */
    @Override
    public Boolean recognizeStp(String id) {
        log.info("数据id为{}，重新识别三维Stp数据开始",id);
        ZtLjbj item = this.getById(id);
        if (item==null){
            return false;
        }
        List<String> fileList = StrCommonUtil.split(item.getFiles());
        Optional<String> stpFileOpt = fileList.stream().filter(path -> path.toLowerCase().endsWith(".stp") || path.toLowerCase().endsWith(".step") || path.toLowerCase().endsWith(".prt") ).findFirst() ;
        String stpFilePath = stpFileOpt.orElse( null);
        stpFilePath = bjZipUtil.getPath(stpFilePath);
        StpData stpData = bjZipUtil.getStpData(stpFilePath);
        TuzhiData tuzhiData = JSONObject.parseObject(item.getSbJson(),TuzhiData.class);
        tuzhiData.setStpData(stpData);
        setLjBjData(item, tuzhiData);
        this.myUpdateById(item);
        // 判断是否 可以进行自动报价
        Boolean flag = hasWs(item);
        if (flag){
            updateBjById(item.getId(),BJStateEnum.WBJ);
        }else {
            // 开始报价
            updateBjById(item.getId(),BJStateEnum.ZDBJWC);
        }
        log.info("数据id为{}，重新识别三维Stp数据结束",id);
        return true;
    }

    /**
     * 添加重新识别的队列
     * @param id
     */
    @Override
    public void addRecognizeTask(String id,Integer sbType) {
        TaskRecognize taskRecognize = new TaskRecognize();
        taskRecognize.setMsgId(IdWorker.getIdStr());
        taskRecognize.setLjId(id);
        taskRecognize.setSbType(sbType);
        taskRecognize.setStatus(TaskEnum.DDSB.getValue());
        recognizeProcessUtil.add(taskRecognize);
    }

    /**
     * 设置重新识别的状态  TaskEnum 的枚举值
     * @param records
     */
    @Override
    public void setRecognizeState(List<ZtLjbj> records) {
        List<TaskRecognize> list =  Optional.ofNullable(recognizeProcessUtil.getList()).orElse(new ArrayList<>());
        Map<String, TaskRecognize> recognizeMap = list.stream().collect(Collectors.toMap(
                TaskRecognize::getLjId,
                task -> task,
                (existing, replacement) -> existing
        ));
        for (ZtLjbj record : records) {
            TaskRecognize taskRecognize = recognizeMap.get(record.getId());
            if (taskRecognize == null){
                continue;
            }
            record.setCxsbState(taskRecognize.getStatus());
        }
    }

    /**
     * 获取识别中的列表
     * @return
     */
    public List<TaskRecognize>  getSbTaskList() {
        return Optional.ofNullable(recognizeProcessUtil.getList()).orElse(new ArrayList<>());
    }

    /**
     * 获取某个分组的 历史的和正在识别的文件名称列表
     * @param orderId
     * @return
     */
    @Override
    public List<String> getHistoryFileNames(String orderId) {
        List<ZtLjbj> list =  Optional.ofNullable(this.getListByMainId(orderId)).orElse(new ArrayList<>());
        List<TaskData> aiZipUploadList = this.getAiZipUploadList(orderId);
        List<String> fileNames = new ArrayList<>();
        for (ZtLjbj ztLjbj : list) {
            fileNames.add(ztLjbj.getName());
        }
        for (TaskData taskData : aiZipUploadList) {
            String name = taskData.getName();
            name = name.substring(0, name.length() - 4);
            fileNames.add(name);
        }
        fileNames = fileNames.stream().distinct().collect(Collectors.toList());
        return fileNames;
    }

    /**
     * 重新使用原来的 ai识别的json 数据重新匹配
     * @param id
     */
    @Override
    public void rematchBj(String id) {
        // 通过压缩文件 获取并设置匹配零件信息
        ZtLjbj item = this.getById(id);
        TuzhiData tuzhiData = JSONObject.parseObject(item.getSbJson(), TuzhiData.class);
        setLjBjData(item,tuzhiData);
        BJStateEnum enumByValue;
        Boolean flag = hasWs(item);
        if (flag){
            enumByValue  =  BJStateEnum.WBJ;
        }else {
            enumByValue  =  BJStateEnum.ZDBJWC;
        }
        // 保存数据
        this.updateById(item);
        // 计算报价
        this.updateBjById(id,enumByValue);
    }

    /**
     * 重新使用原来的 ai识别的json 数据批量重新匹配
     * @param idList
     */
    @Override
    public void batchRematchBj(List<String> idList) {
        for (String id : idList) {
            this.rematchBj(id);
        }
    }

    /**
     * 查询重复的历史数据
     * @return
     */
    @Override
    public List<Map<String, String>> queryCf() {
        return ztLjbjMapper.queryCf();
    }

    @Override
    public List<String> getMainIdErrorList() {
        List<Map<String, String>> mapList = Optional.ofNullable(ztLjbjMapper.queryCf()).orElse(new ArrayList<>()) ;
        List<String> mainIds = mapList.stream().map(item -> item.get("main_id")).distinct().collect(Collectors.toList());
        return mainIds;
    }

    /**
     * 根据一码通获取详细的信息
     * @param ymt
     * @return
     */
    @Override
    public ZtLjbj getInfoByYmt(String ymt) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getYmt,ymt);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.isEmpty()){
            return null;
        }
        ZtLjbj item = list.get(0);
        this.setInfo(item);
        return item;
    }

    /**
     * 检查是否存在
     * @param ymt
     * @return
     */
    @Override
    public Boolean checkCzByYmt(String ymt) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getYmt,ymt);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.isEmpty()){
            return false;
        }
        return true;
    }


    /**
     * @param id
     * @return
     */
    @Override
    public ZtLjbj getInfoById(String id) {
        ZtLjbj item = this.getById(id);
        if (item==null){
            return null;
        }
        this.setInfo(item);
        return item;
    }

    /**
     * 根据试制号，和零件名称查询 详细信息
     * @param szh
     * @param ljName
     * @return
     */
    @Override
    public ZtLjbj getInfoBySzhAndLjName(String szh, String ljName) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getSzh,szh).eq(ZtLjbj::getTitle,ljName);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.isEmpty()){
            return null;
        }
        ZtLjbj item = list.get(0);
        this.setInfo(item);
        return item;
    }

    /**
     * 设置详细信息
     * @param item
     */
    @Override
    public void setInfo(ZtLjbj item) {
        String id = item.getId();
        QueryWrapper<ZtFymx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtFymx::getMainId,id);
        List<ZtFymx> list = Optional.ofNullable(ztFymxService.list(queryWrapper)).orElse(new ArrayList<>());
        Double sum = 0.0;
        for (ZtFymx ztFymx : list) {
            String name = FyTypeEnum.getTextByValue(ztFymx.getType());
            ztFymx.setName(name);
            sum += ztFymx.getFy();
        }
        // 计算总费用
        //item.setZfy(sum);
        item.setFymxList(list);

        Double zzSum = 0.0;
        try {
            zzSum = item.getZzJg() * item.getNum();
        }catch (Exception e){
        }
        sum = ChatVoFactoryUtil.roundHalfUpDecimals(sum,2);
        zzSum = ChatVoFactoryUtil.roundHalfUpDecimals(zzSum,2);
        item.setZfy(sum);
        item.setZzZfy(zzSum);

        // 获取A B 面的费用数据
        List<ZtLjJgcc> jgccList = ztLjJgccService.getListByMainid(id);
        item.setLjJgccList(jgccList);
    }


    /**
     * 计算人工费
     * @param ljItem
     * @param bjAllDataVo
     */
    private ZtFymx computeRgfBj(ZtLjbj ljItem,BjAllDataVo bjAllDataVo){
        Integer px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);

        Rgcb.Bcf bcf = rgcbConfig.getBcf();
        Rgcb.Tjf tjf = rgcbConfig.getTjf();

        Integer num = ljItem.getNum();
        // 加工时间 小时
        Double jgTime = ljItem.getJgTime() / 3600.0;
        Double bcfNum = bcf.getBcf()*bcf.getBcxs()*jgTime;
        // 值机时间小时
        Double zjsj = tjf.getTjsj()/60;
        Double tjfNum =  tjf.getTjjg()*zjsj*num;
        Double fy = bcfNum+tjfNum;

        jgTime = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jgTime);
        zjsj = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(zjsj);

        String info ="编程费 × 编程系数 × 加工时长(小时) + 值机费×固定操作人员时长(小时) × 数量";
        String jsgs = bcf.getBcf()+"*"+bcf.getBcxs()+"*"+jgTime+"+"+tjf.getTjjg()+"*"+zjsj+"*"+num;
        String bz ="";



        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.RGF);
        if (!flag){
            fy = 0.0;
            bz += ";"+FyTypeEnum.RGF.getText()+"组成被关闭";
        }

        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.RGF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo(info);

        ztFymx.setJsgs(jsgs);
        ztFymx.setPx(px);
        ztFymx.setBz("");
        ztFymx.setMainId(ljItem.getId());
        ztFymx.setBz(bz);
        //ztFymxService.save(ztFymx);
        bjAllDataVo.setFymx(FyTypeEnum.RGF,ztFymx);
        return ztFymx;
    }

    /**
     * 计算其他费
     * @param ljItem
     * @param bjAllDataVo
     */
    private ZtFymx computeQtfBj(ZtLjbj ljItem,BjAllDataVo bjAllDataVo){
        Integer px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);
        // 其他费 =（材料费+热处理费+机加费+表处费+人工费）×税率
        Double clf = bjAllDataVo.getFymx(FyTypeEnum.CLF).getFy();
        Double rclf = bjAllDataVo.getFymx(FyTypeEnum.RCLF).getFy();
        Double jjf = bjAllDataVo.getFymx(FyTypeEnum.JJF).getFy();
        Double bcf = bjAllDataVo.getFymx(FyTypeEnum.BCF).getFy();
        Double rgf = bjAllDataVo.getFymx(FyTypeEnum.RGF).getFy();
        //  其他费
        double sl = qtcbConfig.getSl()/100.0;

        Double fy = (clf+rclf+jjf+bcf+rgf)*sl;

        // 4舍5入
        clf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(clf);
        rclf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rclf);
        jjf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jjf);
        bcf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(bcf);
        rgf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rgf);

        String bz="";
        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.QTF);
        if (!flag){
            fy = 0.0;
            bz += ";"+FyTypeEnum.QTF.getText()+"组成被关闭";
        }


        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.QTF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("(材料费+热处理费+机加费+表处费+人工费)×税率");
        ztFymx.setJsgs("("+clf+"+"+rclf+"+"+jjf+"+"+bcf+"+"+rgf+")*"+sl);
        ztFymx.setPx(px);
        ztFymx.setBz(bz);
        ztFymx.setMainId(ljItem.getId());
        //ztFymxService.save(ztFymx);
        // 其他费用
        bjAllDataVo.setFymx(FyTypeEnum.QTF,ztFymx);
        return ztFymx;
    }

    /**
     * 计算管理利润费
     * @param ljItem
     * @param bjAllDataVo
     */
    private ZtFymx computeGllrBj(ZtLjbj ljItem,BjAllDataVo bjAllDataVo){
        Integer px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);

        // 管理利润费 =(材料费+热处理费+机加费+表处费+人工费+其他费)×管理费系数&利润;
        Double clf = bjAllDataVo.getFymx(FyTypeEnum.CLF).getFy();
        Double rclf = bjAllDataVo.getFymx(FyTypeEnum.RCLF).getFy();
        Double jjf = bjAllDataVo.getFymx(FyTypeEnum.JJF).getFy();
        Double bcf = bjAllDataVo.getFymx(FyTypeEnum.BCF).getFy();
        Double rgf = bjAllDataVo.getFymx(FyTypeEnum.RGF).getFy();
        Double qtf = bjAllDataVo.getFymx(FyTypeEnum.QTF).getFy();
         // 根据客户 获取 管理费系数&利润
        ZtKhxx khxx = getKhxxByMainId(ljItem.getMainId());
        // 利润率
        Double lrl = khxx == null ? 0.0 : (khxx.getLrl() == null ? 0.0 : khxx.getLrl());
        lrl = lrl/100.0;

        // 计算管理利润费
        Double fy = (clf+rclf+jjf+bcf+rgf+qtf)* lrl;

        // 4舍5入
        clf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(clf);
        rclf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rclf);
        jjf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jjf);
        bcf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(bcf);
        rgf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rgf);
        qtf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(qtf);

        String bz="";
        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.GLLRF);
        if (!flag){
            fy = 0.0;
            bz += ";"+FyTypeEnum.GLLRF.getText()+"组成被关闭";
        }


        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.GLLRF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("(材料费+热处理费+机加费+表处费+人工费+其他费)×管理费系数&利润");
        ztFymx.setJsgs("("+clf+"+"+rclf+"+"+jjf+"+"+bcf+"+"+rgf+"+"+qtf+")*"+lrl);
        ztFymx.setPx(px);
        ztFymx.setBz(bz);
        ztFymx.setMainId(ljItem.getId());
        //ztFymxService.save(ztFymx);
        // 其他费用
        bjAllDataVo.setFymx(FyTypeEnum.GLLRF,ztFymx);

        return ztFymx;
    }

    /**
     * 根据主表id 获取 客户信息
     * @param mainId
     * @return
     */
    private ZtKhxx getKhxxByMainId(String mainId){
        ZtKhBj byId = ztKhBjService.getById(mainId);
        if (byId==null){
            return null;
        }
        String khId = byId.getKh();
        if (StringUtils.isBlank(khId)){
            return null;
        }
        return ztKhxxService.getById(khId);
    }


    /**
     * 获取相对路径
     * @param path
     * @return
     */
    private String getPathStr(String path){
        if (path == null || path.isEmpty()) {
            return "";
        }
        // 统一将反斜杠替换为正斜杠
        String normalizedPath = path.replace('\\', '/');
        // 使用基准路径分割字符串
        int index = normalizedPath.indexOf(upLoadPath);
        if (index != -1) {
            // 提取基准路径后的部分
            return normalizedPath.substring(index + upLoadPath.length()+1);
        }
        return normalizedPath;
    }


    @Override
    public void myRemoveById(String id) {
        // 删除关联表的费用信息
        ztFymxService.removeByMainId(id);
        // 删除
        ztLjJgccService.removeByMainId(id);
        this.removeById(id);
        // 文件夹路径
//        String dirPath = upLoadPath + File.separator+id;
//        File directory = new File(dirPath);
//        try {
//            // 使用 Apache Commons IO 删除目录（推荐）
//            FileUtils.deleteDirectory(directory);
//        } catch (IOException e) {
//            log.error("删除文件夹失败: " + dirPath, e);
//        }
    }

    @Override
    public void myRemoveByIds(List<String> ids) {
        if (ids==null){
            return;
        }
        for (String id : ids) {
            myRemoveById(id);
        }
    }

    /**
     * 设置费用明细
     * @param records
     */
    @Override
    public void setFymxList(List<ZtLjbj> records) {
        if (records==null || records.isEmpty()){
            return;
        }
        List<String> ljIds = records.stream().map(ZtLjbj::getId).collect(Collectors.toList());
        // 费用明细 list
        QueryWrapper<ZtFymx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtFymx::getMainId,ljIds);
        List<ZtFymx> list = Optional.ofNullable(ztFymxService.list(queryWrapper)).orElse(new ArrayList<>());

        // 获取A B 面的费用数据
        Map<String, List<ZtLjJgcc>> jgccMap = ztLjJgccService.getMapListByMainids(ljIds);

        Map<String, List<ZtFymx>> groupedMap = list.stream().collect(Collectors.groupingBy(ZtFymx::getMainId));
        for (ZtLjbj record : records) {
            String id = record.getId();
            List<ZtFymx> ztFymxes = Optional.ofNullable(groupedMap.get(id)).orElse(new ArrayList<>());
            List<ZtLjJgcc> jgccList = Optional.ofNullable(jgccMap.get(id)).orElse(new ArrayList<>());
            record.setLjJgccList(jgccList);
            record.setFymxList(ztFymxes);
            for (ZtFymx ztFymx : ztFymxes) {
                String name = FyTypeEnum.getTextByValue(ztFymx.getType());
                ztFymx.setName(name);
            }

            // 计算总费用
            Double bjSum  = ztFymxes.stream().mapToDouble(ZtFymx::getFy).sum();
            Double zzSum = 0.0;
            try {
                zzSum = record.getZzJg() * record.getNum();
            }catch (Exception e){
            }
            bjSum = ChatVoFactoryUtil.roundHalfUpDecimals(bjSum,2);
            zzSum = ChatVoFactoryUtil.roundHalfUpDecimals(zzSum,2);
            record.setZfy(bjSum);
            record.setZzZfy(zzSum);
        }
        // 设置A B 面详细信息

    }

    /**
     * 根据主表id 获取详细的信息
     * @param id
     * @return
     */
    @Override
    public List<ZtLjbj> getInfoListByMainId(String id) {
        QueryWrapper<ZtLjbj> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getMainId,id);
        List<ZtLjbj> list = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>()) ;
        this.setFymxList(list);
        return list;
    }

    /**
     * 根据主表id 获取列表数据
     * @param id
     * @return
     */
    @Override
    public List<ZtLjbj> getListByMainId(String id) {
        QueryWrapper<ZtLjbj> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getMainId,id);
        List<ZtLjbj> list = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>()) ;
        return list;
    }


}
