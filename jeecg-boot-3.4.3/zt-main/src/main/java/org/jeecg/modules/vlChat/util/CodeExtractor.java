package org.jeecg.modules.vlChat.util;

import org.apache.commons.lang.StringUtils;
import org.hsqldb.lib.StringUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CodeExtractor {

    /**
     * 提取目标编码
     * @param input 原始字符串
     * @return 匹配到的编码，没有则返回 null
     */
    public static String extractCode(String input) {
        // 检查输入是否为空
        if (input == null || input.isEmpty()) {
            return "";
        }
        // 按"-( "分割字符串
        String[] parts = input.split("-\\(");
        // 如果分割后至少有两部分
        if (parts.length >= 2) {
            String firstPart = parts[0];
            // 检查第一部分长度是否在6-15之间
            if (checkFh(firstPart)) {
                return firstPart;
            }else {
                // 取后一段字符串，用")"分割并返回第一段
                String secondPart = parts[1];
                String[] secondParts = secondPart.split("\\)");
                return secondParts.length > 0 ? secondParts[0] : "";
            }
        }
        // 直接根据 - 分割的情况
        String[] splitList = input.split("-");
        for (int i = 0; i < splitList.length; i++) {
            String item = splitList[i];
            // 检查当前项是否符合长度条件
            if (checkFh(item)) {
                // 检查下一项是否存在且长度为1，如果是则拼接
                if (i + 2 < splitList.length && splitList[i + 1].length() == 1  && splitList[i + 2].length() == 1) {
                    return item + "-" + splitList[i + 1] + "-"+splitList[i + 2];
                }else if (i + 1 < splitList.length && splitList[i + 1].length() == 1) {
                    return item + "-" + splitList[i + 1];
                } else {
                    return item;
                }
            }
        }


        // 如果分割后不足两部分，返回空字符串或根据需求处理
        return "";
    }

    /**
     * 试用于
     * @param input
     * @return
     */
    public static String extractCodeOcr(String input){
        if (input == null || input.isEmpty()) {
            return "";
        }
        // 定义需要替换的特殊字符正则表达式
        // 这里匹配非字母、非数字、非下划线的字符
        String regex = "[^a-zA-Z0-9()\\-+]";
        input = input.replaceAll(regex, "\n");
        String[] lines = input.split("\n");
        for (String line : lines) {
            line = line.replaceAll("\\s+", "");
            String value = extractCode(line);
            if (!validateString(value)){
                continue;
            }
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    public static boolean validateString(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        // 确保不包含中文
        String regex = "^[^\\u4e00-\\u9fa5]*$";
        return str.matches(regex);
    }


    /**
     * 字符串如果没带+号  必须在 6~15 之间  带了最多 20位
     * @param input
     * @return
     */
    private static boolean checkFh(String input) {
        boolean b1 = input.length() >= 6 && input.length() <= 15;
        boolean b2 = input.length()>=15 && input.length() <= 32 && input.contains("+");
        if (b1 || b2){
            return true;
        }
        return false;
    }

}