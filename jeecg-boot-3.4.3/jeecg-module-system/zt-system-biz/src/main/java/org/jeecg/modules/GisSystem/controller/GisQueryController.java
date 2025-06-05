package org.jeecg.modules.GisSystem.controller;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.record.DVALRecord;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.jeecg.modules.GisSystem.entity.GisQuery;
import org.jeecg.modules.GisSystem.enums.EsriGeometryType;
import org.jeecg.modules.GisSystem.enums.EsriSpatialRelType;
import org.jeecg.modules.GisSystem.enums.SpatialReference;
import org.jeecg.modules.GisSystem.service.IGisQueryService;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.ztSystem.mapLayer.entity.PolygonGeometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author 13603
 */
@Api(tags="gis-相关")
@RestController
@RequestMapping("/gis")
@Slf4j
public class GisQueryController {

    @Autowired
    IGisQueryService gisQueryService;
    private Gson gson = new Gson();

    /**
     *
     * @param url 例子（完整地址）：http://202.96.170.92:6080/arcgis/rest/services/XM_YWT/QYHX_TEST/MapServer/0/query
     * @param feature
     * @return
     */
    @PostMapping(value = "/query")
    @ApiOperation(value = "查询相交", notes = "")
    public Result<?> query(@RequestParam(name="url",required=true) String url, @RequestParam(name="feature",required=true) String feature){
        //构建面
        PolygonGeometry polygonGeometry = new PolygonGeometry();
        polygonGeometry.setAttribute(feature);

        // 构建查询条件
        GisQuery gisQuery = new GisQuery();
        // 空间查询面 相交与该面的
        gisQuery.setGeometry(polygonGeometry);
        gisQuery.setSpatialRel(EsriSpatialRelType.INTERSECTS);
        gisQuery.setGeometryType(EsriGeometryType.POLYGON);
        // 查询拿到查询结果
        GeoJson geoJson = gisQueryService.query(url, gisQuery, GeoJson.class);
        return Result.OK(geoJson);
    }

    /**
     * 根据geoJson 下载shp 文件
     * @param geoJson
     * @param response
     */
    @PostMapping(value = "/downloadShpZip")
    @ApiOperation(value = "根据geoJson下载shp文件", notes = "")
    public void downloadShpZip(@RequestParam(name="geoJson",required=true) String geoJson, HttpServletResponse response){
        try {
            ShpFileUtil.downloadShpZip(geoJson, SpatialReference.WGS84,response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * shp 文件解析
     * @param request
     * @param response
     * @return
     */
    @PostMapping(value = "/shpUpload")
    @ApiOperation(value = "shp文件解析", notes = "")
    public Result<?> shpUpload(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 获取上传文件对象
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile file = multipartRequest.getFile("file");
        GeoJson geoJson = ShpFileUtil.shpToGeoJson(file);
        return Result.ok(geoJson);
    }

}
