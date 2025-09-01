package org.jeecg.modules.ZtKhBj.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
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
 * @Description: 零件加工时长 附表 主要记录 零件 A面 B面加工时长的信息
 * @Author: jeecg-boot
 * @Date:   2025-08-31
 * @Version: V1.0
 */
@Data
@TableName("zt_lj_jgcc")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_lj_jgcc对象", description="零件加工时长")
public class ZtLjJgcc implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**主表id(零件id)*/
	@Excel(name = "主表id(零件id)", width = 15)
    @ApiModelProperty(value = "主表id(零件id)")
    private java.lang.String mainId;
	/**面名称*/
	@Excel(name = "面名称", width = 15)
    @ApiModelProperty(value = "面名称")
    private java.lang.String name;
	/**加工时间*/
	@Excel(name = "加工时间", width = 15)
    @ApiModelProperty(value = "加工时间")
    private java.lang.Integer jgTime;

    /**时长占比*/
    @Excel(name = "时长占比", width = 15)
    @ApiModelProperty(value = "时长占比")
    private java.lang.Double scZb;


    /**机加费用*/
    @Excel(name = "机加费用", width = 15)
    @ApiModelProperty(value = "机加费用")
    private java.lang.Double money;
}
