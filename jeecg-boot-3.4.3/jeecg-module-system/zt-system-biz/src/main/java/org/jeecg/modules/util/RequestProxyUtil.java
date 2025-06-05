package org.jeecg.modules.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.RestUtil;
import org.jeecg.config.RestTemplateConfig;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * 请求代理转发工具类
 * 使用示例：
 *
 *
 * @author 13603
 */
@Slf4j
@Component
public class RequestProxyUtil {

    /**
     * 代理转发 到对应的服务器 接口
     * @param request  请求
     * @param keyWork 关键字
     * @param firstPartyUrl 目标服务器地址
     * @param headers 目标服务器 地址需要携带的请求头
     * @param holdKeyWork 转发后的请求的实际地址是否 携带关键字
     * @return
     * @throws URISyntaxException
     * @throws NoSuchAlgorithmException
     * @throws KeyStoreException
     * @throws KeyManagementException
     * @throws IOException
     */
    public ResponseEntity<byte[]> serverProxy(HttpServletRequest request, String keyWork, String firstPartyUrl, HttpHeaders headers, Boolean holdKeyWork) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException {
        // 获取请求的初始地址
        URI uri = new URI(request.getRequestURI());
        String path = uri.getPath();
        // 截keyWork afterUrl后面的路径直接代入到拼接到代理目标地址
        String afterUrl = extractKeyAfterAllFromUrl(keyWork,path);

        // 组装完整的地址
        String targetUrl = firstPartyUrl+"/"+keyWork+afterUrl;
        if (!holdKeyWork){
            targetUrl = firstPartyUrl+"/"+afterUrl;
        }
        log.info("转发地址：{}",targetUrl);
        // 添加参数原本自带的参数
        String query = request.getQueryString();
        URI newUri = new URI(targetUrl + "?" + query);
        // 发起请求
        RestTemplate restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());

        // 创建 HttpEntity 对象 获取请求体
        String requestBody = this.getRequestBody(request);
        HttpEntity<String> entity = new HttpEntity<>(requestBody,headers);

        ResponseEntity<byte[]> forEntity =null;
        try {
            HttpMethod method = HttpMethod.resolve(request.getMethod());
            assert method != null;
            forEntity = restTemplate.exchange(newUri, method, entity, byte[].class);
        } catch (HttpClientErrorException e) {
            // 这里是处理错误的代码
            log.info("请求失败，状态码：" + e.getStatusCode());
            forEntity=new ResponseEntity<byte[]>( e.getStatusCode());
        }
        return forEntity;
    }

    /**
     * 代理转发 到对应的服务器 接口
     * @param request 请求
     * @param keyWork 关键字
     * @param firstPartyUrl 目标服务器地址
     * @param headers 请求头
     * @return
     * @throws URISyntaxException
     * @throws NoSuchAlgorithmException
     * @throws KeyStoreException
     * @throws KeyManagementException
     * @throws IOException
     */
    public ResponseEntity<byte[]> serverProxy(HttpServletRequest request, String keyWork, String firstPartyUrl, HttpHeaders headers) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, IOException {
        return this.serverProxy(request,keyWork,firstPartyUrl,headers,true);
    }



    /**
     *
     * @param keyStr 获取url 某个/keyStr 后面一个的值(比如获取ztsi后面全部的值就是 **)
     * @param url  /ztsis/**
     * @return
     */
    private static String extractKeyFromUrl(String keyStr,String url) {
        String key = "";
        String[] parts = url.split("/");
        for (int i = 0; i < parts.length-1; i++) {
            if (parts[i].equals(keyStr)) {
                key = parts[i+1];
                break;
            }
        }
        return key;
    }

    /**
     *
     * @param keyStr 获取url 某个/keyStr 全部的值  比如获取ztsi后面全部的值就是 xx/xxx
     * @param url  /ztsis/xx/xxx
     * @return
     */
    private static String extractKeyAfterAllFromUrl(String keyStr,String url) {
        String key = "";
        Boolean flag = false;
        String[] parts = url.split("/");
        for (int i = 0; i < parts.length-1; i++) {
            if (parts[i].equals(keyStr) || flag) {
                flag =true;
                key += ("/"+parts[i+1]);
            }
        }
        return key;
    }

    /**
     * 获取请求体
     * @param request
     * @return
     * @throws IOException
     */
    private String getRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder requestBody = new StringBuilder();
        String line;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()))) {
            while ((line = reader.readLine()) != null) {
                requestBody.append(line).append('\n');
            }
        }
        return requestBody.toString();
    }
}
