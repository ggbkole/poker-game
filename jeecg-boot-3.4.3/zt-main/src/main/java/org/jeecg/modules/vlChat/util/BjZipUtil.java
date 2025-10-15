package org.jeecg.modules.vlChat.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.bjConfig.rgcb.vo.UgServerConfig;
import org.jeecg.modules.util.ImageCropperUtil;
import org.jeecg.modules.util.ZipUtil;
import org.jeecg.modules.vlChat.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

import java.io.File;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
@Slf4j
@Component
public class BjZipUtil {

    @Value("${zt.ollama.chat}")
    private String chatUrl;

    @Value("${zt.ug.url}")
    private String ugUrl;

    @Value("${spring.profiles.active}")
    private String active;


    @Value(value = "${jeecg.path.upload}")
    private String uploadpath;

    @Autowired
    private ChatVoFactoryUtil chatVoFactoryUtil;

    /**
     * ug 服务列表
     */
    @Autowired
    private UgServerConfig ugServerConfig;

    private Integer ugServerIndex = 0;
    private Integer aiServerIndex = 0;



    /**
     * 获取zip压缩文件并解析图纸数据
     * @param file
     * @return
     */
    public TuzhiData  getTuzhiDataByZip(File file,String tempPathStr){
        String dirPath = uploadpath + File.separator+tempPathStr+File.separator;
        String fileName = getFileName(file);
        // 解压出来的全部文件的文件路径
        List<String> fileList = ZipUtil.unZipFiles(file, dirPath);
        // 校验并提取文件路径
        Optional<String> pdfFileOpt = fileList.stream().filter(path -> path.toLowerCase().endsWith(".pdf")).findFirst();
        Optional<String> stpFileOpt = fileList.stream().filter(path -> path.toLowerCase().endsWith(".stp") || path.toLowerCase().endsWith(".step") || path.toLowerCase().endsWith(".prt") ).findFirst() ;
        // 验证必要文件是否存在
        String pdfFilePath = pdfFileOpt.orElseThrow(() ->
                new IllegalArgumentException("解压结果中未找到PDF文件")
        );
        String stpFilePath = stpFileOpt.orElseThrow(() ->
                new IllegalArgumentException("解压结果中未找到STP文件")
        );

        // ai服务列表  先注释
//        List<UgServerConfig.AiServer> aiList =  Optional.ofNullable(ugServerConfig.getAiList()).orElse(new ArrayList<>()) ;
//        aiList = aiList.stream().filter(UgServerConfig.AiServer::getOpen).collect(Collectors.toList());
//        String aiChatUrl = chatUrl;
//        String model = "qwen2.5vl:72b";
//        if (!aiList.isEmpty()){
//            aiServerIndex= aiServerIndex % aiList.size();
//            UgServerConfig.AiServer aiServer = aiList.get(aiServerIndex);
//            aiServerIndex++;
//            if (StringUtils.isNotBlank(aiServer.getUrl())){
//                aiChatUrl = aiServer.getUrl();
//                model = aiServer.getModel();
//            }
//        }
        // 异步执行第一个个任务
        CompletableFuture<TuzhiData> tuzhiDataFuture = CompletableFuture.supplyAsync(() ->
                chatVoFactoryUtil.getImgData(chatUrl, pdfFilePath, dirPath)
        );
        // 异步执行第二个任务
        CompletableFuture<StpData> stpDataFuture = CompletableFuture.supplyAsync(() ->
                this.getStpData(stpFilePath)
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
            tuzhiData = chatVoFactoryUtil.getImgData(chatUrl, pdfFilePath, dirPath);
            stpData = this.getStpData(stpFilePath);
        }

//        // 设置pdf 和 stp 文件路径
        tuzhiData.setFile2DPath(pdfFilePath);
        tuzhiData.setFile3DPath(stpFilePath);
        tuzhiData.setStpData(stpData);
        tuzhiData.setFileName(fileName);

//        String mat = tuzhiData.getTuZhi().getMat();
//        String fileImgPath = tuzhiData.getFileImgPath();
//        tuzhiData = JSONObject.parseObject("{\n" +
//                "    \"file2DPath\": \"/opt/zt-bjtlnew/upload\\\\1962773957827563522\\\\00-ZMG-MMI-003_JIG----20.pdf\",\n" +
//                "    \"file3DPath\": \"/opt/zt-bjtlnew/upload\\\\1962773957827563522\\\\00-zmg-mmi-003_jig.stp\",\n" +
//                "    \"fileImgPath\": \"/opt/zt-bjtlnew/upload\\\\1962773957827563522\\\\00-ZMG-MMI-003_JIG----20_1.png\",\n" +
//                "    \"fileName\": \"00-zmg-mmi-003_jig@20\",\n" +
//                "    \"stpData\": {\n" +
//                "        \"img\": \"C:\\\\opt\\\\zt-bjtlnew\\\\upload\\\\1962773957827563522\\\\00-zmg-mmi-003_jig.jpg\",\n" +
//                "        \"jc\": [\n" +
//                "            {\n" +
//                "                \"name\": \"A面\",\n" +
//                "                \"time\": 549\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"name\": \"B面\",\n" +
//                "                \"time\": 159\n" +
//                "            }\n" +
//                "        ],\n" +
//                "        \"mpcc\": [\n" +
//                "            24,\n" +
//                "            15,\n" +
//                "            10\n" +
//                "        ],\n" +
//                "        \"sjBmj\": 15.5583,\n" +
//                "        \"sjTj\": 1.75994,\n" +
//                "        \"stl\": \"C:\\\\opt\\\\zt-bjtlnew\\\\upload\\\\1962773957827563522\\\\00-zmg-mmi-003_jig.stl\",\n" +
//                "        \"time\": 709\n" +
//                "    },\n" +
//                "    \"tuZhi\": {\n" +
//                "        \"bmccd\": \"Ra 3.2\",\n" +
//                "        \"finish\": \"黑色喷砂阳极\",\n" +
//                "        \"idCode\": \"97H003144081\",\n" +
//                "        \"jd\": 0.02,\n" +
//                "        \"mat\": \"AL6061\",\n" +
//                "        \"pcs\": 2,\n" +
//                "        \"rcl\": \"无明确标注\",\n" +
//                "        \"title\": \"转轴固定座21\"\n" +
//                "    }\n" +
//                "}", TuzhiData.class);
//        tuzhiData.getTuZhi().setMat(mat);

//        tuzhiData.setFileImgPath(fileImgPath);
        return tuzhiData;
    }

