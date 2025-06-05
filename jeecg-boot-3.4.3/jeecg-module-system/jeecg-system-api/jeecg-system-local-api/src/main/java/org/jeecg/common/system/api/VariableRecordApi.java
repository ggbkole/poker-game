package org.jeecg.common.system.api;

import java.lang.reflect.Type;

/**
 * @author xue
 */
public interface VariableRecordApi {

    /**
     * 根据code 获取详细记录表中的值
     * @param code  编码
     * @param classOfT 转换类型
     * @return
     * @param <T>
     */
    public <T> T  getVariableByCode(String code,Class<T> classOfT);

    public<T> T getVariableByCode(String code, Type typeOfT);
}
