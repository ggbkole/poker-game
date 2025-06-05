package org.jeecg.modules.layerManage.strategy.menTag;

import cn.hutool.core.bean.BeanUtil;
import org.jeecg.modules.layerManage.vo.SysRoleCheckVo;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.service.ISysRoleTreeService;
import org.jeecg.modules.ztSystem.service.ISysTagService;
import org.jeecg.modules.ztSystem.strategy.AbstractMenuTagHandle;
import org.jeecg.modules.ztSystem.strategy.MenuTagStrategy;
import org.jeecg.modules.ztSystem.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author 13603
 * ?templateCode=menu_sys_role&typeCode=menu_sys_role@Check&type=0（树）或1（列表)
 * 请求体{treeId:"",configCode:""}    请求体内的是配置类独有需要的参数
 * 说明treeId 是配置树id ,configCode 配置树模板code
 *
 * 配置树右击的查看角色授权列表的接口
 */
@Component("menu_sys_role@Check")
public class RoleCheckMenuHandle extends AbstractMenuTagHandle {

    @Autowired
    private ISysRoleTreeService sysRoleTreeService;

    @Autowired
    private ISysTagService sysTagService;

    @Autowired
    private CommonUtil commonUtil;

    @Override
    public List<SysTag> getTargetList(String id, String templateCode, Map<String,String> params) {
        // 这里的id 是配置树的id 并非分类树id
        String treeId = params.get("treeId");
        String configCode = params.get("configCode");
        List<SysTag> roleList = Optional.ofNullable(sysRoleTreeService.queryRoleListByTagId(treeId, configCode))
                .orElse(new ArrayList<>()).stream()
                .map(item -> {
                    SysRoleCheckVo sysRoleCheckVo = new SysRoleCheckVo();
                    BeanUtil.copyProperties(item,sysRoleCheckVo);
                    // 上级 就是他的菜单id
                    sysRoleCheckVo.setPid(item.getMenuId());
                    return sysRoleCheckVo;
                }) .collect(Collectors.toList());
        return roleList;

    }

    @Override
    public Boolean isDiyQuerySysTag() {
        return true;
    }

    @Override
    public List<SysTag> getSysTagList(String id, String templateCode, Map<String, String> params) {
        List<SysTag> sysTagList =null;
        // 当前用户是否是管理员角色
        Boolean bool = commonUtil.checkLoginUserContainsOneAdminRoles();
        // 获取sysTagList 并设置setChildren起关联的图层数据
        if (bool){
            sysTagList = sysTagService.queryListByCode(templateCode);
        }else {
            sysTagList = sysTagService.queryListByUserAndCode(templateCode);
        }
        return sysTagList;
    }
}
