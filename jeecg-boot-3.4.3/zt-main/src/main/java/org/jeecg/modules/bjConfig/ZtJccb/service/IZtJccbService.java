package org.jeecg.modules.bjConfig.ZtJccb.service;

import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccb;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;

import java.util.List;

/**
 * @Description: 机床成本表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface IZtJccbService extends IService<ZtJccb>, CbMatchInterface {


    /**
     * 根据尺寸和材质类型 匹配可以加工的机床列表 用单价升序排序
     * @param mpcc
     * @param clId
     * @return
     */
    public List<ZtJccb> matchJcList(String mpcc, String clId);

}
