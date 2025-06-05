package org.jeecg.modules.ztSystem.entity;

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
 * @Description: 中国日历表
 * @Author: jeecg-boot
 * @Date:   2024-10-10
 * @Version: V1.0
 */
@Data
@TableName("zt_cn_calendar")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_cn_calendar对象", description="中国日历表")
public class ZtCnCalendar implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;

    /**年*/
    @Excel(name = "年", width = 15)
    @ApiModelProperty(value = "年")
    private Integer year;


	/**日期*/
	@Excel(name = "日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "日期")
    private Date dayDate;
	/**农历日期*/
	@Excel(name = "农历日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "农历日期")
    private Date lunarDate;
	/**周内天数（1-7）*/
	@Excel(name = "周内天数（1-7）", width = 15)
    @ApiModelProperty(value = "周内天数（1-7）")
    private Integer weekDay;
	/**状态：1上班， 2放假*/
	@Excel(name = "状态：1上班， 2放假", width = 15)
    @ApiModelProperty(value = "状态：1上班， 2放假")
    private Integer status;
	/**节日*/
	@Excel(name = "节日", width = 15)
    @ApiModelProperty(value = "节日")
    private String festival;
	/**是否补班：1补班*/
	@Excel(name = "是否补班：1补班", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否补班：1补班")
    private Integer badDay;
	/**描述*/
	@Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private String description;
	/**是否法定节假日：1是*/
	@Excel(name = "是否法定节假日：1是", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否法定节假日：1是")
    private Integer statutory;
}
