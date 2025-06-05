package org.jeecg.modules.ztSystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.aspect.annotation.comLink.ZtFieldMapping;
import org.jeecg.modules.ztSystem.entity.SysCommonLink;
import org.jeecg.modules.ztSystem.mapper.CommonBaseMapper;
import org.jeecg.modules.ztSystem.mapper.SysCommonLinkMapper;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.ISysCommonLinkService;
import org.jeecg.modules.ztSystem.vo.ComLinkBatchAddVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;

/**
 * @Description: 公共关联表
 * @Author: jeecg-boot
 * @Date:   2023-12-20
 * @Version: V1.0
 */
@Service
public class SysCommonLinkServiceImpl extends ServiceImpl<SysCommonLinkMapper, SysCommonLink> implements ISysCommonLinkService {

    @Autowired
    private SysCommonLinkMapper sysCommonLinkMapper;

    @Autowired
    private CommonBaseMapper commonBaseMapper;

    @Autowired
    @Lazy
    private Map<String, ICommonLinkHandelService<?,?,?>> serviceMap;

    /**
     * 根据rightId 查询左id列表
     * @param rightId
     * @param code
     * @return
     */
    @Override
    public List<String> getLeftIdListByRightId(String rightId, String code) {
        List<String> ids = sysCommonLinkMapper.getLeftIdListByRightId(rightId,code);
        return Optional.ofNullable(ids).orElse(new ArrayList<>());
    }

    /**
     * 根据 sysCommonLink 实体查询一条数据 要求 code 不能为空   leftId 和 rightId 至少一个不为空
     * @param sysCommonLink  sysCommonLink实体类 实体查询一条数据 要求 code 不能为空   leftId 和 rightId 至少一个不为空
     * @return
     */
    @Override
    public SysCommonLink getOneBySysCommonLink(SysCommonLink sysCommonLink) {
        if (sysCommonLink==null || StringUtils.isBlank(sysCommonLink.getCode())){
            throw new RuntimeException("查询条件异常");
        }
        String leftId = sysCommonLink.getLeftId();
        String rightId = sysCommonLink.getRightId();
        if (StringUtils.isBlank(leftId) && StringUtils.isBlank(rightId)){
            throw new RuntimeException("查询条件异常");
        }
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<SysCommonLink> lambda = queryWrapper.lambda();
        lambda.eq(SysCommonLink::getCode,sysCommonLink.getCode());
        if (StringUtils.isNotBlank(leftId)){
            lambda.eq(SysCommonLink::getLeftId,leftId);
        }
        if (StringUtils.isNotBlank(rightId)){
            lambda.eq(SysCommonLink::getRightId,rightId);
        }
        return this.getOne(queryWrapper);
    }

