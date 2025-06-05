package org.jeecg.modules.ztSystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.modules.myValidator.ComLinkCheckCode;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.UpdateAction;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Null;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 公共关联表
 * @Author: jeecg-boot
 * @Date:   2023-12-20
 * @Version: V1.0
 */
@Data
@TableName("sys_common_link")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sys_common_link对象", description="公共关联表")
public class SysCommonLink implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    @Null(groups = AddAction.class, message = "id需为空")
    @NotBlank(groups = UpdateAction.class, message = "不能为空")
    private String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**左关联id*/
	@Excel(name = "左关联id", width = 15)
    @ApiModelProperty(value = "左关联id")
    @NotBlank(groups = AddAction.class, message = "左关联id不能为空")
    private String leftId;
	/**右关联id*/
	@Excel(name = "右关联id", width = 15)
    @ApiModelProperty(value = "右关联id")
    @NotBlank(groups = AddAction.class, message = "右关联id不能为空")
    private String rightId;
	/**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private Integer sort;
	/**左表-右表(说明)*/
	@Excel(name = "左表-右表(说明)", width = 15)
    @ApiModelProperty(value = "左表-右表(说明)")
    @NotBlank(groups = AddAction.class, message = "左表-右表(说明)不能为空")
    @ComLinkCheckCode(groups = AddAction.class, message = "值在后台未定义，请检查传递是否正确")
    private String code;
	/**拓展字段1*/
	@Excel(name = "拓展字段1", width = 15)
    @ApiModelProperty(value = "拓展字段1")
    private String expand1;
	/**拓展字段2*/
	@Excel(name = "拓展字段2", width = 15)
    @ApiModelProperty(value = "拓展字段2")
    private String expand2;
	/**拓展字段3*/
	@Excel(name = "拓展字段3", width = 15)
    @ApiModelProperty(value = "拓展字段3")
    private String expand3;
}
