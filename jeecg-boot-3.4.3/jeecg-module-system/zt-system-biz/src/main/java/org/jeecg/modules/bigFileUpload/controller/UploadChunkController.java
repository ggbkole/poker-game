package org.jeecg.modules.bigFileUpload.controller;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.bigFileUpload.dto.FileChunkDTO;
import org.jeecg.modules.bigFileUpload.dto.FileChunkResultDTO;
import org.jeecg.modules.bigFileUpload.service.IUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * @author xue
 */
@RestController
@Slf4j
@RequestMapping("/chunk")
public class UploadChunkController {

    @Autowired
    private IUploadService uploadService;

    /**
     * 检查分片是否存在
     * @param chunkDTO
     * @return
     */
    @GetMapping(value = "/upload")
    public Result<?> checkChunkExist(FileChunkDTO chunkDTO) {
        log.info("文件MD5:" + chunkDTO.getIdentifier());
        FileChunkResultDTO fileChunkCheckDTO;
        fileChunkCheckDTO = uploadService.checkChunkExist(chunkDTO);
        return Result.OK(fileChunkCheckDTO);
    }

    /**
     * 上传文件分片
     * @param chunkDTO
     * @return
     */
    @PostMapping(value = "/upload")
    public Result<?>  uploadChunk(FileChunkDTO chunkDTO) {
        uploadService.uploadChunk(chunkDTO);
        chunkDTO.setFile(null);
        return Result.OK(chunkDTO);
    }

    /**
     * 对分片上传的进行合并成一个文件
     */
    @PostMapping(value = "/uploadMergeChunk")
    public Result<?>  uploadMergeChunk(@RequestBody FileChunkDTO chunkDTO)  {
        FileChunkDTO fileChunkDTO = uploadService.mergeChunks(chunkDTO.getIdentifier(), chunkDTO.getFilename());
        return Result.OK(fileChunkDTO);
    }
}
