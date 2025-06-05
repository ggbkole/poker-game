package org.jeecg.modules.ztSystem.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.ztSystem.entity.SysRoleTag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.ztSystem.entity.SysTag;

/**
 * @Description: 角色分类菜单关联表
 * @Author: jeecg-boot
 * @Date:   2023-08-15
 * @Version: V1.0
 */
public interface SysRoleTagMapper extends BaseMapper<SysRoleTag> {


    /**
     * tagId 查询关联下的角色id 列表
     * @param tagId
     * @param code
     * @return
     */
    List<String> getRoleIdListByTagId(@Param("tagId")String tagId, @Param("code")String code);

    /**
     * 根据code 和角色id 获取授权的SysTag数据
     * @param roleId
     * @param code
     * @return
     */
    List<SysTag> listByRoIdAndCode(@Param("roleId") String roleId, @Param("code")String code);
}
