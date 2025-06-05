package org.jeecg.modules.ztSystem.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.vo.SysTreeTagVo;

/**
 * @Description: 角色配置树关联表
 * @Author: jeecg-boot
 * @Date:   2023-05-31
 * @Version: V1.0
 */
public interface SysRoleTreeMapper extends BaseMapper<SysRoleTree> {

    /**
     * 查询角色id 关联下的配置TreeTag 数据
     * @param roleId 角色id
     * @param code 编码
     * @return
     */
    List<SysTreeTag> listByRoIdAndCode(@Param("roleId") String roleId, @Param("code")String code,@Param("hasOpen")String hasOpen);

    /**
     * 根据TargetId 查询列表并关联sys_role_tree 授权表 查询出SysTreeTag数据是否绑定角色
     * @param targetId
     * @param roleId
     * @return
     */
    List<SysTreeTagVo> listByTargetIdInRoId(@Param("targetId") String targetId, @Param("roleId")String roleId);


    /**
     * 根据treeid 查询关联下的角色id 列表
     * @param treeId
     * @param code
     * @return
     */
    List<String> getRoleIdListByTreeId(@Param("treeId") String treeId, @Param("code")String code);

    /**
     * 根据code 和treeId 删除关联的角色数据
     * @param code
     * @param treeId
     * @return
     */
    Integer deleteByCodeAndTreeId(@Param("code")String code, @Param("treeId")String treeId);

    /**
     * 根据角色id 和类型查询 指定类型的数据
     * @param roleId
     * @param type
     * @return
     */
    List<SysTreeTagVo> queryListByRoleId(@Param("roleId")String roleId,@Param("pid")String pid, @Param("type")String type);

    /**
     * 根据角色ids 和类型查询 指定类型的数据
     * @param roleIds
     * @param type
     * @return
     */
    List<SysTreeTagVo> queryListByRoleIds(@Param("roleIds")List<String> roleIds, @Param("type")String type);
}
