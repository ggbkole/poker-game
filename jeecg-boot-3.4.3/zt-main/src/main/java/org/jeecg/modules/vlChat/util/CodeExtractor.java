package org.jeecg.modules.vlChat.util;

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
            if (firstPart.length() >= 6 && firstPart.length() <= 15) {
                return firstPart;
            } else {
                // 取后一段字符串，用")"分割并返回第一段
                String secondPart = parts[1];
                String[] secondParts = secondPart.split("\\)");
                return secondParts.length > 0 ? secondParts[0] : "";
            }
        }
        // 如果分割后不足两部分，返回空字符串或根据需求处理
        return "";
    }


}