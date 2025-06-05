package org.jeecg.modules.ztSystem.mapLayer.util;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.config.RestTemplateConfig;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapFeature;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapGeometry;
import org.jeecg.modules.ztSystem.mapLayer.vo.MapResult;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * sed 地图服务图层增删改服务实现类
 * @author 13603
 */
@Slf4j
public class ZtSdeUtilHandel<T extends MapGeometry> implements ZtSdeUtil<T> {
    private Gson gson = new Gson();

    private String mapUrl="";

    /**
     * 设置 配置请求地址
     * @param url
     * @return
     */
    @Override
    public ZtSdeUtil<T> setUrl(String url) {
        this.mapUrl = url;
        return this;
    }

    /**
     * 添加一个元素
     * @param feature
     * @return 返回一个 id
     */
    @Override
    public  MapResult.Result  addFeature(MapFeature<T> feature) {
        List<MapFeature<T>> list = new ArrayList<>();
        list.add(feature);
        List<MapResult.Result> results = this.addFeatures(list);
        if (results.size()==0){
            return null;
        }
        return results.get(0);
    }

    /**
     * 添加多个元素
     * @param list
     * @return 返回ids
     */
    @Override
    public List<MapResult.Result> addFeatures(List<MapFeature<T>> list) {
        String features = gson.toJson(list);
        MapResult mapResult = this.addFeatures(features);
        return Optional.of(mapResult.getAddResults()).orElse(new ArrayList<>());
    }

    /**
     * 更新 某个元素
     * @param feature 传递一个元素
     * @return 返回 id
     */
    @Override
    public MapResult.Result updateFeature(MapFeature<T> feature) {
        List<MapFeature<T>> list = new ArrayList<>();
        list.add(feature);
        List<MapResult.Result> results = this.updateFeatures(list);
        if (results.size()==0){
            return null;
        }
        return results.get(0);
    }

    /**
     * 更新 多个元素
     * @param mapFeatures 传递多个元素
     * @return 返回id 列表
     */
    @Override
    public List<MapResult.Result> updateFeatures(List<MapFeature<T>> mapFeatures) {
        String features = gson.toJson(mapFeatures);
        MapResult mapResult = this.updateFeatures(features);
        return Optional.of(mapResult.getUpdateResults()).orElse(new ArrayList<>());
    }

    /**
     * 根据id 删除某个元素
     * @param id
     * @return
     */
    @Override
    public  MapResult.Result deleteById(String id) {
        MapResult mapResult = this.deleteFeatureById(id);
        List<MapResult.Result> deleteResults = mapResult.getDeleteResults();
        if (deleteResults.size()==0){
            return null;
        }
        return deleteResults.get(0);
    }

    /**
     * 批量删除
     * @param ids
     * @return
     */
    @Override
    public List<MapResult.Result> deleteByIds(List<String> ids) {
        MapResult mapResult = this.deleteFeatureByIds(ids);
        return Optional.of(mapResult.getDeleteResults()).orElse(new ArrayList<>());
    }


    /**
     * TODO ============================= 下方是接口请求方法 ==============================================
     * 发送一个添加接口的请求
     * @param features
     * @return
     */
    private MapResult sendFeatures(String type,String features){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, String> map= new LinkedMultiValueMap<>();
        map.add("f", "json");
        map.add(type, features);
        log.info("sendFeatures:  {}:{}",type,features);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
        RestTemplate restTemplate = null;
        try {
            restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());
        } catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException e) {
            throw new RuntimeException(e);
        }
        if (StringUtils.isBlank(this.mapUrl)){
            throw new JeecgBootException("未初始化sed图层请求地址");
        }
        ResponseEntity<String> response = restTemplate.exchange(this.mapUrl, HttpMethod.POST, request, String.class);
        log.info("信息:  {}:{}",response.getStatusCode(),response.getBody());
        return gson.fromJson(response.getBody(), MapResult.class);
//        if (HttpStatus.OK.equals( response.getStatusCode()) ){
//            return gson.fromJson(response.getBody(), MapResult.class);
//        }
//        // 设置错误信息
//        MapResult mapResult = new MapResult();
//        mapResult.setErrorMsg(response.getStatusCodeValue(),response.getBody());
//        return  mapResult;
    }

    /**
     * 添加元素
     * @param features
     * @return
     */
    private MapResult addFeatures(String features){
       return this.sendFeatures("adds",features);
    }

    /**
     * 更新元素
     * @param features
     * @return
     */
    private MapResult updateFeatures(String features){
        return this.sendFeatures("updates",features);
    }

    /**
     * 根据ids 删除元素
     * @param idList
     * @return
     */
    private MapResult deleteFeatureByIds(List<String> idList){
        String ids = String.join(",", idList);
        return this.sendFeatures("deletes",ids);
    }

    /**
     * 根据id 删除元素
     * @param id
     * @return
     */
    private MapResult deleteFeatureById(String id){
        return this.sendFeatures("deletes",id);
    }






}
