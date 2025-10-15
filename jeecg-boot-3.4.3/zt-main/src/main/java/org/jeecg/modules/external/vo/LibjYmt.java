package org.jeecg.modules.external.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 零件一码通 查询
 */
@Data
public class LibjYmt implements Serializable {
    private static final long serialVersionUID = 1L;


    /**一码通*/
    @ApiModelProperty(value = "一码通")
    private String ymt;

    /**第几面*/
    @ApiModelProperty(value = "A面或者B面")
    private String nFaces;


}
