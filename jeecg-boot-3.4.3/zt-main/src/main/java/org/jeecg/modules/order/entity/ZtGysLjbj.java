package org.jeecg.modules.order.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.myValidator.ZtDictCheck;
import org.jeecg.modules.validation.AddAction;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

/**
 * @Description: 供应商零件报价
 * @Author: jeecg-boot
 * @Date:   2025-08-28
 * @Version: V1.0
 */
@Data
@TableName("zt_gys_ljbj")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_gys_ljbj对象", description="供应商零件报价")
public class ZtGysLjbj implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**订单零件id*/
	@Excel(name = "订单零件id", width = 15)
    @ApiModelProperty(value = "订单零件id")
    @ZtDictCheck(groups = AddAction.class, message = "传递的零件子表不存在",dictTable = "zt_order_goods", dicCode = "id")
    @NotBlank(message = "传递的订单零件子表id 不能为空")
    private java.lang.String mainId;

    /**订单零件id*/
    @ApiModelProperty(value = "供应商id")
    @Dict(dictTable = "zt_supplier", dicText = "name", dicCode = "id")
    private java.lang.String supplierId;
	/**单价*/
	@Excel(name = "单价", width = 15)
    @ApiModelProperty(value = "单价")
    @Min(value = 0, groups = AddAction.class, message = "报价单价必须大于0")
    private java.lang.Double bj;
	/**备注信息*/
	@Excel(name = "备注信息", width = 15)
    @ApiModelProperty(value = "备注信息")
    private java.lang.String bz;
}
