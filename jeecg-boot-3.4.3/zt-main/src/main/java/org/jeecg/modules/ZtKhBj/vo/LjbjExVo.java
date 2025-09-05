package org.jeecg.modules.ZtKhBj.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.vlChat.annotation.BjNotBlank;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * 导出数据
 */
@Data
public class LjbjExVo {

    /**试制号*/
    @Excel(name = "试制号", width = 15)
    @ApiModelProperty(value = "试制号")
    private java.lang.String szh;

    /**零件名*/
    @Excel(name = "零件名", width = 15)
    @ApiModelProperty(value = "零件名")
    private java.lang.String title;


    /**状态*/
    @Excel(name = "状态", width = 15, dicCode = "bjzt")
    @Dict(dicCode = "bjzt")
    @ApiModelProperty(value = "状态")
    private java.lang.String state;


    /**材料*/
    @Excel(name = "材料", width = 15, dictTable = "zt_clcb", dicText = "czmc", dicCode = "id")
    @Dict(dictTable = "zt_clcb", dicText = "czmc", dicCode = "id")
    @ApiModelProperty(value = "材料")
    private java.lang.String cl;

}
