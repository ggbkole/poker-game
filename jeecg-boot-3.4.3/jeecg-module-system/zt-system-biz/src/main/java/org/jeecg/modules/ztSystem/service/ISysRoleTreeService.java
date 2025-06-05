package org.jeecg.modules.ztSystem.service;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;
import org.jeecg.common.system.vo.ComboModel;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.vo.ButtonRoleTagVo;
import org.jeecg.modules.ztSystem.vo.SysRoleTreeVo;
import org.jeecg.modules.ztSystem.vo.SysTreeTagVo;

import java.util.List;
import java.util.Map;

/**
 * @Description: 角色配置树关联表
 * @Author: jeecg-boot
 * @Date:   2023-05-31
 * @Version: V1.0
 */
public interface ISysRoleTreeService extends IService<SysRoleTree> {

    /**
     * 更新角色配置树 关联表
     * @param sysRoleTree
     * @return
     */
    Boolean updateRoleTree(SysRoleTreeVo sysRoleTree);

    /**
     * 更新按钮类型的 授权
     * @param buttonRoleTagVo
     * @return
     */
    Boolean updateRoleButtonTree(ButtonRoleTagVo buttonRoleTagVo);

    /**
     * 查询角色id 关联下的配置TreeTag 数据
     * @param roleId
     * @param code
     * @return
     */
    List<SysTreeTag> listByRoIdAndCode(String roleId, String code,String hasOpen);

    /**
     * 查询角色id 关联下的配置SysRoleTree 数据
     * @param roleId
     * @param code
     * @return
     */
    List<SysRoleTree> roleTreeListByRoIdAndCode(String roleId, String code);

    /**
     * 查询角色id 关联下的配置TreeTag 数据 并构建成一颗树结构
     * @param roleId
     * @param code
     * @return
     */
    List<Map<String, Object>> treeListByRoIdAndCode(String roleId, String code,String hasOpen);

    /**
     * 查询用户名下 对应的多个角色汇总下的TreeTag 数据 并构建成一颗树结构
     * @param username
     * @param code
     * @return
     */
    List<Map<String, Object>> treeListByUsernameAndCode(String username, String code);


    /**
     * 根据treeid 查询关联下的角色id 列表
     * @param treeId
     * @param code
     * @return
     */
    List<String> getRoleIdListByTreeId(String treeId,String code);

    List<ComboModel> queryRoleListByTagId(String treeTagId, String code);

    /**
     * 根据code 和treeId 删除
     * @param treeId
     * @return
     */
    boolean removeByTreeId(String treeId);


    /**
     * 根据code 和List<treeId> 批量删除
     * @param treeIds
     * @return
     */
    boolean removeByTreeIds(List<String> treeIds);

    /**
     * 根据TargetId 查询列表并关联sys_role_tree 授权表 查询出SysTreeTag数据是否绑定角色
     * @param targetId
     * @param roleId
     * @return
     */
    List<SysTreeTagVo> querylistByTargetIdInRoId(String targetId, String roleId);


    /**
     *  根据角色 查询指定节点下关联的指定类型的数据
     * @param roleId
     * @param type
     * @return
     */
    List<SysTreeTagVo> queryListByRoleId(String roleId,String pid,String type);

    /**
     *  根据角色 查询按钮类型的数据
     * @param roleId
     * @return
     */
    List<SysTreeTagVo> queryButtonListByRoleId(String roleId,String pid);


    /**
     * 根据TargetId 查询列表并关联sys_role_tree 授权表 查询出SysTreeTag数据 并根据sys:config 里面的child_code来分组
     * @param targetId
     * @return
     */
    Map<String, List<SysTreeTagVo>> getConfigMapByTargetIdInRoId(String targetId,String roleId);

    boolean cascadeAdd(SysRoleTree sysRoleTree);


    /**
     * 查询当前用户下授权的 所有按钮数据
     * @param username
     * @return
     */
    List<SysTreeTagVo> queryButtonListByUserName(String username);

    /**
     * 查询按钮类型的所有
     * @return
     */
    List<SysTreeTag> buttonList();
}
