package org.jeecg.modules.ztSystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.mapper.SysTagMapper;
import org.jeecg.modules.ztSystem.service.ISysRoleTagService;
import org.jeecg.modules.ztSystem.service.ISysTagService;
import org.jeecg.modules.ztSystem.strategy.MenuTagStrategy;
import org.jeecg.modules.ztSystem.util.CommonUtil;
import org.jeecg.modules.ztSystem.vo.SysTagVo;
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
public class SysTagServiceImpl extends ServiceImpl<SysTagMapper, SysTag> implements ISysTagService {

    @Autowired
    private SysTagMapper sysTagMapper;

    @Autowired
    private ISysRoleTagService sysRoleTagService;

    @Autowired
    private CommonUtil commonUtil;


    @Autowired
    @Lazy
    private Map<String, MenuTagStrategy> menuTagStrategyHandlerMap;



    /**
     * 查询当前节点 构成的树形节点
     * @param id
     * @return
     */
    @Override
    public List<SysTag> queryTreeListById(String id, String templateCode) {
        //  根据templateId 获取所有的列表
        List<SysTag> list = this.queryListByCode(templateCode);
        // 分组
        Map<String, List<SysTag>> map = list.stream().filter(tag -> tag.getPid() != null).collect(Collectors.groupingBy(SysTag::getPid));
        // 获取最上层节点
        List<SysTag> collect = map.get(id);
        // 构建树列表
        this.recursionFnTree(collect,map);
        return collect;
    }

    /**
     * 递归遍历节点
     * @param list
     * @param map
     */
    public void recursionFnTree(List<SysTag> list, Map<String, List<SysTag>> map){
        if (list ==null || list.size() == 0){
            return;
        }
        for (SysTag item : list) {
            List<SysTag> childList = Optional.ofNullable(map.get(item.getId())).orElse(new ArrayList<>());
            childList.addAll(item.getChildren());
            item.setChildren(childList);
            if (null != childList && 0 < childList.size()) {
                recursionFnTree(childList, map);
            }
        }
    }

    /**
     *
     * @param sysTagList
     * @param sysTagMap  根据菜单id 分组的关联表Map<String, List<? extends SysTag>>   必须继承SysTag
     * @return
     */
    public List<SysTag> createTree(List<SysTag> sysTagList, Map<String, List<SysTag>> sysTagMap,String pid) {
        Map<String, List<SysTag>> SysTagMap = sysTagList.stream().filter(tag -> tag.getPid() != null).collect(Collectors.groupingBy(SysTag::getPid));
        sysTagList.stream().forEach(item->{
            List< ? extends SysTag> extensSysTagVo = Optional.ofNullable(sysTagMap.get(item.getId())).orElse(new ArrayList<>());
            item.setChildren(extensSysTagVo);
        });

        // 获取最上层节点
        List<SysTag> collect = SysTagMap.get(pid);
        // 构建树列表
        this.recursionFnTree(collect,SysTagMap);
        return collect;
    }

    @Override
    public List<SysTag> createTree(List<SysTag> sysTagList, String pid) {
        // 分组
        Map<String, List<SysTag>> map = sysTagList.stream().filter(tag -> tag.getPid() != null).collect(Collectors.groupingBy(SysTag::getPid));
        // 获取最上层节点
        List<SysTag> collect = map.get(pid);
        // 构建树列表
        this.recursionFnTree(collect,map);
        return collect;
    }

    /**
     * 查询指定用户当前节点 构成的树形节点
     * @param id
     * @return
     */
    @Override
    public List<SysTag> queryTreeListByIdAndUser(String id, String templateCode, String userName) {
        //  根据templateId 获取所有的列表
        QueryWrapper<SysTag> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(SysTag::getTemplateCode,templateCode).eq(SysTag::getCreateBy,userName).orderByAsc(SysTag::getSort);
        List<SysTag> list = this.list(queryWrapper);
        // 分组
        Map<String, List<SysTag>> map = list.stream().filter(tag -> tag.getPid() != null).collect(Collectors.groupingBy(SysTag::getPid));
        // 获取最上层节点
        List<SysTag> collect = map.get(id);
        // 构建树列表
        this.recursionFnTree(collect,map);
        return collect;
    }

