package org.jeecg.modules.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.service.FileCompress;
import org.jeecg.modules.system.util.FileCompressInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 文件压缩工具类
 * @author 13603
 */
@Component
@Slf4j
public class FileCompressUtil implements FileCompressInterface {
    @Data
    static class FileEnum{
        private String typeName;
        private List<String> typeList;

        // 有参构造器
        public FileEnum(String typeName, String types) {
            this.typeName = typeName;
            this.typeList = Arrays.asList(types.split(","));
        }

    }

    /**
     * 设置可以压缩的文件
     */
    private static final List<FileEnum> FILE_TYPE_LIST = new ArrayList<>();
    static {
        FILE_TYPE_LIST.add(new FileEnum("image", "image,png,jpg,jpeg,bmp,heic"));
        FILE_TYPE_LIST.add(new FileEnum("video", "mp4"));
        // 先注释掉pdf的压缩
      //  FILE_TYPE_LIST.add(new FileEnum("pdf", "pdf"));
    }

    /**
     * 各种文件类型压缩对应的处理类
     */
    @Autowired
    private Map<String, FileCompress> fileCompressMap;

    /**
     * 文件压缩队列
     */
    @Autowired
    private FileCompressTaskQueue fileCompressTaskQueue;

    /**
     * 添加文件压缩任务队列
     * @param source
     */
    @Override
    public void addCompressTask(File source) {
        this.addCompressTask(source.getPath());
    }
    /**
     * 添加文件压缩任务队列
     * @param sourcePath
     */
    @Override
    public void addCompressTask(String sourcePath) {
        FileCompress compress = this.getCompress(sourcePath);
        if (compress==null){
            return;
        }
        // 添加压缩的任务队列
        fileCompressTaskQueue.addTask(()->{  this.compress(sourcePath); return true;});
    }


    /**
     * 压缩文件（同步）
     * @param source
     */
    @Override
    public void compress(File source) {
        FileCompress fileCompress = this.getCompress(source);
        if (fileCompress==null){
            return;
        }
        String path = source.getParent();
        String name = source.getName();
        String sourceName = path+File.separator+name;
        String ysName = path+File.separator+"ys_"+name;
        File target = new File(ysName);
        this.compress(source,target);
        // 如果原文件 比压缩文件还小 直接用原文件删除压缩文件
        if (source.length()<target.length() || target.length()==0 || !target.exists()){
            boolean delete = target.delete();
            return;
        }
        // 代表压缩变小了 直接使用压缩文件  删除原文件
        boolean bool = source.delete();
        if (bool){
            // 将压缩文件变为原文件名
            boolean b = target.renameTo(new File(sourceName));
        }else {
            boolean b = target.delete();
        }
    }

    /**
     * 根据文件路径地址压缩一个文件（同步）
     * @param sourcePath
     */
    @Override
    public void compress(String sourcePath) {
        File source = new File(sourcePath);
        this.compress(source);
    }

    /**
     * 压缩文件（同步）
     * @param source 源文件
     * @param target 目标文件
     */
    @Override
    public void compress(File source, File target){
        FileCompress fileCompress = this.getCompress(source);
        if (fileCompress==null){
            return;
        }
        fileCompress.compress(source,target);
    }

    /**
     * 压缩文件（同步）
     * @param sourcePath 原文件路径
     * @param targetPath 压缩文件路径
     */
    @Override
    public void compress(String sourcePath, String targetPath){
        // 压缩前文件路径
        File source = new File(sourcePath);
        // 压缩后的文件路径
        File target = new File(targetPath);
        this.compress(source,target);
    }





    /**
     * 获取文件归属的文件类型
     * @param source
     * @return
     */
    private String getFileType(File source){
       return this.getFileType(source.getName());
    }
    private String getFileType(String fileName){
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("文件没有扩展名");
        }
        String extensionName = fileName.substring(dotIndex + 1).toLowerCase();
        for (FileEnum fileEnum : FILE_TYPE_LIST) {
            List<String> typeList = fileEnum.getTypeList();
            boolean bool = typeList.contains(extensionName);
            if (bool){
                return fileEnum.getTypeName();
            }
        }
        return "other";
    }

    /**
     * 检查文件是否可以压缩
     * @param source
     * @return
     */
    private FileCompress getCompress(File source){
        if (source == null || !source.exists()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        String fileType = this.getFileType(source);
        return fileCompressMap.get(fileType);
    }
    /**
     * 检查文件是否可以压缩
     * @param sourcePath
     * @return
     */
    private FileCompress getCompress(String sourcePath){
        if (StringUtils.isBlank(sourcePath)) {
            return null;
        }
        String fileType = this.getFileType(sourcePath);
        return fileCompressMap.get(fileType);
    }



}
