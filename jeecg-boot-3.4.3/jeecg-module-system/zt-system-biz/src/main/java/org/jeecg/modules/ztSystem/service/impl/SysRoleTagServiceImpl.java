package org.jeecg.modules.ztSystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.ComboModel;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.entity.SysRoleTag;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.mapper.SysRoleTagMapper;
import org.jeecg.modules.ztSystem.service.ISysRoleTagService;
import org.jeecg.modules.ztSystem.service.ISysTagService;
import org.jeecg.modules.ztSystem.vo.SysRoleTagVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 角色分类菜单关联表
 * @Author: jeecg-boot
 * @Date:   2023-08-15
 * @Version: V1.0
 */
@Service
public class SysRoleTagServiceImpl extends ServiceImpl<SysRoleTagMapper, SysRoleTag> implements ISysRoleTagService {
    @Autowired
    ISysBaseAPI sysBaseApi;

    @Autowired
    private ISysUserService sysUserService;


    @Lazy
    @Autowired
    private ISysTagService sysTagService;

    @Autowired
    SysRoleTagMapper sysRoleTagMapper;

    @Override
    public List<ComboModel> queryRoleListByTagId(String tagId, String code) {
        List<String> roleIdListByTreeId = this.getRoleIdListByTagId(tagId, code);
        String[] roleArr = roleIdListByTreeId.toArray(new String[0]);
        List<ComboModel> comboModels = sysBaseApi.queryAllRole(roleArr);
        return comboModels;
    }

    @Override
    public List<String> getRoleIdListByTagId(String tagId, String code) {
        List<String> roleIdListByTagId = sysRoleTagMapper.getRoleIdListByTagId(tagId, code);
        return Optional.ofNullable(roleIdListByTagId).orElse(new ArrayList<>());
    }

    @Override
    public List<SysTag> listByUsernameAndCode(String username, String code) {
        List<String> roleIds = sysUserService.getRoleId(username);
        Map<String,List<SysTag>> map = new HashMap<>();
        for (String roleId : roleIds) {
            List<SysTag> sysRoleTags = Optional.ofNullable(sysRoleTagMapper.listByRoIdAndCode(roleId, code)).orElse(new ArrayList<>()) ;
            sysRoleTags = sysRoleTags.stream().filter(item-> item!=null).collect(Collectors.toList());
            map.put(roleId,sysRoleTags);
        }
        // 获取所有 SysRoleTag 对象，并根据 id 去重
        List<SysTag> distinctTags = map.values().stream()
                .flatMap(List::stream)
                .distinct().sorted(Comparator.comparing(SysTag::getSort))
                .collect(Collectors.toList());
        return distinctTags;
    }

    /**
     * 根据角色id 和code 查询List<SysRoleTag>
     * @param roleId
     * @param code
     * @return
     */
    @Override
    public List<SysRoleTag> listByRoIdAndCode(String roleId, String code) {
        QueryWrapper<SysRoleTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysRoleTag::getRoleId,roleId).eq(SysRoleTag::getCode,code);
        List<SysRoleTag> list = sysRoleTagMapper.selectList(queryWrapper);
        if (list ==null) {
            list = new ArrayList<>();
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRoleTree(SysRoleTagVo sysRoleTagVo) {
        // 删除该角色对应code下的旧数据
        QueryWrapper<SysRoleTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysRoleTag::getRoleId,sysRoleTagVo.getRoleId()).eq(SysRoleTag::getCode,sysRoleTagVo.getCode());
        sysRoleTagMapper.delete(queryWrapper);

        // 更新数据
        List<SysRoleTag> addRoleTreeList = new ArrayList<>();
        List<SysRoleTagVo.TableTagId> tableTagIds = sysRoleTagVo.getTableTagIds();
        for (SysRoleTagVo.TableTagId item : tableTagIds) {
            for (SysRoleTag tagId : item.getTagIdList()) {
                SysRoleTag sysRoleTag = new SysRoleTag();
                sysRoleTag.setTagId(tagId.getId());
                sysRoleTag.setCode(sysRoleTagVo.getCode());
                sysRoleTag.setRoleId(sysRoleTagVo.getRoleId());
                sysRoleTag.setTableName(item.getTableName());
                sysRoleTag.setExpand(tagId.getExpand());
                addRoleTreeList.add(sysRoleTag);
            }
        }
        if (addRoleTreeList.size()==0){
            return true;
        }
        boolean b = this.saveBatch(addRoleTreeList);
        return b;
    }

    /**
     * 根据TagId 删除数据
     * @param tagId
     * @return
     */
    @Override
    public Boolean removeByTagId(String tagId) {
        QueryWrapper<SysRoleTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysRoleTag::getTagId,tagId);
        return this.remove(queryWrapper);
    }

    /**
     * 根据TagIds 删除数据
     * @param tagIds
     * @return
     */
    @Override
    public Boolean removeByTagIds(List<String> tagIds) {
        if (tagIds==null || tagIds.size()<=0){
            return false;
        }
        QueryWrapper<SysRoleTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(SysRoleTag::getTagId,tagIds);
        return this.remove(queryWrapper);
    }

    /**
     * 勾选子项 授权时 自动授权其所在路径下的 所有上级菜单
     * @param sysRoleTag
     * @param menuId
     * @param menuTableName
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cascadeAdd(SysRoleTag sysRoleTag,String menuId,String menuTableName) {
        // 查询出未授权的菜单 有未授权的菜单就添加该角色的授权
        SysTag menuTag = sysTagService.getById(menuId);
        Set<String> unAuthorizedTagIdsSet = new HashSet<>(Arrays.asList(menuTag.getPids().split(",")));

        List<SysRoleTag> menuList = new ArrayList<>();
        if (menuTag!=null && unAuthorizedTagIdsSet!=null && unAuthorizedTagIdsSet.size() > 0){
            List<SysRoleTag> authorizedTags = this.listByRoIdAndCode(sysRoleTag.getRoleId(), sysRoleTag.getCode());
            Map<String, SysRoleTag> sysTagMap = authorizedTags.stream().collect(Collectors.toMap(SysRoleTag::getTagId, sysTag -> sysTag));
            unAuthorizedTagIdsSet.removeIf(sysTagMap.keySet()::contains);

            for (String tagId : unAuthorizedTagIdsSet) {
                SysRoleTag roleTag = new SysRoleTag();
                roleTag.setTagId(tagId);
                roleTag.setRoleId(sysRoleTag.getRoleId());
                roleTag.setTableName(menuTableName);
                roleTag.setCode(sysRoleTag.getCode());
                menuList.add(roleTag);
            }
        }
        // 添加本来的授权
        menuList.add(sysRoleTag);
        boolean save = this.saveBatch(menuList);
        return save;
    }
}
