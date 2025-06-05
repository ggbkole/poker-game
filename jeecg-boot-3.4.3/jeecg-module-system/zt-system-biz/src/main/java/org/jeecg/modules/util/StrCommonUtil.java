package org.jeecg.modules.util;

import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 字符串处理工具类，（1.字符串逗号分割处理）
 * @author 13603
 */
public  class StrCommonUtil {

    /**
     * 多个逗号拼接的合成一个 list 数组
     * @param values
     * @return
     */
    public static List<String> split(String ...values){
        List<String> allList = new ArrayList<>();
        for (String value : values) {
            if (StringUtils.isBlank(value)){
               continue;
            }
            String[] split = value.split(",");
            List<String> list = new ArrayList<>(Arrays.asList(split));
            boolean b = allList.addAll(list);
            // 过滤掉 空串
            allList = allList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        }
        return allList;
    }

    /**
     * 增
     * 多个逗号拼接的合成一个 逗号拼接的字符串
     * @return
     */
    public static String stringSplitAdd(String ...values){
        List<String> split = StrCommonUtil.split(values);
        split = split.stream().distinct().collect(Collectors.toList());
        return String.join(",", split);
    }

    /**
     * 删
     * 将目标字符串的targetStr 逗号拼接的 包含存在removeStrs 的删除
     * @param targetStr 逗号拼接的目标字符串
     * @param removeStrs 逗号拼接的需要删除的值
     * @return
     */
    public static String stringSplitRemove(String targetStr,String ...removeStrs){
        List<String> targetList = StrCommonUtil.split(targetStr);
        List<String> removeList = StrCommonUtil.split(removeStrs);
        // 使用Set来存储removeList，以便快速查找
        Set<String> removeSet = new HashSet<>(removeList);
        // 使用removeIf方法从targetList中删除与removeSet中的元素相同的字符串
        targetList.removeIf(removeSet::contains);
        return String.join(",", targetList);
    }

    /**
     * 改（替换）
     * 将目标字符串targetStr 中替换目标（replaceTarget）的字符串替换成 指定的多个值replaceValues
     * 如果目标字符串不存在 会新增替换值
     * @param targetStr 逗号拼接的目标字符串
     * @param replaceTarget 被替换的值
     * @param replaceValues 替换的值
     * @return
     */
    public static String stringSplitReplace(String targetStr,String replaceTarget,String ...replaceValues){
        // 删除目标字符串
        targetStr = StrCommonUtil.stringSplitRemove(targetStr, replaceTarget);
        String values = StrCommonUtil.stringSplitAdd(replaceValues);
        // 将删除的目标字符串 和需要替换的 合成一个字符串
        return StrCommonUtil.stringSplitAdd(targetStr,values);
    }

    /**
     * 交集 取所有逗号拼接字符串中 所有字符串的交集
     * @param values  所有逗号拼接字符串
     * @return
     */
    public static List<String> stringSplitCoincide(String ...values){
        if (values == null || values.length == 0) {
            return new ArrayList<>();
        }
        // 将第一个字符串分割并转换为Set
        Set<String> intersection = new HashSet<>(Arrays.asList(values[0].split(",")));
        // 对其余的每个字符串
        for (int i = 1; i < values.length; i++) {
            // 将当前字符串分割并转换为Set
            Set<String> currentSet = new HashSet<>(Arrays.asList(values[i].split(",")));
            // 保留交集
            intersection.retainAll(currentSet);
            // 如果交集为空，可以提前结束
            if (intersection.isEmpty()) {
                return new ArrayList<>();
            }
        }
        // 直接返回交集的ArrayList版本
        return new ArrayList<>(intersection);
    }

    /**
     * 检查目标字符串 是否包含checkStr字符串中的一个
     * @param targetStr  逗号拼接的目标字符串
     * @param checkStr 逗号拼接的需检查的字符串
     */
    public static Boolean checkTargetStrIncludesOneValue(String targetStr,String checkStr){
        List<String> coincidList = StrCommonUtil.stringSplitCoincide(targetStr, checkStr);
        return coincidList.size()>0;
    }

    /**
     * 检查目标字符串 是否包含checkStr字符串中的所有（无需连续）
     * @param targetStr  逗号拼接的目标字符串
     * @param checkStr 逗号拼接的需检查的字符串
     * @return
     */
    public static Boolean checkTargetStrIncludesAllValue(String targetStr,String checkStr){
        // 求交集
        List<String> coincideList = StrCommonUtil.stringSplitCoincide(targetStr, checkStr);
        List<String> checkList = StrCommonUtil.split(checkStr);
        // 如果交集的长度和需要检查字符串长度一致则包含 所有
        return coincideList.size()==checkList.size();
    }


}
