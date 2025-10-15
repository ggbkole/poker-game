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
import org.jeecg.modules.aspect.annotation.ZtAutoDict;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.vlChat.annotation.BjNotBlank;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Data
@TableName("zt_ljbj")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zt_ljbj对象", description="零件报价附表")
public class ZtLjbj implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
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


	/**名称*/
	@Excel(name = "名称", width = 15)
	@ApiModelProperty(value = "名称")
	private java.lang.String name;

	/**零件名*/
	@Excel(name = "零件名", width = 15)
	@ApiModelProperty(value = "零件名")
	private java.lang.String title;

	/**试制号*/
	@Excel(name = "试制号", width = 15)
	@ApiModelProperty(value = "试制号")
	private java.lang.String szh;


	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "bjzt")
	@Dict(dicCode = "bjzt")
    @ApiModelProperty(value = "状态")
    private java.lang.String state;
	/**3d文件列表*/
	@Excel(name = "3d文件列表", width = 15)
    @ApiModelProperty(value = "3d文件列表")
    private java.lang.String files;

	/**2d图纸文件*/
	@Excel(name = "2d图纸文件", width = 15)
	@ApiModelProperty(value = "2d图纸文件")
	private java.lang.String tuzFile;


	/**材料*/
	@Excel(name = "材料", width = 15, dictTable = "zt_clcb", dicText = "czmc", dicCode = "id")
	@Dict(dictTable = "zt_clcb", dicText = "czmc", dicCode = "id")
    @ApiModelProperty(value = "材料")
	@BjNotBlank
    private java.lang.String cl;
	/**表面处理*/
	@Excel(name = "表面处理", width = 15, dictTable = "zt_bmcl", dicText = "name", dicCode = "id")
	@Dict(dictTable = "zt_bmcl", dicText = "name", dicCode = "id")
    @ApiModelProperty(value = "表面处理")
    private java.lang.String bmcl;
	/**热处理*/
	@Excel(name = "热处理", width = 15, dictTable = "zt_rcl", dicText = "type", dicCode = "id")
	@Dict(dictTable = "zt_rcl", dicText = "type", dicCode = "id")
    @ApiModelProperty(value = "热处理")
    private java.lang.String rcl;
	/**机床*/
	@Excel(name = "机床", width = 15, dictTable = "zt_jccb", dicText = "xh", dicCode = "id")
	@Dict(dictTable = "zt_jccb", dicText = "xh", dicCode = "id")
    @ApiModelProperty(value = "机床")
	@BjNotBlank
    private java.lang.String jc;
	/**精度*/
	@Excel(name = "精度", width = 15, dictTable = "zt_jdcb", dicText = "type", dicCode = "id")
	@Dict(dictTable = "zt_jdcb", dicText = "type", dicCode = "id")
    @ApiModelProperty(value = "精度")
    private java.lang.String jd;
	/**表面粗糙度*/
	@Excel(name = "表面粗糙度", width = 15, dictTable = "zt_ccd", dicText = "type", dicCode = "id")
	@Dict(dictTable = "zt_ccd", dicText = "type", dicCode = "id")
    @ApiModelProperty(value = "表面粗糙度")
    private java.lang.String bmccd;
	/**数量*/
	@Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
	@BjNotBlank
    private java.lang.Integer num;
	/**实际体积（cm3）*/
	@Excel(name = "实际体积（cm3）", width = 15)
    @ApiModelProperty(value = "实际体积（cm3）")
    private java.lang.Double sjtj;
	/**表面积(dm2)*/
	@Excel(name = "表面积(dm2)", width = 15)
    @ApiModelProperty(value = "表面积(dm2)")
    private java.lang.Double bmj;


	/**毛坯尺寸(mm)*/
	@Excel(name = "毛坯尺寸(mm)", width = 15)
	@ApiModelProperty(value = "毛坯尺寸(mm)")
	@BjNotBlank
	private java.lang.String mpcc;

	/**加工时间（秒）*/
	@Excel(name = "加工时间（秒）", width = 15)
    @ApiModelProperty(value = "加工时间（秒）")
	@BjNotBlank
    private java.lang.Integer jgTime;

	/**上一次记录的加工时长  只做记录效果*/
    private java.lang.Integer lastJgTime;
	/**报价主表id*/
	@Excel(name = "报价主表id", width = 15)
    @ApiModelProperty(value = "报价主表id")
    private java.lang.String mainId;

	/**材料密度(g/ cm³)  (匹配出来的)*/
	@Excel(name = "材料密度", width = 15)
	@ApiModelProperty(value = "材料密度")
	private java.lang.Double clMd;

	/**
	 * 毛重(算出来的)
	 */
	@Excel(name = "毛重", width = 15)
	@ApiModelProperty(value = "毛重")
	private Double  mz;

	/**
	 * 净重(算出来的)
	 */
	@Excel(name = "净重", width = 15)
	@ApiModelProperty(value = "净重")
	private Double jz;


	@Excel(name = "最终成交单价", width = 15)
	@ApiModelProperty(value = "最终成交单价")
	private Double zzJg;


	@Excel(name = "一码通", width = 15)
	@ApiModelProperty(value = "一码通")
	private String ymt;

	@Excel(name = "番号", width = 15)
	@ApiModelProperty(value = "番号")
	private String fh;

	@Excel(name = "品名", width = 15)
	@ApiModelProperty(value = "品名")
	private String pm;



	/**
	 * 识别的Json数据
	 */
	@Excel(name = "识别的Json数据", width = 15)
	@ApiModelProperty(value = "识别的Json数据")
	private String sbJson;

	/**
	 *
	 * 重新识别的状态 TaskEnum
	 */
	@TableField(exist = false)
	private Integer cxsbState;



	/**
	 * 费用明细list
	 */
	@TableField(exist = false)
	private List<ZtFymx>  fymxList;

	/**
	 * 自动报价 总费用
	 */
	@TableField(exist = false)
	private Double  zfy;

	/**
	 * 最终 总费用
	 */
	@TableField(exist = false)
	private Double  zzZfy;


	/**
	 * 是否存在与订单 0否 1是
	 */
	@TableField(exist = false)
	private String hasOrder;


	/**
	 * 零件加工时长
	 */
	@TableField(exist = false)
	private List<ZtLjJgcc> ljJgccList;






	/**
	 * 获取毛重
	 * @return
	 */
	public Double gainMz(){
		// 检查毛坯尺寸和密度是否存在
		if (mpcc == null || mpcc.isEmpty() || clMd == null || clMd <= 0) {
			return 0.0;
		}
		try {
			// 解析尺寸字符串（格式：长x宽x高）
			String[] dimensions = mpcc.split("x");
			if (dimensions.length != 3) {
				return 0.0;
			}
			// 将尺寸从毫米转换为厘米（1毫米=0.1厘米）
			double length = Double.parseDouble(dimensions[0].trim()) * 0.1;
			double width = Double.parseDouble(dimensions[1].trim()) * 0.1;
			double height = Double.parseDouble(dimensions[2].trim()) * 0.1;
			// 计算体积（立方厘米）
			double volume = length * width * height;
			// 计算毛重（克）并转换为千克
			return (volume * clMd) / 1000.0;
		} catch (NumberFormatException e) {
			// 尺寸格式错误时返回null
			return 0.0;
		}
	}

	/**
	 * 获取净重
	 * @return
	 */
	public Double gainJz(){
		// 成品体积
		if (sjtj == null || sjtj <= 0) {
			return 0.0;
		}
		// 计算净重重（克）并转换为千克
		return (sjtj * clMd) / 1000.0;
	}



	/**
	 * 获取厚度
	 * @return
	 */
	public Double gainHd(){
		// 检查毛坯尺寸和密度是否存在
		if (mpcc == null || mpcc.isEmpty() || clMd == null || clMd <= 0) {
			return 0.0;
		}
		try {
			// 解析尺寸字符串（格式：长x宽x高）
			String[] dimensions = mpcc.split("x");
			if (dimensions.length != 3) {
				return 0.0;
			}
			// 将尺寸从毫米转换为厘米（1毫米=0.1厘米）
			double length = Double.parseDouble(dimensions[0].trim());
			double width = Double.parseDouble(dimensions[1].trim());
			double height = Double.parseDouble(dimensions[2].trim());
			return Math.min(Math.min(length,width), height);
		} catch (NumberFormatException e) {
			// 尺寸格式错误时返回null
			return 0.0;
		}
	}



}
