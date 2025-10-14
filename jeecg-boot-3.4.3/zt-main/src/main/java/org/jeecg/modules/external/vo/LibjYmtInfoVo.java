package org.jeecg.modules.external.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * 零件一码通 查询
 */
@Data
public class LibjYmtInfoVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 一码通
     */
    private String ymt;

    /**状态*/
    @Dict(dicCode = "bjzt")
    @ApiModelProperty(value = "状态")
    private java.lang.String state;

    /**当前查询时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "当前时间")
    private java.util.Date nowTime;


    @ApiModelProperty(value = "番号")
    private String fh;

    @ApiModelProperty(value = "品名")
    private String pm;

    @ApiModelProperty(value = "图号")
    private String th;


    @ApiModelProperty(value = "数量")
    private java.lang.Integer num;


    @ApiModelProperty(value = "加工时间（分钟）")
    private Double jgTime;

    @ApiModelProperty(value = "加工金额")
    private Double money;

}
