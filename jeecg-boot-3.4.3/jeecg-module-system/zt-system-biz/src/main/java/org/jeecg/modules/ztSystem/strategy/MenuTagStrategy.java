package org.jeecg.modules.ztSystem.strategy;

import org.jeecg.modules.ztSystem.entity.SysTag;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
@Component
public interface MenuTagStrategy {

    /**
     * 获取关联表的 list 数据转化为SysTag 类型
     * @return
     */
    public abstract List<SysTag> getTargetList(String id, String templateCode,Map<String,String> params);

    /**
     * 是否自定义查询 SysTag 表
     * @return
     */
    public abstract Boolean isDiyQuerySysTag();


    /**
     * 查询SysTag 实现
     * @param id
     * @param templateCode
     * @param params
     * @return
     */
    public abstract List<SysTag> getSysTagList(String id, String templateCode,Map<String,String> params);


    /**
     * 根据sysTag  和对应得关联表（例如ztLayer 图层表）形成放回一颗树的结构
     * @return
     */
    public List<? extends SysTag>  createTree(String id, String templateCode, Map<String,String> params);

    /**
     * 根据sysTag  和对应得关联表（例如ztLayer 图层表）形成一个列表
     * @return
     */
    public List<? extends SysTag> createList(String id,String templateCode,Map<String,String> params);


}