    @Override
    public SysCommonLink getOneByLeftIdAndCode(String leftId, String code) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<SysCommonLink> lambda = queryWrapper.lambda();
        lambda.eq(SysCommonLink::getCode,code).eq(SysCommonLink::getLeftId,leftId);
        return this.getOne(queryWrapper);
    }

    @Override
    public SysCommonLink getOneByRightIdAndCode(String rightId, String code) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<SysCommonLink> lambda = queryWrapper.lambda();
        lambda.eq(SysCommonLink::getCode,code).eq(SysCommonLink::getRightId,rightId);
        return this.getOne(queryWrapper);
    }

    /**
     * 根据leftId 查询右id列表
     * @param leftId
     * @param code
     * @return
     */
    @Override
    public List<String> getRightIdListByLeftId(String leftId, String code) {
        List<String> ids = sysCommonLinkMapper.getRightIdListByLeftId(leftId,code);
        return Optional.ofNullable(ids).orElse(new ArrayList<>());
    }

    /**
     * 根据leftId删除数据
     * @param leftId
     * @return
     */
    @Override
    public Boolean removeByLeftId(String leftId) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysCommonLink::getLeftId,leftId);
        return this.remove(queryWrapper);
    }

    /**
     * 根据leftId code 删除数据
     * @param leftId
     * @param code
     * @return
     */
    @Override
    public Boolean removeByLeftId(String leftId, String code) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysCommonLink::getLeftId,leftId).eq(SysCommonLink::getCode,code);
        return this.remove(queryWrapper);
    }


    /**
     * 根据leftId 和  rightId 与 code 删除数据
     * @param leftId
     * @param rightId
     * @param code
     * @return
     */
    @Override
    public Boolean removeByLeftIdAndRightId(String leftId, String rightId, String code) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysCommonLink::getLeftId,leftId).eq(SysCommonLink::getRightId,rightId).eq(SysCommonLink::getCode,code);
        return this.remove(queryWrapper);
    }

    /**
     * 根据leftIds 删除数据
     * @param leftIds
     * @return
     */
    @Override
    public Boolean removeByLeftIds(List<String> leftIds) {
        if (leftIds==null || leftIds.size()<=0){
            return false;
        }
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(SysCommonLink::getLeftId,leftIds);
        return this.remove(queryWrapper);
    }

    /**
     * 根据rightId删除数据
     * @param rightId
     * @return
     */
    @Override
    public Boolean removeByRightId(String rightId) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysCommonLink::getRightId,rightId);
        return this.remove(queryWrapper);
    }

    /**
     * 根据rightId code删除数据
     * @param rightId
     * @param code
     * @return
     */
    @Override
    public Boolean removeByRightId(String rightId, String code) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysCommonLink::getRightId,rightId).eq(SysCommonLink::getCode,code);
        return this.remove(queryWrapper);
    }

    /**
     * 根据rightIds 删除数据
     * @param rightIds
     * @return
     */
    @Override
    public Boolean removeByRightIds(List<String> rightIds) {
        if (rightIds==null || rightIds.size()<=0){
            return false;
        }
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(SysCommonLink::getRightId,rightIds);
        return this.remove(queryWrapper);
    }

    @Override
    public Boolean removeByCode(String code) {
        QueryWrapper<SysCommonLink> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysCommonLink::getCode,code);
        return this.remove(queryWrapper);
    }

    /**
     * 批量添加
     * @param comLinkBatchAddVo
     * @return
     */
    @Override
    public boolean batchSaveByComLinkVo(ComLinkBatchAddVo comLinkBatchAddVo) {
        List<SysCommonLink> links = comLinkBatchAddVo.getLinks();
        if (links==null){
            return false;
        }
        for (SysCommonLink link : links) {
            // 这个id 是左id
            if (comLinkBatchAddVo.getIsLeft()){
                link.setLeftId(comLinkBatchAddVo.getId());
            }else {
                // 这个id 是右id
                link.setRightId(comLinkBatchAddVo.getId());
            }
            link.setCode(comLinkBatchAddVo.getCode());
        }
        return this.saveBatch(links);
    }

    /**
     * 根据表名 删除所有 映射到处理类的数据
     * @param tableName 表名
     * @return
     */
    @Override
    public Boolean removeAllHandelByTableNameAndId(String tableName,String id) {
        if (serviceMap==null){
            return false;
        }
        for (String key : serviceMap.keySet()) {
            ICommonLinkHandelService<?,?,?> linkHandelService = serviceMap.get(key);
            Boolean aBoolean = linkHandelService.checkTableNameExist(tableName);
            if (aBoolean){
                linkHandelService.deleteByTableName(tableName,id);
            }
        }
        return true;
    }

    @Override
    public Boolean removeAllHandelByTableName(String tableName) {
        if (serviceMap==null){
            return false;
        }
        for (String key : serviceMap.keySet()) {
            ICommonLinkHandelService<?,?,?> linkHandelService = serviceMap.get(key);
            Boolean aBoolean = linkHandelService.checkTableNameExist(tableName);
            if (aBoolean){
                linkHandelService.deleteByTableName(tableName);
            }
        }
        return true;
    }


    /**
     * 注册 创建处理类
     * @param clazz
     * @return
     * @param <R>
     */
    @Override
    public<R,V,K> CommonLinkHandel<R,V,K> getCommonLinkHandel(Class<R> clazz,Class<V> leftClazz, Class<K> rightClazz) {
        return new CommonLinkHandel<>(clazz,leftClazz,rightClazz,this,commonBaseMapper);
    }


    /**
     * 得到所有的处理类
     * @return
     */
    @Override
    public Map<String, ICommonLinkHandelService<?,?,?>> getAllCommonLinkHandel() {
        return serviceMap;
    }


    /**
     * 删除右id 数据没有在 tableName id 存在的数据
     * @param tableName
     * @param code
     * @return
     */
    @Override
    public Boolean repairDataByLeftTableName(String tableName, String code) {
        sysCommonLinkMapper.repairDataByLeftTableName(tableName, code);
        return true;
    }


    /**
     * 删除右id 数据没有在 tableName id 存在的数据
     * @param tableName
     * @param code
     * @return
     */
    @Override
    public Boolean repairDataByRightTableName(String tableName, String code) {
        sysCommonLinkMapper.repairDataByRightTableName(tableName, code);
        return true;
    }

}
