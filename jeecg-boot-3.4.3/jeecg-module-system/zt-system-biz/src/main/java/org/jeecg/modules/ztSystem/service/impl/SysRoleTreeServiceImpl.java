package org.jeecg.modules.ztSystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.ComboModel;
import org.jeecg.modules.ztSystem.config.Bean.ZtDataRuleConfig;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.enums.TagTreeFixedFieldEnum;
import org.jeecg.modules.ztSystem.enums.TreeTagTypeEnum;
import org.jeecg.modules.ztSystem.mapper.SysRoleTreeMapper;
import org.jeecg.modules.ztSystem.service.ISysRoleTreeService;
import org.jeecg.modules.ztSystem.service.ISysTreeTagService;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.vo.ButtonRoleTagVo;
import org.jeecg.modules.ztSystem.vo.SysRoleTreeVo;
import org.jeecg.modules.ztSystem.vo.SysTreeTagVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 角色配置树关联表
 * @Author: jeecg-boot
 * @Date:   2023-05-31
 * @Version: V1.0
 */
@Service
public class SysRoleTreeServiceImpl extends ServiceImpl<SysRoleTreeMapper, SysRoleTree> implements ISysRoleTreeService {

    @Autowired
    private SysRoleTreeMapper sysRoleTreeMapper;

    @Autowired
    private ISysTreeTagService sysTreeTagService;
    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private ZtDataRuleConfig dataRuleConfig;

    @Autowired
    ISysBaseAPI sysBaseApi;

    private Gson gson = new Gson();
    /**
     * 更新角色配置树 关联表
     * @param sysRoleTree
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRoleTree(SysRoleTreeVo sysRoleTree) {
        // 删除该角色对应code下的旧数据
        QueryWrapper<SysRoleTree> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysRoleTree::getRoleId,sysRoleTree.getRoleId()).eq(SysRoleTree::getCode,sysRoleTree.getCode()).eq(SysRoleTree::getType,"0");
        sysRoleTreeMapper.delete(queryWrapper);
        // 更新的模板
        List<String> treeIdList = sysRoleTree.getTreeIdList();
        if (treeIdList==null || treeIdList.size()==0){
            return true;
        }
        // 需要重新插入的数据
        List<SysRoleTree> addRoleTreeList = treeIdList.stream().map(treeid -> {
            SysRoleTree item = new SysRoleTree();
            item.setType("0");
            item.setTreeId(treeid);
            item.setCode(sysRoleTree.getCode());
            item.setRoleId(sysRoleTree.getRoleId());
            return item;
        }).collect(Collectors.toList());
        return this.saveBatch(addRoleTreeList);
    }

    /**
     * 更新按钮类型的授权
     * @param buttonRoleVo
     * @return
     */
    @Override
    public Boolean updateRoleButtonTree(ButtonRoleTagVo buttonRoleVo) {
        // 删除该角色对应code下的旧数据
        QueryWrapper<SysRoleTree> queryWrapper = new QueryWrapper<>();
        //
        queryWrapper.lambda().eq(SysRoleTree::getRoleId,buttonRoleVo.getRoleId())
                //查询该菜单id 下
                .eq(SysRoleTree::getCode,buttonRoleVo.getMenuId())
                // 按钮类型
                .eq(SysRoleTree::getType, TreeTagTypeEnum.BUTTON.getValue());
        sysRoleTreeMapper.delete(queryWrapper);
        // 更新的模板
        List<String> treeIdList = buttonRoleVo.getTreeIdList();
        if (treeIdList==null || treeIdList.size()==0){
            return true;
        }
        // 需要重新插入的数据
        List<SysRoleTree> addRoleTreeList = treeIdList.stream().map(treeid -> {
            SysRoleTree item = new SysRoleTree();
            item.setType(TreeTagTypeEnum.BUTTON.getValue());
            item.setTreeId(treeid);
            item.setCode(buttonRoleVo.getMenuId());
            item.setRoleId(buttonRoleVo.getRoleId());
            return item;
        }).collect(Collectors.toList());
        return this.saveBatch(addRoleTreeList);
    }

    @Override
    public List<SysTreeTag> listByRoIdAndCode(String roleId, String code,String hasOpen) {
        return sysRoleTreeMapper.listByRoIdAndCode(roleId,code,hasOpen);
    }

