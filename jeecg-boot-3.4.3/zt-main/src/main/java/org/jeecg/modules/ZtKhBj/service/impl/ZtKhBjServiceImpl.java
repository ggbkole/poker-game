package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.mapper.ZtKhBjMapper;
import org.jeecg.modules.ZtKhBj.service.IZtFileUploadService;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.ZtKhBj.util.ProcessData;
import org.jeecg.modules.bjConfig.ZtKhxx.entity.ZtKhxx;
import org.jeecg.modules.bjConfig.ZtKhxx.service.IZtKhxxService;
import org.jeecg.modules.bjConfig.util.OrderNumberGenerator;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Slf4j
@Service
public class ZtKhBjServiceImpl extends ServiceImpl<ZtKhBjMapper, ZtKhBj> implements IZtKhBjService {

    @Autowired
    private IZtLjbjService ztLjbjService;

    @Autowired
    private IZtFileUploadService ztFileUploadService;


    @Autowired
    private ZtKhBjMapper ztKhBjMapper;

    @Autowired
    private IZtKhxxService ztKhxxService;


    @Value("${jeecg.path.upload}")
    private String upLoadPath;




    /**
     * 根据id 删除数据
     * @param id
     */
    @Override
    public void myRemoveById(String id) {
        this.removeById(id);
        // 删除上传文件记录表
        ztFileUploadService.removeByMainId(id);

        ztLjbjService.removeByMainId(id);
        // 删除目录文件
        // 文件夹路径
        String dirPath = upLoadPath + File.separator+id;
        File directory = new File(dirPath);
        try {
            // 使用 Apache Commons IO 删除目录（推荐）
            FileUtils.deleteDirectory(directory);
        } catch (IOException e) {
            log.error("删除文件夹失败: " + dirPath, e);
        }
    }

    @Override
    public void myRemoveByIds(List<String> ids) {
        if (ids==null){
            return;
        }
        for (String id : ids) {
            this.myRemoveById(id);
        }
    }


    /**
     * 设置详细信息
     * @param record
     */
    @Override
    public void setInfo(ZtKhBj record) {
        List<ZtLjbj> ljList = ztLjbjService.getInfoListByMainId(record.getId());
        // 计算数据状态
        Integer ybjNum =0;
        Integer zdbjNum =0;
        Integer totalNum =0;
        Integer ljNum =0;
        Double fyTotal =0.0;
        for (ZtLjbj ljbj : ljList) {
            fyTotal += ljbj.getZzZfy();
            ljNum += ljbj.getNum();
            if (BJStateEnum.RGSHWC.getValue().equals(ljbj.getState())){
                ybjNum++;
            }
            if (BJStateEnum.ZDBJWC.getValue().equals(ljbj.getState())){
                zdbjNum++;
            }
            totalNum++;
        }
        // 保留2位小数
        fyTotal = ChatVoFactoryUtil.roundHalfUpDecimals(fyTotal,2);
        record.setYbjNum(ybjNum);
        record.setZdbjNum(zdbjNum);
        record.setTotalNum(totalNum);
        record.setLjNum(ljNum);
        record.setFyTotal(fyTotal);
        record.setList(ljList);

        // 设置识别的状态信息
        List<TaskData> recognizeList = ztLjbjService.getAiZipUploadList(record.getId());
        if (recognizeList==null || recognizeList.isEmpty()){
            return;
        }
        // 设置识别的进度
        // 使用 lambda 表达式
        List<TaskData> success = recognizeList.stream()
                // 先过滤掉null的taskData对象
                .filter(Objects::nonNull)
                .filter(taskData -> {
                    // 处理状态判断（避免getStatus()返回null）
                    Integer status = taskData.getStatus();
                    boolean statusMatch = TaskEnum.SBWC.getValue().equals(status);
                    // 处理stop判断（不为null且为true）
                    Boolean stop = taskData.getStop();
                    boolean stopMatch = stop != null && stop;
                    // 两个条件满足一个即可
                    return statusMatch || stopMatch;
                })
                .collect(Collectors.toList());
        double successRate = BigDecimal.valueOf((double) success.size() / recognizeList.size()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        record.setSbProgress(successRate);
        record.setSbTaskData(recognizeList);
    }

    /**
     * TODO 需修改
     * @return
     */
    @Override
    public List<String> getSpIdList() {
        Map<String, List<TaskData>> mapProgressList = ztLjbjService.getMapProgressList();
        if (mapProgressList==null){
            return Collections.emptyList();
        }
        return new ArrayList<>(mapProgressList.keySet());
    }

    @Override
    public void mySave(ZtKhBj ztKhBj) {
        // 设置单号
        String orderId = OrderNumberGenerator.generateOrderNumber();
        ztKhBj.setId(orderId);
        this.save(ztKhBj);
    }

    /**
     * 根据试制号 查询一条数据
     * @param str
     * @return
     */
    @Override
    public ZtKhBj getSzh(String str) {
        QueryWrapper<ZtKhBj> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ZtKhBj::getQrbm,str);
        return this.getOne(wrapper);
    }

    /**
     * 查询错误的文件
     * @return
     */
    @Override
    public List<String> getErrorList() {
        List<String> ids =  ztLjbjService.getMainIdErrorList();
        List<String> strings = ztKhBjMapper.selectMainIdsWithInconsistentSzh();
        Set<String> idSet = new HashSet<>();
        idSet.addAll(ids);
        idSet.addAll(strings);
        return new ArrayList<>(idSet);
    }

    @Override
    public ZtKhBj queryOrSave(String fh, String kh) {
        QueryWrapper<ZtKhxx> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(ZtKhxx::getName,kh);
        ZtKhxx one = ztKhxxService.getOne(wrapper);
        if (one==null){
            log.info("未查询到对应的该【{}】客户信息",kh);
            return null;
        }
        QueryWrapper<ZtKhBj> khBjQueryWrapper = new QueryWrapper<>();
        khBjQueryWrapper.lambda().eq(ZtKhBj::getQrbm,fh);
        ZtKhBj ztKhBj = ztKhBjMapper.selectOne(khBjQueryWrapper);
        if (ztKhBj==null){
            ztKhBj = new ZtKhBj();
            ztKhBj.setKh(one.getId());
            ztKhBj.setQrbm(fh);
            ztKhBjMapper.insert(ztKhBj);
        }
        return ztKhBj;
    }
}
