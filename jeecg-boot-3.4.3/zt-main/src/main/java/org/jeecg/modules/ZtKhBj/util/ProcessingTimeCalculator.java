package org.jeecg.modules.ZtKhBj.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 加工时长计算器
 * 根据总价格反推加工时长的工具类
 */
public class ProcessingTimeCalculator {

    /**
     * 根据总价格反推加工时长
     *
     * @param totalPrice 总费用(T)
     * @param materialCost 材料费(M)
     * @param heatTreatmentCost 热处理费(H)
     * @param surfaceTreatmentCost 表处费(S)
     * @param laborCost 人工费(L)
     * @param machineHourlyRate 机床单价(元/小时)(P)
     * @param taxRate 税率(r)，以小数表示(如0.1表示10%)
     * @param managementProfitRate 管理费&利润系数(k)，以小数表示(如0.2表示20%)
     * @return 加工时长(小时)
     * @throws IllegalArgumentException 当输入参数不合法时抛出
     *
     * 计算公式：
     * 加工时长t =  总费用 - (材料费+热处理费+表面处理费)(1+税率)（1+管理费和利润系数） / 机床单位加工成本*(1+税率+管理费利润系数)
     * 加工时长t = T-(M+H+S)(1+r)(1+k)  / P(1+r+k)
     */
    public static double calculateProcessingTime(
            double totalPrice,
            double materialCost,
            double heatTreatmentCost,
            double surfaceTreatmentCost,
            double laborCost,
            double machineHourlyRate,
            double taxRate,
            double managementProfitRate) {
        // 使用BigDecimal提高计算精度
        BigDecimal totalPriceBD = BigDecimal.valueOf(totalPrice);
        BigDecimal materialCostBD = BigDecimal.valueOf(materialCost);
        BigDecimal heatTreatmentCostBD = BigDecimal.valueOf(heatTreatmentCost);
        BigDecimal surfaceTreatmentCostBD = BigDecimal.valueOf(surfaceTreatmentCost);
        BigDecimal laborCostBD = BigDecimal.valueOf(laborCost);
        BigDecimal machineHourlyRateBD = BigDecimal.valueOf(machineHourlyRate);
        BigDecimal taxRateBD = BigDecimal.valueOf(taxRate);
        BigDecimal managementProfitRateBD = BigDecimal.valueOf(managementProfitRate);
        // 参数验证
        validateParameters(totalPriceBD, materialCostBD, heatTreatmentCostBD,
                surfaceTreatmentCostBD, laborCostBD, machineHourlyRateBD,
                taxRateBD, managementProfitRateBD);
        // 计算 (1 + r)
        BigDecimal onePlusTax = BigDecimal.ONE.add(taxRateBD);
        // 计算 (1 + k)
        BigDecimal onePlusManagement = BigDecimal.ONE.add(managementProfitRateBD);
        // 计算 (1 + r)(1 + k)
        BigDecimal taxManagementProduct = onePlusTax.multiply(onePlusManagement);
        // 计算 (M + H + S)
        BigDecimal mhsSum = materialCostBD.add(heatTreatmentCostBD).add(surfaceTreatmentCostBD);
        // 计算 (M + H + S)(1 + r)(1 + k)
        BigDecimal mhsProduct = mhsSum.multiply(taxManagementProduct);
        // 计算 L * k
        BigDecimal laborManagementProduct = laborCostBD.multiply(managementProfitRateBD);
        // 计算分子部分: T - L*k - (M + H + S)(1 + r)(1 + k)
        BigDecimal numerator = totalPriceBD.subtract(laborManagementProduct).subtract(mhsProduct);
        // 计算分母部分: P*(1 + r)(1 + k)
        BigDecimal denominator = machineHourlyRateBD.multiply(taxManagementProduct);
        // 计算最终结果: 分子 / 分母
        BigDecimal processingTime = numerator.divide(denominator, 4, RoundingMode.HALF_UP);
        return processingTime.doubleValue();
    }

