package org.jeecg.modules.GisSystem.util;



import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.geotools.data.*;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.ShapefileDataStoreFactory;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.referencing.CRS;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.jeecg.modules.GisSystem.enums.SpatialReference;
import org.jeecg.modules.util.ZipUtil;
import org.locationtech.jts.geom.*;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.filter.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.*;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * shp文件工具类
 * @author 13603
 */
@Component
@Slf4j
public class ShpFileUtil {


    @Value(value = "${jeecg.path.upload}")
    private String uploadpath;


    private static String staticUploadPath;

    @PostConstruct
    public void init() {
        staticUploadPath = this.uploadpath;
    }

    /**
     * 下载shp文件
     * @param geoJson
     * @param response
     * @throws Exception
     */
    public  static void downloadShpZip(String geoJson,SpatialReference crs,HttpServletResponse response) throws Exception {
        ShpFileUtil.getShpZipByGeoJson(geoJson, crs,(shpZip)->{
            // 4. 设置HTTP响应头
            response.setContentType("application/force-download");
            response.setHeader("Content-Disposition", "attachment; filename=shapefile.zip");
            response.setHeader("Content-Length", String.valueOf(shpZip.length()));
            // 5. 将ZIP文件写入响应流
            try {
                writeToResponse(response,shpZip);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }


    /**
     * 根据GeoJson 获取shp的zip 文件
     * @param geoJson
     * @return
     */
    public static void getShpZipByGeoJson(String geoJson, SpatialReference crs, Consumer<File> consumer) throws Exception {
        File tempDir = null;
        File zipFile = null;
        try {
            // 1. 创建临时目录存放文件
            tempDir = createTempDirectory();
            String baseName = System.currentTimeMillis()+"output";
            // 2. 将GeoJSON转换为Shapefile
            File shpFile = new File(tempDir, baseName + ".shp");
            convertGeoJsonToShp(geoJson, shpFile,crs);
            // 3. 将Shapefile相关文件打包成ZIP
            zipFile = createShapefileZip(tempDir, baseName);
            consumer.accept(zipFile);
        } catch (Exception e) {
            throw new Exception("转换GeoJSON到Shapefile失败: " + e.getMessage(), e);
        } finally {
            // 5. 清理临时文件
            cleanupTempFiles(tempDir);
        }
    }

    /**
     * 根据shp 压缩包解析出 FeatureCollection
     * @param zipFile
     * @return
     * @throws IOException
     */
    public static FeatureCollection getFeatureCollectionByShpFile(File shapeDir,File zipFile) throws IOException {
        try {
            shapeDir.mkdir();
            List<String> files = ZipUtil.unZipFiles(zipFile, shapeDir.getPath() + File.separator);
            String shapFileName = "";
            for (String fileName : files) {
                String suffix = fileName.substring(fileName.lastIndexOf(".") + 1);
                if ("shp".equals(suffix)) {
                    shapFileName = fileName;
                }
            }
            File shapeFile = new File(shapFileName);
            List<SimpleFeature> list = new ArrayList<>();
            Map<String, Object> shapeFileParams = new HashMap();
            shapeFileParams.put("url", shapeFile.toURI().toURL());
            // 设置编码
            shapeFileParams.put("charset", "UTF-8");
            DataStore dataStore = DataStoreFinder.getDataStore(shapeFileParams);
            if (dataStore == null) {
                throw new RuntimeException("couldn't load the damn data store: " + shapeFileParams);
            }
            String typeName = dataStore.getTypeNames()[0];
            FeatureSource<SimpleFeatureType, SimpleFeature> source = dataStore.getFeatureSource(typeName);
            FeatureCollection<SimpleFeatureType, SimpleFeature> collection = source.getFeatures(Filter.INCLUDE);
            return collection;
        }catch (Exception e){
            throw e;
        }
    }

    /**
     * 根据shp 压缩包解析出 JSONObject
     * @param zipFile
     * @return
     * @throws IOException
     */
    public static GeoJson shpToGeoJson(File zipFile) throws IOException {
        File tempDirectory = createTempDirectory();
        FeatureCollection collection = getFeatureCollectionByShpFile(tempDirectory,zipFile);
        JSONObject jsonObject = GisComUtil.featureCollectionToJSONObject(collection);
        cleanupTempFiles(tempDirectory);
        return JSONObject.parseObject(jsonObject.toJSONString(), GeoJson.class);
    }
    /**
     * 根据shp 压缩包解析出 JSONObject
     * @param zipFile
     * @return
     * @throws IOException
     */
    public static GeoJson shpToGeoJson(MultipartFile zipFile) throws IOException {
        // 1. 确定保存目录并创建目录
        File convert = convert(zipFile,null);
        File tempDirectory = createTempDirectory();
        FeatureCollection collection = getFeatureCollectionByShpFile(tempDirectory,convert);
        JSONObject jsonObject = GisComUtil.featureCollectionToJSONObject(collection);
        // 删除文件
        boolean delete = convert.delete();
        cleanupTempFiles(tempDirectory);
        if (!delete){
            log.info("临时文件删除失败:文件路径{}",convert.getAbsolutePath());
        }
        return JSONObject.parseObject(jsonObject.toJSONString(), GeoJson.class);
    }

    /**
     * 临时转化文件
     * @param mf
     * @param directoryPath
     * @return
     * @throws IOException
     */
    public static File convert(MultipartFile mf,String directoryPath) throws IOException {
        // 1. 确定保存目录并创建目录
        if (StringUtils.isBlank(directoryPath)){
            directoryPath =staticUploadPath;
        }else {
            directoryPath = staticUploadPath+File.separator+directoryPath;
        }
        File directory = new File(directoryPath + File.separator);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new IOException("目录创建失败: " + directoryPath);
            }
        }
        // 2. 获取并处理文件名
        String originalFilename = mf.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        String savePath = directory.getPath() + File.separator + originalFilename;
        // 3. 创建目标文件对象
        File savefile = new File(savePath);
        // 4. 写入文件内容
        FileCopyUtils.copy(mf.getBytes(), savefile);
        return savefile;
    }

    /**
     * 将一系列文件 压缩到对应的directoryPath文件夹 并命名为 fileName
     * @param list
     * @param fileName
     * @param directoryPath
     * @return
     * @throws IOException
     */
    public static File zipFiles(List<File> list,String fileName,String directoryPath) throws IOException {
        // 1. 确定保存目录并创建目录
        if (StringUtils.isBlank(directoryPath)) {
            directoryPath = staticUploadPath;
        } else {
            directoryPath = staticUploadPath + File.separator + directoryPath;
        }
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new IOException("目录创建失败: " + directoryPath);
            }
        }

