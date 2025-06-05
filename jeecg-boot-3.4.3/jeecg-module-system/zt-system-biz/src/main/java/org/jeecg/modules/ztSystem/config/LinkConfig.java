package org.jeecg.modules.ztSystem.config;

import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.ztSystem.config.Bean.SysTreeTagRoleConfig;
import org.jeecg.modules.ztSystem.config.Bean.ZtDataRuleConfig;
import org.jeecg.modules.ztSystem.entity.ZtDataRule;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.ISysCommonLinkService;
import org.jeecg.modules.ztSystem.util.VariableRecordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 关联表配置类；
 * @author 13603
 */
@Configuration
public class LinkConfig {
    @Autowired
    private ISysCommonLinkService sysCommonLinkService;

    @Autowired
    VariableRecordUtil variableRecordUtil;

    /**
     * 数据规则 角色id 配置关联类
     * @return
     */
    @Bean
    public ICommonLinkHandelService<SysTreeTagRoleConfig,ZtDataRule, SysRole> dataRuleRole(){ return  sysCommonLinkService.getCommonLinkHandel(SysTreeTagRoleConfig.class, ZtDataRule.class, SysRole.class); }


    /**
     * 数据规则总开关
     * @return
     */
    @Bean
    public ZtDataRuleConfig ztDataRuleCode(){
        return variableRecordUtil.addVariableObj("ztDataRuleCode", ZtDataRuleConfig.class);
    }

}
