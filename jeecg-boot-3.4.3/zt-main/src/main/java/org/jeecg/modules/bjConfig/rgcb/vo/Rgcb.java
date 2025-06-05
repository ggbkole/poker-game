package org.jeecg.modules.bjConfig.rgcb.vo;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;


//@Autowired
//private Rgcb rgcb;

/**
 * 人工成本
 * @author 13603
 */
@Data
public class Rgcb {
    // 设计费配置
    private  Sjf sjf;
    // 编程费配置
    private  Bcf bcf;
    // 调机费
    private  Tjf tjf;

    /**
     * 设计费
     */
    @Data
    public static class Sjf {
        /**
         * 设计费（元/小时）
         */
        private  double sjf;
        /**
         * 系数（相对加工时长的比例系数））
         */
        private  double sjxs;
   }

    /**
     * 编程费
     */
    @Data
    public static class Bcf {
        /**
         * 人工编程费（元/小时）
         */
        private double bcf;
        /**
         * 系数（相对加工时长的比例系数））
         */
        private double bcxs;
    }

    /**
     * 调机费
     */
    @Data
    public static class Tjf {
        /**
         * 调机价格（元/小时）
         */
        private double tjjg;
        /**
         * 调机时间（分钟）
         */
        private double tjsj;
    }
}
