package org.jeecg.modules.thirdparty.vo;

import lombok.Data;

@Data
public class SignVo {
    // 应用签
    private String ak;
    private String sk;

    // 时间戳
    private String ts;
    private String sign;
    // 基础的url 路径
    private String baseUrl;
}
