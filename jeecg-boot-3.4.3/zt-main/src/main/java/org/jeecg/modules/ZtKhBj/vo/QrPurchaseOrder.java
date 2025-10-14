package org.jeecg.modules.ZtKhBj.vo;

import lombok.Data;
import org.apache.commons.lang.StringUtils;

/**
 * 二维码对应 属性类
 */
@Data
public class QrPurchaseOrder {
    // 是否一码通数据
    private Boolean isYmt;

    private String purchaseNo;    // 申购单号   试制号
    private String partDrawingNo; // 零件图号
    private String name;          // 名称
    private String material;      // 材料
    private Integer totalNum;      // 总数量

    // 一码通
    private String ymt;
    // 番号
    private String fh;
    // 品名
    private String pm;


    // 通过字符串构造实体对象
    public QrPurchaseOrder(String orderString) {
        if (orderString == null || orderString.trim().isEmpty()) {
            return;
        }
        if (!orderString.contains("申购单号")){
            this.isYmt = true;
            this.setYmt(orderString);
            return;
        }
        // 不是一码通数据
        this.isYmt = false;
        // 按分号分割字符串
        String[] parts = orderString.split(";");
        for (String part : parts) {
            if (part == null || part.trim().isEmpty()) {
                continue;
            }

            // 按冒号分割键值对
            String[] keyValue = part.split(":", 2);
            if (keyValue.length != 2) {
                continue;
            }

            String key = keyValue[0].trim();
            String value = keyValue[1].trim();
            if (StringUtils.isBlank(value)){
                continue;
            }
            // 赋值给对应属性
            switch (key) {
                case "申购单号":
                    this.purchaseNo = value;
                    break;
                case "零件图号":
                    this.partDrawingNo = value;
                    break;
                case "名称":
                    this.name = value;
                    break;
                case "材料":
                    this.material = value;
                    break;
                case "总数量":
                    try {
                        double doubleNum = Double.parseDouble(value);
                        this.totalNum = (int) doubleNum;
                    }catch (Exception e){
                        this.totalNum = null;
                    }
                    break;
                default:
                    // 忽略未知字段
                    break;
            }
        }
    }

    /**
     * 默认构造函数
     */
    public QrPurchaseOrder(){
    }



}
