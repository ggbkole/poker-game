package org.jeecg.modules.commonTj.vo;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.commonTj.enums.OperateEnum;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计翻译的实体类
 * @author 13603
 */
@Data
public class TjFyVo {
    @Data
    public static class FyDict{
        private String fieldName;
        private String dictCode;
        Map<String, DictModel> dictModelMap;
        List<DictModel> dictModelList;
    }

    @Data
    public static class Operate{
        private String fieldName;
        private OperateEnum operateEnum;
    }

    private List<FyDict> dictFieldList;
    private List<Operate> operateList;

    private Set<String> dictSet;

    public TjFyVo(){
        this.dictFieldList= new ArrayList<>();
        this.operateList=new ArrayList<>();
    }

    public void addOperate(String fieldName,OperateEnum operateEnum){
        Operate operate = new Operate();
        operate.setFieldName(fieldName);
        operate.setOperateEnum(operateEnum);
        this.operateList.add(operate);
    }


    public void addDictField(String fieldName,String dictCode){
        FyDict item = new FyDict();
        item.setFieldName(fieldName);
        item.setDictCode(dictCode);
        this.dictFieldList.add(item);
    }


    /**
     * 获取字典的排列组合
     * @return
     */
    public void createSet(){
        List<TjFyVo.FyDict> dictFieldList = this.getDictFieldList();
         // 1. 收集每个字段和其对应的字典值
        List<Map.Entry<String, List<String>>> fieldValues = dictFieldList.stream()
                .map(fyDict -> new AbstractMap.SimpleEntry<>(
                        fyDict.getFieldName(),
                        fyDict.getDictModelList().stream()
                                .map(DictModel::getValue)
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());

        // 2. 生成组合
        Set<String> dictSet = new HashSet<>();
        generateCombinations(fieldValues, 0, new LinkedHashMap<>(), dictSet);
        this.dictSet = dictSet;
    }


    /**
     * 递归生成组合
     * @param fieldValues 字段及其值列表
     * @param index 当前处理的字段索引
     * @param current 当前组合
     * @param result 结果集
     */
    private void generateCombinations(
            List<Map.Entry<String, List<String>>> fieldValues,
            int index,
            Map<String, String> current,
            Set<String> result) {

        if (index == fieldValues.size()) {
            // 将当前组合转换为字符串并添加到结果集
            String combination = current.values().stream()
                    .collect(Collectors.joining(","));
            result.add(combination);
            return;
        }
        // 获取当前字段和其值列表
        Map.Entry<String, List<String>> entry = fieldValues.get(index);
        String fieldName = entry.getKey();
        List<String> values = entry.getValue();
        // 对当前字段的每个值进行组合
        for (String value : values) {
            current.put(fieldName, value);
            generateCombinations(fieldValues, index + 1, current, result);
        }
        current.remove(fieldName);
    }



}
