package org.jeecg.modules.order.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 订单表
 * @Author: jeecg-boot
 * @Date:   2025-08-19
 * @Version: V1.0
 */
@ApiModel(value="zt_order对象", description="订单表")
@Data
@TableName("zt_order")
public class ZtOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private java.lang.String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**订单号*/
	@Excel(name = "订单号", width = 15)
    @ApiModelProperty(value = "订单号")
    private java.lang.String orderNum;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "order_state")
    private java.lang.String state;
	/**有意向的供应商*/
	@Excel(name = "有意向的供应商", width = 15)
    @ApiModelProperty(value = "有意向的供应商")
    @Dict(dictTable = "zt_supplier", dicText = "name", dicCode = "id")
    private java.lang.String gysId;


    /**最终接单的供应商*/
    @Excel(name = "最终接单的供应商", width = 15)
    @ApiModelProperty(value = "最终接单的供应商")
    @Dict(dictTable = "zt_supplier", dicText = "name", dicCode = "id")
    private java.lang.String zdGys;
	/**交付时间*/
	@Excel(name = "交付时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "交付时间")
    private java.util.Date jfTime;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String bz;



    @Version
    private Integer version;

    /**
     * 审核节点  OrderShTypeEnums
     */
    /**审核节点*/
    @Excel(name = "审核节点", width = 15)
    @ApiModelProperty(value = "审核节点")
    private String shNode;

    /**
     *
     */
    @TableField(exist = false)
    private List<ZtOrderShMsg> shList;
}
