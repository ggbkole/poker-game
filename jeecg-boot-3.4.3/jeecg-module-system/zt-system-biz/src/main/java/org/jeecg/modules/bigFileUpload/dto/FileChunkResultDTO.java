package org.jeecg.modules.bigFileUpload.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author xue
 * 返回前端数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileChunkResultDTO implements Serializable {
    /**
     * 是否跳过上传
     */
    private Boolean uploaded;

    /**
     * 已上传分片的集合
     */
    private Set<Integer> uploadedChunks;
}
