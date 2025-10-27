package org.jeecg.modules.thirdparty.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@TableName("QR_CPQ_PURCHASE_ORDER_D_VIEW")
public class ErpOrderGoods {

    /**
     * 采购单号
     */
    @TableField(value = "采购单号")
    @ApiModelProperty(value = "采购单号")
    private String cgdh;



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
     * 数量
     */
    @TableField(value = "数量")
    @ApiModelProperty(value = "数量")
    private Double num;


    /**
     * 单位
     */
    @TableField(value = "单位")
    @ApiModelProperty(value = "单位")
    private String dw;


    /**
     * 计价数量
     */
    @TableField(value = "计价数量")
    @ApiModelProperty(value = "计价数量")
    private Double jjsl;



    /**
     * 计价单位
     */
    @TableField(value = "计价单位")
    @ApiModelProperty(value = "计价单位")
    private String jjdw;


    /**
     * 单价
     */
    @TableField(value = "单价")
    @ApiModelProperty(value = "单价")
    private Double dj;


    /**
     * 末税单价
     */
    @TableField(value = "末税单价")
    @ApiModelProperty(value = "末税单价")
    private Double msdj;


    /**
     * 金额
     */
    @TableField(value = "金额")
    @ApiModelProperty(value = "金额")
    private Double money;


    /**
     * 预到货日
     */
    @TableField(value = "预到货日")
    @ApiModelProperty(value = "预到货日")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date ydhr;


}
