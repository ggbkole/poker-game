package org.jeecg.modules.bjConfig.ZtJccb.entity;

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
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 机床成本表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Data
@TableName("zt_jccb")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_jccb对象", description="机床成本表")
public class ZtJccb implements Serializable {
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
	/**机床类型*/
	@Excel(name = "机床类型", width = 15)
    @ApiModelProperty(value = "机床类型")
    private String type;
	/**机床型号*/
	@Excel(name = "机床型号", width = 15)
    @ApiModelProperty(value = "机床型号")
    private String xh;
	/**最大夹次*/
	@Excel(name = "最大夹次", width = 15)
    @ApiModelProperty(value = "最大夹次")
    private Integer zdjc;
	/**单次装夹费用*/
	@Excel(name = "单次装夹费用", width = 15)
    @ApiModelProperty(value = "单次装夹费用")
    private Double dczjfy;
	/**最大行程(mm)*/
	@Excel(name = "最大行程(mm)", width = 15)
    @ApiModelProperty(value = "最大行程(mm)")
    private String zdxc;
	/**优先加工材科*/
	@Excel(name = "优先加工材科", width = 15, dicCode = "clType")
	@Dict(dicCode = "clType")
    @ApiModelProperty(value = "优先加工材科")
    private String yxcl;
	/**工时单价(元/小时)*/
	@Excel(name = "工时单价(元/小时)", width = 15)
    @ApiModelProperty(value = "工时单价(元/小时)")
    private Double gsdj;

    /**
     * 机加费阶梯价
     */
    @TableField(exist = false)
    private List<ZtJccbJt> JtList;
}
