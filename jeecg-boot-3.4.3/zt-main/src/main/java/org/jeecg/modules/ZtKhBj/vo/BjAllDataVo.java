package org.jeecg.modules.ZtKhBj.vo;

import lombok.Data;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.bjConfig.bjzcfy.entity.BjftType;

import java.util.*;
import java.util.stream.Collectors;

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
    private Integer index;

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

    public BjAllDataVo(List<BjftType> list) {
        this.fyTypeMap = new HashMap<>();
        Map<String, Boolean> map = list.stream().collect(Collectors.toMap(BjftType::getType, BjftType::getOpen));
        for (FyTypeEnum fyTypeEnum : FyTypeEnum.values()) {
            FyTypeData fyTypeData = new FyTypeData();
            fyTypeData.setOpen(map.get(fyTypeEnum.getValue()));
            fyTypeMap.put(fyTypeEnum,fyTypeData);
        }
        this.index = 0;
    }



    /**
     * 获取匹配的数据
     * @param type
     * @param clazz
     * @return
     * @param <T>
     */
    public<T> T getTableData(FyTypeEnum type,Class<T> clazz){
        FyTypeData fyTypeData = this.fyTypeMap.get(type);
        T tableData = (T)fyTypeData.getTableData();
        return tableData;
    }

    /**
     * 设置匹配的数据
     * @param type
     * @param data
     */
    public void setTableData(FyTypeEnum type,Object data){
        FyTypeData fyTypeData = this.fyTypeMap.get(type);
        fyTypeData.setTableData(data);
    }

    /**
     * 获取费用明细
     * @param type
     * @return
     */
    public ZtFymx getFymx(FyTypeEnum type){
        FyTypeData fyTypeData = this.fyTypeMap.get(type);
        return fyTypeData.getFymx();
    }


    /**
     * 获取已经打开的费用明细
     * @return
     */
    public List<ZtFymx> getOpenFymxList(){
        List<ZtFymx> openFymxList = new ArrayList<>();
        for (FyTypeData fyTypeData : this.fyTypeMap.values()) {
            if (fyTypeData.getFymx()==null){
                continue;
            }
            openFymxList.add(fyTypeData.getFymx());
        }
        return openFymxList;
    }

    /**
     * 设置费用明细
     * @param type
     * @param fymx
     */
    public void setFymx(FyTypeEnum type,ZtFymx fymx){
        FyTypeData fyTypeData = this.fyTypeMap.get(type);
        fyTypeData.setFymx(fymx);
    }


    /**
     * 获取是否纳入计算
     * @param type
     * @return
     */
    public Boolean getOpen(FyTypeEnum type){
        FyTypeData fyTypeData = this.fyTypeMap.get(type);
        return fyTypeData.getOpen();
    }

    /**
     * 设置是否纳入计算
     * @param type
     * @param bool
     */
    public void setOpen(FyTypeEnum type,Boolean bool){
        FyTypeData fyTypeData = this.fyTypeMap.get(type);
        fyTypeData.setOpen(bool);
    }

}
