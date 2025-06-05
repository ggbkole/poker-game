package org.jeecg.modules.commonTj.service;

import org.jeecg.modules.commonTj.entity.ZtTjInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.commonTj.vo.ZtTjInfoVo;

import java.util.List;

/**
 * @Description: 全局统计条件记录表
 * @Author: jeecg-boot
 * @Date:   2024-12-25
 * @Version: V1.0
 */
public interface IZtTjInfoService extends IService<ZtTjInfo> {
    /**
     * 转化
     * @param records
     * @return
     */
    List<ZtTjInfoVo> transform(List<ZtTjInfo> records);

    ZtTjInfoVo transform(ZtTjInfo record);

    /**
     * 根据codes 获取数据
     * @param codes
     * @return
     */
    List<ZtTjInfoVo> getByCodes(List<String> codes);

    ZtTjInfoVo getByCode(String code);
}
