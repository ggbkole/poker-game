package org.jeecg.modules.bigFileUpload.service;
import org.jeecg.modules.bigFileUpload.dto.FileChunkDTO;
import org.jeecg.modules.bigFileUpload.dto.FileChunkResultDTO;

/**
 * @author xue
 * 2022/09/27
 */
public interface IUploadService {

    /**
     * 检查文件是否存在，如果存在则跳过该文件的上传，如果不存在，返回需要上传的分片集合
     * @param chunkDTO
     * @return
     */
    FileChunkResultDTO checkChunkExist(FileChunkDTO chunkDTO);


    /**
     * 上传文件分片
     * @param chunkDTO
     */
    void uploadChunk(FileChunkDTO chunkDTO);

    /**
     * 合并文件
     * @param identifier
     * @param filename
     * @return
     */
    FileChunkDTO mergeChunks(String identifier, String filename);
}
