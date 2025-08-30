package org.jeecg.modules.vlChat.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.RestUtil;
import org.jeecg.modules.ZtKhBj.util.QRCodeReaderUtil;
import org.jeecg.modules.ZtKhBj.vo.QrPurchaseOrder;
import org.jeecg.modules.util.ImageCropperUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.annotation.ApiChat;
import org.jeecg.modules.vlChat.vo.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 获取ChatVo 工厂类
 * @author 13603
 */
@Slf4j
public class ChatVoFactoryUtil {
    /**
     * 获取实体类的字段列表
     * @param clazz
     * @return
     */
    private static Field[] getAllFields(Class<?> clazz) {
        List<Field> fieldList = new ArrayList<>();
        while (clazz != null) {
            fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
            clazz = clazz.getSuperclass();
        }
        Field[] fields = new Field[fieldList.size()];
        fieldList.toArray(fields);
        return fields;
    }

    /**
     * 根据配置的实体类结构 获取请求体
     * @param clazz
     * @return
     */
    private static ChatVo getBy(String imgBase64,Class<?> clazz){
        ChatVo chatVo = new ChatVo();
        Field[] allFields = getAllFields(clazz);
        ChatVo.Format format = chatVo.getFormat();

        String content ="这是一张机械加工工程图纸，请严格按照以下要求提取指定字段信息，对于图纸中间的结构可以适当忽略避免造成干扰，确保内容准确无误：";
        if (clazz.isAnnotationPresent(ApiChat.class)) {
            // 获取类上的ApiChat注解
            ApiChat apiChat = clazz.getAnnotation(ApiChat.class);
            // 返回注解的description属性值
            content = apiChat.description();
        }

        Map<String,Object> propertiesMap = new HashMap<String,Object>();
        List<String> requiredList = new ArrayList<>();
        int num = 1;
        for (Field field : allFields) {
            ApiChat annotation = field.getAnnotation(ApiChat.class);
            if (annotation==null){
                continue;
            }
            Map<String,String> typeMap = new HashMap<String,String>();
            typeMap.put("type",annotation.type());
            propertiesMap.put(field.getName(),typeMap);
            requiredList.add(field.getName());
            String msg = num+"."+field.getName()+"("+annotation.value()+"):"+annotation.description()+"。";
            content+= msg;
            num++;
        }
        format.setProperties(propertiesMap);
        format.setRequired(requiredList);
        // 处理返回的数据
        List<ChatVo.Message> messages = chatVo.getMessages();
        ChatVo.Message message = messages.get(0);
        message.setContent(content);
        List<String> images = new ArrayList<>();
        images.add(imgBase64);
        message.setImages(images);
        return chatVo;
    }