    /**
     * 根据总价格反推加工时长
     *
     * @param totalPrice 总费用(T)
     * @param materialCost 材料费(M)
     * @param heatTreatmentCost 热处理费(H)
     * @param surfaceTreatmentCost 表处费(S)
     * @param laborCost 人工费(L)
     * @param machineHourlyRate 机床单价(元/小时)(P)
     * @param taxRate 税率(r)，以小数表示(如0.1表示10%)
     * @param managementProfitRate 管理费&利润系数(k)，以小数表示(如0.2表示20%)
     * @return 加工时长分钟
     * @throws IllegalArgumentException 当输入参数不合法时抛出
     */
    public static double calculateProcessingMinuteTime(double totalPrice,
                                                       double materialCost,
                                                       double heatTreatmentCost,
                                                       double surfaceTreatmentCost,
                                                       double laborCost,
                                                       double machineHourlyRate,
                                                       double taxRate,
                                                       double managementProfitRate){
        double v = calculateProcessingTime(totalPrice, materialCost, heatTreatmentCost, surfaceTreatmentCost, laborCost, machineHourlyRate, taxRate, managementProfitRate);
        return v*60;
    }

    /**
     * 根据总价格反推加工时长
     *
     * @param totalPrice 总费用(T)
     * @param materialCost 材料费(M)
     * @param heatTreatmentCost 热处理费(H)
     * @param surfaceTreatmentCost 表处费(S)
     * @param laborCost 人工费(L)
     * @param machineHourlyRate 机床单价(元/小时)(P)
     * @param taxRate 税率(r)，以小数表示(如0.1表示10%)
     * @param managementProfitRate 管理费&利润系数(k)，以小数表示(如0.2表示20%)
     * @return 加工时长(秒)
     * @throws IllegalArgumentException 当输入参数不合法时抛出
     */
    public static double calculateProcessingSecondsTime(double totalPrice,
                                                       double materialCost,
                                                       double heatTreatmentCost,
                                                       double surfaceTreatmentCost,
                                                       double laborCost,
                                                       double machineHourlyRate,
                                                       double taxRate,
                                                       double managementProfitRate){
        double v = calculateProcessingTime(totalPrice, materialCost, heatTreatmentCost, surfaceTreatmentCost, laborCost, machineHourlyRate, taxRate, managementProfitRate);
        return v*3600;
    }



    /**
     * 参数验证
     */
    private static void validateParameters(BigDecimal... params) {
        // 验证所有金额不能为负数
        for (BigDecimal param : params) {
            if (param.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("参数不能为负数: " + param);
            }
        }

        // 特别验证机床单价不能为零
        if (params[5].compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("机床单价不能为零");
        }
    }

    /**
     * 示例用法
     */
    public static void main(String[] args) {
        // 示例参数
        double totalPrice = 39.44;            // 总费用
        double materialCost = 8.70;           // 材料费
        double heatTreatmentCost = 0.0;       // 热处理费
        double surfaceTreatmentCost = 6.20;   // 表处费
        double laborCost = 0;                 // 人工费
        double machineHourlyRate = 66;        // 	机床单价(元/小时) × 真实加工时长系数 × (精度系数 × 粗糙度系数)
        double taxRate = 0.08;                // 税率8%
        double managementRate = 0.02;         // 管理利润系数2%

        try {
            double time = calculateProcessingMinuteTime(
                    totalPrice,
                    materialCost,
                    heatTreatmentCost,
                    surfaceTreatmentCost,
                    laborCost,
                    machineHourlyRate,
                    taxRate,
                    managementRate
            );

            System.out.printf("根据总价格 %.2f 元，计算得到加工时长为: %.2f 分钟%n", totalPrice, time);
        } catch (IllegalArgumentException e) {
            System.err.println("计算失败: " + e.getMessage());
        }
    }

}