        // 2. 创建ZIP文件（使用时间戳作为文件名，避免重复）
        String zipFileName = fileName + ".zip";
        File zipFile = new File(directory, zipFileName);

        // 3. 写入文件到ZIP
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            for (File file : list) {
                // 跳过目录和不存在的文件
                if (!file.exists() || !file.isFile()) {
                    continue;
                }
                // 创建ZIP条目（使用文件名作为条目名）
                ZipEntry zipEntry = new ZipEntry(file.getName());
                zos.putNextEntry(zipEntry);
                // 写入文件内容
                try (InputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[1024 * 8];
                    int len;
                    while ((len = fis.read(buffer)) != -1) {
                        zos.write(buffer, 0, len);
                    }
                }
                zos.closeEntry(); // 关闭当前条目
            }
        }

        // 4. 返回生成的ZIP文件
        return zipFile;
    }




    /**
     * 将GeoJSON转换为Shapefile
     * @param geoJson    GeoJSON字符串
     * @param shpFile  输出的Shapefile文件
     * @param crs  坐标系
     */
    private static void convertGeoJsonToShp(String geoJson, File shpFile, SpatialReference crs) {
        GeometryJSON gjson = new GeometryJSON();
        try {
            JSONObject json = JSONObject.parseObject(geoJson);
            JSONArray features = (JSONArray) json.get("features");
            if (features.size()==0){
                throw  new JeecgBootException("错误");
            }
            // 获取第一个 feature 的几何类型
            JSONObject feature0 = JSONObject.parseObject(features.get(0).toString());
            String strType = ((JSONObject) feature0.get("geometry")).getString("type");

            Class<?> geoType = null;
            switch (strType) {
                case "Point": geoType = Point.class; break;
                case "MultiPoint": geoType = MultiPoint.class; break;
                case "LineString": geoType = LineString.class; break;
                case "MultiLineString": geoType = MultiLineString.class; break;
                case "Polygon": geoType = Polygon.class; break;
                case "MultiPolygon": geoType = MultiPolygon.class; break;
                default: throw new IllegalArgumentException("Unsupported geometry type: " + strType);
            }

            // 获取所有 properties 字段及其类型
            Map<String, Class<?>> propertiesMap = new HashMap<>();
            for (int i = 0; i < features.size(); i++) {
                JSONObject feature = JSONObject.parseObject(features.get(i).toString());
                JSONObject properties = feature.getJSONObject("properties");
                for (String key : properties.keySet()) {
                    Object value = properties.get(key);
                    if (!propertiesMap.containsKey(key)) {
                        if (value instanceof String) {
                            propertiesMap.put(key, String.class);
                        } else if (value instanceof Number) {
                            // 可以根据需要调整类型
                            propertiesMap.put(key, Double.class);
                        } else {
                            // 其他类型统一处理为字符串
                            propertiesMap.put(key, String.class);
                        }
                    }
                }
            }

            // 创建 shapefile 对象
            Map<String, Serializable> params = new HashMap<>();
            params.put(ShapefileDataStoreFactory.URLP.key, shpFile.toURI().toURL());

            ShapefileDataStore ds = (ShapefileDataStore) new ShapefileDataStoreFactory().createNewDataStore(params);

            // 定义图形信息和属性信息
            SimpleFeatureTypeBuilder tb = new SimpleFeatureTypeBuilder();
            tb.setCRS(CRS.decode("EPSG:"+crs.getCode()));
            tb.setName("shapefile");
            tb.add("the_geom", geoType);
            // 添加 properties 字段
            for (Map.Entry<String, Class<?>> entry : propertiesMap.entrySet()) {
                tb.add(entry.getKey(), entry.getValue());
            }

            SimpleFeatureType featureType = tb.buildFeatureType();
            ds.createSchema(featureType);

            // 设置编码
            ds.setCharset(StandardCharsets.UTF_8);

            // 设置 Writer
            FeatureWriter<SimpleFeatureType, SimpleFeature> writer = ds.getFeatureWriter(ds.getTypeNames()[0], Transaction.AUTO_COMMIT);

            for (int i = 0; i < features.size(); i++) {
                JSONObject feature = JSONObject.parseObject(features.get(i).toString());
                JSONObject geometry = feature.getJSONObject("geometry");
                JSONObject properties = feature.getJSONObject("properties");
                Geometry geom = gjson.read(geometry.toString());
                SimpleFeature featureToAdd = writer.next();
                featureToAdd.setAttribute("the_geom", geom);
                // 设置 properties 属性
                for (String key : propertiesMap.keySet()) {
                    Object value = properties.get(key);
                    if (value == null) {
                        value = "";
                    }
                    featureToAdd.setAttribute(key, value);
                }
                writer.write();
            }
            writer.close();
            ds.dispose();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 创建包含Shapefile所有相关文件的ZIP文件
     * @param directory 源文件目录
     * @param baseName 文件基础名称
     * @return ZIP文件
     * @throws IOException IO异常
     */
    private static File createShapefileZip(File directory, String baseName) throws IOException {
        File zipFile = new File(directory, baseName + ".zip");

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            // Shapefile相关文件扩展名
            String[] extensions = {".shp", ".shx", ".dbf", ".prj", ".fix", ".qix", ".cpg"};

            // 添加所有存在的相关文件到ZIP
            for (String ext : extensions) {
                File file = new File(directory, baseName + ext);
                if (file.exists()) {
                    addToZip(file, zos);
                }
            }
        }

        return zipFile;
    }

    /**
     * 将单个文件添加到ZIP输出流
     * @param file 要添加的文件
     * @param zos ZIP输出流
     * @throws IOException IO异常
     */
    private static void addToZip(File file, ZipOutputStream zos) throws IOException {
        byte[] buffer = new byte[1024];

        try (FileInputStream fis = new FileInputStream(file)) {
            zos.putNextEntry(new ZipEntry(file.getName()));

            int length;
            while ((length = fis.read(buffer)) > 0) {
                zos.write(buffer, 0, length);
            }

            zos.closeEntry();
        }
    }

    /**
     * 清理临时文件和目录
     * @param directory 临时目录
     */
    private static void cleanupTempFiles(File directory) {
        if (directory != null && directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
            directory.delete();
        }
    }


    /**
     * 创建临时目录
     * @return 临时目录File对象
     * @throws IOException IO异常
     */
    private static File createTempDirectory() throws IOException {
        // 检查 staticUploadPath 是否为空或 null
        if (staticUploadPath == null || staticUploadPath.isEmpty()) {
            throw new IllegalArgumentException("staticUploadPath must be specified.");
        }
        // 指定创建临时目录的目录路径
        Path dir = Paths.get(staticUploadPath);
        // 检查指定目录是否存在且为目录
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            throw new IOException("The specified directory does not exist or is not a directory: " + dir);
        }
        // 创建临时目录，并设置在 JVM 关闭时删除
        Path tempDirPath = Files.createTempDirectory(dir, "shpTemp"+System.currentTimeMillis());
        // 将 Path 转换为 File 对象
        File tempDir = tempDirPath.toFile();
        // 设置目录在 JVM 关闭时删除（确保兼容旧版本 Java）
        tempDir.deleteOnExit();
        return tempDir;
    }




    /**
     * 将ZIP文件写入HTTP响应流
     * @param zipFile ZIP文件
     * @param response HTTP响应对象
     * @throws IOException IO异常
     */
    private static void writeToResponse(HttpServletResponse response,File zipFile) throws IOException {
        try (InputStream is = new FileInputStream(zipFile);
             OutputStream os = response.getOutputStream()) {

            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
            os.flush();
        }
    }


}
