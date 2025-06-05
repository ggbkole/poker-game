package org.jeecg.modules.system.util;

import java.io.File;

/**
 * @author 13603
 */
public interface FileCompressInterface {


    /**
     * 添加压缩文件任务
     * @param source
     */
    void addCompressTask(File source);

    /**
     * 添加压缩文件任务 根据文件路径
     * @param sourcePath
     */
    void addCompressTask(String sourcePath);




    /**
     * 压缩文件
     * @param source
     */
    void compress(File source);

    /**
     * 压缩文件 根据文件路径
     * @param sourcePath
     */
    void compress(String sourcePath);


    /**
     * 压缩文件
     * @param source 源文件
     * @param target 目标文件
     */
    void compress(File source, File target);

    /**
     * 压缩文件
     * @param sourcePath 原文件路径
     * @param targetPath 压缩文件路径
     */
    void compress(String sourcePath, String targetPath);
}
