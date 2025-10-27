package org.jeecg.modules.thirdparty.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * rep 试制号 相关查询
 */
@Data
@TableName("QR_CPQ_SALES_ORDER_DOC_D_VIEW")
public class ErpSzhInfo {


    /**
     * 试制号
     */
    @TableField(value = "试制号")
    @ApiModelProperty(value = "试制号")
    private String szh;



    /**
     * 品号
     */
    @TableField(value = "品号")
    @ApiModelProperty(value = "品号")
    private String ph;


    /**
     * 品名
     */
    @TableField(value = "品名")
    @ApiModelProperty(value = "品名")
    private String pm;


    /**
     * 规格
     */
    @TableField(value = "规格")
    @ApiModelProperty(value = "规格")
    private String gg;


    /**
     * 业务数量
     */
    @TableField(value = "业务数量")
    @ApiModelProperty(value = "业务数量")
    private Double num;


    /**
     * 业务单位
     */
    @TableField(value = "业务单位")
    @ApiModelProperty(value = "业务单位")
    private String ywdw;
}
