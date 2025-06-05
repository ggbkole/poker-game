package org.jeecg.modules.ztSystem.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;

import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.ztSystem.constant.SysTreeTagConstant;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.enums.TreeTagTypeEnum;
import org.jeecg.modules.ztSystem.mapper.SysTreeTagMapper;
import org.jeecg.modules.ztSystem.service.ISysRoleTreeService;
import org.jeecg.modules.ztSystem.service.ISysTreeTagService;
import org.jeecg.modules.ztSystem.service.ISysVariableRecordService;
import org.jeecg.modules.ztSystem.util.VariableRecordUtil;
import org.jeecg.modules.ztSystem.vo.ButtonTagVo;
import org.jeecg.modules.ztSystem.vo.FieldConfigVo;
import org.jeecg.modules.ztSystem.vo.GroupSysTreeTagVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 树形分类表
 * @Author: jeecg-boot
 * @Date:   2023-02-27
 * @Version: V1.0
 */
@Service
public class SysTreeTagServiceImpl extends ServiceImpl<SysTreeTagMapper, SysTreeTag> implements ISysTreeTagService {

    private Gson gson = new Gson();

    @Autowired
    private ISysVariableRecordService sysVariableRecordService;

    // 延时加载 因为SysTreeTagServiceImpl 和  sysRoleTreeServiceImpl 有循环依赖问题
    @Lazy
    @Autowired
    private ISysRoleTreeService sysRoleTreeService;

    @Autowired
    private SysTreeTagMapper sysTreeTagMapper;

    @Autowired
    private VariableRecordUtil variableRecordUtil;

    /**
     * 查询当前节点 构成的树形节点
     * @param id 节点
     * @param templateCode  模板code
     * @return
     */
    @Override
    public List<SysTreeTag> queryTreeListById(String id, String templateCode,String hasOpen) {
        //  根据templateId 获取所有的列表
        QueryWrapper<SysTreeTag> queryWrapper =new QueryWrapper<>();

        if (StringUtils.isNotBlank(hasOpen)){
            queryWrapper.lambda().eq(SysTreeTag::getTemplateCode,templateCode).eq(SysTreeTag::getHasOpen,hasOpen).orderByAsc(SysTreeTag::getSort);
        }else {
            queryWrapper.lambda().eq(SysTreeTag::getTemplateCode,templateCode).orderByAsc(SysTreeTag::getSort);
        }

        List<SysTreeTag> list = this.list(queryWrapper);
        // 分组
        Map<String, List<SysTreeTag>> map = list.stream().collect(Collectors.groupingBy(SysTreeTag::getPid));
        // 获取最上层节点
        List<SysTreeTag> collect = map.get(id);
        // TODO 构建树列表(可优化 弃用递归的方法，提升速度，记录需改动)
        this.recursionFnTree(collect,map);
        return collect;
    }

    /**
     *  根据id code 创建一颗展开的树
     * @param id
     * @param templateCode
     * @return
     */
    public List<Map<String, Object>> queryTreeListExpandById(String id, String templateCode,String hasOpen) {
        //  根据templateId 获取所有的列表
        QueryWrapper<SysTreeTag> queryWrapper =new QueryWrapper<>();

        if (StringUtils.isNotBlank(hasOpen)){
            queryWrapper.lambda().eq(SysTreeTag::getTemplateCode,templateCode).eq(SysTreeTag::getHasOpen,hasOpen).orderByAsc(SysTreeTag::getSort);
        }else {
            queryWrapper.lambda().eq(SysTreeTag::getTemplateCode,templateCode).orderByAsc(SysTreeTag::getSort);
        }

        List<SysTreeTag> treeList = this.list(queryWrapper);
        return this.creatExpandTreeList(treeList,id);
    }

