package org.jeecg.modules.util;

import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.jeecg.common.exception.JeecgBootException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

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
//            File outputFile = new File("E:\\temp\\11.png");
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
     * 根据四个边距比例裁剪图片
     *
     * @param path       图片路径
     * @param topRatio   上边裁掉的比例（0~1）
     * @param rightRatio 右边裁掉的比例（0~1）
     * @param bottomRatio 下边裁掉的比例（0~1）
     * @param leftRatio  左边裁掉的比例（0~1）
     * @return 裁剪后的图片 Base64 字符串
     */
    public static String cropImageByRatios(String path, double topRatio, double rightRatio, double bottomRatio, double leftRatio) {
        try {
            // 1. 读取原始图片
            File inputFile = new File(path);
            BufferedImage originalImage = ImageIO.read(inputFile);

            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            // 2. 计算裁剪坐标和宽高
            int startX = (int) Math.round(originalWidth * leftRatio);
            int startY = (int) Math.round(originalHeight * topRatio);
            int endX = (int) Math.round(originalWidth * (1 - rightRatio));
            int endY = (int) Math.round(originalHeight * (1 - bottomRatio));

            // 防止越界
            startX = Math.max(0, Math.min(startX, originalWidth));
            startY = Math.max(0, Math.min(startY, originalHeight));
            endX = Math.max(startX, Math.min(endX, originalWidth));
            endY = Math.max(startY, Math.min(endY, originalHeight));

            int cropWidth = endX - startX;
            int cropHeight = endY - startY;

            if (cropWidth <= 0 || cropHeight <= 0) {
                throw new IllegalArgumentException("裁剪比例导致宽或高为 0，请检查参数");
            }
            // 3. 执行裁剪
            BufferedImage croppedImage = originalImage.getSubimage(startX, startY, cropWidth, cropHeight);

//            File outputFile = new File("E:\\temp\\"+IdWorker.getIdStr()+"-"+topRatio+"-"+rightRatio+"-"+bottomRatio+"-"+leftRatio+".png");
//            ImageIO.write(croppedImage, "png", outputFile);

            // 4. 转 Base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(croppedImage, "png", baos);
            byte[] imageBytes = baos.toByteArray();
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
        return cropImageByRatios(path, 0.7, 0.01, 0.016, 0.06);
    }

    /**
     * 裁剪 试制号 区域的位置
     * @param path
     * @return
     */
    public static String imageCropperSzh(String path) {
        return cropImageByRatios(path, 0.016, 0.40, 0.85, 0.28);
    }




    /**
     * 裁剪 二维码所在的位置的base64
     * @param path
     * @return
     */
    public static String imageCropperQrcode(String path) {
        return cropImageByRatios(path, 0.06, 0.018, 0.75, 0.8);
    }


    /**
     * 裁剪精度 系数区域
     * @param path
     * @return
     */
    public static String imageCropperJd(String path) {
        return cropImageByRatios(path, 0.1, 0.018, 0.13, 0.155);
    }


    /**
     * 提取表面粗糙度 区域
     * @param path
     * @return
     */
    public static String imageCropperBmccd(String path) {
        return cropImageByRatios(path, 0.0, 0.0, 0.75, 0.62);
    }


//    public static void main(String[] args) {
//        String base64 = imageCropperToBase64("", 0.35, 0.20);
//    }
}
