package org.jeecg.modules.ztSystem.service;

import org.jeecg.modules.ztSystem.entity.ZtCnCalendar;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 中国日历表
 * @Author: jeecg-boot
 * @Date:   2024-10-10
 * @Version: V1.0
 */
public interface IZtCnCalendarService extends IService<ZtCnCalendar> {
    /**
     * 获取某一年的数据
     * @param currentYear
     * @return
     */
    List<ZtCnCalendar> getListByYear(int currentYear);


    /**
     * 获取某一年的数据 如果没有 或者没有全年数据 自动获取api接口数据补充到本地并返回
     * @param currentYear
     * @return
     */
    List<ZtCnCalendar> getOnlineListByYear(int currentYear);
}
