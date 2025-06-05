package org.jeecg.modules.layerManage.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * @author 13603
 */
public interface RequestProxyService {
    /**
     * 地图服务代理 转发
     * @param request
     * @return
     */
    ResponseEntity<byte[]> mapServerProxy(HttpServletRequest request) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException;

    ResponseEntity<byte[]> mapServerProxy(String preWord,HttpServletRequest request) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException;

    ResponseEntity<byte[]> mapServerProxy(String preWord,String targetUrl,HttpServletRequest request) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException;
}
