package org.jeecg.modules.ZtKhBj.vo;

import lombok.Data;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;

import java.util.HashMap;
import java.util.Map;

/**
 * 计算报价时需要传递的 数据在这里声明
 *
 * CbMatchInterface--> computeBj
 * @author 13603
 */
@Data
public class BjAllDataVo {
    /**
     * 报价类型对应的数据
     */
    private Map<FyTypeEnum,FyTypeData>  fyTypeMap;

    /**
     * 对应的下标
     */
    private Integer index=0;

    @Data
    public static class FyTypeData{
        // 记录该类型对应的表数据  比如材料 就对应材料的配置菜单的具体数据
        private Object tableData;
        // 计算产生的具体的费用明细
        private ZtFymx fymx;
        // 该付费类型是否纳入计算
        private Boolean open;

    }

    /**
     * 生成
     */
    public BjAllDataVo() {
        this.fyTypeMap = new HashMap<>();
        for (FyTypeEnum value : FyTypeEnum.values()) {
            fyTypeMap.put(value,new FyTypeData());
        }
        this.index = 0;
    }
}
