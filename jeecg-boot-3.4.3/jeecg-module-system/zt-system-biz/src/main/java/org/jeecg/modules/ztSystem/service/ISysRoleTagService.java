package org.jeecg.modules.ztSystem.service;

import org.jeecg.common.system.vo.ComboModel;
import org.jeecg.modules.ztSystem.entity.SysRoleTag;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.vo.SysRoleTagVo;
import org.jeecg.modules.ztSystem.vo.SysRoleTreeVo;

import java.util.List;

/**
 * @Description: 角色分类菜单关联表
 * @Author: jeecg-boot
 * @Date:   2023-08-15
 * @Version: V1.0
 */
public interface ISysRoleTagService extends IService<SysRoleTag> {

    /**
     * 根据TagId 查询角色授权情况
     * @param tagId
     * @param code
     * @return
     */
    List<ComboModel> queryRoleListByTagId(String tagId, String code);

    /**
     * 根据tagId 查询角色id列表
     * @param tagId
     * @param code
     * @return
     */
    List<String> getRoleIdListByTagId(String tagId, String code);

    /**
     * 查询当前用户下 的SysRoleTag 数据
     * @param username
     * @param code
     * @return
     */
    List<SysTag> listByUsernameAndCode(String username, String code);

    /**
     * 根据角色id 和code 查询List<SysRoleTag>
     * @param roleId
     * @param code
     * @return
     */
    List<SysRoleTag> listByRoIdAndCode(String roleId,String code);

    /**
     * 更新角色配置树 关联表
     * @param sysRoleTagVo
     * @return
     */
    Boolean updateRoleTree(SysRoleTagVo sysRoleTagVo);

    /**
     * 根据tagId 删除数据
     * @param tagId
     * @return
     */
    Boolean removeByTagId(String tagId);

    /**
     * 根据tagIds 删除数据
     * @param tagIds
     * @return
     */
    Boolean removeByTagIds(List<String> tagIds);

    /**
     * 级联授权添加
     * @param sysRoleTag
     * @param menuId
     * @param menuTableName
     * @return
     */
    boolean cascadeAdd(SysRoleTag sysRoleTag,String menuId,String menuTableName);
}