    /**
     * 根据treeList 创建一颗展开的树
     * @param treeList
     * @param pid
     * @return
     */
    public List<Map<String, Object>> creatExpandTreeList(List<SysTreeTag> treeList,String pid) {
        List<Map<String, Object>> list = treeList.stream().map(item -> BeanUtil.beanToMap(item)).collect(Collectors.toList());
        // 分组
        Map<String, List<Map<String, Object>>> map = list.stream().collect(Collectors.groupingBy( item -> (String)item.get("pid") ));
        // 获取最上层节点
        List<Map<String, Object>> collect = map.get(pid);
        // TODO 构建树列表(可优化 弃用递归的方法，提升速度，记录需改动)
        this.recursionFnTreeExpand(collect,map);
        return collect;
    }



    /**
     * 递归遍历节点
     * @param list
     * @param map
     */
    private void recursionFnTree(List<SysTreeTag> list, Map<String, List<SysTreeTag>> map){
        if (list ==null || list.size() == 0){
            return;
        }
        for (SysTreeTag item : list) {
            List<SysTreeTag> childList = map.get(item.getId());
            item.setChildren(childList);

            if (null != childList && 0 < childList.size()) {
                recursionFnTree(childList, map);
            }
        }
    }

    /**
     * 递归遍历节点
     * @param list
     * @param map
     */
    private void recursionFnTreeExpand(List<Map<String, Object>> list, Map<String, List<Map<String, Object>>> map){
        if (list ==null || list.size() == 0){
            return;
        }
        for (Map<String, Object> item : list) {
            List<Map<String, Object>> childList = map.get( item.get("id") );
            item.put("children",childList);
            Map<String, Object> fieldJson = this.gson.fromJson((String) item.get("fieldJson"), Map.class);
            item.remove("fieldJson");
            fieldJson.forEach((key, value) -> {
                item.put(key,value);
            });
            if (null != childList && 0 < childList.size()) {
                recursionFnTreeExpand(childList, map);
            }
        }
    }

    /**
     * 查询当前节点下 自己与所有的孩子节点
     * @param id
     * @return
     */
    @Override
    public List<SysTreeTag> queryChildrenListById(String id) {
        QueryWrapper<SysTreeTag> queryWrapper=new QueryWrapper<>();
        queryWrapper.lambda().apply("FIND_IN_SET ('"+id+"',pids)");
        List<SysTreeTag> list = this.list(queryWrapper);
        return list;
    }

    /**
     * 树数据节点的保存 -- 需要记录路径
     * @param sysTag
     * @return
     */
    @Override
    public Boolean treeSave(SysTreeTag sysTag) {
        // 自己生成id
        String uid= IdWorker.getIdStr();
        sysTag.setId(uid);
        // 如果pid 直接是0
        if ( "0".equals(sysTag.getPid()) ){
            sysTag.setPids(uid);
        }else {
            SysTreeTag pTag = this.getById(sysTag.getPid());
            if (pTag ==null){
                return false;
            }
            sysTag.setPids(pTag.getPids()+","+uid);
            sysTag.setTemplateCode(pTag.getTemplateCode());
        }

        // 设置关联id
        String targetId = this.getTargetIdByCodeAndFieldJson(sysTag);
        sysTag.setTargetId(targetId);
        // 设置排序值
        Integer sort = sysTreeTagMapper.getSortByTemplateCodeAndPid(sysTag.getTemplateCode(), sysTag.getPid());
        if (sort==null){
            sort=0;
        }
        sysTag.setSort(++sort);
        boolean save = this.save(sysTag);
        return save;
    }



    /**
     * 树节点编辑 需要更改路劲
     * @param sysTag
     * @return
     */
    @Override
    public Boolean treeUpdateById(SysTreeTag sysTag) {
        // 设置关联id
        String targetId = this.getTargetIdByCodeAndFieldJson(sysTag);
        sysTag.setTargetId(targetId);
        // 没有传递pid 直接更新
        if (sysTag.getPid()==null || sysTag.getPid()==""){
            return this.updateById(sysTag);
        }
        // 如果是顶级节点
        if ( "0".equals(sysTag.getPid()) ){
            sysTag.setPids(sysTag.getId());
        }else {
            // 如果不是顶级节点
            SysTreeTag pTag = this.getById(sysTag.getPid());
            if (pTag ==null){
                return false;
            }
            // TODO 这里涉及到sysTag 族谱（pis）的变化，本质上其原来的孩子节点都必须跟着改变族谱（pis）,比如节点支持可移动的时候，需要完善这里
            sysTag.setPids(pTag.getPids()+","+sysTag.getId());
        }
        boolean b = this.updateById(sysTag);
        return b;
    }

