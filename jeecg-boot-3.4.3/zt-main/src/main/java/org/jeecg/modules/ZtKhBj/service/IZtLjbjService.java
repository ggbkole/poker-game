package org.jeecg.modules.ZtKhBj.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.ZtKhBj.util.ProcessData;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.config.TaskRecognize;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtLjbjService extends IService<ZtLjbj> {

    /**
     * 存在订单状态的列表
     * @param queryWrapper
     * @return
     */
    public IPage<ZtLjbj>  getLjbjHasOrderList(IPage<ZtLjbj> page, QueryWrapper<ZtLjbj> queryWrapper);

    public List<ZtLjbj>  getLjbjHasOrderList(QueryWrapper<ZtLjbj> queryWrapper);

    /**
     * 根据主表id 删除数据
     * @param id
     */
    void removeByMainId(String id);


    /**
     * 根据主表ids 删除数据
     * @param ids
     */
    void removeByMainIds(List<String> ids);

    /**
     * 识别数据
     * @param file
     */
    void sbZipData(MultipartFile file,String id);


    /**
     * 识别数据
     * @param file
     */
    void sbZipData(File file, String id);

    void sbZipData(TaskData taskData);

    ZtLjbj getSbZipData(File file, String id);


    /**
     * 异步识别数据
     * @param file
     * @param id
     * @param startHandler
     * @param resultHandler
     */
    public  void sbZipDataAsyncExecutor(File file, String id,Runnable startHandler,BiConsumer<Boolean, String> resultHandler);

    /**
     * 异步识别数据
     * @param filePath
     * @param id
     * @param startHandler
     * @param resultHandler
     */
    public void sbZipDataAsyncExecutor(String filePath, String id,Runnable startHandler,BiConsumer<Boolean, String> resultHandler);


    /**
     * 根据id 删除数据
     * @param id
     */
    void myRemoveById(String id);

    /**
     * 根据ids 删除数据
     * @param ids
     */
    void myRemoveByIds(List<String> ids);

    /**
     * 设置费用明细
     * @param records
     */
    void setFymxList(List<ZtLjbj> records);

    /**
     * 根据主表id 获取详细的信息列表
     * @param id
     * @return
     */
    List<ZtLjbj> getInfoListByMainId(String id);


    List<ZtLjbj> getListByMainId(String id);

    /**
     * 更新报价
     * @param id
     */
    void updateBjById(String id, BJStateEnum type);

    /**
     * 根据id 获取详细信息
     * @param id
     * @return
     */
    ZtLjbj getInfoById(String id);


    ZtLjbj getInfoBySzhAndLjName(String szh, String ljName);

    void setInfo(ZtLjbj item);

    ZtLjbj computeBj(ZtLjbj ztLjbj);

    void addSbZipData(TaskData taskData);

    /**
     * 获取正在解析的ai压缩包列表
     * @param id
     * @return
     */
    List<TaskData> getAiZipUploadList(String id);


    /**
     * 获取识别的进度列表
     */
    Map<String, List<TaskData>> getMapProgressList();

    /**
     * 停止识别的列表
     * @param id
     * @param msgId
     */
    void stopAiZipUpload(String id, String msgId);


    /**
     * 重新识别数据
     * @param id
     */
    Boolean recognize(String id);

    /**
     * 重新识别stp的数据 并更新
     * @param id
     * @return
     */
    Boolean recognizeStp(String id);

    /**
     * 添加重新识别的队列 0全部 1是stp  识别
     * @param id
     */
    void addRecognizeTask(String id,Integer sbType);

    /**
     * 设置重新识别的状态
     * @param records
     */
    void setRecognizeState(List<ZtLjbj> records);


    /**
     * 获取识别中的列表
     * @return
     */
    public List<TaskRecognize>  getSbTaskList();


    /**
     * 获取已经识别的 或者正在识别的数据
     * @param orderId
     * @return
     */
    List<String> getHistoryFileNames(String orderId);

    /**
     * 重新匹配数据
     * @param id
     */
    void rematchBj(String id);

    /**
     * 批量重新识别
     * @param idList
     */
    void batchRematchBj(List<String> idList);

    /**
     * 查询重复的历史数据
     * @return
     */
    List<Map<String, String>> queryCf();

    /**
     * 查询重复的数据 所在的分组数据
     * @return
     */
    List<String> getMainIdErrorList();

    /**
     * 根据一码通 获取详细的信息
     * @param ymt
     * @return
     */
    ZtLjbj getInfoByYmt(String ymt);

    /**
     * 检查是否存在
     * @param ymt
     * @return
     */
    Boolean checkCzByYmt(String ymt);
}
