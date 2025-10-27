package org.jeecg.modules.thirdparty.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 一码通 图纸信息
 */
@Data
@TableName("QR_MO_MO_PURCHASE_ORDER_JJ_VIEW")
public class ErpTzInfo {

    /**
     * 一码通
     */
    @TableField(value = "ymt")
//    @TableId(type = IdType.ASSIGN_ID)
    private String ymt;

    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @TableField(value = "创建时间")
    private java.util.Date createTime;

    @TableField(value = "单据类别名称")
    private String djlbmc;

    @TableField(value = "规格")
    private String gg;

    @TableField(value = "料号")
    private String lh;

    @TableField(value = "名称")
    private String name;

    @TableField(value = "材料")
    private String cl;

    @TableField(value = "总数量")
    private Integer num;

    @TableField(value = "番号")
    private String fh;

    @TableField(value = "客户")
    private String kh;

    @TableField(value = "pdf_storage_id")
    private String pdfStorageId;

    @TableField(value = "doc_storage_id")
    private String docStorageId;

}