    @Override
    public List<? extends SysTag> queryTreeTableList(String id, String templateCode, String typeCode, String type, Map<String, String> params) {
        List<? extends SysTag> tree =null;
        if (StringUtils.isBlank(typeCode)){
            typeCode = templateCode;
        }
        MenuTagStrategy menuTagStrategy = menuTagStrategyHandlerMap.get(typeCode);
        if(menuTagStrategy==null){
            throw new JeecgBootException("未找到处理类");
        }
        if ("0".equals(type)){
            tree = menuTagStrategy.createTree(id, templateCode,params);
        }else {
            tree = menuTagStrategy.createList(id, templateCode,params);
        }
        return tree;
    }

    @Override
    public List<SysTag> queryTreeList(String id, String templateCode) {
        MenuTagStrategy menuTagStrategy = menuTagStrategyHandlerMap.get(templateCode);
        List<SysTag> treeList =null;
        if (menuTagStrategy!=null && menuTagStrategy.isDiyQuerySysTag()){
            treeList = menuTagStrategy.getSysTagList(id, templateCode, null);
            treeList = this.createTree(treeList,id);
        }else {
            treeList = this.queryTreeListById(id,templateCode);
        }
        return treeList;
    }

    /**
     * 查询当前节点下 自己与所有的孩子节点
     * @param id
     * @return
     */
    @Override
    public List<SysTag> queryChildrenListById(String id) {
        QueryWrapper<SysTag> queryWrapper=new QueryWrapper<>();
        queryWrapper.lambda().apply("FIND_IN_SET ('"+id+"',pids)");
        List<SysTag> list = this.list(queryWrapper);
        return list;
    }

    /**
     * 查询templateCode 的所有列表
     * @param templateCode
     * @return
     */
    public List<SysTag> queryListByCode(String templateCode){
        QueryWrapper<SysTag> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(SysTag::getTemplateCode,templateCode).orderByAsc(SysTag::getSort);
        List<SysTag> list = this.list(queryWrapper);
        return list;
    }

    /**
     * 查询当前用户 授权的  templateCode的所有列表
     * @param templateCode
     * @return
     */
    public List<SysTag> queryListByUserAndCode(String templateCode){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        return sysRoleTagService.listByUsernameAndCode(sysUser.getUsername(),templateCode);
    }


    /**
     * 树数据节点的保存 -- 需要记录路径
     * @param sysTag
     * @return
     */
    @Override
    public Boolean treeSave(SysTag sysTag) {
        // 自己生成id
        String uid= IdWorker.getIdStr();
        sysTag.setId(uid);
        // 如果pid 直接是0
        if ( "0".equals(sysTag.getPid()) ){
            sysTag.setPids(uid);
        }else {
            SysTag pTag = this.getById(sysTag.getPid());
            if (pTag ==null){
                return false;
            }
            sysTag.setPids(pTag.getPids()+","+uid);
            sysTag.setTemplateCode(pTag.getTemplateCode());
        }
        boolean save = this.save(sysTag);
        return save;
    }




    /**
     * 树节点编辑 需要更改路劲
     * @param sysTag
     * @return
     */
    @Override
    public Boolean treeUpdateById(SysTag sysTag) {
        // 没有传递pid 直接更新
        if (sysTag.getPid()==null || sysTag.getPid()==""){
            return this.updateById(sysTag);
        }
        // 如果是顶级节点
        if ( "0".equals(sysTag.getPid()) ){
            sysTag.setPids(sysTag.getId());
        }else {
            // 如果不是顶级节点
            SysTag pTag = this.getById(sysTag.getPid());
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
     * 删除包括当前id 下包括自己的所有孩子节点数据 (并删除授权相关的数据)
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean treeRemoveById(String id) {
        List<SysTag> sysTags = this.queryChildrenListById(id);
        List<String> ids = sysTags.stream().map(item -> item.getId()).collect(Collectors.toList());
        // TODO 删除授权相关的数据
        sysRoleTagService.removeByTagIds(ids);
        boolean b = this.removeByIds(ids);
        return b;
    }
}
