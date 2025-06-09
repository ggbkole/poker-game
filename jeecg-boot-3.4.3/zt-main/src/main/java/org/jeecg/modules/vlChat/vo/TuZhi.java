package org.jeecg.modules.vlChat.vo;

import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

import java.util.Map;

/**
 * 图纸对象
 * @author 13603
 */
@Data
public class TuZhi {
    @ApiChat(value = "材料",type = "string",description = "提取图纸中右下角中【MAT'L:】明确标注的材料名称")
    private String mat;


    @ApiChat(value = "表面处理",type = "string",description = "提取图纸中右下角中【FINISH:】明确标注的表面处理工艺")
    private String finish;

    @ApiChat(value = "件数",type = "integer",description = "确认图纸标题栏或技术要求中的零件数量")
    private Integer pcs;

//    @ApiChat(value = "单位",type = "string",description = "确认图纸中标注的尺寸单位（如 mm、inch 等）")
//    private String unit;

    @ApiChat(value = "热处理",type = "string",description = "识别图纸中关于热处理工艺")
    private String rcl;

//    @ApiChat(value = "机床",type = "string",description = "提取图纸标题栏或技术要求中提及的加工机床型号")
//    private String jc;

    @ApiChat(value = "精度",type = "object",description = "图纸中所有尺寸的公差要求")
    private Map<String,Object> jd;

    @ApiChat(value = "表面粗糙度",type = "string",description = "[重要]提取图纸右上角：【其余】对应隔壁的数字，对应的 Ra 值（如 Ra 1.6），[注意]识别是否有小数点")
    private String bmccd;


}
