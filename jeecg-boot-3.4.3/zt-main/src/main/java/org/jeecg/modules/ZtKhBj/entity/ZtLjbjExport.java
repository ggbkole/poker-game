package org.jeecg.modules.ZtKhBj.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.vlChat.annotation.BjNotBlank;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 *  零件导出实体类
 * @author 13603
 */
@Data
public class ZtLjbjExport {

    @Excel(name = "序号", width = 10)
    private Integer xh;
    @Excel(name = "名称", width = 15)
    private String name;

    /**3d文件列表*/
    @Excel(name = "3d模型",width = 35,height = 50,type = 2 )
    private java.lang.String mxPng;


    @Excel(name = "实际体积（cm3）", width = 15,groupName = "参数")
    private Double sjtj;

    /**表面积(dm3)*/
    @Excel(name = "表面积(dm2)", width = 15 ,groupName = "参数")
    private java.lang.Double bmj;

    /**毛坯尺寸(mm)*/
    @Excel(name = "毛坯尺寸(mm)", width = 20 ,groupName = "参数")
    private java.lang.String mpcc;
    /**
     * 毛重(算出来的)
     */
    @Excel(name = "毛重（kg）", width = 15 ,groupName = "参数")
    private Double  mz;
    /**
     * 净重(算出来的)
     */
    @Excel(name = "净重（kg）", width = 15 ,groupName = "参数")
    private Double  jz;

    /**材料*/
    @Excel(name = "材料", width = 15, dictTable = "zt_clcb", dicText = "czmc", dicCode = "czmc" ,groupName = "加工要求")
    private java.lang.String cl;

    /**表面处理*/
    @Excel(name = "表面处理", width = 15, dictTable = "zt_bmcl", dicText = "name", dicCode = "name" ,groupName = "加工要求")
    private java.lang.String bmcl;


    /**热处理*/
    @Excel(name = "热处理", width = 15, dictTable = "zt_rcl", dicText = "type", dicCode = "type" ,groupName = "加工要求")
    private java.lang.String rcl;


    /**机床*/
    @Excel(name = "机床", width = 15, dictTable = "zt_jccb", dicText = "xh", dicCode = "xh" ,groupName = "加工要求")
    private java.lang.String jc;


    /**精度*/
    @Excel(name = "精度", width = 15, dictTable = "zt_jdcb", dicText = "type", dicCode = "type" ,groupName = "加工要求")
    private java.lang.String jd;


    /**表面粗糙度*/
    @Excel(name = "表面粗糙度", width = 15, dictTable = "zt_ccd", dicText = "type", dicCode = "type" ,groupName = "加工要求")
    private java.lang.String bmccd;


    @Excel(name = "费用详情", width = 20,groupName = "费用")
    private String  fyxq;



    @Excel(name = "单价（元）", width = 15,groupName = "费用")
    private Double  dj;


    /**数量*/
    @Excel(name = "数量", width = 15,groupName = "费用")
    private java.lang.Integer num;

    @Excel(name = "总价（元）", width = 15, isStatistics = true,groupName = "费用")
    private Double  zfy;

}
