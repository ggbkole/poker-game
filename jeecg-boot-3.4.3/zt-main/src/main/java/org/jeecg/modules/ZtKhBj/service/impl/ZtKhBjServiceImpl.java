package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.annotation.TableField;
import org.apache.commons.io.FileUtils;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.mapper.ZtKhBjMapper;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
public class ZtKhBjServiceImpl extends ServiceImpl<ZtKhBjMapper, ZtKhBj> implements IZtKhBjService {

    @Autowired
    private IZtLjbjService ztLjbjService;

    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    /**
     * 根据id 删除数据
     * @param id
     */
    @Override
    public void myRemoveById(String id) {
        this.removeById(id);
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
            fyTotal += ljbj.getZfy();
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
    }
}
