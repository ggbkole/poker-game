package org.jeecg.modules.GisSystem.util;


import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.jeecg.modules.GisSystem.enums.SpatialReference;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;

import java.math.BigDecimal;
import java.util.List;

/**
 * 坐标转化工具类
 * @author 13603
 */
public class CrsTransformUtil {



    /**
     * 坐标转化 根据GeoJson 格式的JSONObject 转化坐标
     * @param geoJson 目标数据
     * @param source  源坐标系
     * @param target  目标坐标系
     * @return
     */
    public static GeoJson transformGeoJson(GeoJson geoJson, SpatialReference source, SpatialReference target) {
        try {
            // 获取源坐标系和目标坐标系
            CoordinateReferenceSystem sourceCrs = getCrs(source);
            CoordinateReferenceSystem targetCrs = getCrs(target);

            // 创建坐标转换器
            MathTransform transform = CRS.findMathTransform(sourceCrs, targetCrs);

            // 遍历所有 Feature
            for (GeoJson.Feature feature : geoJson.getFeatures()) {
                // 获取几何图形
                GeoJson.Geometry geometry = feature.getGeometry();

                // 根据几何图形类型处理坐标
                switch (geometry.getType()) {
                    case "Point":
                        transformPoint(geometry, transform);
                        break;
                    case "LineString":
                        transformLineString(geometry, transform);
                        break;
                    case "Polygon":
                        transformPolygon(geometry, transform);
                        break;
                    case "MultiPoint":
                        transformMultiPoint(geometry, transform);
                        break;
                    case "MultiLineString":
                        transformMultiLineString(geometry, transform);
                        break;
                    case "MultiPolygon":
                        transformMultiPolygon(geometry, transform);
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported geometry type: " + geometry.getType());
                }
            }

            return geoJson;
        } catch (Exception e) {
            e.printStackTrace();
            throw new JeecgBootException("坐标转换失败");
        }
    }

    /**
     * 转化一个点位的坐标
     * @param source
     * @param target
     * @return
     */
    public static Point transform(Double x,Double y,Double z,SpatialReference source, SpatialReference target){
        try {
            CoordinateReferenceSystem sourceCrs = getCrs(source);
            CoordinateReferenceSystem targetCrs = getCrs(target);
            // 创建坐标转换器
            MathTransform transform = CRS.findMathTransform(sourceCrs, targetCrs);
            // 创建几何工厂
            GeometryFactory geometryFactory = new GeometryFactory();
            // 定义源坐标（WGS84 经纬度）
            Coordinate sourceCoordinate = new Coordinate(x, y,z);
            Point sourcePoint = geometryFactory.createPoint(sourceCoordinate);
            // 转换坐标
            return  (Point) JTS.transform(sourcePoint, transform);
        } catch (Exception e) {
            e.printStackTrace();
        }
        throw  new JeecgBootException("转化错误");
    }


    /**
     * 转换单个点坐标
     * @param x X 坐标
     * @param y Y 坐标
     * @param z Z 坐标（可选）
     * @param transform 坐标转换器
     * @return 转换后的点
     */
    private static Point transform(double x, double y, double z, MathTransform transform) throws Exception {
        GeometryFactory geometryFactory = new GeometryFactory();
        Coordinate sourceCoordinate = new Coordinate(x, y, z);
        Point sourcePoint = geometryFactory.createPoint(sourceCoordinate);
        return (Point) JTS.transform(sourcePoint, transform);
    }





    /**
     * 转换点坐标
     * @param geometry 几何图形
     * @param transform 坐标转换器
     */
    private static void transformPoint(GeoJson.Geometry geometry, MathTransform transform) throws Exception {
        List<Double> coordinates = (List<Double>)geometry.getCoordinates();
        double x = convertToDouble(coordinates.get(0));
        double y = convertToDouble(coordinates.get(1));
        double z = coordinates.size() > 2 ? convertToDouble(coordinates.get(2)) : Double.NaN;


        Point point = transform(x, y, z, transform);
        coordinates.set(0, point.getX());
        coordinates.set(1, point.getY());
        if (coordinates.size() > 2) {
            coordinates.set(2, point.getCoordinate().z);
        }
    }

