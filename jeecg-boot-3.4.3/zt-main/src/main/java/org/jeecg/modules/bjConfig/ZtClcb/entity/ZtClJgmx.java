package org.jeecg.modules.bjConfig.ZtClcb.entity;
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
import javax.validation.constraints.NotNull;

/**
 * @Description: 材料价格明细
 * @Author: jeecg-boot
 * @Date:   2025-08-12
 * @Version: V1.0
 */
@Data
@TableName("zt_cl_jgmx")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_cl_jgmx对象", description="材料价格明细")
public class ZtClJgmx implements Serializable {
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
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**材料主表id*/
	//@Excel(name = "材料主表id", width = 15)
    @ApiModelProperty(value = "材料主表id")
    @NotBlank(groups = AddAction.class,message = "材料主表id不能为空")
    @ZtDictCheck(groups = AddAction.class, message = "没有该材料",dictTable = "zt_clcb", dicCode = "id")
    private java.lang.String mainId;
	/**最小厚度（mm）*/
	@Excel(name = "最小厚度（mm）", width = 15)
    @ApiModelProperty(value = "最小厚度（mm）")
    @Min(value = 0, groups = AddAction.class, message = "最小厚度必须大于0")
    private java.lang.Integer zxHd;
	/**最大厚度（mm）*/
	@Excel(name = "最大厚度（mm）", width = 15)
    @ApiModelProperty(value = "最大厚度（mm）")
    @Min(value = 0, groups = AddAction.class, message = "最大厚度必须大于0")
    private java.lang.Integer zdHd;
	/**含税单价 (元/kg）*/
	@Excel(name = "含税单价 (元/kg）", width = 15)
    @ApiModelProperty(value = "含税单价 (元/kg）")
    @Min(value = 0, groups = AddAction.class, message = "含税单价必须大于0")
    private java.lang.Double hsdj;
}
