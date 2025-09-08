package org.jeecg.modules.vlChat.vo;


import lombok.Data;
import org.jeecg.modules.vlChat.annotation.ApiChat;

@Data
@ApiChat(type = "string",description = "这是一张机械加工工程图纸一部分，请严格按照以下要求提取指定字段信息，确保内容准确无误：")
public class NumImg {

    @ApiChat(value = "PCS(件)/T(套)",type = "integer",description = "确认图纸中多少件为一套,其中表达形式有【PCS/T】或者【件/套】")
    private Integer pcs;

    @ApiChat(value = "套",type = "integer",description = "确认图纸中标注有多少套")
    private Integer tao;

    public Integer gainTotal(){
        Integer tempPcs=pcs;
        Integer tempTao=tao;

        if (pcs==null){
            tempPcs = 1;
        }
        if (tao==null){
            tempTao = 1;
        }
        return tempPcs*tempTao;
    }

}
