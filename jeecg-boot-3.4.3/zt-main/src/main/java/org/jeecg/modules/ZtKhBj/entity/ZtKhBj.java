package org.jeecg.modules.ZtKhBj.entity;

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
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.myValidator.ZtDictCheck;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.DeleteAction;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Data
@TableName("zt_kh_bj")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_kh_bj对象", description="客户报价主表")
public class ZtKhBj implements Serializable {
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

	/**客户信息*/
	@Excel(name = "客户信息", width = 15)
    @ApiModelProperty(value = "客户信息")
    @Dict(dictTable = "zt_khxx", dicText = "name", dicCode = "id")
    @ZtDictCheck(groups = AddAction.class, message = "客户信息错误",dictTable = "zt_khxx", dicCode = "id")
    @NotBlank(groups = AddAction.class, message = "客户信息不能为空")
    private String kh;

    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "bjzbzt")
    private String state;


    @Excel(name = "强瑞编码", width = 15)
    @ApiModelProperty(value = "强瑞编码")
    private String qrbm;


    /**
     * zdbjNUm  自动报价数量
     */
    @TableField(exist = false)
    private Integer zdbjNum;


    /**
     * 已报价数量
     */
    @TableField(exist = false)
    private Integer ybjNum;


    /**
     * 总数
     */
    @TableField(exist = false)
    private Integer totalNum;



    /**
     * 零件数量
     */
    @TableField(exist = false)
    private Integer ljNum;

    /**
     * 总费用
     */
    @TableField(exist = false)
    private Double fyTotal;

    /**
     * 零件列表
     */
    @TableField(exist = false)
    private List<ZtLjbj> list;


    /**
     * 识别进度
     */
    @TableField(exist = false)
    private Double sbProgress;

    /**
     * 识别的队列
     */
    @TableField(exist = false)
    private List<TaskData> sbTaskData;
}
