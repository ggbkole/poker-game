package org.jeecg.modules.ZtKhBj.vo;

import lombok.Data;

/**
 * 二维码对应 属性类
 */
@Data
public class QrPurchaseOrder {
    private String purchaseNo;    // 申购单号   试制号
    private String partDrawingNo; // 零件图号
    private String name;          // 名称
    private String material;      // 材料

    // 通过字符串构造实体对象
    public QrPurchaseOrder(String orderString) {
        if (orderString == null || orderString.trim().isEmpty()) {
            return;
        }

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
                default:
                    // 忽略未知字段
                    break;
            }
        }
    }
}
