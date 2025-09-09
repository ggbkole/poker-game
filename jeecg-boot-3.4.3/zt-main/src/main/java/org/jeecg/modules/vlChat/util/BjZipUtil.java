package org.jeecg.modules.vlChat.util;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.modules.util.ImageCropperUtil;
import org.jeecg.modules.util.ZipUtil;
import org.jeecg.modules.vlChat.vo.ClBmcl;
import org.jeecg.modules.vlChat.vo.StpData;
import org.jeecg.modules.vlChat.vo.TuZhi;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author 13603
 */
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
        // 提取图片数据
        TuzhiData tuzhiData = chatVoFactoryUtil.getImgData(chatUrl, pdfFilePath, dirPath);

        // 识别stp文件
//        StpData stpData = ChatVoFactoryUtil.getStpData(new File(stpFilePath));
        StpData stpData=this.getStpData(stpFilePath);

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
    public StpData  getStpData(String stpFilePath){
        StpData stpData =null;
        if ("dev".equals(active)) {
            stpData = ChatVoFactoryUtil.getStpData(ugUrl,new File(stpFilePath));
        }else {
            stpData = ChatVoFactoryUtil.get56StpData(ugUrl,new File(stpFilePath));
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





}
