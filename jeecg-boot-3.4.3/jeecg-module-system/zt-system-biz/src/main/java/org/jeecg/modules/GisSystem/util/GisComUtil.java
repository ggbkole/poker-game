package org.jeecg.modules.GisSystem.util;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSONObject;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;
import org.geotools.geojson.feature.FeatureJSON;
import org.locationtech.jts.geom.*;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 13603
 */
public class GisComUtil {

    static private final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    /**
     * 创建闭合的线
     * @param list
     * @return
     */
    public static LinearRing getLinearRing(List<List<Double>> list){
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
    public static Polygon getHasHolePolygon(List<List<List<Double>>> feature){
        LinearRing shell = getLinearRing(feature.get(0));
        if (feature.size()==1){
            return GEOMETRY_FACTORY.createPolygon(shell);
        }
        int len = feature.size()-1;
        LinearRing[] linearRingArr = new LinearRing[len];
        for (int i = 0; i < len; i++) {
            LinearRing hole = getLinearRing(feature.get(i));
            linearRingArr[i] = hole;
        }
        return GEOMETRY_FACTORY.createPolygon(shell,linearRingArr);
    }

    /**
     * 创建一个面
     * @param feature
     * @return
     */
    public static Polygon getPolygon(List<List<Double>> feature){
        LinearRing shell = getLinearRing(feature);
        return GEOMETRY_FACTORY.createPolygon(shell);
    }

    /**
     * geojson 转化为对象集合
     * @param geoJsonCollection
     * @return
     */
    public static FeatureCollection getFeatureCollection(String geoJsonCollection){
        Reader reader = new StringReader(geoJsonCollection);
        FeatureJSON fjson = new FeatureJSON();
        try {
            return fjson.readFeatureCollection(reader);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * FeatureCollection 转 JSONObject
     * @param collection
     * @return
     * @throws IOException
     */
    public static JSONObject featureCollectionToJSONObject(FeatureCollection collection)throws IOException{
        FeatureJSON fjson = new FeatureJSON();
        JSONObject geoJsonObject = new JSONObject();
        geoJsonObject.put("type", "FeatureCollection");
        try {
            FeatureIterator iterator = collection.features();
            List<JSONObject> array  = new ArrayList<JSONObject>();
            //遍历feature转为json对象
            while (iterator.hasNext()) {
                SimpleFeature feature = (SimpleFeature) iterator.next();
                StringWriter writer = new StringWriter();
                fjson.writeFeature(feature, writer);
                String temp = writer.toString();
                JSONObject json = JSONObject.parseObject(temp);
                array.add(json);
            }
            geoJsonObject.put("features",array);
            iterator.close();
        }catch (Exception e){
            throw e;
        }
        return geoJsonObject;
    }


}
