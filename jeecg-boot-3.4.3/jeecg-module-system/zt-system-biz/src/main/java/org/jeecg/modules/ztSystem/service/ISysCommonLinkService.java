package org.jeecg.modules.ztSystem.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ztSystem.entity.SysCommonLink;
import org.jeecg.modules.ztSystem.service.impl.CommonLinkHandel;
import org.jeecg.modules.ztSystem.vo.ComLinkBatchAddVo;

import java.util.List;
import java.util.Map;

/**
 * @Description: 公共关联表
 * @Author: jeecg-boot
 * @Date:   2023-12-20
 * @Version: V1.0
 */
public interface ISysCommonLinkService extends IService<SysCommonLink> {

    /**
     * 根据rightId 查询左id列表
     * @param rightId
     * @param code
     * @return
     */
    List<String> getLeftIdListByRightId(String rightId, String code);

    /**
     * 根据 sysCommonLink 实体查询一条数据 要求 code 不能为空   leftId 和 rightId 至少一个不为空
     * @param sysCommonLink  sysCommonLink实体类 实体查询一条数据 要求 code 不能为空   leftId 和 rightId 至少一个不为空
     * @return
     */
    SysCommonLink getOneBySysCommonLink(SysCommonLink sysCommonLink);

    SysCommonLink getOneByLeftIdAndCode(String leftId, String code);

    SysCommonLink getOneByRightIdAndCode(String rightId, String code);


    /**
     * 根据leftId 查询右id列表
     * @param leftId
     * @param code
     * @return
     */
    List<String> getRightIdListByLeftId(String leftId, String code);



    /**
     * 根据leftId删除数据
     * @param leftId
     * @return
     */
    Boolean removeByLeftId(String leftId);

    /**
     * 根据leftId code 删除数据
     * @param leftId
     * @param code
     * @return
     */
    Boolean removeByLeftId(String leftId,String code);

    /**
     * 根据leftId 和  rightId 与 code 删除数据
     * @param leftId
     * @param rightId
     * @param code
     * @return
     */
    Boolean removeByLeftIdAndRightId(String leftId,String rightId,String code);

    /**
     * 根据leftIds 删除数据
     * @param leftIds
     * @return
     */
    Boolean removeByLeftIds(List<String> leftIds);



    /**
     * 根据rightId删除数据
     * @param rightId
     * @return
     */
    Boolean removeByRightId(String rightId);

    /**
     * 根据rightId code删除数据
     * @param rightId
     * @param code
     * @return
     */
    Boolean removeByRightId(String rightId,String code);

    /**
     * 根据rightIds 删除数据
     * @param rightIds
     * @return
     */
    Boolean removeByRightIds(List<String> rightIds);

    /**
     * 删除对应code 的全部数据
     * @param code
     * @return
     */
    Boolean removeByCode(String code);


    /**
     * 批量添加
     * @param comLinkBatchAddVo
     * @return
     */
    boolean batchSaveByComLinkVo(ComLinkBatchAddVo comLinkBatchAddVo);

    /**
     * 根据表名 删除所有 映射到处理类的数据
     * @param tableName 表名
     * @param id 根据id 删除tableName表 在通用关联表的所有数据
     * @return
     */
    Boolean removeAllHandelByTableNameAndId(String tableName,String id);

    /**
     * 根据表名 删除所有 映射到处理类的数据
     * @param tableName 表名
     * @return
     */
    Boolean removeAllHandelByTableName(String tableName);

    /**
     * 删除左id 数据没有在 tableName id 存在的数据
     * @param tableName
     * @param code
     * @return
     */
    Boolean repairDataByLeftTableName(String tableName, String code);

    /**
     * 删除右id 数据没有在 tableName id 存在的数据
     * @param tableName
     * @param code
     * @return
     */
     Boolean repairDataByRightTableName(String tableName, String code);

    /**
     * 注册 创建处理类
     * @param clazz
     * @return
     * @param <R>
     */
    public<R,V,K> CommonLinkHandel<R,V,K> getCommonLinkHandel(Class<R> clazz,Class<V> leftClazz, Class<K> rightClazz);

    /**
     * 得到所有的处理类
     * @return
     */
    public Map<String, ICommonLinkHandelService<?,?,?>> getAllCommonLinkHandel();


}
