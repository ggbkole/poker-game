package org.jeecg.modules.layerManage.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.config.RestTemplateConfig;
import org.jeecg.modules.layerManage.entity.ZtUserLayer;
import org.jeecg.modules.layerManage.service.IZtUserLayerService;
import org.jeecg.modules.layerManage.service.RequestProxyService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;


import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

import org.jsoup.nodes.Document;


/**
 * @author 13603
 */
@Service
@Slf4j
public class RequestProxyServiceImpl implements RequestProxyService {
    @Autowired
    private IZtUserLayerService ztUserLayerService;

    private final String mapServiceString = "proxyMapServer";


    /**
     * TODO 请求代理，转发到真实arcgis服务器
     * xue 此处代码 后续需整理 此处记录一波
     * @param request
     * @return
     * @throws URISyntaxException
     */
    @Override
    public ResponseEntity<byte[]> mapServerProxy(HttpServletRequest request) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
      return this.mapServerProxy(mapServiceString,request);
    }

    @Override
    public ResponseEntity<byte[]> mapServerProxy(String preWord,HttpServletRequest request) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        // 获取请求的初始地址
        URI uri = new URI(request.getRequestURI());
        String path = uri.getPath();
        // 截下ztsis 项目前缀的第一个路径值就是key id;
        String key = extractKeyFromUrl(preWord, path);
        // 截下proxyMapServer afterUrl后面的路径直接代入到拼接到代理目标地址
        String afterUrl = extractKeyAfterAllFromUrl(key,path);
        ZtUserLayer userLayer = ztUserLayerService.getCacheById(key);
        if (userLayer==null || userLayer.getEndTime().getTime() < System.currentTimeMillis() || userLayer.getResidueNum()<0){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // 组装完整的地址
        String targetUrl = userLayer.getResourceUrl()+afterUrl;
        // 添加参数原本自带的参数
        String query = request.getQueryString();
        URI newUri = new URI(targetUrl + "?" + query);
        // 发起请求
        RestTemplate restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());
        ResponseEntity<byte[]> forEntity =null;


        try {
            forEntity = restTemplate.getForEntity(newUri, byte[].class);
        } catch (HttpClientErrorException e) {
            // 这里是处理错误的代码
            log.info("请求失败，状态码：" + e.getStatusCode());
            forEntity=new ResponseEntity<byte[]>( e.getStatusCode());
        }

        forEntity = initHtml(forEntity,key,preWord,query);
        return forEntity;
    }


    @Override
    public ResponseEntity<byte[]> mapServerProxy(String preWord,String targetUrl,HttpServletRequest request) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        // 获取请求的初始地址
        URI uri = new URI(request.getRequestURI());
        String path = uri.getPath();
        // 截下ztsis 项目前缀的第一个路径值就是key id;
        String key = extractKeyFromUrl(preWord, path);
        // 截下proxyMapServer afterUrl后面的路径直接代入到拼接到代理目标地址
        String afterUrl = extractKeyAfterAllFromUrl(key,path);
        // 组装完整的地址
         targetUrl = targetUrl+afterUrl;
        // 添加参数原本自带的参数
        String query = request.getQueryString();
        URI newUri = new URI(targetUrl + "?" + query);
        // 发起请求
        RestTemplate restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());
        ResponseEntity<byte[]> forEntity =null;

        try {
            forEntity = restTemplate.getForEntity(newUri, byte[].class);
        } catch (HttpClientErrorException e) {
            // 这里是处理错误的代码
            log.info("请求失败，状态码：" + e.getStatusCode());
            forEntity=new ResponseEntity<byte[]>( e.getStatusCode());
        }

        forEntity = initHtml(forEntity,key,preWord,query);
        return forEntity;
    }



    /**
     * 重置代理转发的 回来的html a标签的链接
     * @param forEntity
     * @return
     */
    private ResponseEntity<byte[]> initHtml(ResponseEntity<byte[]> forEntity,String id,String preWord,String queryParame){
        // 检查内容类型是否为HTML
        MediaType contentType = forEntity.getHeaders().getContentType();
        if (contentType == null || !contentType.getType().equals("text") || !contentType.getSubtype().equals("html")) {
            // 如果不是html 直接返回原来的
            return  forEntity;
        }

        // 将返回的字节数组转换为字符串
        String html = new String(forEntity.getBody(), StandardCharsets.UTF_8);
        // 使用 Jsoup 解析网页字符串
        Document doc = Jsoup.parse(html);
        // 找到所有的 <a> 标签并修改 href 属性
        Elements links = doc.select("a");

        // 根据MapServer 去切割获取后面的地址  TODO： 后续可以换成在目标地址截取最后一个的代替完成（因为不确定MapServer 是否固定）
        for (Element link : links) {
            String href = link.attr("href");
            String serverName = "MapServer";
            String[] split = href.split(serverName);
            if (split.length == 2) {

                String url =  "/ztsis/"+preWord+"/"+id+split[1];
                // 处理查询参数
                if (StringUtils.isNotBlank(queryParame)) {
                    if (url.contains("?")) {
                        url += "&" + queryParame;
                    } else {
                        url += "?" + queryParame;
                    }
                }
                link.attr("href", url);
            }else {
                link.attr("href", "http://prj.gdzt.net.cn:7020");
            }
            //link.attr("href", mapServiceString+"/"+key);
        }
        // 将修改后的网页字符串转换回字节数组
        byte[] modifiedHtmlBytes = doc.html().getBytes(StandardCharsets.UTF_8);
        // 创建一个新的 ResponseEntity 对象
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(forEntity.getHeaders());
        ResponseEntity<byte[]> modifiedEntity = new ResponseEntity<>(modifiedHtmlBytes, headers, forEntity.getStatusCode());
        return modifiedEntity;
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
}
