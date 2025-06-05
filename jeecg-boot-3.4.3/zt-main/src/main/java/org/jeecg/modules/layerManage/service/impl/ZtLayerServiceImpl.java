package org.jeecg.modules.layerManage.service.impl;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.mapper.ZtLayerMapper;
import org.jeecg.modules.layerManage.service.IZtLayerService;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 图层属性表
 * @Author: jeecg-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Service
public class ZtLayerServiceImpl extends ServiceImpl<ZtLayerMapper, ZtLayer> implements IZtLayerService {
    @Autowired
    private ZtLayerMapper ztLayerMapper;

    @Autowired
    private ISysUserService sysUserService;

    /**
     * 根据用户名查询授权的图层数据
     * @param username
     * @return
     */
    @Override
    public List<ZtLayer> listByUsername(String username) {
        List<String> roleIds = sysUserService.getRoleId(username);
        Map<String,List<ZtLayer>> map = new HashMap<>();
        for (String roleId : roleIds) {
            List<ZtLayer> ztLayerList = Optional.ofNullable(ztLayerMapper.listByRoId(roleId)).orElse(new ArrayList<>()) ;
            ztLayerList = ztLayerList.stream().filter(item-> item!=null).collect(Collectors.toList());
            map.put(roleId,ztLayerList);
        }
        // 获取所有 SysRoleTag 对象，并根据 id 去重
        List<ZtLayer> distinctTags = map.values().stream()
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
        return distinctTags;
    }

    @Override
    public List<ZtLayer> listByUser() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<ZtLayer> ztLayers = this.listByUsername(sysUser.getUsername());
        return ztLayers;
    }
}