    public String  getPath(String path){
        return uploadpath + File.separator+path;
    }


    /**
     * 根据图片地址 获取图纸信息
     * @param imgPath
     * @return
     */
    public TuzhiData getImgData(String imgPath){
        return chatVoFactoryUtil.getImgData(chatUrl, imgPath);
    }

    /**
     * 根据stp 文件获取解析文件信息
     * @param stpFilePath
     * @return
     */
    public StpData  getStpData(String stpFilePath) {
        StpData stpData =null;
        String ugUrlTemp = ugUrl;
        List<UgServerConfig.UgServer> ugList =  Optional.ofNullable(ugServerConfig.getUgList()).orElse(new ArrayList<>()) ;
        ugList = ugList.stream().filter(UgServerConfig.UgServer::getOpen).collect(Collectors.toList());
        UgServerConfig.UgServer ugServer = null;
        if (!ugList.isEmpty()){
             ugServerIndex= ugServerIndex % ugList.size();
             ugServer = ugList.get(ugServerIndex);
             ugServerIndex++;
            if (StringUtils.isNotBlank(ugServer.getUrl())){
                ugUrlTemp = ugServer.getUrl();
            }
        }

        try {
            stpData = ChatVoFactoryUtil.getStpData(ugUrlTemp,new File(stpFilePath));
//            if ("dev".equals(active)) {
//                stpData = ChatVoFactoryUtil.getStpData(ugUrlTemp,new File(stpFilePath));
//            }else {
//                stpData = ChatVoFactoryUtil.get56StpData(ugUrlTemp,new File(stpFilePath));
//            }
        }catch (ResourceAccessException e){
            // 递归检查异常链，判断是否为连接被拒绝」
            if (hasConnectException(e)) {
                log.error("{}：UG服务未启动（连接被拒绝）", ugUrlTemp, e);
                if (ugServer != null) {
                    log.error("配置服务设置为false");
                    ugServer.setOpen(false);
                    // 如果服务断了 使用命令行执行
                    return ChatVoFactoryUtil.getStpData(new File(stpFilePath));
                }
            } else {
                // 其他异常（如超时），仅打日志，不特殊处理
                log.error("{}：UG服务异常（非连接被拒绝）", ugUrlTemp, e);
            }

        }
        if ( stpData == null){
            stpData = new StpData();
        }
        // 检查数据
        if (stpData.getSjTj()==null || stpData.getSjTj()<0){
            stpData.setSjTj(0.0);
        }
        if (stpData.getTime()==null || stpData.getTime()<0){
            stpData.setTime(0);
        }
        // 设置夹层时间 错误时设置默认值
        List<JcVo> jcList = Optional.ofNullable(stpData.getJc()).orElse(new ArrayList<>());
        for (JcVo item : jcList) {
            if (item.getTime()==null || item.getTime()<0){
                item.setTime(0);
            }
        }
        stpData.setJc(jcList);

        if (stpData.getMpcc()==null || stpData.getMpcc().isEmpty()){
            List<Double> mpList = new ArrayList<>();
            mpList.add(0.0);
            mpList.add(0.0);
            mpList.add(0.0);
            stpData.setMpcc(mpList);
        }
        List<Double> mpcc = stpData.getMpcc();
        for (int i = 0; i < mpcc.size(); i++) {
            if (mpcc.get(i)<0){
                mpcc.set(i,0.0);
            }
        }
        if (stpData.getSjBmj()==null || stpData.getSjBmj()<0){
            stpData.setSjBmj(0.0);
        }
        return stpData;
    }



    /**
     * 获取文件名称
     * @param file
     * @return
     */
    private String getFileName(File file){
        Path path = Paths.get(file.getPath());
        String fileName = path.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        return  (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
    }


//    File file = new File("C:\\Users\\13603\\Desktop\\临时文件\\cs11.zip");
//    TuzhiData aiTemp = bjZipUtil.getTuzhiDataByZip(file, "111");


    /**
     * 递归检查异常链，是否包含 ConnectException（排除 SocketTimeoutException）
     */
    private boolean hasConnectException(Throwable throwable) {
        while (throwable != null) {
            // 如果是「连接被拒绝」，返回true
            if (throwable instanceof ConnectException) {
                return true;
            }
            // 如果是「超时」，直接返回false（排除该情况）
            if (throwable instanceof SocketTimeoutException) {
                return false;
            }
            // 继续递归检查下层异常
            throwable = throwable.getCause();
        }
        return false;
    }



}
