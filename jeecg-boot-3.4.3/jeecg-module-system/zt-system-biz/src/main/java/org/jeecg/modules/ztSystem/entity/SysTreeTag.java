package org.jeecg.modules.ztSystem.entity;

import java.io.Serializable;;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 树形分类表
 * @Author: jeecg-boot
 * @Date:   2023-02-27
 * @Version: V1.0
 */
@Data
@TableName("sys_tree_tag")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sys_tree_tag对象", description="树形分类表")
public class SysTreeTag implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**父id*/
	@Excel(name = "父id", width = 15)
    @ApiModelProperty(value = "父id")
    private String pid;
	/**名称*/
	@Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private String name;
	/**父id集合*/
	@Excel(name = "父id集合", width = 15)
    @ApiModelProperty(value = "父id集合")
    private String pids;
	/**节点类型  TreeTagTypeEnum*/
	@Excel(name = "节点类型", width = 15)
    @ApiModelProperty(value = "节点类型")
    private String hasChild;
	/**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private Integer sort;
	/**模板code*/
	@Excel(name = "模板code", width = 15)
    @ApiModelProperty(value = "模板code")
    private String templateCode;

    /**模板code*/
    @Excel(name = "模板code", width = 15)
    @ApiModelProperty(value = "关联的子templateCode")
    private String childCode;


    @ApiModelProperty(value = "是否是打开的（0否1是）")
    private String hasOpen;

    /**名称*/
    @Excel(name = "动态字段json", width = 15)
    @ApiModelProperty(value = "动态字段json")
    private String fieldJson;

    /**
     * 关联id
     */
    private String targetId;


    @TableField(exist = false)
    private List<SysTreeTag> children=new ArrayList<>();


}
