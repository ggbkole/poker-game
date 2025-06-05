package org.jeecg.modules.ztSystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.ztSystem.entity.SysCommonLink;

import java.util.List;
import java.util.Map;

/**
 * @Description: 公共关联表
 * @Author: jeecg-boot
 * @Date:   2023-12-20
 * @Version: V1.0
 */
public interface SysCommonLinkMapper extends BaseMapper<SysCommonLink> {

    /**
     * 根据code 和右关联 查询左关联列表
     * @param rightId
     * @param code
     * @return
     */
    @Select("SELECT left_id FROM sys_common_link WHERE right_id = #{rightId} AND code = #{code}")
    List<String> getLeftIdListByRightId(String rightId, String code);

    /**
     * 根据code 和左关联 查询右关联列表
     * @param leftId
     * @param code
     * @return
     */
    @Select("SELECT right_id FROM sys_common_link WHERE left_id = #{leftId} AND code = #{code}")
    List<String> getRightIdListByLeftId(String leftId, String code);

    @Delete("DELETE FROM sys_common_link WHERE NOT EXISTS ( SELECT 1  FROM ${tableName} b WHERE sys_common_link.left_id = b.id AND sys_common_link.code = #{code} )")
    void repairDataByLeftTableName(String tableName, String code);

    @Delete("DELETE FROM sys_common_link WHERE NOT EXISTS ( SELECT 1  FROM ${tableName} b WHERE sys_common_link.right_id = b.id AND sys_common_link.code = #{code}  )")
    void repairDataByRightTableName(String tableName, String code);
}