    /**
     * 转换线坐标
     * @param geometry 几何图形
     * @param transform 坐标转换器
     */
    private static void transformLineString(GeoJson.Geometry geometry, MathTransform transform) throws Exception {
        List<?> coordinatesList = geometry.getCoordinates();
        for (Object coordinates : coordinatesList) {
            List<Double> pointCoordinates = (List<Double>) coordinates;
            // 动态转换坐标
            double x = convertToDouble(pointCoordinates.get(0));
            double y = convertToDouble(pointCoordinates.get(1));
            double z = pointCoordinates.size() > 2 ? convertToDouble(pointCoordinates.get(2)) : Double.NaN;

            Point point = transform(x, y, z, transform);
            pointCoordinates.set(0, point.getX());
            pointCoordinates.set(1, point.getY());
            if (pointCoordinates.size() > 2) {
                pointCoordinates.set(2, point.getCoordinate().z);
            }
        }
    }

    /**
     * 转换多边形坐标
     * @param geometry 几何图形
     * @param transform 坐标转换器
     */
    private static void transformPolygon(GeoJson.Geometry geometry, MathTransform transform) throws Exception {
        List<?> rings = geometry.getCoordinates();
        for (Object ring : rings) {
            List<?> coordinatesList = (List<?>) ring;
            for (Object coordinates : coordinatesList) {
                List<Double> pointCoordinates = (List<Double>) coordinates;
                // 动态转换坐标
                double x = convertToDouble(pointCoordinates.get(0));
                double y = convertToDouble(pointCoordinates.get(1));
                double z = pointCoordinates.size() > 2 ? convertToDouble(pointCoordinates.get(2)) : Double.NaN;

                Point point = transform(x, y, z, transform);
                pointCoordinates.set(0, point.getX());
                pointCoordinates.set(1, point.getY());
                if (pointCoordinates.size() > 2) {
                    pointCoordinates.set(2, point.getCoordinate().z);
                }
            }
        }
    }

    /**
     * 转换多点坐标
     * @param geometry 几何图形
     * @param transform 坐标转换器
     */
    private static void transformMultiPoint(GeoJson.Geometry geometry, MathTransform transform) throws Exception {
        List<?> coordinatesList = geometry.getCoordinates();
        for (Object coordinates : coordinatesList) {
            List<Double> pointCoordinates = (List<Double>) coordinates;
            // 动态转换坐标
            double x = convertToDouble(pointCoordinates.get(0));
            double y = convertToDouble(pointCoordinates.get(1));
            double z = pointCoordinates.size() > 2 ? convertToDouble(pointCoordinates.get(2)) : Double.NaN;

            Point point = transform(x, y, z, transform);
            pointCoordinates.set(0, point.getX());
            pointCoordinates.set(1, point.getY());
            if (pointCoordinates.size() > 2) {
                pointCoordinates.set(2, point.getCoordinate().z);
            }
        }
    }

    /**
     * 转换多线坐标
     * @param geometry 几何图形
     * @param transform 坐标转换器
     */
    private static void transformMultiLineString(GeoJson.Geometry geometry, MathTransform transform) throws Exception {
        List<?> lines = geometry.getCoordinates();
        for (Object line : lines) {
            List<?> coordinatesList = (List<?>) line;
            for (Object coordinates : coordinatesList) {
                List<Double> pointCoordinates = (List<Double>) coordinates;
                // 动态转换坐标
                double x = convertToDouble(pointCoordinates.get(0));
                double y = convertToDouble(pointCoordinates.get(1));
                double z = pointCoordinates.size() > 2 ? convertToDouble(pointCoordinates.get(2)) : Double.NaN;

                Point point = transform(x, y, z, transform);
                pointCoordinates.set(0, point.getX());
                pointCoordinates.set(1, point.getY());
                if (pointCoordinates.size() > 2) {
                    pointCoordinates.set(2, point.getCoordinate().z);
                }
            }
        }
    }