    /**
     *
     * 1.删除包括当前id 下包括自己的所有孩子节点数据
     * 2.并删除配置的动态字段表信息)
     * 3.删除角色授权时 关联的的数据表 sys_role_tree
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean treeRemoveById(String id) {
        List<SysTreeTag> sysTags = this.queryChildrenListById(id);
        if (sysTags == null || sysTags.size() <= 0) {
            return false;
        }
        // 如果删除不是'sys:config' SysTreeTagConstant.SYS_CONFIG 系统配置节点 则可以级联删除
        SysTreeTag sysTreeTag = sysTags.stream().filter(item -> item.getId().equals(id)).findFirst().orElse(null);
        if ( !SysTreeTagConstant.SYS_CONFIG.equals(sysTreeTag.getTemplateCode()) ){
            List<String> ids = sysTags.stream().map(item -> item.getId()).collect(Collectors.toList());
            //级联删除了自身的节点
            boolean b = this.removeByIds(ids);
            // 删除角色授权关联的表（sys_role_tree）数据
            sysRoleTreeService.removeByTreeIds(ids);
            return b;
        }
        // 如果删除的是系统配置节点 且长度超过1 不允许删除
        if ( sysTags.size()!=1 ){
            return false;
        }
        // 如果删除的是系统配置节点 且只删除一个但是 是叶子的节点
        if ( TreeTagTypeEnum.LEAF.getValue().equals(sysTreeTag.getHasChild()) ){
            this.removeById(sysTreeTag.getId());
//            Map<String, Object> fieldMap = this.gson.fromJson(sysTreeTag.getFieldJson(), Map.class);
//            String templateCode = (String)fieldMap.get("templateId");
            String templateCode = sysTreeTag.getChildCode();
            // 删除对应的code  以及录入的数据
            sysVariableRecordService.removeByCode(templateCode);
            QueryWrapper<SysTreeTag> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(SysTreeTag::getTemplateCode,templateCode);
            int num = sysTreeTagMapper.delete(queryWrapper);
        }else {
            // 如果删除的是系统配置节点 且只删除一个但是 是菜单的节点 就可以直接删除
            this.removeById(sysTreeTag.getId());
            // 删除角色授权关联的表（sys_role_tree）数据
            sysRoleTreeService.removeByTreeId(sysTreeTag.getId());
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean copyNode(SysTreeTag targetTree, int num) {
        if (targetTree == null){
            return false;
        }
        for (int i = 1; i <= num; i++) {
            SysTreeTag copyTree = new SysTreeTag();
            copyTree.setPid(targetTree.getPid());
            copyTree.setName("拷贝节点"+i);
            copyTree.setHasChild(targetTree.getHasChild());
            copyTree.setTemplateCode(targetTree.getTemplateCode());
            copyTree.setFieldJson(targetTree.getFieldJson());
            copyTree.setSort(targetTree.getSort()+i);
            this.treeSave(copyTree);
        }
        return true;
    }

    /**
     * sysTag 通过code 和 fieldJson 获取设置的关联的目标id的值
     *
     * hasChild  '1'是菜单节点menu  '0' 是leaf
     * @return
     */
    @Override
    public String getTargetIdByCodeAndFieldJson(SysTreeTag sysTag) {
        if (StringUtils.isBlank(sysTag.getFieldJson())){
            return null;
        }
        Map<String, Object> fieldMap = this.gson.fromJson(sysTag.getFieldJson(), Map.class);
        String code = sysTag.getTemplateCode();
        FieldConfigVo fieldConfigVo = variableRecordUtil.getVariableByCode(code, FieldConfigVo.class);
        List<FieldConfigVo.Menu> menu = new ArrayList<>();
        if (TreeTagTypeEnum.MENU.getValue().equals(sysTag.getHasChild())){
            menu = fieldConfigVo.getMenu();
        }else {
            menu = fieldConfigVo.getLeaf();
        }
        String value = null;
        for (FieldConfigVo.Menu item : menu) {
            if (item.getHasTargetId()!=null && item.getHasTargetId()){
                value = (String)fieldMap.get(item.getYName());
                break;
            }
        }
        return value;
    }

