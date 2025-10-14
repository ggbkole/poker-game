package org.jeecg.modules.external.service;

import org.jeecg.modules.external.vo.LibjYmt;
import org.jeecg.modules.external.vo.LibjYmtInfoVo;
import org.jeecg.modules.external.vo.LjbjInfoVo;

public interface ExternalService {
    /**
     * 查询数据获取 报价信息列表
     * @param query
     * @return
     */
    LjbjInfoVo queryLjbjInfo(LjbjInfoVo query);

    /**
     * 查询数据
     * @param query
     * @return
     */
    LibjYmtInfoVo queryInfoByYmt(LibjYmt query);
}
