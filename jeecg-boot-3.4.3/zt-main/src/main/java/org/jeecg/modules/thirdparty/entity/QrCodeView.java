package org.jeecg.modules.thirdparty.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@TableName("QR_MO_MO_PM_PURCHASEORDER_VIEW")
public class QrCodeView {

    /**
     * 一码通
     */
    @TableField(value = "一码通")
    @ApiModelProperty(value = "一码通")
    private String ymt;

    /**
     * 番号
     */
    @TableField(value = "番号")
    @ApiModelProperty(value = "番号")
    private String fh;


    /**
     * 零件图号
     */
    @TableField(value = "零件图号")
    @ApiModelProperty(value = "零件图号")
    private String ljth;


    /**
     * 名称
     */
    @TableField(value = "名称")
    @ApiModelProperty(value = "名称")
    private String mc;


    /**
     * 材料
     */
    @TableField(value = "材料")
    @ApiModelProperty(value = "材料")
    private String cl;


    /**
     * 总数量
     */
    @TableField(value = "总数量")
    @ApiModelProperty(value = "总数量")
    private Integer num;


    /**
     * 单号
     */
    @TableField(value = "单号")
    @ApiModelProperty(value = "单号")
    private String dh;


}
