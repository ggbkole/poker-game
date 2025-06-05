package org.jeecg.modules.service.impl;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.service.FileCompress;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

/**
 * 图片压缩实现
 * @author 13603
 */
@Component("image")
@Slf4j
public class ImageCompress implements FileCompress {

    /**
     * 图片压缩
     * @param source 源文件
     * @param target 目标文件
     */
    @Override
    public void compress(File source, File target) {
        try {
            log.info("图片文件开始压缩");
            Thumbnails.of(source).scale(1f).outputQuality(0.5f).toFile(target);
        } catch (IOException e) {
            log.info("图片压缩错误！");
            e.printStackTrace();
            throw new JeecgBootException("图片压缩错误！！");
        }
    }

    /**
     * 图片压缩
     * @param sourcePath 原文件路径
     * @param targetPath 压缩文件路径
     */
    @Override
    public void compress(String sourcePath, String targetPath) {
        // 压缩前文件路径
        File source = new File(sourcePath);
        // 压缩后的文件路径
        File target = new File(targetPath);
        this.compress(source,target);
    }
}
