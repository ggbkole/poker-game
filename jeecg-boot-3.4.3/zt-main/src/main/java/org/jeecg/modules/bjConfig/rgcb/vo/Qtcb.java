package org.jeecg.modules.bjConfig.rgcb.vo;

import lombok.Data;

/**
 * @Autowired
 * private Qtcb qtcb;
 * 其他成本配置项
 * @author 13603
 */
@Data
public class Qtcb {
    /**
     * 税率%
     */
    private double sl;
    /**
     * 包装费（元）
     */
    private double bzf;

    /**
     * 运输费（元）
     */
    private double ysf ;
}