    @Override
    public List<SysRoleTree> roleTreeListByRoIdAndCode(String roleId, String code) {
        QueryWrapper<SysRoleTree> queryWrap  = new QueryWrapper<>();
        queryWrap.lambda().eq(SysRoleTree::getRoleId,roleId).eq(SysRoleTree::getCode,code);
        List<SysRoleTree> list = this.list(queryWrap);
        if (list == null) {
            list  = new ArrayList<>();
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> treeListByRoIdAndCode(String roleId, String code,String hasOpen) {
        List<SysTreeTag> sysTreeTags = sysRoleTreeMapper.listByRoIdAndCode(roleId, code,hasOpen);
        return sysTreeTagService.creatExpandTreeList(sysTreeTags,"0");
    }

    @Override
    public List<Map<String, Object>> treeListByUsernameAndCode(String username, String code) {
        // 获取当前用户所有角色的 配置 并且是打开的（hasOpen ='1'） 并合并去重
        List<String> roleIds = sysUserService.getRoleId(username);
        Map<String,List<SysTreeTag>> map = new HashMap<>();
        String hasOpen="1";
        for (String roleId : roleIds) {
            List<SysTreeTag> sysTreeTags = Optional.ofNullable(sysRoleTreeMapper.listByRoIdAndCode(roleId, code,hasOpen)).orElse(new ArrayList<>()) ;
            sysTreeTags = sysTreeTags.stream().filter(item-> item!=null).collect(Collectors.toList());
            map.put(roleId,sysTreeTags);
        }
        // 获取所有 SysTreeTag 对象，并根据 id 去重
        List<SysTreeTag> distinctTags = map.values().stream()
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
        //配置了 返回配置的数据 构建一个树
        return sysTreeTagService.creatExpandTreeList(distinctTags,"0");
    }

    /**
     * 根据treeid 查询关联下的角色id 列表
     * @param treeId
     * @param code
     * @return
     */
    @Override
    public List<String> getRoleIdListByTreeId(String treeId, String code) {
        List<String> roleIdListByTreeId = sysRoleTreeMapper.getRoleIdListByTreeId(treeId, code);
        return Optional.ofNullable(roleIdListByTreeId).orElse(new ArrayList<>());
    }

    @Override
    public List<ComboModel> queryRoleListByTagId(String treeTagId, String code) {
        List<String> roleIdListByTreeId = this.getRoleIdListByTreeId(treeTagId, code);
        String[] roleArr = roleIdListByTreeId.toArray(new String[0]);
        return sysBaseApi.queryAllRole(roleArr);
    }

    /**
     * 根据code 和treeId 删除关联的角色数据
     * @param treeId
     * @return
     */
    @Override
    public boolean removeByTreeId(String treeId) {
        QueryWrapper<SysRoleTree> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().eq(SysRoleTree::getTreeId, treeId);
        int num = sysRoleTreeMapper.delete(deleteWrapper);
        return num > 0;
    }

    @Override
    public boolean removeByTreeIds(List<String> treeIds) {
        List<String> treeIdList = Optional.ofNullable(treeIds).orElse(new ArrayList<>());
        QueryWrapper<SysRoleTree> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().in(SysRoleTree::getTreeId, treeIdList);
        int num = sysRoleTreeMapper.delete(deleteWrapper);
        return num > 0;
    }

    @Override
    public List<SysTreeTagVo> querylistByTargetIdInRoId(String targetId, String roleId) {
        return sysRoleTreeMapper.listByTargetIdInRoId(targetId,roleId);
    }

    /**
     * 根据角色 查询关联的指定类型的数据
     * @param roleId
     * @param type
     * @return
     */
    @Override
    public List<SysTreeTagVo> queryListByRoleId(String roleId,String pid, String type) {
        List<SysTreeTagVo>  list = sysRoleTreeMapper.queryListByRoleId(roleId,pid,type);
        return Optional.ofNullable(list).orElse(new ArrayList<>());
    }

    /**
     * 根据角色查询 按钮类型的数据
     * @param roleId
     * @param pid
     * @return
     */
    @Override
    public List<SysTreeTagVo> queryButtonListByRoleId(String roleId, String pid) {
        List<SysTreeTagVo> sysTreeTagVos = this.queryListByRoleId(roleId, pid, TreeTagTypeEnum.BUTTON.getValue());
//        if (sysTreeTagVos.size()==0){
//            return sysTreeTagVos;
//        }
        SysTreeTag treeTag = sysTreeTagService.getById(pid);
        if (treeTag==null){
            return new ArrayList<>();
        }
        String preCode= this.getCodeByJson(treeTag.getFieldJson(),TagTreeFixedFieldEnum.BUTTON_PREFIX.getyName());
        if (StringUtils.isBlank(preCode)){
            throw new JeecgBootException("请在菜单节点绑定对应的权限按钮前缀："+TagTreeFixedFieldEnum.BUTTON_PREFIX.getyName());
        }
        // 获取到固定的按钮列表数据
        List<ZtDataRuleConfig.Button> buttonList = dataRuleConfig.getButtonList();
        List<SysTreeTagVo> tagVoList = buttonList.stream().filter(item -> sysTreeTagVos.stream().noneMatch(tagVo -> tagVo.getChildCode().equals(item.getCode())))
                .map(item->{
                    SysTreeTagVo sysTreeTagVo = new SysTreeTagVo();
                    sysTreeTagVo.setName(item.getName());
                    sysTreeTagVo.setChildCode(item.getCode());
                    return sysTreeTagVo;
                }).collect(Collectors.toList());

        for (SysTreeTagVo tagVo : sysTreeTagVos) {
            tagVo.setChildCode(preCode+":"+tagVo.getChildCode());
        }
        sysTreeTagVos.addAll(tagVoList);
        return sysTreeTagVos;
    }

    /**
     * 根据获取json 的按钮指定的字段的code
     * @param fieldJson
     * @return
     */
    private<T> T getCodeByJson(String fieldJson,String fieldName){
        Map<String,Object> fieldMap = gson.fromJson(fieldJson, Map.class);
        // 如果没有该字段 返回空数据 报错
        if (fieldMap==null || fieldMap.get(fieldName) ==null){
//            if (TagTreeFixedFieldEnum.BUTTON_PREFIX.getyName().equals(fieldName)){
//                throw new JeecgBootException("请在菜单节点绑定对应的前缀："+TagTreeFixedFieldEnum.BUTTON_PREFIX.getyName());
//            }
            return null;
        }
        return (T)fieldMap.get(fieldName);
    }

    @Override
    public Map<String, List<SysTreeTagVo>> getConfigMapByTargetIdInRoId(String targetId, String roleId) {
        List<SysTreeTagVo> sysTreeTagVos = sysRoleTreeMapper.listByTargetIdInRoId(targetId, roleId);
        Map<String, List<SysTreeTagVo>> collect = sysTreeTagVos.stream().collect(Collectors.groupingBy(SysTreeTagVo::getTemplateCode));
        Map<String,List<SysTreeTagVo>> map = new HashMap<>();

        List<SysTreeTag> configTagList = sysTreeTagService.getConfigTagList();
        for (SysTreeTag configTag : configTagList) {
            String childCode = configTag.getChildCode();
            String name = configTag.getName();
            List<SysTreeTagVo> tagList = collect.get(childCode);
            if(tagList!=null && tagList.size() > 0){
                map.put(name,tagList);
            }
        }
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean cascadeAdd(SysRoleTree sysRoleTree) {
        //sysTreeTag 的getPids 都是包含他自己的所以直接提添加所有的pids 就可以
        SysTreeTag sysTreeTag = sysTreeTagService.getById(sysRoleTree.getTreeId());
        Set<String> unAuthorizedTagIdsSet = new HashSet<>(Arrays.asList(sysTreeTag.getPids().split(",")));
        List<SysRoleTree> menuRoleTreeList = new ArrayList<>();
        if (sysTreeTag!=null && unAuthorizedTagIdsSet!=null && unAuthorizedTagIdsSet.size() > 0){
            List<SysRoleTree> sysRoleTrees = this.roleTreeListByRoIdAndCode(sysRoleTree.getRoleId(), sysRoleTree.getCode());
            Map<String, SysRoleTree> sysTagMap = sysRoleTrees.stream().collect(Collectors.toMap(SysRoleTree::getTreeId, sysTag -> sysTag));
            unAuthorizedTagIdsSet.removeIf(sysTagMap.keySet()::contains);

            for (String treeId : unAuthorizedTagIdsSet) {
                SysRoleTree item = new SysRoleTree();
                item.setTreeId(treeId);
                item.setRoleId(sysRoleTree.getRoleId());
                item.setCode(sysRoleTree.getCode());
                menuRoleTreeList.add(item);
            }
        }
        return this.saveBatch(menuRoleTreeList);
    }

    // TODO xue 查询当前用下的所有按钮权限
    @Override
    public List<SysTreeTagVo> queryButtonListByUserName(String username) {
        List<String> roleIds = sysUserService.getRoleId(username);
        List<SysTreeTagVo> sysTreeTagVos = sysRoleTreeMapper.queryListByRoleIds(roleIds, TreeTagTypeEnum.BUTTON.getValue());
        Collection<SysTreeTagVo> values = sysTreeTagVos.stream().collect(Collectors.toMap(SysTreeTagVo::getId, Function.identity(), (existing, replacement) -> existing)).values();
        sysTreeTagVos = new ArrayList<>(values);
        if (sysTreeTagVos.size()==0){
            return sysTreeTagVos;
        }
        // 获取所有按钮的pid
        List<String> pids = sysTreeTagVos.stream() .map(SysTreeTagVo::getPid).distinct().collect(Collectors.toList());
        QueryWrapper<SysTreeTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(SysTreeTag::getId,pids);
        List<SysTreeTag> menuList = Optional.ofNullable(sysTreeTagService.list(queryWrapper)).orElse(new ArrayList<>());
        Map<String, SysTreeTag> menuMap = menuList.stream()
                .collect(Collectors.toMap(SysTreeTag::getId, Function.identity()));
        for (SysTreeTagVo tagVo : sysTreeTagVos) {
            SysTreeTag sysTreeTag = menuMap.get(tagVo.getPid());
            String preCode = this.getCodeByJson(sysTreeTag.getFieldJson(),TagTreeFixedFieldEnum.BUTTON_PREFIX.getyName());
            if (StringUtils.isBlank(preCode)){
                continue;
            }
            tagVo.setChildCode(preCode+":"+tagVo.getChildCode());

        }
        return sysTreeTagVos;
    }

    /**
     * TODO xue 该方法和上面的方法 可以优化记录下
     * @return
     */
    @Override
    public List<SysTreeTag> buttonList() {
        QueryWrapper<SysTreeTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysTreeTag::getHasChild, TreeTagTypeEnum.BUTTON.getValue());
        List<SysTreeTag> list = Optional.ofNullable(sysTreeTagService.list(queryWrapper)).orElse(new ArrayList<>());
        if (list.size()==0){
            return list;
        }
        // 获取所有按钮的pid
        List<String> pids = list.stream() .map(SysTreeTag::getPid).distinct().collect(Collectors.toList());
        QueryWrapper<SysTreeTag> menuQueryWrapper = new QueryWrapper<>();
        menuQueryWrapper.lambda().in(SysTreeTag::getId,pids);
        List<SysTreeTag> menuList = Optional.ofNullable(sysTreeTagService.list(menuQueryWrapper)).orElse(new ArrayList<>());
        Map<String, SysTreeTag> menuMap = menuList.stream()
                .collect(Collectors.toMap(SysTreeTag::getId, Function.identity()));

        for (SysTreeTag sysTreeTag : list) {
            SysTreeTag menuTag = menuMap.get(sysTreeTag.getPid());
            if (menuTag!=null){
                Boolean bool = this.getCodeByJson(menuTag.getFieldJson(), TagTreeFixedFieldEnum.OPEN.getyName());
                String code = this.getCodeByJson(menuTag.getFieldJson(), TagTreeFixedFieldEnum.BUTTON_PREFIX.getyName());
                sysTreeTag.setHasOpen("0");
                if (StringUtils.isBlank(code)){
                    continue;
                }
                sysTreeTag.setChildCode(code+":"+sysTreeTag.getChildCode());
                if ( bool!=null && bool){
                    sysTreeTag.setHasOpen("1");
                }
            }

        }
        return list;
    }
}
