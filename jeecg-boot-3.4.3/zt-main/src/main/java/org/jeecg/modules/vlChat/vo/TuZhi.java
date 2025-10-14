package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

import java.util.Map;

/**
 * 图纸对象
 * @author 13603
 */
@Data
@ApiChat(type = "string",description = "这是一张机械加工工程图纸，请严格按照以下要求提取指定字段信息，对于图纸中间的结构可以适当忽略避免造成干扰，确保内容准确无误：")
public class TuZhi {
//    @ApiChat(value = "材料",type = "string",description = "提取图纸中右下角中【MAT'L:】明确标注的材料名称")
    private String mat;


//    @ApiChat(value = "表面处理",type = "string",description = "[重要]提取图纸中右下角中【FINISH】明确标注的文字即可")
    private String finish;

//    @ApiChat(value = "件数",type = "integer",description = "确认图纸标题栏或技术要求中的零件数量：总数量 = PCS(件)/T(套) × 套数")
    private Integer pcs;

    /**
     * 零件名称
     */
    private String title;


    /**
     * 图号
     */
    private String tuNo;

    /**
     * 试制号
     */
    private String IdCode;


//    @ApiChat(value = "热处理",type = "string",description = "识别图纸中关于热处理工艺")
    private String rcl;


//    @ApiChat(value = "精度",type = "number",description = "图纸中所有尺寸的公差要求,并提取出最小的精度")
    private Double jd;

    //@ApiChat(value = "表面粗糙度",type = "string",description = "[重要]提取图纸右上角：【其余】对应隔壁的数字，对应的 Ra 值（如 Ra 3.2），[注意]识别是否有小数点")
    private String bmccd;


    // 二维码上的数据
    // 一码通
    private String ymt;
    // 番号
    private String fh;
    // 品名
    private String pm;



}
