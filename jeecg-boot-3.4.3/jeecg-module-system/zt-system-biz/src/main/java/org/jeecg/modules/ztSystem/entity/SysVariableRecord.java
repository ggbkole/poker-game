package org.jeecg.modules.ztSystem.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.validation.AddAction;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @Description: 系统变量记录表
 * @Author: jeecg-boot
 * @Date:   2023-01-31
 * @Version: V1.0
 */
@Data
@TableName("sys_variable_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sys_variable_record对象", description="系统变量记录表")
public class SysVariableRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /**菜单id*/
    @Excel(name = "菜单id", width = 15)
    @ApiModelProperty(value = "菜单id")
    @Dict(dictTable = "sys_tag", dicText = "name", dicCode = "id")
    @ZtDict(dictTable = "sys_tag", dicText = "name", dicCode = "id")
    private java.lang.String menuId;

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
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**模块*/
	@Excel(name = "模块", width = 15)
    @ApiModelProperty(value = "模块")
    @NotBlank(groups = AddAction.class, message = "模块描述不能为空")
    private java.lang.String model;
	/**类型*/
	@Excel(name = "类型", width = 15, dicCode = "sys_type")
	@Dict(dicCode = "sys_type")
    @ApiModelProperty(value = "类型")
    @NotBlank(groups = AddAction.class, message = "类型不能为空")
    private java.lang.String type;
	/**编码*/
	@Excel(name = "编码", width = 15)
    @ApiModelProperty(value = "编码")
    @NotBlank(groups = AddAction.class, message = "编码不能为空")
    private java.lang.String code;
	/**值(json格式)*/
	@Excel(name = "值(json格式)", width = 15)
    @ApiModelProperty(value = "值(json格式)")
    private java.lang.String json;

    @ApiModelProperty(value = "组件")
    private String component;
    @ApiModelProperty(value = "组件参数")
    private String componentPara;

	/**描述*/
	@Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private java.lang.String remarks;
}