    /**
     * 图片转Base64的字符串
     * @param file
     * @return
     * @throws IOException
     */
    private static String imageToBase64(File file)  {
        byte[] bytes = new byte[0];
        try {
            bytes = Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return Base64.getEncoder().encodeToString(bytes);
    }


    /**
     * 获取识别的数据
     * @param url ollama 识别的地址
     * @param file 文件
     * @param clazz 入参的实体类结构，决定这请求的提示词与结构
     * @return
     */
    private static AiMsgBody getImgData(String url,File file,Class<?> clazz){
        String base64 = imageToBase64(file);
        ChatVo item = getBy(base64, clazz);
        String jsonString = JSONObject.toJSONString(item);
        JSONObject jsonObject = JSONObject.parseObject(jsonString);
        JSONObject post = RestUtil.post(url, null, jsonObject);

        AiMsgBody aiMsgBody = post.toJavaObject(AiMsgBody.class);
        return aiMsgBody;
    }

    private static AiMsgBody getImgData(String url,String base64,Class<?> clazz){
        ChatVo item = getBy(base64, clazz);
        String jsonString = JSONObject.toJSONString(item);
        JSONObject jsonObject = JSONObject.parseObject(jsonString);
        JSONObject post = RestUtil.post(url, null, jsonObject);
        AiMsgBody aiMsgBody = post.toJavaObject(AiMsgBody.class);
        return aiMsgBody;
    }

    /**
     * 根据图片识别参数
     * @param url  ollama ai 请求地址
     * @param pdfPath pdf 图片地址
     * @param outDir 输出的文件夹
     * @return
     */
    public static TuzhiData getImgData(String url, String pdfPath, String outDir) {
        List<String> imageUrls = null;
        TuzhiData tuzhiData = new TuzhiData();
        try {
            imageUrls = convertPdfToImages(pdfPath,outDir);
        } catch (IOException e) {
            throw new JeecgBootException(e.getMessage());
        }
        String path = imageUrls.get(0);

        TuZhi tuZhi = getTuzhi(url, path, TuZhi.class);
        if (tuZhi==null){
            tuZhi = new TuZhi();
        }
//        if (tuZhi.getPcs()==null || tuZhi.getPcs()<=0){
//            tuZhi.setPcs(1);
//        }
        tuzhiData.setTuZhi(tuZhi);
        tuzhiData.setFileImgPath(path);
        // 提取精度区域的图片
        String base64Jd = ImageCropperUtil.imageCropperJd(path);
        JdImg jdData = getTuData(url, base64Jd, JdImg.class);
        tuZhi.setJd(jdData.getJd());

        // 再次提取
        String base64 = ImageCropperUtil.imageCropperLowerRight(path);
        ClBmcl clBmclItem = getTuData(url, base64, ClBmcl.class);
        // 识别数量
        NumImg numData = getTuData(url, base64, NumImg.class);
        if (numData.getPcs()==null || numData.getPcs()<=0){
            numData.setPcs(1);
        }
        // 提取 试制号 所在区域的图片
        String szhBase64 = ImageCropperUtil.imageCropperSzh(path);
        IdCode tuData = getTuData(url, szhBase64, IdCode.class);
        String idCode = CodeExtractor.extractCode(tuData.getCode());
        tuZhi.setIdCode(idCode);
//        System.out.println(idCode+":"+tuData.getCode());
        String finish = StrCommonUtil.stringSplitAdd(tuZhi.getFinish(), clBmclItem.getFinish());
        tuZhi.setFinish(finish);
        String mat = StrCommonUtil.stringSplitAdd(tuZhi.getMat(), clBmclItem.getMat());
        tuZhi.setMat(mat);
        tuZhi.setPcs(numData.gainTotal());
        tuZhi.setTitle(clBmclItem.getTitle());

        // 根据二维码 提取内容
        String qrCodeBase64 = ImageCropperUtil.imageCropperQrcode(path);
        QrPurchaseOrder qrPurchaseOrder = QRCodeReaderUtil.qrCodeByBase64(qrCodeBase64);
        if (qrPurchaseOrder!=null){
            // 材料
            String material = qrPurchaseOrder.getMaterial();
            if (StringUtils.isNotBlank(material)){
                tuZhi.setMat(material);
            }
            // 试制号
            String purchaseNo = qrPurchaseOrder.getPurchaseNo();
            if (StringUtils.isNotBlank(purchaseNo)){
                tuZhi.setIdCode(purchaseNo);
            }
            // 零件名称
            String name = qrPurchaseOrder.getName();
            if (StringUtils.isNotBlank(name)){
                tuZhi.setTitle(name);
            }
            // 设置图号
            String partDrawingNo = qrPurchaseOrder.getPartDrawingNo();
            if (StringUtils.isNotBlank(partDrawingNo)){
                tuZhi.setTuNo(partDrawingNo);
            }
        }

        return tuzhiData;
    }

    public static <T> T getTuzhi(String url,String path, Class<T> clazz){
        File file = new File(path);
        T tuZhi =null;
        AiMsgBody imgData =null;
        try {
            imgData = getImgData(url,file, clazz);
            tuZhi = JSONObject.parseObject(imgData.getMessage().getContent(),clazz);
        }catch (Exception e){
            // Ai图纸识别错误
            log.error("AI图纸识别-JSON解析错误（格式无效）: {},错误：{}", imgData,e.getMessage());
            // 3. 打印有问题的JSON内容（调试级别）
            log.error("有问题的JSON内容: {}", imgData != null && imgData.getMessage() != null ?
                    imgData.getMessage().getContent() : "null");
            return null;
        }
        return tuZhi;
    }


    public static <T> T getTuData(String url,String base64, Class<T> clazz){
        T tuZhi =null;
        AiMsgBody imgData =null;
        try {
            imgData = getImgData(url,base64, clazz);
            tuZhi = JSONObject.parseObject(imgData.getMessage().getContent(),clazz);
        }catch (Exception e){
            // Ai图纸识别错误
            log.error("AI图纸识别-JSON解析错误（格式无效）: {},错误：{}", imgData,e.getMessage());
            // 3. 打印有问题的JSON内容（调试级别）
            log.error("有问题的JSON内容: {}", imgData != null && imgData.getMessage() != null ?
                    imgData.getMessage().getContent() : "null");
            return null;
        }
        return tuZhi;
    }


    /**
     * pdf 转化为多张图片
     * @param pdfPath
     * @param outputDir
     * @return
     * @throws IOException
     */
    public static List<String> convertPdfToImages(String pdfPath,String outputDir) throws IOException {
        List<String> pathList = new ArrayList<>();
        String imageFormat ="png";
        int dpi =300;
        //String fileName = pdfPath.substring(pdfPath.lastIndexOf("/"), pdfPath.lastIndexOf("."));
        String fileName = extractFileName(pdfPath);
        // 加载PDF文档
        try (PDDocument document = PDDocument.load(new File(pdfPath))) {
            PDFRenderer renderer = new PDFRenderer(document);

            // 创建输出目录
            File outputFolder = new File(outputDir);
            if (!outputFolder.exists()) {
                outputFolder.mkdirs();
            }
            // 遍历每一页并转换为图片
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                // 渲染页面为图像
                BufferedImage image = renderer.renderImageWithDPI(page, dpi);
                // 生成输出路径
                String outputPath = String.format("%s"+fileName+"_%d.%s",  outputDir,  page + 1, imageFormat);
                // 保存图片
                ImageIO.write(image, imageFormat, new File(outputPath));
                pathList.add(outputPath);
            }
        }
        return pathList;
    }


