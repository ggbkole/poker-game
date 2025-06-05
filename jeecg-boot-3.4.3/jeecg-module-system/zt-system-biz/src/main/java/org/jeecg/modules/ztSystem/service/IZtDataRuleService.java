package org.jeecg.modules.ztSystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ztSystem.entity.ZtDataRule;

import java.util.List;

/**
 * @Description: 数据规则表
 * @Author: jeecg-boot
 * @Date:   2024-01-24
 * @Version: V1.0
 */
public interface IZtDataRuleService extends IService<ZtDataRule> {


    /**
     * 根据角色id  和全路径类名方法 找到一条数据规则
     * @param classMethod
     * @param roleIds
     * @return
     */
    public ZtDataRule getOneByClassMethod(String classMethod,String roleIds);

    /**
     * 根据用户名 和全路径类名方法 找到一条数据规则
     * @param classMethod
     * @param userName
     * @return
     */
    public ZtDataRule getOneByUserName(String classMethod,String userName);


    /**
     *  根据当前用户 找到一条数据规则
     * @return
     */
    public ZtDataRule getOneByCurrentUser(String classMethod);

    /**
     * 更新关联表
     * @param roleId
     * @param oldRuleId
     * @param newRuleId
     * @return
     */
    Boolean addOrUpdateLink(String roleId, String oldRuleId, String newRuleId);

    /**
     * 删除关联表
     * @param roleId
     * @param dataRuleId
     * @return
     */
    Boolean deleteLink(String roleId, String dataRuleId);

    /**
     * 根据角色和菜单id 查询规则列表 并has 记录是否被该角色持有
     * @param roleId
     * @param menuId
     * @return
     */
    List<ZtDataRule> queryRuleListByRoleId(String roleId, String menuId);
}
