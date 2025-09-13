package org.jeecg.modules.bjConfig;

import org.jeecg.modules.bjConfig.rgcb.vo.*;
import org.jeecg.modules.ztSystem.util.VariableRecordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author 13603
 */
@Configuration
public class VariableServerConfig {

    @Autowired
    VariableRecordUtil variableRecordUtil;

    /**
     * 人工成本 配置项
     * @return
     */
    @Bean
    public Rgcb rgcbSystem(){
        return variableRecordUtil.addVariableObj("rgcb", Rgcb.class);
    }

    /**
     * 其他成本配置项
     * @return
     */
    @Bean
    public Qtcb qtcbSystem(){
        return variableRecordUtil.addVariableObj("qtcb", Qtcb.class);
    }

    /**
     * 表面处理配置项
     * @return
     */
    @Bean
    public Bmcl bmclSystem(){
        return variableRecordUtil.addVariableObj("bmcl", Bmcl.class);
    }


    /**
     * 毛坯余料
     * @return
     */
    @Bean
    public Mpyl mpylSystem(){
        return variableRecordUtil.addVariableObj("mpyl", Mpyl.class);
    }

    /**
     * ug服务列表配置
     * @return
     */
    @Bean
    public UgServerConfig ugServerSystem(){
        return variableRecordUtil.addVariableObj("ugurl", UgServerConfig.class);
    }
}
