package org.jeecg.modules.bigFileUpload.service.impl;


import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.bigFileUpload.dto.FileChunkDTO;
import org.jeecg.modules.bigFileUpload.dto.FileChunkResultDTO;
import org.jeecg.modules.bigFileUpload.service.IUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.util.*;


/**
 * 大文件上传 未优化版本
 * @author xue
 * 2022/09/27
 */
@Service
@Slf4j
@SuppressWarnings("all")
public class UploadServiceImpl implements IUploadService {
    @Autowired
    private RedisUtil redisUtil;


    /**
     * 附件上传地址
     */
    @Value(value = "${jeecg.path.upload}")
    private String uploadFolder;

    /**
     * 检查文件是否存在，如果存在则跳过该文件的上传，如果不存在，返回需要上传的分片集合
     *
     * @param chunkDTO
     * @return
     */
    @Override
    @SuppressWarnings("all")
    public FileChunkResultDTO checkChunkExist(FileChunkDTO chunkDTO) {
        //1.检查文件是否已上传过
        //1.1)检查在磁盘中是否存在
        String fileFolderPath = getFileFolderPath(chunkDTO.getIdentifier());
//        String filePath = getFilePath(chunkDTO.getIdentifier(), chunkDTO.getFilename());
//        File file = new File(filePath);
//        boolean exists = file.exists();
        //1.2)检查Redis中是否存在,并且所有分片已经上传完成。
        Set<Integer> uploadeds = (Set<Integer>) redisUtil.hget(chunkDTO.getIdentifier(), "uploaded");
        if (uploadeds != null && uploadeds.size() == chunkDTO.getTotalChunks() ) {
            return new FileChunkResultDTO(true,uploadeds);
        }
        File fileFolder = new File(fileFolderPath);
        if (!fileFolder.exists()) {
            boolean mkdirs = fileFolder.mkdirs();
            log.info("准备工作,创建文件夹,fileFolderPath:{},mkdirs:{}", fileFolderPath, mkdirs);
        }
        return new FileChunkResultDTO(false, uploadeds);
    }


    /**
     * 上传分片
     *
     * @param chunkDTO
     */
    @Override
    public void uploadChunk(FileChunkDTO chunkDTO) {
        //分块的目录
        String chunkFileFolderPath = getChunkFileFolderPath(chunkDTO.getIdentifier());
        File chunkFileFolder = new File(chunkFileFolderPath);
        if (!chunkFileFolder.exists()) {
            boolean mkdirs = chunkFileFolder.mkdirs();
            log.info("创建分片文件夹:{}", mkdirs);
        }
        //写入分片
        try {
            InputStream inputStream = chunkDTO.getFile().getInputStream();
            FileOutputStream outputStream = new FileOutputStream(new File(chunkFileFolderPath + chunkDTO.getChunkNumber()));
            IOUtils.copy(inputStream, outputStream);
            inputStream.close();
            outputStream.close();
            log.info("文件标识:{},chunkNumber:{}", chunkDTO.getIdentifier(), chunkDTO.getChunkNumber());
            //将该分片写入redis
            long size = saveToRedis(chunkDTO);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
//            throw new BusinessException(BusinessErrorCode.INVALID_PARAMETER, e.getMessage());
        }
    }

