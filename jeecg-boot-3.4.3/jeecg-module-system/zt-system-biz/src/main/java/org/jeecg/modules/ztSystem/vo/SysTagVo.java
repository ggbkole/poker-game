package org.jeecg.modules.ztSystem.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.modules.ztSystem.entity.SysTag;

import java.io.Serializable;
import java.util.List;

/**
 * @author xue
 */
@Data
@ApiModel(value="SysTagVo", description="SysTagVo")
public class SysTagVo implements Serializable {
    @ApiModelProperty(value = "添加到的节点id")
    private String id;
    @ApiModelProperty(value = "结构")
    private List<SysTag> tagList;
}
