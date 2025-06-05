package org.jeecg.modules.ZtAreaData.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.ZtAreaData.entity.ZtAreaData;
import org.jeecg.modules.ZtAreaData.mapper.ZtAreaDataMapper;
import org.jeecg.modules.ZtAreaData.service.IZtAreaDataService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description: 省市县区域
 * @Author: jeecg-boot
 * @Date:   2025-04-13
 * @Version: V1.0
 */
@Service
public class ZtAreaDataServiceImpl extends ServiceImpl<ZtAreaDataMapper, ZtAreaData> implements IZtAreaDataService {

    @Override
    public Boolean treeSave(ZtAreaData ztAreaData) {
        // 自己生成id
        String uid= IdWorker.getIdStr();
        if (StringUtils.isNotBlank(ztAreaData.getId())){
            uid = ztAreaData.getId();
        }
        ztAreaData.setId(uid);
        // 如果pid 直接是0
        if ( "0".equals(ztAreaData.getPid()) ){
            ztAreaData.setPids(uid);
        }else {
            ZtAreaData pTag = this.getById(ztAreaData.getPid());
            if (pTag ==null){
                throw new JeecgBootException("错误，无对应上级，请检查pid是否正确");
            }
            ztAreaData.setPids(pTag.getPids()+","+uid);
        }
        return this.save(ztAreaData);
    }


    /**
     * 树节点编辑
     * @param ztAreaData
     * @return
     */
    @Override
    public Boolean treeUpdateById(ZtAreaData ztAreaData) {
        // 没有传递pid 直接更新
        if (StringUtils.isBlank(ztAreaData.getPid())){
            return this.updateById(ztAreaData);
        }
        // 如果是顶级节点
        if ( "0".equals(ztAreaData.getPid()) ){
            ztAreaData.setPids(ztAreaData.getId());
        }else {
            // 如果不是顶级节点
            ZtAreaData pTag = this.getById(ztAreaData.getPid());
            if (pTag ==null){
                throw new JeecgBootException("错误，无对应上级，请检查pid是否正确");
            }
            ztAreaData.setPids(pTag.getPids()+","+ztAreaData.getId());
        }
        return this.updateById(ztAreaData);
    }

    @Override
    public Boolean treeRemoveById(String id) {
        List<ZtAreaData> ztAreaDataList = this.queryChildrenListById(id);
        List<String> ids = ztAreaDataList.stream().map(item -> item.getId()).collect(Collectors.toList());
        return this.removeByIds(ids);
    }

    @Override
    public List<ZtAreaData> queryTreeList(String id,Integer cj) {
        QueryWrapper<ZtAreaData> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(id) && !"0".equals(id)){
            queryWrapper.apply("FIND_IN_SET ('"+id+"',pids)");
        }
        queryWrapper.apply("LENGTH (pids) - LENGTH (REPLACE (pids, ',', '')) < " +cj);
        queryWrapper.lambda().orderByAsc(ZtAreaData::getSort);
        //  根据templateId 获取所有的列表
        List<ZtAreaData> list = this.list(queryWrapper);
        // 分组
        Map<String,List<ZtAreaData>> map = list.stream().filter(tag -> tag.getPid() != null).collect(Collectors.groupingBy(ZtAreaData::getPid));
        // 获取最上层节点
        List<ZtAreaData> collect = map.get(id);
        // 构建树列表
        this.recursionFnTree(collect,map);
        return collect;
    }


    /**
     * 递归遍历节点
     * @param list
     * @param map
     */
    private void recursionFnTree(List<ZtAreaData> list, Map<String, List<ZtAreaData>> map){
        if (list ==null || list.size() == 0){
            return;
        }
        for (ZtAreaData item : list) {
            List<ZtAreaData> childList = Optional.ofNullable(map.get(item.getId())).orElse(new ArrayList<>());
            childList.addAll(item.getChildren());
            item.setChildren(childList);
            if (null != childList && 0 < childList.size()) {
                recursionFnTree(childList, map);
            }
        }
    }


    /**
     * 查询所有的孩子节点
     * @param id
     * @return
     */
    private List<ZtAreaData> queryChildrenListById(String id) {
        QueryWrapper<ZtAreaData> queryWrapper=new QueryWrapper<>();
        queryWrapper.lambda().apply("FIND_IN_SET ('"+id+"',pids)");
        List<ZtAreaData> list = this.list(queryWrapper);
        return list;
    }
}
