package org.jeecg.modules.layerManage.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.layerManage.entity.ZtFwKey;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.service.IZtFwKeyService;
import org.jeecg.modules.layerManage.service.IZtLayerService;
import org.jeecg.modules.layerManage.service.RequestProxyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author 13603
 */
@RestController
@Slf4j
public class ProxyController {
    @Autowired
    private RequestProxyService requestProxyService;

    @Autowired
    private IZtFwKeyService ztFwKeyService;

    @Autowired
    private IZtLayerService ztLayerService;


    /**
     * TODO 此处可优化 /proxyMapServer/{key}/**
     * @PathVariable String key
     * @param request
     * @param response
     * @return
     * @throws URISyntaxException
     */
    @RequestMapping(value = "/proxyMapServer/**", method = RequestMethod.GET)
    public ResponseEntity<byte[]> proxyGet(HttpServletRequest request, HttpServletResponse response) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        return requestProxyService.mapServerProxy(request);
    }


    @RequestMapping(value = "/mapServer/{layerId}/**", method = RequestMethod.GET)
    public ResponseEntity<byte[]> mapServer(@PathVariable(name="layerId") String layerId, HttpServletRequest request, HttpServletResponse response) throws URISyntaxException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
        String tk = request.getParameter("tk");
        if (StringUtils.isBlank(tk)){
            throw new JeecgBootException("key不能为空");
        }
        // 校验请求头 和 layerId 是否为同一账户
        ZtFwKey ztFwKey = ztFwKeyService.checkKeyAndLayerId(tk, layerId);
        // 获取该图层源地址
        ZtLayer targetLayer = ztLayerService.getById(layerId);
        if (targetLayer ==null || StringUtils.isBlank(targetLayer.getResourceUrl())){
            throw new JeecgBootException("错误");
        }
        ResponseEntity<byte[]> mapServer = requestProxyService.mapServerProxy("mapServer", targetLayer.getResourceUrl(), request);
        // 减少图层次数
        Integer yl = ztFwKey.getAvailableNum()-1;
        yl = yl<0? 0 :yl;
        ztFwKey.setAvailableNum(yl);
        ztFwKeyService.updateById(ztFwKey);
        return mapServer;
    }



//    @RequestMapping(value = "/proxyMapServer/**", method = RequestMethod.POST)
//    public ResponseEntity<byte[]> proxyPost(HttpServletRequest request, HttpServletResponse response) throws URISyntaxException {
//        return requestProxyService.mapServerProxy(request);
//    }

    @RequestMapping(value = "/interface/wapi/login",method = RequestMethod.POST)
    public Map<String,Object> login(@RequestBody Object object){
//        System.out.println(map.toString());

        Map<String,Object> temp= new HashMap<>();

        temp.put("error","0");
        temp.put("loginid","cae2e202-4720-4fa7-babe-bcba836bb382");
        temp.put("managerid","1");
        temp.put("desc","成功");

        return temp;
    }



    @RequestMapping(value = "/interface/wapi/callfunction",method = RequestMethod.POST)
    public Map<String,Object> jm(@RequestBody Object object){
//        System.out.println(map.toString());
        Map<String,Object> temp= new HashMap<>();
        temp.put("error","0");
        return temp;
    }



}