    /**
     * 提取文件名
     * @param filePath
     * @return
     */
    public static String extractFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        // 匹配最后一个路径分隔符后的所有字符，直到扩展名前
        Pattern pattern = Pattern.compile("[/\\\\]([^/\\\\]+)\\.[^/\\\\.]+$");
        Matcher matcher = pattern.matcher(filePath);
        if (matcher.find()) {
            // 返回不带扩展名的文件名
            return matcher.group(1);
        }
        // 处理没有路径分隔符但有扩展名的情况
        int dotIndex = filePath.lastIndexOf('.');
        if (dotIndex > 0) {
            return filePath.substring(0, dotIndex);
        }
        // 处理没有扩展名的情况
        return filePath;
    }




    /**
     * 获取stp 解析的数据
     * TODO 需实现端实现 加工时长 现在默认是966秒
     * @param url
     * @param file
     * @return
     */
    public static StpData getStpData(String url, File file){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("path",file.getAbsolutePath());
        JSONObject data = RestUtil.get(url, jsonObject);
        JSONObject result = data.getJSONObject("result");
        StpData stpData = result.toJavaObject(StpData.class);
        //stpData.setTime(966);
        return stpData;
    }

    /**
     * 对double 小数进行 4舍5入
     * @param number
     * @return
     */
    public static Double roundHalfUpToTwoDecimals(Double number){
       return roundHalfUpDecimals(number,4);
    }

    public static Double roundHalfUpDecimals(Double number,Integer num){
        BigDecimal bd = new BigDecimal(Double.toString(number));
        bd = bd.setScale(num, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }








    /**
     * 获取图片数据
     * @param args
     */
//    public static void main(String[] args) {
//        //TuZhi imgData = getImgData("http://prj.gdzt.net.cn:7010/ollamaApi/chat", "D:/imgText/111.pdf", "D:/imgText");
//
////        File file = new File("C:\\Users\\13603\\Desktop\\临时文件\\cs11.stp");
////        StpData stpData = getStpData("http://127.0.0.1:8000/api/getStpData", file);
////
////        System.out.println(stpData);
//
//    }



}