    /**
     * 查询是 系统配置的节点列表SysTreeTagConstant.SYS_CONFIG
     * @return
     */
    @Override
    public List<SysTreeTag> getConfigTagList() {
        QueryWrapper<SysTreeTag> queryWrap = new QueryWrapper<>();
        queryWrap.lambda().eq(SysTreeTag::getTemplateCode,SysTreeTagConstant.SYS_CONFIG).eq(SysTreeTag::getHasChild,TreeTagTypeEnum.LEAF.getValue());
        List<SysTreeTag> list = this.list(queryWrap);
        return Optional.ofNullable(list).orElse(new ArrayList<>());
    }

    /**
     * 根据关联的目标id 查询列表
     * @return
     */
    @Override
    public List<SysTreeTag> getListByTargetIds(List<String> targetIds) {
        QueryWrapper<SysTreeTag> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().in(SysTreeTag::getTargetId,targetIds);
        List<SysTreeTag> list = this.list(queryWrapper);
        return Optional.ofNullable(list).orElse(new ArrayList<>());
    }

    @Override
    public List<SysTreeTag> getListByTargetId(String targetId) {
        QueryWrapper<SysTreeTag> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(SysTreeTag::getTargetId,targetId);
        List<SysTreeTag> list = this.list(queryWrapper);
        return Optional.ofNullable(list).orElse(new ArrayList<>());
    }

    /**
     * 查询targetIds 列表数据 并根据sys:config 里面的child_code来分组
     * @param targetId
     * @return
     */
    @Override
    public List<GroupSysTreeTagVo> getConfigMapByTargetId(String targetId) {
        List<SysTreeTag> sysTreeTagList = this.getListByTargetId(targetId);
        Map<String, List<SysTreeTag>> collect = sysTreeTagList.stream().collect(Collectors.groupingBy(SysTreeTag::getTemplateCode));

        List<GroupSysTreeTagVo> groupTagList = new ArrayList<>();

        List<SysTreeTag> configTagList = this.getConfigTagList();
        for (SysTreeTag configTag : configTagList) {
            String childCode = configTag.getChildCode();
            String name = configTag.getName();
            List<SysTreeTag> tagList = collect.get(childCode);
            if(tagList!=null && tagList.size() > 0){
                GroupSysTreeTagVo groupSysTreeTagVo = new GroupSysTreeTagVo();
                groupSysTreeTagVo.setCode(childCode);
                groupSysTreeTagVo.setName(name);
                groupSysTreeTagVo.setTagList(tagList);
                groupTagList.add(groupSysTreeTagVo);
            }
        }

        return groupTagList;
    }

    /**
     * 保存或者更新 按钮类型的type
     * @param buttonTagVo
     * @return
     */
    @Override
    public Boolean saveOrUpdateButtonType(ButtonTagVo buttonTagVo) {
        SysTreeTag sysTag = new SysTreeTag();
        BeanUtils.copyProperties(buttonTagVo,sysTag);
        sysTag.setChildCode(buttonTagVo.getChildCode());
        sysTag.setHasChild(TreeTagTypeEnum.BUTTON.getValue());
        Boolean b = false;
        if (com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(sysTag.getId())){
            b = this.treeUpdateById(sysTag);
        }else {
            b = this.treeSave(sysTag);
        }
        buttonTagVo.setId(sysTag.getId());
        return b;
    }

}
