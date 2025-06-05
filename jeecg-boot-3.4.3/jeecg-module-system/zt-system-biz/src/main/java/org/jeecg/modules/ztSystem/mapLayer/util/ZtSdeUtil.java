package org.jeecg.modules.ztSystem.mapLayer.util;

import org.jeecg.modules.ztSystem.mapLayer.entity.MapFeature;
import org.jeecg.modules.ztSystem.mapLayer.entity.MapGeometry;
import org.jeecg.modules.ztSystem.mapLayer.vo.MapResult;

import java.util.List;

/**
 * sed 地图服务图层增删改服务
 * @author 13603
 */
public interface ZtSdeUtil<T extends MapGeometry> {

    /**
     * 设置接口操作地址
     * @return
     */
    public ZtSdeUtil<T> setUrl(String url);

    /**
     * 添加一个元素
     * @param feature
     * @return
     */
    public MapResult.Result addFeature(MapFeature<T> feature);

    /**
     * 添加多个元素
     * @param featureList
     * @return
     */
    public List<MapResult.Result>  addFeatures(List<MapFeature<T>> featureList);


    /**
     * 更新 某个元素
     * @param feature
     * @return
     */
    public MapResult.Result updateFeature(MapFeature<T> feature);


    /**
     * 更新 多个元素
     * @param featureList
     * @return
     */
    public List<MapResult.Result> updateFeatures(List<MapFeature<T>> featureList);


    /**
     * 根据id 删除
     * @param id
     * @return
     */
    public MapResult.Result deleteById(String id);


    /**
     * 根据多个id 批量删除
     * @param ids
     * @return
     */
    public  List<MapResult.Result> deleteByIds(List<String> ids);


}
