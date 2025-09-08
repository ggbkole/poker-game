package org.jeecg.modules.config;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.RestUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 文件解密工具类（带登录状态管理）
 */
@Component
@Slf4j
public class JmUtil {

    @Value("${zt.wapi.url}")  // 服务端地址
    private String wapiUrl;
    @Value("${zt.wapi.name}") // 登录账号
    private String name;
    @Value("${zt.wapi.password}") // 登录密码
    private String password;

    // 线程安全的当前loginId存储
    private final AtomicReference<String> currentLoginId = new AtomicReference<>(null);
    private volatile long lastUsedTime = 0; // 最后使用时间戳
    private static final long EXPIRATION_TIME = 10 * 60 * 1000; // 30分钟有效期(毫秒)

    /**
     * 智能获取loginId（自动维护有效期）
     * 1. 已有未过期的loginId -> 直接返回并续期
     * 2. 无loginId或已过期 -> 重新登录
     */
    public String getLoginId() {
        // 检查现有loginId是否有效
        String existingId = currentLoginId.get();
        if (existingId != null && !isLoginIdExpired()) {
            renewExpiration(); // 更新有效期
            return existingId;
        }

        // 需要重新登录
        String newLoginId = doLogin();
        if (newLoginId != null) {
            currentLoginId.set(newLoginId);
            renewExpiration();
        }
        return newLoginId;
    }

    // 执行登录操作
    private String doLogin() {
        String url = wapiUrl + "interface/wapi/login";
        JSONObject params = new JSONObject();
        params.put("Name", name);
        params.put("Password", password);
        JSONObject response = RestUtil.post(url, params);
        boolean success = "0".equals(response.get("error"));
        if (!success){
            log.info("请求结果："+response.toJSONString());
        }
        return success ? (String) response.get("loginid") : null;
    }

    // 检查是否过期
    private boolean isLoginIdExpired() {
        return System.currentTimeMillis() - lastUsedTime >= EXPIRATION_TIME;
    }

    // 续期操作
    private void renewExpiration() {
        lastUsedTime = System.currentTimeMillis();
    }

    /**
     * 带自动登录管理的解密方法
     */
    public Boolean jmZip(String path) {
        String loginId = getLoginId();
        return loginId != null && jmZip(loginId, path);
    }

    /**
     *
     *
     * 原始解密方法（需传入loginId）
     */
    public Boolean jmZip(String loginId, String path) {
        String url = wapiUrl + "interface/wapi/callfunction";
        JSONObject params = new JSONObject();
        params.put("LoginID", loginId);
        params.put("Func", "DecryptFile");
        JSONObject fileParam = new JSONObject();
        JSONArray fileArray = new JSONArray();
        fileArray.add(path);
        fileParam.put("files", fileArray);
        fileParam.put("compress", true);
        params.put("Param", fileParam);

        JSONObject response = RestUtil.post(url, params);
        boolean success = "0".equals(response.get("error"));
        if (!success){
            log.info("解密方法请求结果："+response.toJSONString());
        }
        return success;
    }

    /**
     * 注销当前loginId
     */
    public void logout() {
        String loginId = currentLoginId.getAndSet(null);
        if (loginId != null) {
            String url = wapiUrl + "interface/wapi/logout";
            JSONObject params = new JSONObject();
            params.put("LoginID", loginId);
            RestUtil.post(url, params); // 不关心返回值
        }
    }
}