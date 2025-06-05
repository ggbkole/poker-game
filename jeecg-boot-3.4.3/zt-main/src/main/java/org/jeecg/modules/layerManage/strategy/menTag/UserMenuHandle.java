package org.jeecg.modules.layerManage.strategy.menTag;

import cn.hutool.core.bean.BeanUtil;
import org.jeecg.modules.layerManage.vo.UserVo;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.entity.SysTag;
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
 * 用户菜单 构建出树形数据
 * 参数传递 ?templateCode=menu_sys_role&type= 0&typeCode=menu_sys_role@User（树）或1（列表）  请求体空对象  {}
 */
@Component("menu_sys_role@User")
public class UserMenuHandle extends AbstractMenuTagHandle{
    @Autowired
    ISysUserService sysUserService;

    @Autowired
    private ISysTagService sysTagService;

    @Autowired
    private CommonUtil commonUtil;

    @Override
    public List<SysTag> getTargetList(String id, String templateCode, Map<String, String> params) {
        List<SysTag> roleList = Optional.ofNullable(sysUserService.list())
                .orElse(new ArrayList<>()).stream()
                .map(item -> {
                    UserVo userVo = new UserVo();
                    BeanUtil.copyProperties(item,userVo);
                    // 上级 就是他的菜单id
                    userVo.setPid(item.getMenuId());
                    return userVo;
                }) .collect(Collectors.toList());
        return roleList;
    }

    @Override
    public Boolean isDiyQuerySysTag() {
        return false;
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
