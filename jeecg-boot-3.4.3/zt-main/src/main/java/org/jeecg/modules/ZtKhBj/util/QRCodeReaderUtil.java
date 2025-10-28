package org.jeecg.modules.ZtKhBj.util;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.JsonObject;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
//import net.sourceforge.tess4j.ITesseract;
//import net.sourceforge.tess4j.Tesseract;
//import net.sourceforge.tess4j.TesseractException;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.vo.QrPurchaseOrder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Base64;

public class QRCodeReaderUtil {

    // 语言库位置
    private static final String LANGUAGE_DATA_PATH = "D:\\Program Files\\Tesseract-OCR\\tessdata";

    /**
     * 解析文件中的二维码内容
     * @param filePath 二维码图片文件路径
     * @return 二维码中的文本内容
     * @throws IOException 图片读取异常
     * @throws NotFoundException 未找到二维码
     * @throws ChecksumException 校验和异常
     * @throws FormatException 格式异常
     */
    public static String readQRCode(String filePath) throws IOException, NotFoundException, ChecksumException, FormatException {
        // 读取二维码图片
        File file = new File(filePath);
        BufferedImage image = ImageIO.read(file);
        return decodeImage(image);
    }

    /**
     * 根据文件路径 获取信息
     * @param filePath
     * @return
     * @throws IOException
     * @throws NotFoundException
     * @throws ChecksumException
     * @throws FormatException
     */
    public static QrPurchaseOrder readQRCodeByPath(String filePath)  {
        String text = null;
        try {
            text = readQRCode(filePath);
        } catch (Exception e) {
           e.printStackTrace();
        }
        if (StringUtils.isBlank(text)) {
            return null;
        }
        return new QrPurchaseOrder(text);
    }


    /**
     * 解析Base64格式的二维码图片内容
     * @param base64 Base64编码的图片字符串（可以包含data:image前缀）
     * @return 二维码中的文本内容，解析失败返回null
     */
    public static String readQRCodeByBase64(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return null;
        }
        try {
            // 去除可能存在的Base64前缀（如data:image/png;base64,）
            String base64Data = base64.contains(",") ? base64.split(",")[1] : base64;
            // Base64字符串解码为字节数组
            byte[] imageBytes = Base64.getDecoder().decode(base64Data);
            // 字节数组转换为BufferedImage
            try (InputStream inputStream = new ByteArrayInputStream(imageBytes)) {
                BufferedImage image = ImageIO.read(inputStream);
                return decodeImage(image);
            }
        } catch (Exception e) {
            // 处理各种可能的异常
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 通用的二维码图片解码方法
     * @param image 二维码图片
     * @return 解码后的文本内容
     * @throws NotFoundException 未找到二维码
     * @throws ChecksumException 校验和异常
     * @throws FormatException 格式异常
     */
    private static String decodeImage(BufferedImage image) throws NotFoundException, ChecksumException, FormatException {
        // 将图像转换为ZXing需要的格式
        BufferedImageLuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
        // 解码二维码
        QRCodeReader reader = new QRCodeReader();
        Result result = reader.decode(bitmap);
        return result.getText();
    }

    /**
     * 通过base64的二维码 获取QrPurchaseOrder的信息
     * @param base64
     * @return
     */
    public static QrPurchaseOrder qrCodeByBase64(String base64) {
        String text = readQRCodeByBase64(base64);
        if (StringUtils.isBlank(text)) {
            return null;
        }
        return new QrPurchaseOrder(text);
    }

//    public static void main(String[] args) {
//        // 二维码图片路径
//        String qrCodePath = "C:\\Users\\test03\\Desktop\\1111.png";
//        QrPurchaseOrder qrPurchaseOrder = readQRCodeByPath(qrCodePath);
//        String jsonString = JSONObject.toJSONString(qrPurchaseOrder);
//        System.out.println(jsonString);
//    }

    /**
     * 通过base64 识别文字
     * @param base64
     * @return
     */
    public static String getOrcByBase64(String base64) {
//        byte[] imageBytes = Base64.getDecoder().decode(base64);
//        Tesseract tesseract = new Tesseract();
//        tesseract.setDatapath(LANGUAGE_DATA_PATH);
//        tesseract.setLanguage("chi_sim+eng");
//        try (InputStream inputStream = new ByteArrayInputStream(imageBytes)) {
//            BufferedImage image = ImageIO.read(inputStream);
//            return tesseract.doOCR(image);
//        } catch (TesseractException | IOException e) {
//            e.printStackTrace();
//            return null;
//        }
        return null;
    }




}
