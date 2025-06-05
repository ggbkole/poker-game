package org.jeecg.modules.ztSystem.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;

/**
 * @Description: 树形分类表
 * @Author: jeecg-boot
 * @Date:   2023-02-27
 * @Version: V1.0
 */
public interface SysTreeTagMapper extends BaseMapper<SysTreeTag> {
    /**
     *  根据code 和pid 查询表 sys_tree_tag 字段sort 的最大值
     * @param code
     * @param pid
     * @return
     */
    public Integer getSortByTemplateCodeAndPid(@Param("code") String code ,@Param("pid") String pid);
}