    /**
     * 合并分片
     *
     * @param identifier
     * @param filename
     */
    public FileChunkDTO mergeChunks(String identifier, String filename){
        // 过滤特殊的字符串
//        filename = StrAttackFilter.filter(filename);
        //总文件已存在时直接返回
        try {
            String filePath = getFilePath(identifier, filename);
            File mergeFile = new File(filePath);
            if (null!=mergeFile&&mergeFile.isFile()) {
                FileChunkDTO fileChunkDTO = new FileChunkDTO();
                fileChunkDTO.setFilePath(getFileRelativelyPath(identifier, filename));
                return fileChunkDTO;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage(), e);
        }
        String chunkFileFolderPath = getChunkFileFolderPath(identifier);
        String filePath = getFilePath(identifier, filename);
        File chunkFileFolder = new File(chunkFileFolderPath);
        File mergeFile = new File(filePath);
        File[] chunks = chunkFileFolder.listFiles();
        if (null==chunks||chunks.length==0) {
            redisUtil.del(identifier);
            throw new JeecgBootException("获取分片文件失败,请重试");
        }
        //排序
        Arrays.stream(chunks).sorted(Comparator.comparing(o -> Integer.valueOf(o.getName())));
        try {
            RandomAccessFile randomAccessFileWriter = new RandomAccessFile(mergeFile, "rw");
            byte[] bytes = new byte[1024];
            for (File chunk : chunks) {
                RandomAccessFile randomAccessFileReader = new RandomAccessFile(chunk, "r");
                int len;
                while ((len = randomAccessFileReader.read(bytes)) != -1) {
                    randomAccessFileWriter.write(bytes, 0, len);
                }
                randomAccessFileReader.close();
            }
            randomAccessFileWriter.close();

        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage(), e);
//            throw new BusinessException(BusinessErrorCode.INVALID_PARAMETER);
        }
        FileChunkDTO fileChunkDTO = new FileChunkDTO();
        if (mergeFile!=null){
            fileChunkDTO.setFilePath(getFileRelativelyPath(identifier,filename));
            boolean del = FileUtil.del(chunkFileFolderPath);
            log.info("文件合并完成删除分块所在文件目录"+chunkFileFolderPath+"-删除是否成功"+del);
        }
        return fileChunkDTO;
    }

    /**
     * 分片写入Redis
     *
     * @param chunkDTO
     */
    @SuppressWarnings("all")
    private synchronized long saveToRedis(FileChunkDTO chunkDTO) {
        Set<Integer> uploaded = (Set<Integer>) redisUtil.hget(chunkDTO.getIdentifier(), "uploaded");
        if (uploaded == null) {
            uploaded = new HashSet<>(Arrays.asList(chunkDTO.getChunkNumber()));
            HashMap<String, Object> objectObjectHashMap = new HashMap<>();
            objectObjectHashMap.put("uploaded", uploaded);
            objectObjectHashMap.put("totalChunks", chunkDTO.getTotalChunks());
            objectObjectHashMap.put("totalSize", chunkDTO.getTotalSize());
            objectObjectHashMap.put("path", getFileRelativelyPath(chunkDTO.getIdentifier(), chunkDTO.getFilename()));
            redisUtil.hmset(chunkDTO.getIdentifier(),objectObjectHashMap,60*30);
        } else {
            uploaded.add(chunkDTO.getChunkNumber());
            redisUtil.hset(chunkDTO.getIdentifier(),"uploaded",uploaded);
        }
        return uploaded.size();
    }

    /**
     * 得到文件的绝对路径
     *
     * @param identifier
     * @param filename
     * @return
     */
    private String getFilePath(String identifier, String filename) {
        String ext = filename.substring(filename.lastIndexOf("."));
        String orgName="";
        if(filename.indexOf(".")!=-1){
            orgName = filename.substring(0, filename.lastIndexOf(".")) + "_" + identifier + ext;
        }else{
            orgName = filename+ "_" + identifier;
        }

        return getFileFolderPath(identifier) + orgName;
    }

    /**
     * 得到文件的相对路径
     *
     * @param identifier
     * @param filename
     * @return
     */
    private String getFileRelativelyPath(String identifier, String filename) {
        String ext = filename.substring(filename.lastIndexOf("."));
        String orgName="";
        if(filename.indexOf(".")!=-1){
            orgName = filename.substring(0, filename.lastIndexOf(".")) + "_" + identifier + ext;
        }else{
            orgName = filename+ "_" + identifier;
        }
        return identifier + "/" + orgName;
    }


    /**
     * 得到分块文件所属的目录
     *
     * @param identifier
     * @return
     */
    private String getChunkFileFolderPath(String identifier) {
        return getFileFolderPath(identifier) + "chunks" + File.separator;
    }

    /**
     * 得到文件所属的目录
     *
     * @param identifier
     * @return
     */
    private String getFileFolderPath(String identifier) {
        return uploadFolder +File.separator+identifier + File.separator;
    }
}
