package org.jeecg.modules.ztSystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.vo.ButtonTagVo;
import org.jeecg.modules.ztSystem.vo.GroupSysTreeTagVo;

import java.util.List;
import java.util.Map;

/**
 * @Description: 树形分类表
 * @Author: jeecg-boot
 * @Date:   2023-02-27
 * @Version: V1.0
 */
public interface ISysTreeTagService extends IService<SysTreeTag> {

    /**
     * 查询当前节点 构成的树形节点
     * @param id
     * @param templateCode
     * @param hasOpen  是否打开的
     * @return
     */
    List<SysTreeTag> queryTreeListById(String id,String templateCode,String hasOpen);

    /**
     * 查询当前节点 构成的展开的树形节点
     * @param id
     * @param templateCode
     * @param hasOpen
     * @return
     */
     List<Map<String, Object>> queryTreeListExpandById(String id, String templateCode,String hasOpen);


    /**
     * 根据treeList  构建一颗展开的树
     * @param treeList
     * @param pid
     * @return
     */
    public List<Map<String, Object>> creatExpandTreeList(List<SysTreeTag> treeList,String pid);

    /**
     * 查询当前节点下 自己与所有的孩子节点
     * @param id
     * @return
     */
    List<SysTreeTag> queryChildrenListById(String id);

    /**
     * 树节点的添加
     * @param sysTag
     */
    Boolean treeSave(SysTreeTag sysTag);

    /**
     * 树节点编辑
     * @param sysTag
     * @return
     */
    Boolean treeUpdateById(SysTreeTag sysTag);

    /**
     * 树节点的 删除 需要级联删除
     * @param id
     * @return
     */
    Boolean treeRemoveById(String id);

    /**
     * 拷贝节点
     * @param targetTree
     * @param num
     * @return
     */
    boolean copyNode(SysTreeTag targetTree, int num);

    /**
     * sysTag 通过code 和 fieldJson 获取设置的关联的目标id的值
     * @return
     */
    String getTargetIdByCodeAndFieldJson(SysTreeTag sysTag);

    /**
     * 查询是 系统配置的节点列表SysTreeTagConstant.SYS_CONFIG
     * @return
     */
    List<SysTreeTag> getConfigTagList();

    /**
     * 根据关联的目标id 查询列表
     * @return
     */
    List<SysTreeTag> getListByTargetIds(List<String> targetIds);

    /**
     * 根据关联的目标id 查询列表
     * @return
     */
    List<SysTreeTag> getListByTargetId(String targetId);

    /**
     * 查询targetId 列表数据 并根据sys:config 里面的child_code来分组
     * @param targetId
     * @return
     */
    List<GroupSysTreeTagVo> getConfigMapByTargetId(String targetId);

    /**
     *保存或者更新按钮类型的 sysTreeTag
     * @param buttonTagVo
     * @return
     */
    Boolean saveOrUpdateButtonType(ButtonTagVo buttonTagVo);
}
