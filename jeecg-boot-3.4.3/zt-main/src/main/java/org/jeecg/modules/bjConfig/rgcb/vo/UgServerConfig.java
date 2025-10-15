package org.jeecg.modules.bjConfig.rgcb.vo;

import lombok.Data;

import java.util.List;

/**
 *
 * {"name":"ug服务","ugList":[{"url":"http://127.0.0.1:8000/api/getStpData","open":true},{"url":"http://127.0.0.1:8001/api/getStpData","open":true}]}
 * ug的服务接口控制类
 */
@Data
public class UgServerConfig {
    /**
     * 名称
     */
    private String name;
    /***
     * ug服务列表
     */
    private List<UgServer> ugList;

    /***
     * ai服务列表
     */
    private List<AiServer> aiList;


    @Data
    public static class UgServer{
        private String url;
        private Boolean open;
    }

    @Data
    public static class AiServer{
        private String url;
        private String model;
        private Boolean open;
    }
}
