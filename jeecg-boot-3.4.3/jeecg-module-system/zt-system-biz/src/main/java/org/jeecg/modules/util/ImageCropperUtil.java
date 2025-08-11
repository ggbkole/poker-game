package org.jeecg.modules.util;

import org.jeecg.common.exception.JeecgBootException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Base64;

/**
 * @author 13603
 */
public class ImageCropperUtil {

    /**
     * 裁剪图片右下角的图片
     * @param path
     * @param cropWidthBl
     * @param cropHeightBl
     * @return
     */
    public static String imageCropperLowerRight(String path, double cropWidthBl, double cropHeightBl){
        try {
            // 1. 读取原始图片
            File inputFile = new File(path);
            BufferedImage originalImage = ImageIO.read(inputFile);

            // 2. 计算裁剪区域（宽度33%，高度18%）
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            // 33%宽度
            int cropWidth = (int)(originalWidth * cropWidthBl);
            // 18%高度
            int cropHeight = (int)(originalHeight * cropHeightBl);

            // 3. 计算右下角起点坐标
            int startX = originalWidth - cropWidth;
            int startY = originalHeight - cropHeight;

            // 4. 边界检查（理论上不需要，因为比例计算不会越界，但保留更安全）
            startX = Math.max(0, startX);
            startY = Math.max(0, startY);
            cropWidth = Math.min(cropWidth, originalWidth - startX);
            cropHeight = Math.min(cropHeight, originalHeight - startY);

            // 5. 执行裁剪
            BufferedImage croppedImage = originalImage.getSubimage(  startX,  startY,  cropWidth, cropHeight  );
//            // 4. 保存裁剪后的图片
//            File outputFile = new File("E:\\Downloads\\ZMG-SAR-002_JIG----25_out.png");
//            ImageIO.write(croppedImage, "png", outputFile);

            // 6. 将裁剪后的图片转换为字节数组
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(croppedImage, "png", baos);
            byte[] imageBytes = baos.toByteArray();
            // 7. 将字节数组转换为Base64字符串
            return Base64.getEncoder().encodeToString(imageBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 裁剪图纸右下角的图片 转化为base64 字符串
     * @param path
     * @return
     */
    public static String  imageCropperLowerRight(String path){
        return imageCropperLowerRight(path, 0.35, 0.20);
    }


//    public static void main(String[] args) {
//        String base64 = imageCropperToBase64("", 0.35, 0.20);
//    }
}
