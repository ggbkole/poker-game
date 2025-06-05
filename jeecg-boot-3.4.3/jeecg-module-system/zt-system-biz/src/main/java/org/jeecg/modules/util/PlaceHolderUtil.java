package org.jeecg.modules.util;
import cn.hutool.core.bean.BeanUtil;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 占位符替换工具类
 * @Description: TODO
 * @author: XJQ
 * @date: 2022年01月12日 12:04
 */
public class PlaceHolderUtil {
    private static final Pattern pattern = Pattern.compile("\\$\\{.*?\\}");
    private static Matcher matcher;

    /**
     * 替换字符串占位符, 字符串中使用${key}表示占位符
     * 利用反射 自动获取对象属性值 (必须有get方法)
     *
     * @param sourceString 需要匹配的字符串
     * @param obj        参数对象
     * @return
     */
    public static <T> String replaceWithObject(String sourceString, T obj) {
        String targetString = sourceString;
        Matcher matcher = pattern.matcher(sourceString);

        while (matcher.find()) {
            String key = matcher.group();
            String holderName = key.substring(2, key.length() - 1).trim();
            Object value = null;

            if (obj instanceof Map) {
                // 如果是 Map 类型，直接使用 key 获取值
                value = ((Map<?, ?>) obj).get(holderName);
            } else {
                // 如果不是就转map
                Map<String, Object> map = BeanUtil.beanToMap(obj);
                value= map.get(holderName);
            }

            if (value != null) {
                targetString = targetString.replace(key, value.toString());
            }
        }
        return targetString;
    }

}
