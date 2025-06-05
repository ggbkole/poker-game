package org.jeecg.modules.ztSystem.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.constant.ZtCacheConstant;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.config.Bean.SysTreeTagRoleConfig;
import org.jeecg.modules.ztSystem.entity.ZtDataRule;
import org.jeecg.modules.ztSystem.mapper.ZtDataRuleMapper;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.IZtDataRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 数据规则表
 * @Author: jeecg-boot
 * @Date:   2024-01-24
 * @Version: V1.0
 */
@Service
public class ZtDataRuleServiceImpl extends ServiceImpl<ZtDataRuleMapper, ZtDataRule> implements IZtDataRuleService {

    @Autowired
    private ICommonLinkHandelService<SysTreeTagRoleConfig,ZtDataRule, SysRole> dataRuleRoleService;


    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * TODO xue设置缓存添加
     * 根据角色id  和全路径类名方法 找到一条数据规则
     * @param classMethod
     * @return
     */
    @Override
    @Cacheable(value = ZtCacheConstant.DATA_RULE_CACHE,key = "#classMethod+'_'+#roleIds")
    public ZtDataRule getOneByClassMethod(String classMethod,String roleIds) {
        QueryWrapper<ZtDataRule> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtDataRule::getClassMethod,classMethod);
        List<ZtDataRule> ztDataRules = dataRuleRoleService.queryVTargetListById(ZtDataRule.class, item -> item.setRoleId(roleIds), queryWrapper);
        if (ztDataRules!=null && ztDataRules.size()>0){
            return ztDataRules.get(0);
        }
        return null;
    }

    /**
     * 根据用户名 和全路径类名方法 找到一条数据规则
     * @param classMethod
     * @param userName
     * @return
     */
    @Override
    public ZtDataRule getOneByUserName(String classMethod, String userName) {
        List<String> roleIds = sysUserService.getRoleId(userName);
        if (roleIds==null || roleIds.size()==0){
            return null;
        }
        String ids = String.join(",", roleIds);
        return this.getOneByClassMethod(classMethod,ids);
    }

    /**
     * 获取当前用户的 一条数据规则
     * @param classMethod
     * @return
     */
    @Override
    public ZtDataRule getOneByCurrentUser(String classMethod) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null){
            return null;
        }
        return this.getOneByUserName(classMethod,sysUser.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addOrUpdateLink(String roleId, String oldRuleId, String newRuleId) {
        if (StringUtils.isNotBlank(oldRuleId) && StringUtils.isNotBlank(newRuleId)){
            // 删除旧id
            Boolean delete = dataRuleRoleService.delete(item -> {
                item.setRoleId(roleId);
                item.setDataRuleId(oldRuleId);
            });
        }
        SysTreeTagRoleConfig addTagRole = new SysTreeTagRoleConfig();
        addTagRole.setDataRuleId(newRuleId);
        addTagRole.setRoleId(roleId);
        Boolean aBoolean = dataRuleRoleService.saveOrUpdateObj(addTagRole);
        // 清除缓存数据
        Set keys = redisTemplate.keys(ZtCacheConstant.DATA_RULE_CACHE + "*");
        redisTemplate.delete(keys);
        return aBoolean;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteLink(String roleId, String dataRuleId) {
        Boolean aBoolean = dataRuleRoleService.delete(item -> {
            item.setDataRuleId(dataRuleId);
            item.setRoleId(roleId);
        });
        // 清除缓存数据
        Set keys = redisTemplate.keys(ZtCacheConstant.DATA_RULE_CACHE + "*");
        redisTemplate.delete(keys);
        return aBoolean;
    }

    @Override
    public List<ZtDataRule> queryRuleListByRoleId(String roleId, String menuId) {
        List<String> ruleIdList = dataRuleRoleService.queryTargetIdsById(item -> item.setRoleId(roleId));
        QueryWrapper<ZtDataRule> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtDataRule::getMenuId,menuId);
        List<ZtDataRule> list= this.list(queryWrapper);
        list.forEach(rule -> {
            if (ruleIdList.contains(rule.getId())) {
                rule.setHas(true);
            }
        });
        return list;
    }
}
