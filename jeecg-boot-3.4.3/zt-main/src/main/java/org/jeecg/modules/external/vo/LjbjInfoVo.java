package org.jeecg.modules.external.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import org.jeecg.modules.vlChat.annotation.BjNotBlank;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.util.List;

/**
 * 零件报价对外详细信息
 */
@Data
public class LjbjInfoVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @ApiModelProperty(value = "主键")
    private java.lang.String id;

    /**试制号*/
    @ApiModelProperty(value = "试制号")
    private java.lang.String szh;

    /**零件名*/
    @ApiModelProperty(value = "零件名")
    private java.lang.String title;

    /**状态*/
    @Dict(dicCode = "bjzt")
    @ApiModelProperty(value = "状态")
    private java.lang.String state;


    /**数量*/
    @Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.lang.Integer num;

    /**总加工时间（分钟）*/
    @ApiModelProperty(value = "加工时间（分钟）")
    private java.lang.Double jgTime;

    @ApiModelProperty(value = "单价")
    private Double dj;


    /**
     * 费用的明细
     */
    @TableField(exist = false)
    private List<Fymx> fymxList;


    /**
     * 零件加工时长
     */
    @TableField(exist = false)
    private List<LjJc> ljJcList;


    @Data
    static public class Fymx{
       // 费用名称
       private String name;
       // 单价
       private Double dj;
    }

    @Data
    static public class LjJc{
        // 名称
        private String name;
        // 加工时间（分钟）
        private Double jgTime;
        // 加工金额
        private Double money;
    }
}
