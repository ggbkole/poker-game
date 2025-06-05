package org.jeecg.modules.config;

import org.jeecg.modules.enums.ComLinkEnum;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.ISysCommonLinkService;
import org.jeecg.modules.ztSystem.service.impl.CommonLinkHandel;
import org.jeecg.modules.ztSystem.util.VariableRecordUtil;
import org.jeecg.modules.ztSystem.vo.FieldConfigVo;
import org.jeecg.modules.ztSystem.vo.VariableObjVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author 13603
 * 变量配置类
 */
@Configuration
public class VariableConfig {
    @Autowired
    VariableRecordUtil variableRecordUtil;

    @Autowired
    private ISysCommonLinkService sysCommonLinkService;

    /**
     * 这个是demo 这个 mapSystem 加入容器中并没有什么意义；
     * @return
     */
    @Bean
    public FieldConfigVo mapSystem(){
        return variableRecordUtil.addVariableObj("mapSystem", FieldConfigVo.class);
    }

    @Bean
    public ICommonLinkHandelService<LayerRoleVo,ZtLayer,SysRole> getLayerRole(){ return  sysCommonLinkService.getCommonLinkHandel(LayerRoleVo.class, ZtLayer.class, SysRole.class); }
}
