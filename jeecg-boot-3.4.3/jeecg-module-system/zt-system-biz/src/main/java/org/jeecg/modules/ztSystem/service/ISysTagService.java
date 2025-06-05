package org.jeecg.modules.ztSystem.service;

import org.jeecg.modules.ztSystem.entity.SysTag;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ztSystem.vo.SysTagVo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 树形分类表
 * @Author: jeecg-boot
 * @Date:   2023-02-27
 * @Version: V1.0
 */
public interface ISysTagService extends IService<SysTag> {

    /**
     * 查询当前节点 构成的树形节点
     * @param id
     * @return
     */
    List<SysTag> queryTreeListById(String id,String templateCode);

    /**
     * 查询当前节点下 自己与所有的孩子节点
     * @param id
     * @return
     */
    List<SysTag> queryChildrenListById(String id);

    /**
     * 查询templateCode 的所有列表
     * @param templateCode
     * @return
     */
    public List<SysTag> queryListByCode(String templateCode);

    /**
     * 查询当前用户 授权下的templateCode 的所有列表
     * @param templateCode
     * @return
     */
    public List<SysTag> queryListByUserAndCode(String templateCode);

    /**
     * 树节点的添加
     * @param sysTag
     */
    Boolean treeSave(SysTag sysTag);

    /**
     * 树节点编辑
     * @param sysTag
     * @return
     */
    Boolean treeUpdateById(SysTag sysTag);

    /**
     * 树节点的 删除 需要级联删除
     * @param id
     * @return
     */
    Boolean treeRemoveById(String id);

    void recursionFnTree(List<SysTag> collect, Map<String, List<SysTag>> sysTagMap);

    /**
     * 创建与关联的的表 创建成一棵树
     * @param sysTagList
     * @param sysTagMap  根据菜单id 分组的关联表Map<String, List<? extends SysTag>>   必须继承SysTag
     */
    List<SysTag> createTree(List<SysTag> sysTagList, Map<String, List<SysTag>> sysTagMap,String pid);

    /**
     * 传递list 构建成树列表
     * @param sysTagList
     * @param pid
     * @return
     */
    List<SysTag> createTree(List<SysTag> sysTagList,String pid);

    List<SysTag> queryTreeListByIdAndUser(String id, String templateCode, String createBy);

    List<SysTag> queryTreeList(String id, String templateCode);

    List<? extends SysTag> queryTreeTableList(String id, String templateCode, String typeCode, String type, Map<String, String> params);
}
