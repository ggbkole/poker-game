package org.jeecg.modules.ztSystem.mapLayer.util;

import org.jeecg.config.RestTemplateConfig;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Polygon;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * @author 13603
 */
@Component
public class GisRestUtil {
    private GeometryFactory geometryFactory = new GeometryFactory();
    private RestTemplate restTemplate;


    /**
     * 根据图层地址获取GeoJson
     * @return
     */
    public GeoJson getGeoJson(String url){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> map= new LinkedMultiValueMap<>();
        map.add("f", "geojson");
        map.add("where", "1=1");
        map.add("outSR", 4326);
        map.add("outFields", "*");
        map.add("returnGeometry", true);
        map.add("returnTrueCurves", false);
        map.add("geometryType", "esriGeometryEnvelope");
        map.add("spatialRel", "esriSpatialRelIntersects");

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(map,headers);
        if (this.restTemplate==null){
            try {
                this.restTemplate = new RestTemplate(RestTemplateConfig.generateHttpRequestFactory());
            } catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException e) {
                throw new RuntimeException(e);
            }
        }
        ResponseEntity<GeoJson> response = this.restTemplate.exchange(url, HttpMethod.POST, request, GeoJson.class);
        return response.getBody();
    }



    /**
     * 创建闭合的线
     * @param list
     * @return
     */
    public LinearRing getLinearRing(List<List<Double>> list){
        // 创建面
        int len = list.size();
        Coordinate[] coordinates = new Coordinate[len];
        for (int i = 0; i < len; i++) {
            List<Double> doubles = list.get(i);
            Coordinate coordinate = new Coordinate(doubles.get(0), doubles.get(1));
            coordinates[i] = coordinate;
        }
        return new GeometryFactory().createLinearRing(coordinates);
    }

    /**
     * 创建一个有空洞的面
     * @param feature
     * @return
     */
    public Polygon getHasHolePolygon(List<List<List<Double>>> feature){
        LinearRing shell = getLinearRing(feature.get(0));
        if (feature.size()==1){
            return geometryFactory.createPolygon(shell);
        }
        int len = feature.size()-1;
        LinearRing[] linearRingArr = new LinearRing[len];
        for (int i = 0; i < len; i++) {
            LinearRing hole = getLinearRing(feature.get(i));
            linearRingArr[i] = hole;
        }
        return geometryFactory.createPolygon(shell,linearRingArr);
    }

    /**
     * 创建一个面
     * @param feature
     * @return
     */
    public Polygon getPolygon(List<List<Double>> feature){
        LinearRing shell = getLinearRing(feature);
        return geometryFactory.createPolygon(shell);
    }

}
