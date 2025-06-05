package org.jeecg.modules.layerManage.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.aspect.annotation.ZtTreeDict;
import org.jeecg.modules.myValidator.ZtFilePath;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 图层属性表
 * @Author: jeecg-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("zt_layer")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_layer对象", description="图层属性表")
public class ZtLayer implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    @Excel(name = "id", width = 15)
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

    /**图层日期*/
    @Excel(name = "图层日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "图层日期")
    private Date layerData;

	/**图层名称*/
	@Excel(name = "图层名称", width = 15)
    @ApiModelProperty(value = "图层名称")
    private java.lang.String name;
	/**属性名*/
	@Excel(name = "属性名", width = 15)
    @ApiModelProperty(value = "属性名")
    private java.lang.String propertyName;
	/**资源url*/
	@Excel(name = "资源url", width = 15)
    @ApiModelProperty(value = "资源url")
    private java.lang.String resourceUrl;
	/**服务类型*/
	@Excel(name = "服务类型", width = 15, dicCode = "service_type")
	@Dict(dicCode = "service_type")
    @ApiModelProperty(value = "服务类型")
    private java.lang.String serviceType;

    /**星源*/
    @Excel(name = "星源", width = 15)
    @ApiModelProperty(value = "星源")
    private String starSource;

    /**分辨率*/
    @Excel(name = "分辨率", width = 15)
    @ApiModelProperty(value = "分辨率")
    private String resolutionRate;

    /**区域覆盖率*/
    @Excel(name = "区域覆盖率", width = 15)
    @ApiModelProperty(value = "区域覆盖率")
    private Double coverageRate;

    /**图片*/
    @Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    @ZtFilePath
    private String img;


	/**原始位置*/
	@Excel(name = "原始位置", width = 15)
    @ApiModelProperty(value = "原始位置")
    private java.lang.String originalPosition;
	/**拓展参数*/
	@Excel(name = "拓展参数", width = 15)
    @ApiModelProperty(value = "拓展参数")
    private java.lang.String exten;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remarks;
	/**菜单id*/
	@Excel(name = "菜单id", width = 15)
    @ApiModelProperty(value = "菜单id")
    @Dict(dictTable = "sys_tag", dicText = "name", dicCode = "id")
    @ZtDict(dictTable = "sys_tag", dicText = "name", dicCode = "id")
//    @ZtTreeDict(dictTable = "sys_tag", dicText = "name", dicCode = "id", pCode = "pid")
    private java.lang.String menuId;

    /**
     * 是否打开 角色授权图层的默认打开状态
     */
    @TableField(exist = false)
    private String expand;

    /**菜单ids*/
    private java.lang.String menuIds;
}
