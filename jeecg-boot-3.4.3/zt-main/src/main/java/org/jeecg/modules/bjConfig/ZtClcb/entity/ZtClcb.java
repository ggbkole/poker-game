package org.jeecg.modules.bjConfig.ZtClcb.entity;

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
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 材料成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Data
@TableName("zt_clcb")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_clcb对象", description="材料成本")
public class ZtClcb implements Serializable {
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
	/**材质类型*/
	@Excel(name = "材质类型",needMerge = true, width = 15)
    @ApiModelProperty(value = "材质类型")
    @Dict(dicCode = "clType")
    private String czlx;

    /**材质类型*/
    @Excel(name = "分类标签",needMerge = true, width = 15)
    @ApiModelProperty(value = "分类标签")
    private String tagId;

	/**材质名称*/
	@Excel(name = "材质名称",needMerge = true, width = 15)
    @ApiModelProperty(value = "材质名称")
    private String czmc;

    /**关键词*/
    @Excel(name = "模糊关键词",needMerge = true, width = 15)
    @ApiModelProperty(value = "模糊关键词")
    private String keyWord;


    /**关键词*/
    @Excel(name = "精准关键词",needMerge = true, width = 15)
    @ApiModelProperty(value = "精准关键词")
    private String preciseKeyWord;


	/**密度(g/ cm³)*/
	@Excel(name = "密度(g/ cm³)",needMerge = true, width = 15)
    @ApiModelProperty(value = "密度(g/ cm³)")
    private Double md;
	/**加工难度系数*/
//	@Excel(name = "加工难度系数", width = 15)
//    @ApiModelProperty(value = "加工难度系数")
//    private Double jgxs;
	/**含税单价 (元/kg)*/
//	@Excel(name = "含税单价 (元/kg)", width = 15)
//    @ApiModelProperty(value = "含税单价 (元/kg)")
//    private Double hsdj;
	/**废料回收单价(元/kg)*/
//	@Excel(name = "废料回收单价(元/kg)", width = 15)
//    @ApiModelProperty(value = "废料回收单价(元/kg)")
//    private Double flhsDj;
	/**真实加工时长系数*/
	@Excel(name = "真实加工时长系数",needMerge = true,width = 15)
    @ApiModelProperty(value = "真实加工时长系数")
    private Double zsjgccXs;

    /**
     * 材料所携带的别名列表
     */
    @TableField(exist = false)
    private List<ZtLxbm> lxbmList;

    /**
     * 厚度价格明细列表
     */
    @TableField(exist = false)
    @ExcelCollection(name = "价格明细",orderNum = "3")
    private List<ZtClJgmx> clJgmxList;


    /**
     * 相似度
     */
    @TableField(exist = false)
    private double xsd;
}
