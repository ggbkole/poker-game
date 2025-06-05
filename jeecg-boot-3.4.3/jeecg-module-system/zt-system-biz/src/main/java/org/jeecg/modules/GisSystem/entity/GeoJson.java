package org.jeecg.modules.GisSystem.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
@Data
public class GeoJson {
    @Data
    public static class Feature{
        private String id;
        private String type;
        private Geometry geometry;
        private Map<String,Object> properties;
    }
    @Data
    public static class Geometry{
        private String type;
        private List<?> coordinates;
    }

   private String type;
   private List<Feature> features;
}
