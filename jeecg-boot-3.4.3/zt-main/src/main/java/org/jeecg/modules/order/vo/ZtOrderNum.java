package org.jeecg.modules.order.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.spire.ms.imagecodecs.ico.spi.IcoImageReaderSpi;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@TableName("QR_CPQ_PURCHASE_ORDER_VIEW")
public class ZtOrderNum {
    /**
     * 单据类型
     */
    @TableField(value = "单据类型")
    @ApiModelProperty(value = "单据类型")
    private String djlx;

    /**
     * 采购单号
     */
    @TableField(value = "采购单号")
    @ApiModelProperty(value = "采购单号")
    private String cgdh;

    /**
     * 供应商简称
     */
    @TableField(value = "供应商简称")
    @ApiModelProperty(value = "供应商简称")
    private String gysjc;

    /**
     * 供应商全称
     */
    @TableField(value = "供应商全称")
    @ApiModelProperty(value = "供应商全称")
    private String gysqc;

    /**
     * 采购员
     */
    @TableField(value = "采购员")
    @ApiModelProperty(value = "采购员")
    private String cgy;

    /**
     * 单据日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "单据日期")
    @ApiModelProperty(value = "单据日期")
    private Date djDate;

    /**
     * 订单日期
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "订单日期")
    @ApiModelProperty(value = "订单日期")
    private Date ddDate;

    /**
     * 联系人（修正类型为String，原代码为Date，可能是笔误）
     */
    @TableField(value = "联系人")
    @ApiModelProperty(value = "联系人")
    private String lxr;

    /**
     * 电话
     */
    @TableField(value = "电话")
    @ApiModelProperty(value = "电话")
    private String dh;

    /**
     * 传真
     */
    @TableField(value = "传真")
    @ApiModelProperty(value = "传真")
    private String cz;

    /**
     * 税种
     */
    @TableField(value = "税种")
    @ApiModelProperty(value = "税种")
    private String sz;

    /**
     * 付款条件
     */
    @TableField(value = "付款条件")
    @ApiModelProperty(value = "付款条件")
    private String fktj;

    /**
     * 收货机构
     */
    @TableField(value = "收货机构")
    @ApiModelProperty(value = "收货机构")
    private String shjg;


    /**
     * 表示是否禁用
     */
    @TableField(exist = false)
    private Boolean flag;

    /**
     *  系统
     */
    @TableField(exist = false)
    List<ErpOrderGoods> erpOrderGoodsList;

}
