package org.jeecg.modules.ztSystem.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * @author 13603
 */
@Component
@Slf4j
public class CommonUtil {
    @Autowired
    private ISysUserService sysUserService;

    private List<String> Roles = Arrays.asList("admin", "kfadmin");

    /**
     * 判断用户是否包含角色roleCodeList 当中的一个 是返回true
     * @param roleCodeList
     * @return
     */
    public boolean checkUserContainsOneRoles(String userName,List<String> roleCodeList) {
        Set<String> set = sysUserService.getUserRolesSet(userName);
        for (String item : roleCodeList) {
            if (set.contains(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前登录用户是否 包含固定的管理员角色
     * @return
     */
    public Boolean checkLoginUserContainsOneAdminRoles(){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
       return this.checkUserContainsOneRoles(sysUser.getUsername(),this.Roles);
    }


}
