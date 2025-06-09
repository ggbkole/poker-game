package org.jeecg.modules.bjConfig.rgcb.vo;

import lombok.Data;

/**
 * 毛坯余量
 * @author 13603
 */
@Data
public class Mpyl {

    /**
     * 方料余料
     */
    private Flyl flyl;
    /**
     * 棒料余料
     */
    private Blyl blyl;

    @Data
    public static class Flyl{
        // 长
        private Integer length;
        // 宽
        private Integer width;
        // 高
        private Integer height;
    }

    @Data
    public static class Blyl{
        // 直径
        private Integer zj;
        // 长度
        private Integer cd;
    }
}
