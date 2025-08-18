package org.jeecg.modules.bjConfig.ZtBmcl.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 表面处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Data
@TableName("zt_bmcl")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_bmcl对象", description="表面处理成本")
public class ZtBmcl implements Serializable {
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
	/**表面处理类型*/
	@Excel(name = "表面处理类型", width = 15)
    @ApiModelProperty(value = "表面处理类型")
    private String type;
	/**表面处理名称*/
	@Excel(name = "表面处理名称", width = 15)
    @ApiModelProperty(value = "表面处理名称")
    private String name;


    /**关键词*/
    @Excel(name = "关键词", width = 15)
    @ApiModelProperty(value = "关键词")
    private String keyWord;


	/**按面积核算的成本单价(元/dm²)*/
	@Excel(name = "按面积核算的成本单价(元/dm²)", width = 15)
    @ApiModelProperty(value = "按面积核算的成本单价(元/dm²)")
    private Double mjdj;
	/**按重量核算的成本单价(元/kg)*/
	@Excel(name = "按重量核算的成本单价(元/kg)", width = 15)
    @ApiModelProperty(value = "按重量核算的成本单价(元/kg)")
    private Double zldj;
	/**按数量核算的成本单价(元/件）*/
	@Excel(name = "按数量核算的成本单价(元/件）", width = 15)
    @ApiModelProperty(value = "按数量核算的成本单价(元/件）")
    private Double sldj;
	/**最低消费*/
	@Excel(name = "最低消费", width = 15)
    @ApiModelProperty(value = "最低消费")
    private Double zdxf;



    /**
     * 表面处理携带的别名列表
     */
    @TableField(exist = false)
    private List<ZtLxbm> lxbmList;



    /**
     * 相似度
     */
    @TableField(exist = false)
    private double xsd;
}
