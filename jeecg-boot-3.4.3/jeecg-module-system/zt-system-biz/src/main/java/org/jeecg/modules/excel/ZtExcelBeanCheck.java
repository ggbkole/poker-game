package org.jeecg.modules.excel;

import java.util.List;

/**
 * 实体类检查 实现该ZtExcelBeanCheck 可以自定义Excel 的业务检查  相关工具ZtExcelImportUtil
 * @author 13603
 */
public interface ZtExcelBeanCheck<T> {

    /**
     * 检查业务实体类 返回对应的提示信息
     * @param uid  一次操作 会生成一次唯一的id
     * @param bead 实体
     * @return
     */
    public List<String> check(String uid,Object bead);
}
