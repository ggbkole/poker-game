package org.jeecg.modules.service;

import java.io.File;

/**
 * 文件压缩接口声明
 * @author 13603
 */
public interface FileCompress {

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
