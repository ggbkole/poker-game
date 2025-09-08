package org.jeecg.modules.config;

import lombok.Data;

@Data
public class TaskData extends Task {
    private String id;         // 父ID
    private String msgId;         // 父ID
    private String name;        // 文件名
    // TaskEnum 枚举值
    private Integer status;      // 状态
    private String absolutePath;// 文件路径
    private String userId;   // 用户ID

    private Boolean  success = false;
}
