package org.jeecg.modules.ztSystem.entity;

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
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.UpdateAction;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Null;

/**
 * @Description: 角色分类菜单关联表
 * @Author: jeecg-boot
 * @Date:   2023-08-15
 * @Version: V1.0
 */
@Data
@TableName("sys_role_tag")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sys_role_tag对象", description="角色分类菜单关联表")
public class SysRoleTag implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Null(groups = AddAction.class, message = "id需为空")
    @NotBlank(groups = UpdateAction.class, message = "不能为空")
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**角色id*/
	@Excel(name = "角色id", width = 15)
    @ApiModelProperty(value = "角色id")
    @NotBlank(groups = AddAction.class, message = "角色id不能为空")
    private java.lang.String roleId;
	/**分类菜单id*/
	@Excel(name = "分类菜单id", width = 15)
    @ApiModelProperty(value = "分类菜单id")
    @NotBlank(groups = AddAction.class, message = "分类菜单id不能为空")
    private java.lang.String tagId;
	/**分类code*/
	@Excel(name = "分类code", width = 15)
    @NotBlank(groups = AddAction.class, message = "配置树编码不能为空")
    private java.lang.String code;
    @Excel(name = "表名", width = 15)
    @NotBlank(groups = AddAction.class, message = "表名不能为空")
    private java.lang.String tableName;


    /**
     * 是否打开 角色授权图层的默认打开状态  0否1是
     */
    @ApiModelProperty(value = "图层状态")
    @Excel(name = "展开", width = 15)
    private String expand;
}
