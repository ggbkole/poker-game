package org.jeecg.modules.ztSystem.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import org.jeecg.modules.validation.AddAction;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Null;

/**
 * @Description: 角色配置树关联表
 * @Author: jeecg-boot
 * @Date:   2023-05-31
 * @Version: V1.0
 */
@Data
@TableName("sys_role_tree")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sys_role_tree对象", description="角色配置树关联表")
public class SysRoleTree implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    @Null(groups = AddAction.class, message = "id需为空")
    private String id;
	/**角色id*/
	@Excel(name = "角色id", width = 15)
    @ApiModelProperty(value = "角色id")
    @NotBlank(groups = AddAction.class, message = "角色id不能为空")
    private String roleId;
	/**配置树id*/
	@Excel(name = "配置树id", width = 15)
    @ApiModelProperty(value = "配置树id")
    @NotBlank(groups = AddAction.class, message = "配置树id不能为空")
    private String treeId;

    /**配置树编码  如果是按钮类型 则是 绑定的菜单id*/
    @Excel(name = "配置树编码", width = 15)
    @ApiModelProperty(value = "配置树编码")
    @NotBlank(groups = AddAction.class, message = "配置树编码不能为空")
    private String code;

    /**类型默认0  TreeTagTypeEnum 其他类型在这*/
    private String type;
}
