package org.jeecg.modules.excel.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 解析Excel 获取数据的实体类
 * @author 13603
 */
@Data
public class ZtExcelMsg<T> {
    /**
     * 错误消息列表
     */
    List<Map<String, Object>> msgList;

    /**
     * 数据列表
     */
    List<T> dateList;

    /**
     * 是否成功 没有错误消息 即是成功
     * @return
     */
    public Boolean isSuccess(){
        if (this.msgList!=null && this.msgList.size()>0){
            return false;
        }
        return true;
    }
}
