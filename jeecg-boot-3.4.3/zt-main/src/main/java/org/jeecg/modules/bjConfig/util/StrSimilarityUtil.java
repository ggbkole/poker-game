package org.jeecg.modules.bjConfig.util;

import net.sf.saxon.value.Whitespace;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.util.StrCommonUtil;
import org.simmetrics.SetMetric;
import org.simmetrics.StringMetric;
import org.simmetrics.metrics.*;
import org.simmetrics.tokenizers.Tokenizer;
import org.simmetrics.tokenizers.Tokenizers;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 字符串相似度 工具类
 * @author 13603
 */
public class StrSimilarityUtil {

    // 2.Jaccard
    private static final double WEIGHT_JACCARD = 0.3;

    // 2.Dice
    private static final double WEIGHT_DICE = 0.3;

    // 3. 最长公共子序列
    private static final double WEIGHT_LCS = 0.4;


    /**
     * 带关键字的
     */
    private static final double WEIGHT_ALL = 0.6;
    private static final double WEIGHT_KEYWORD = 0.4;

    /**
     * 计算两个字符串相似度的算法
     * @param targetStr
     * @param sourceStr
     * @return
     */
    public static double calculateCombinedSimilarity(String targetStr, String sourceStr) {
        double jaccard = calculateJaccard(targetStr, sourceStr);
        double dice = calculateDice(targetStr, sourceStr);
        // 3. 最长公共子序列
        StringMetric lcsMetric = new LongestCommonSubsequence();
        float lcsScore = lcsMetric.compare(targetStr, sourceStr);
        // 加权计算综合得分
        return  (jaccard * WEIGHT_JACCARD) + (lcsScore * WEIGHT_LCS)+(dice*WEIGHT_DICE);
    }


    /**
     * 带关键字的匹配
     * @param targetStr
     * @param sourceStr
     * @param sourceKeyWork
     * @return
     */
    public static double calculateCombinedSimilarity(String targetStr, String sourceStr,String sourceKeyWork) {
        if (targetStr.equals(sourceStr)){
            return 1.0;
        }
        if (StringUtils.isBlank(sourceKeyWork)){
            return calculateCombinedSimilarity(targetStr,sourceStr);
        }
        List<String> sourceKeyWorks = StrCommonUtil.split(sourceKeyWork);
        Double keyWork = keyWorkCompare(targetStr, sourceKeyWorks);
        if (keyWork < 0.3){
            return calculateCombinedSimilarity(targetStr,sourceStr);
        }
        double all = calculateCombinedSimilarity(targetStr, sourceStr);
        // 加权计算综合得分
        return  (all * WEIGHT_ALL)+(keyWork * WEIGHT_KEYWORD);
    }

    /**
     * 带精准关键词的匹配
     * @param targetStr
     * @param sourceStr
     * @param likeKeyWork
     * @param preciseKeyWork
     * @return
     */
    public static double calculateCombinedSimilarityAndKeyWork(String targetStr, String sourceStr,String likeKeyWork,String preciseKeyWork) {
        // 如果精准的关键词没有匹配上 直接就是 匹配度为0.0
        Boolean b = similarityAndKeyWork(targetStr, preciseKeyWork);
        if (!b){
            return 0.0;
        }
        // 进入匹配
        return calculateCombinedSimilarity(targetStr,sourceStr,likeKeyWork);
    }

    /**
     * 是否包含精确关键词
     * @param targetStr
     * @param preciseKeyWork
     * @return
     */
    public static Boolean similarityAndKeyWork(String targetStr, String preciseKeyWork){
        List<String> preciseKeyWorks = StrCommonUtil.split(preciseKeyWork);
        if (preciseKeyWorks.isEmpty()){
            return true;
        }
        for (String keyWork : preciseKeyWorks) {
            boolean flag = targetStr.toLowerCase().contains(keyWork.toLowerCase());
            if (flag){
                return true;
            }
        }
        return false;
    }


    /**
     * 匹配是否包含所有关键词
     * @param targetStr
     * @param keyWorks
     * @return
     */
    private static Double keyWorkCompare(String targetStr,List<String> keyWorks){
        if (keyWorks==null || keyWorks.size()==0){
            return 0.0;
        }
        Integer count = 0;
        for (String keyWork : keyWorks) {
            String[] itemList = keyWork.split("/");
            for (String item : itemList) {
                boolean flag = targetStr.toLowerCase().contains(item.toLowerCase());
                if (flag){
                    count++;
                    break;
                }
            }
        }
        // 显式转换count为double
        return (double) count / keyWorks.size();
    }




    // 计算 Jaccard 相似度
    public static double calculateJaccard(String s1, String s2) {
        Set<Character> set1 = toCharSet(s1);
        Set<Character> set2 = toCharSet(s2);

        Set<Character> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<Character> union = new HashSet<>(set1);
        union.addAll(set2);

        return (double) intersection.size() / union.size();
    }

    // 计算 Dice 系数
    public static double calculateDice(String s1, String s2) {
        Set<Character> set1 = toCharSet(s1);
        Set<Character> set2 = toCharSet(s2);

        Set<Character> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        return (2.0 * intersection.size()) / (set1.size() + set2.size());
    }

    // 字符串转字符集合
    private static Set<Character> toCharSet(String s) {
        Set<Character> set = new HashSet<>();
        for (char c : s.toCharArray()) {
            set.add(c);
        }
        return set;
    }


    public static void main(String[] args) {
        double v = calculateCombinedSimilarity("S45C", "SUS440C", "SUS,440");
        System.out.println(v);
    }
}
