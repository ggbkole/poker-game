package org.jeecg.modules.vlChat.util;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.modules.util.ZipUtil;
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
        tuzhiData.setFileName(fileName);
        // 识别stp文件
        StpData stpData = ChatVoFactoryUtil.getStpData(ugUrl, new File(stpFilePath));
        // 设置pdf 和 stp 文件路径
        tuzhiData.setFile2DPath(pdfFilePath);
        tuzhiData.setFile3DPath(stpFilePath);
        tuzhiData.setStpData(stpData);
        return tuzhiData;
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