    /**
     * 转换多多边形坐标
     * @param geometry 几何图形
     * @param transform 坐标转换器
     */
    private static void transformMultiPolygon(GeoJson.Geometry geometry, MathTransform transform) throws Exception {
        List<?> polygons = geometry.getCoordinates();
        for (Object polygon : polygons) {
            List<?> rings = (List<?>) polygon;
            for (Object ring : rings) {
                List<?> coordinatesList = (List<?>) ring;
                for (Object coordinates : coordinatesList) {
                    List<Double> pointCoordinates = (List<Double>) coordinates;

                    // 动态转换坐标
                    double x = convertToDouble(pointCoordinates.get(0));
                    double y = convertToDouble(pointCoordinates.get(1));
                    double z = pointCoordinates.size() > 2 ? convertToDouble(pointCoordinates.get(2)) : Double.NaN;

                    Point point = transform(x, y, z, transform);
                    pointCoordinates.set(0, point.getX());
                    pointCoordinates.set(1, point.getY());
                    if (pointCoordinates.size() > 2) {
                        pointCoordinates.set(2, point.getCoordinate().z);
                    }
                }
            }
        }
    }







    /**
     * 获取坐标系
     * @param sr
     * @return
     * @throws FactoryException
     */
    private static CoordinateReferenceSystem getCrs(SpatialReference sr) throws FactoryException {
        if (SpatialReference.CGCS2000_3_Degree_GK_Zone_38.equals(sr)){
            String wkt =
                    "PROJCS[\"CGCS2000 / 3-degree Gauss-Kruger zone 38\",\n" +
                            "  GEOGCS[\"China Geodetic Coordinate System 2000\",\n" +
                            "    DATUM[\"China 2000\",\n" +
                            "      SPHEROID[\"CGCS2000\", 6378137.0, 298.257222101, AUTHORITY[\"EPSG\",\"1024\"]],\n" +
                            "      TOWGS84[0,0,0,0,0,0,0], AUTHORITY[\"EPSG\",\"1043\"]],\n" +
                            "    PRIMEM[\"Greenwich\", 0.0, AUTHORITY[\"EPSG\",\"8901\"]],\n" +
                            "    UNIT[\"degree\", 0.017453292519943295],\n" +
                            "    AXIS[\"Geodetic latitude\", NORTH],\n" +
                            "    AXIS[\"Geodetic longitude\", EAST],\n" +
                            "    AUTHORITY[\"EPSG\",\"1043\"]],\n" +
                            "  PROJECTION[\"Transverse_Mercator\"],\n" +
                            "  PARAMETER[\"latitude_of_origin\", 0.0],\n" +
                            "  PARAMETER[\"central_meridian\", 114.0],\n" + // 第38带的中央经线为114度
                            "  PARAMETER[\"scale_factor\", 1.0],\n" +
                            "  PARAMETER[\"false_easting\", 38500000.0],\n" + // 第38带的东伪偏移为38500000米
                            "  PARAMETER[\"false_northing\", 0.0],\n" +
                            "  UNIT[\"m\", 1.0],\n" +
                            "  AXIS[\"Easting\", EAST],\n" +
                            "  AXIS[\"Northing\", NORTH],\n" +
                            "  AUTHORITY[\"EPSG\",\"4526\"]]"; // EPSG:4526 是 CGCS2000 3度分带第38带

            return CRS.parseWKT(wkt);
        }
        return CRS.decode("EPSG:"+sr.getCode(),true);
    }


    /**
     * 动态识别类型并转换为 double
     * @param value 坐标值（可能是 Double、BigDecimal 或其他类型）
     * @return 转换后的 double 值
     */
    private static double convertToDouble(Object value) {
        if (value instanceof BigDecimal) {
            // 如果是 BigDecimal，调用 doubleValue()
            return ((BigDecimal) value).doubleValue();
        } else if (value instanceof Double) {
            // 如果是 Double，直接强制类型转换
            return (Double) value;
        } else if (value instanceof Integer) {
            // 如果是 Integer，转换为 double
            return ((Integer) value).doubleValue();
        } else if (value instanceof String) {
            // 如果是字符串，尝试解析为 double
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无法将字符串转换为 double: " + value);
            }
        } else {
            throw new IllegalArgumentException("不支持的类型: " + value.getClass());
        }
    }


}
