package org.jeecg.modules.external.test;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 简化版BOM表去重工具 - 只提取E列数据并去重
 *
 * @author aixl
 * @date 2025-10-25
 */
@Slf4j
public class SimpleBomDeduplication {

    /**
     * 默认过滤规则: 排除纯数字乘法表达式(如 42*22.3*15.36)
     * 匹配规则: 只包含数字、小数点、*符号、空格的数据
     * 不会匹配: 23*22*5黑色棉绒, M8*20螺丝 等包含文字的规格数据
     */
    private static final String DEFAULT_FILTER_REGEX = "^[\\d\\s.*]+$";

    /**
     * 纯符号过滤规则: 排除只包含符号的数据(如 / . - _ 等)
     * 匹配规则: 只包含标点符号、空格、特殊字符,不包含字母和数字
     */
    private static final String SYMBOL_ONLY_REGEX = "^[\\p{Punct}\\s]+$";

    /**
     * 数据过滤正则表达式(null表示不过滤)
     */
    private static String dataFilterRegex = DEFAULT_FILTER_REGEX;

    /**
     * 是否启用纯符号过滤(默认启用)
     */
    private static boolean enableSymbolFilter = true;

    /**
     * 设置数据过滤正则表达式
     * @param regex 正则表达式,匹配的数据将被排除(null表示不过滤)
     */
    public static void setDataFilterRegex(String regex) {
        dataFilterRegex = regex;
        log.info("已设置数据过滤规则: {}", regex == null ? "不过滤" : regex);
    }

    /**
     * 设置是否启用纯符号过滤
     * @param enable true=启用, false=禁用
     */
    public static void setEnableSymbolFilter(boolean enable) {
        enableSymbolFilter = enable;
        log.info("纯符号过滤: {}", enable ? "已启用" : "已禁用");
    }

    /**
     * 重置为默认过滤规则
     */
    public static void resetFilterRegex() {
        dataFilterRegex = DEFAULT_FILTER_REGEX;
        enableSymbolFilter = true;
        log.info("已重置为默认过滤规则: {} + 纯符号过滤", DEFAULT_FILTER_REGEX);
    }

    /**
     * 禁用数据过滤
     */
    public static void disableFilter() {
        dataFilterRegex = null;
        enableSymbolFilter = false;
        log.info("已禁用所有数据过滤");
    }

    /**
     * 检查数据是否应该被过滤
     * @param value 数据值
     * @return true=应该过滤(不保留), false=保留
     */
    private static boolean shouldFilter(String value) {
        if (value == null || value.trim().isEmpty()) {
            return true; // 空值直接过滤
        }

        String trimmedValue = value.trim();

        // 检查纯符号过滤
        if (enableSymbolFilter && trimmedValue.matches(SYMBOL_ONLY_REGEX)) {
            log.debug("过滤纯符号数据: {}", trimmedValue);
            return true;
        }

        // 检查自定义正则过滤
        if (dataFilterRegex != null && trimmedValue.matches(dataFilterRegex)) {
            return true;
        }

        return false;
    }

    /**
     * 批量处理文件夹内所有.xls文件 - 合并去重(多线程版本)
     * 将文件夹内所有.xls文件的E列数据合并到一起,统一去重
     *
     * @param folderPath 文件夹路径
     * @param outputPath 输出文件路径(null=自动生成)
     * @param threadCount 线程数(推荐4-8)
     * @return 保存后的文件路径
     */
    public static String batchProcessFolderParallel(String folderPath, String outputPath, int threadCount) {
        log.info("========== 开始批量处理(多线程模式) ==========");
        log.info("文件夹路径: {}", folderPath);
        log.info("线程数: {}", threadCount);

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            log.error("文件夹不存在或不是目录: {}", folderPath);
            return null;
        }

        File[] files = folder.listFiles((dir, name) -> {
            String lowerName = name.toLowerCase();
            if (name.startsWith("~$")) {
                return false;
            }
            return lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx");
        });

        if (files == null || files.length == 0) {
            log.warn("文件夹内没有找到.xls/.xlsx文件");
            return null;
        }

        log.info("找到{}个Excel文件(.xls/.xlsx),开始多线程处理...", files.length);

        // 创建线程池
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        // 线程安全的统计变量
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        AtomicInteger totalRowsRead = new AtomicInteger(0);
        AtomicInteger filteredCount = new AtomicInteger(0);

        // 线程安全的结果集合
        ConcurrentHashMap<String, String> allUniqueValuesMap = new ConcurrentHashMap<>();

        // 进度跟踪
        AtomicInteger processedCount = new AtomicInteger(0);
        int totalFiles = files.length;

        // 提交任务
        List<Future<?>> futures = new ArrayList<>();
        for (File file : files) {
            Future<?> future = executor.submit(() -> {
                try {
                    Object[] result = extractColumnEWithFilter(file.getAbsolutePath());
                    @SuppressWarnings("unchecked")
                    Set<String> fileData = (Set<String>) result[0];
                    int fileFiltered = (int) result[1];

                    // 合并数据
                    for (String value : fileData) {
                        allUniqueValuesMap.put(value, value);
                    }

                    totalRowsRead.addAndGet(fileData.size());
                    filteredCount.addAndGet(fileFiltered);
                    successCount.incrementAndGet();

                    // 进度显示(每100个文件显示一次)
                    int current = processedCount.incrementAndGet();
                    if (current % 100 == 0 || current == totalFiles) {
                        int percent = (current * 100) / totalFiles;
                        log.info("进度: {}/{} ({}%), 已提取{}条数据",
                                current, totalFiles, percent, totalRowsRead.get());
                    }

                } catch (Exception e) {
                    failCount.incrementAndGet();
                    processedCount.incrementAndGet();
                    log.debug("读取文件失败: {}", file.getName());
                }
            });
            futures.add(future);
        }

        // 等待所有任务完成
        log.info("正在处理,请稍候...");
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                log.error("任务执行失败", e);
            }
        }

        // 关闭线程池
        executor.shutdown();

        // 转换为LinkedHashSet保持顺序
        Set<String> allUniqueValues = new LinkedHashSet<>(allUniqueValuesMap.keySet());

        log.info("\n========== 数据合并完成 ==========");
        log.info("处理文件数: {}/{}", successCount.get(), files.length);
        if (failCount.get() > 0) {
            log.warn("失败文件数: {}", failCount.get());
        }
        log.info("总读取数据: {}条", totalRowsRead.get());
        if (filteredCount.get() > 0) {
            log.info("过滤数据: {}条", filteredCount.get());
        }
        log.info("去重后数据: {}条", allUniqueValues.size());
        log.info("去除重复: {}条", totalRowsRead.get() - allUniqueValues.size());

        if (allUniqueValues.isEmpty()) {
            log.warn("没有提取到任何数据!");
            return null;
        }

        // 生成输出路径(复用原有逻辑)
        if (outputPath == null || outputPath.trim().isEmpty()) {
            String folderName = folder.getName();
            String parentPath = folder.getParent();
            if (parentPath == null) {
                parentPath = folderPath;
            }
            outputPath = parentPath + File.separator + folderName + "_合并去重.xls";
        }

        // 保存结果
        try {
            saveToExcel(allUniqueValues, outputPath, true);
            log.info("\n========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);
            return outputPath;
        } catch (FileNotFoundException e) {
            if (outputPath.startsWith("\\\\")) {
                log.warn("网络路径保存失败,尝试保存到本地桌面...");
                String localPath = System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
                String fileName = new File(outputPath).getName();
                String localOutputPath = localPath + fileName;
                try {
                    saveToExcel(allUniqueValues, localOutputPath, true);
                    log.info("\n========== 处理完成(已保存到本地) ==========");
                    log.info("保存路径: {}", localOutputPath);
                    log.warn("原网络路径不可访问,文件已保存到桌面");
                    return localOutputPath;
                } catch (Exception ex) {
                    log.error("保存到本地也失败", ex);
                    return null;
                }
            } else {
                log.error("保存文件失败", e);
                return null;
            }
        } catch (Exception e) {
            log.error("保存文件失败", e);
            return null;
        }
    }

    /**
     * 批量处理文件夹内所有.xls文件 - 合并去重
     * 将文件夹内所有.xls文件的E列数据合并到一起,统一去重
     *
     * @param folderPath 文件夹路径
     * @return 保存后的文件路径
     */
    public static String batchProcessFolder(String folderPath) {
        return batchProcessFolder(folderPath, null);
    }

    /**
     * 批量处理文件夹内所有.xls文件 - 合并去重
     *
     * @param folderPath 文件夹路径
     * @param outputPath 输出文件路径(null=自动生成)
     * @return 保存后的文件路径
     */
    public static String batchProcessFolder(String folderPath, String outputPath) {
        log.info("========== 开始批量处理(合并去重模式) ==========");
        log.info("文件夹路径: {}", folderPath);

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            log.error("文件夹不存在或不是目录: {}", folderPath);
            return null;
        }

        File[] files = folder.listFiles((dir, name) -> {
            String lowerName = name.toLowerCase();
            // 排除Excel临时文件(~$开头)
            if (name.startsWith("~$")) {
                return false;
            }
            return lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx");
        });

        if (files == null || files.length == 0) {
            log.warn("文件夹内没有找到.xls/.xlsx文件");
            return null;
        }

        log.info("找到{}个Excel文件(.xls/.xlsx),开始合并提取E列数据...", files.length);

        // 使用LinkedHashSet合并所有文件的E列数据并去重
        Set<String> allUniqueValues = new LinkedHashSet<>();
        int totalRowsRead = 0;
        int filteredCount = 0;
        int successCount = 0;

        for (File file : files) {
            log.info("读取文件: {}", file.getName());
            try {
                // 提取该文件的E列数据
                Object[] result = extractColumnEWithFilter(file.getAbsolutePath());
                @SuppressWarnings("unchecked")
                Set<String> fileData = (Set<String>) result[0];
                int fileFiltered = (int) result[1];

                int beforeSize = allUniqueValues.size();
                allUniqueValues.addAll(fileData);
                int afterSize = allUniqueValues.size();

                totalRowsRead += fileData.size();
                filteredCount += fileFiltered;
                successCount++;
                log.info("✅ 文件: {}, 提取{}条{}, 新增{}条数据",
                        file.getName(), fileData.size(),
                        fileFiltered > 0 ? "(过滤" + fileFiltered + "条)" : "",
                        afterSize - beforeSize);
            } catch (Exception e) {
                log.error("❌ 读取文件失败: {}", file.getName(), e);
            }
        }

        log.info("\n========== 数据合并完成 ==========");
        log.info("处理文件数: {}/{}", successCount, files.length);
        log.info("总读取数据: {}条", totalRowsRead);
        if (filteredCount > 0) {
            log.info("过滤数据: {}条", filteredCount);
        }
        log.info("去重后数据: {}条", allUniqueValues.size());
        log.info("去除重复: {}条", totalRowsRead - allUniqueValues.size());

        if (allUniqueValues.isEmpty()) {
            log.warn("没有提取到任何数据!");
            return null;
        }

        // 生成输出路径
        if (outputPath == null || outputPath.trim().isEmpty()) {
            String folderName = folder.getName();
            String parentPath = folder.getParent();
            if (parentPath == null) {
                parentPath = folderPath;
            }
            outputPath = parentPath + File.separator + folderName + "_合并去重.xls";
        } else {
            // 判断是否为文件夹
            File outputFile = new File(outputPath);
            if (outputFile.isDirectory()) {
                // 是文件夹,生成文件名
                String folderName = folder.getName();
                outputPath = outputPath + File.separator + folderName + "_合并去重.xls";
            } else if (!outputPath.toLowerCase().endsWith(".xls")) {
                // 不是文件夹但没有扩展名,先判断父目录是否存在
                File parentDir = outputFile.getParentFile();
                if (parentDir != null && parentDir.isDirectory()) {
                    // 父目录存在,当作文件名,添加扩展名
                    outputPath = outputPath + ".xls";
                } else {
                    // 父目录不存在,可能是文件夹路径
                    if (!outputFile.exists()) {
                        outputFile.mkdirs();
                    }
                    String folderName = folder.getName();
                    outputPath = outputPath + File.separator + folderName + "_合并去重.xls";
                }
            }
        }

        // 保存结果
        try {
            saveToExcel(allUniqueValues, outputPath, true);
            log.info("\n========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);
            return outputPath;
        } catch (FileNotFoundException e) {
            // 网络路径保存失败,尝试保存到本地
            if (outputPath.startsWith("\\\\")) {
                log.warn("网络路径保存失败: {}", e.getMessage());
                log.info("尝试保存到本地桌面...");

                String localPath = System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
                String fileName = new File(outputPath).getName();
                String localOutputPath = localPath + fileName;

                try {
                    saveToExcel(allUniqueValues, localOutputPath, true);
                    log.info("\n========== 处理完成(已保存到本地) ==========");
                    log.info("保存路径: {}", localOutputPath);
                    log.warn("原网络路径不可访问,文件已保存到桌面,请手动复制到目标位置");
                    return localOutputPath;
                } catch (Exception ex) {
                    log.error("保存到本地也失败", ex);
                    return null;
                }
            } else {
                log.error("保存文件失败", e);
                return null;
            }
        } catch (Exception e) {
            log.error("保存文件失败", e);
            return null;
        }
    }

    /**
     * 提取单个文件的E列数据(从 E5开始) - 带过滤统计
     * 支持.xls和.xlsx格式
     * @return Object[]{Set<String> 数据集, int 过滤数量}
     */
    private static Object[] extractColumnEWithFilter(String filePath) throws Exception {
        Set<String> uniqueValues = new LinkedHashSet<>();
        int filteredCount = 0;

        // 根据文件扩展名选择合适的Workbook
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = openWorkbook(filePath, fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            int startRow = 4;  // 从第5行开始(E5)
            int columnE = 4;   // E列索引
            int emptyCount = 0;
            int maxEmpty = 10;

            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    emptyCount++;
                    if (emptyCount >= maxEmpty) {
                        break;
                    }
                    continue;
                }

                Cell cell = row.getCell(columnE);
                String value = getCellValue(cell);

                if (value == null || value.trim().isEmpty()) {
                    emptyCount++;
                    if (emptyCount >= maxEmpty) {
                        break;
                    }
                    continue;
                }

                emptyCount = 0;
                String trimmedValue = value.trim();

                // 应用过滤规则
                if (shouldFilter(trimmedValue)) {
                    filteredCount++;
                    log.debug("过滤数据: {}", trimmedValue);
                    continue;
                }

                uniqueValues.add(trimmedValue);
            }
        }

        return new Object[]{uniqueValues, filteredCount};
    }

    /**
     * 提取单个文件的E列数据(从 E5开始) - 兼容旧方法
     * 支持.xls和.xlsx格式
     */
    private static Set<String> extractColumnE(String filePath) throws Exception {
        Set<String> uniqueValues = new LinkedHashSet<>();

        // 根据文件扩展名选择合适的Workbook
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = openWorkbook(filePath, fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            int startRow = 4;  // 从第5行开始(E5)
            int columnE = 4;   // E列索引
            int emptyCount = 0;
            int maxEmpty = 10;

            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    emptyCount++;
                    if (emptyCount >= maxEmpty) {
                        break;
                    }
                    continue;
                }

                Cell cell = row.getCell(columnE);
                String value = getCellValue(cell);

                if (value == null || value.trim().isEmpty()) {
                    emptyCount++;
                    if (emptyCount >= maxEmpty) {
                        break;
                    }
                    continue;
                }

                emptyCount = 0;
                String trimmedValue = value.trim();

                // 应用过滤规则
                if (shouldFilter(trimmedValue)) {
                    continue;
                }

                uniqueValues.add(trimmedValue);
            }
        }

        return uniqueValues;
    }

    /**
     * 根据多个关键词匹配文件夹并处理(单线程)
     *
     * @param parentPath 父级路径
     * @param folderKeywords 文件夹名关键词数组(开头匹配)
     * @param outputPath 输出文件路径(null=自动生成)
     * @return 保存后的文件路径
     */
    public static String processFolderByKeywords(String parentPath, String[] folderKeywords, String outputPath) {
        log.info("========== 开始匹配文件夹(多关键词模式) ==========");
        log.info("父级路径: {}", parentPath);
        log.info("关键词数量: {}", folderKeywords.length);
        log.info("关键词列表: {}", String.join(", ", folderKeywords));

        File parent = new File(parentPath);
        if (!parent.exists() || !parent.isDirectory()) {
            log.error("父级路径不存在或不是目录: {}", parentPath);
            return null;
        }

        // 匹配文件夹 - 支持多个关键词
        File[] matchedFolders = parent.listFiles((dir, name) -> {
            File f = new File(dir, name);
            if (!f.isDirectory()) {
                return false;
            }
            // 检查是否匹配任意一个关键词
            String lowerName = name.toLowerCase();
            for (String keyword : folderKeywords) {
                if (lowerName.startsWith(keyword.toLowerCase())) {
                    return true;
                }
            }
            return false;
        });

        if (matchedFolders == null || matchedFolders.length == 0) {
            log.warn("未找到匹配的文件夹: {}", String.join(", ", folderKeywords));
            return null;
        }

        log.info("共匹配到 {} 个文件夹:", matchedFolders.length);
        for (File f : matchedFolders) {
            log.info("  - {}", f.getName());
        }

        // 合并所有匹配文件夹的数据
        Set<String> allUniqueValues = new LinkedHashSet<>();
        int totalFiles = 0;
        int totalRowsRead = 0;
        int totalFilteredCount = 0;

        for (File folder : matchedFolders) {
            log.info("\n处理文件夹: {}", folder.getName());

            File[] files = folder.listFiles((dir, name) -> {
                String lowerName = name.toLowerCase();
                if (name.startsWith("~$")) {
                    return false;
                }
                return lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx");
            });

            if (files == null || files.length == 0) {
                log.warn("文件夹 {} 内没有.xls/.xlsx文件", folder.getName());
                continue;
            }

            log.info("找到{}个Excel文件(.xls/.xlsx)", files.length);

            for (File file : files) {
                log.info("读取文件: {}", file.getName());
                try {
                    Object[] result = extractColumnEWithFilter(file.getAbsolutePath());
                    @SuppressWarnings("unchecked")
                    Set<String> fileData = (Set<String>) result[0];
                    int fileFiltered = (int) result[1];

                    int beforeSize = allUniqueValues.size();
                    allUniqueValues.addAll(fileData);
                    int afterSize = allUniqueValues.size();

                    totalRowsRead += fileData.size();
                    totalFilteredCount += fileFiltered;
                    totalFiles++;
                    log.info("✅ 文件: {}, 提取{}条{}, 新增{}条数据",
                            file.getName(), fileData.size(),
                            fileFiltered > 0 ? "(过滤" + fileFiltered + "条)" : "",
                            afterSize - beforeSize);
                } catch (Exception e) {
                    log.error("❌ 读取文件失败: {}", file.getName(), e);
                }
            }
        }

        log.info("\n========== 数据合并完成 ==========");
        log.info("处理文件夹数: {}", matchedFolders.length);
        log.info("处理文件数: {}", totalFiles);
        log.info("总读取数据: {}条", totalRowsRead);
        if (totalFilteredCount > 0) {
            log.info("过滤数据: {}条", totalFilteredCount);
        }
        log.info("去重后数据: {}条", allUniqueValues.size());
        log.info("去除重复: {}条", totalRowsRead - allUniqueValues.size());

        if (allUniqueValues.isEmpty()) {
            log.warn("没有提取到任何数据!");
            return null;
        }

        // 生成输出路径
        if (outputPath == null || outputPath.trim().isEmpty()) {
            String outputName = folderKeywords.length == 1 ? folderKeywords[0] : String.join("_", folderKeywords);
            outputPath = parentPath + File.separator + outputName + "_合并去重.xls";
        } else {
            // 确保输出路径有正确的扩展名
            outputPath = ensureExcelExtension(outputPath, folderKeywords);
        }

        // 保存结果
        try {
            saveToExcel(allUniqueValues, outputPath, true);
            log.info("\n========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);
            return outputPath;
        } catch (FileNotFoundException e) {
            if (outputPath.startsWith("\\\\")) {
                log.warn("网络路径保存失败,尝试保存到本地桌面...");
                String localPath = System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
                String fileName = new File(outputPath).getName();
                String localOutputPath = localPath + fileName;
                try {
                    saveToExcel(allUniqueValues, localOutputPath, true);
                    log.info("\n========== 处理完成(已保存到本地) ==========");
                    log.info("保存路径: {}", localOutputPath);
                    log.warn("原网络路径不可访问,文件已保存到桌面");
                    return localOutputPath;
                } catch (Exception ex) {
                    log.error("保存到本地也失败", ex);
                    return null;
                }
            } else {
                log.error("保存文件失败", e);
                return null;
            }
        } catch (Exception e) {
            log.error("保存文件失败", e);
            return null;
        }
    }

    /**
     * 根据多个关键词匹配文件夹并处理(多线程)
     *
     * @param parentPath 父级路径
     * @param folderKeywords 文件夹名关键词数组
     * @param outputPath 输出文件路径
     * @param threadCount 线程数
     * @return 保存后的文件路径
     */
    public static String processFolderByKeywordsParallel(String parentPath, String[] folderKeywords, String outputPath, int threadCount) {
        log.info("========== 开始匹配文件夹(多关键词+多线程模式) ==========");
        log.info("父级路径: {}", parentPath);
        log.info("关键词数量: {}", folderKeywords.length);
        log.info("关键词列表: {}", String.join(", ", folderKeywords));
        log.info("线程数: {}", threadCount);

        File parent = new File(parentPath);
        if (!parent.exists() || !parent.isDirectory()) {
            log.error("父级路径不存在或不是目录: {}", parentPath);
            return null;
        }

        // 匹配文件夹 - 支持多个关键词
        File[] matchedFolders = parent.listFiles((dir, name) -> {
            File f = new File(dir, name);
            if (!f.isDirectory()) {
                return false;
            }
            String lowerName = name.toLowerCase();
            for (String keyword : folderKeywords) {
                if (lowerName.startsWith(keyword.toLowerCase())) {
                    return true;
                }
            }
            return false;
        });

        if (matchedFolders == null || matchedFolders.length == 0) {
            log.warn("未找到匹配的文件夹: {}", String.join(", ", folderKeywords));
            return null;
        }

        log.info("共匹配到 {} 个文件夹:", matchedFolders.length);
        for (File f : matchedFolders) {
            log.info("  - {}", f.getName());
        }

        // 收集所有文件
        List<File> allFiles = new ArrayList<>();
        for (File folder : matchedFolders) {
            File[] files = folder.listFiles((dir, name) -> {
                String lowerName = name.toLowerCase();
                if (name.startsWith("~$")) {
                    return false;
                }
                return lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx");
            });

            if (files != null && files.length > 0) {
                for (File f : files) {
                    allFiles.add(f);
                }
            }
        }

        if (allFiles.isEmpty()) {
            log.warn("所有匹配文件夹内都没有.xls/.xlsx文件");
            return null;
        }

        log.info("总计找到{}个Excel文件,开始多线程处理...", allFiles.size());

        // 使用多线程处理(复用现有逻辑)
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        AtomicInteger totalRowsRead = new AtomicInteger(0);
        AtomicInteger filteredCount = new AtomicInteger(0);
        AtomicInteger processedCount = new AtomicInteger(0);

        ConcurrentHashMap<String, String> allUniqueValuesMap = new ConcurrentHashMap<>();

        int totalFiles = allFiles.size();
        List<Future<?>> futures = new ArrayList<>();

        for (File file : allFiles) {
            Future<?> future = executor.submit(() -> {
                try {
                    Object[] result = extractColumnEWithFilter(file.getAbsolutePath());
                    @SuppressWarnings("unchecked")
                    Set<String> fileData = (Set<String>) result[0];
                    int fileFiltered = (int) result[1];

                    for (String value : fileData) {
                        allUniqueValuesMap.put(value, value);
                    }

                    totalRowsRead.addAndGet(fileData.size());
                    filteredCount.addAndGet(fileFiltered);
                    successCount.incrementAndGet();

                    int current = processedCount.incrementAndGet();
                    if (current % 100 == 0 || current == totalFiles) {
                        int percent = (current * 100) / totalFiles;
                        log.info("进度: {}/{} ({}%), 已提取{}条数据",
                                current, totalFiles, percent, totalRowsRead.get());
                    }

                } catch (Exception e) {
                    failCount.incrementAndGet();
                    processedCount.incrementAndGet();
                    log.debug("读取文件失败: {}", file.getName());
                }
            });
            futures.add(future);
        }

        log.info("正在处理,请稍候...");
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                log.error("任务执行失败", e);
            }
        }

        executor.shutdown();

        Set<String> allUniqueValues = new LinkedHashSet<>(allUniqueValuesMap.keySet());

        log.info("\n========== 数据合并完成 ==========");
        log.info("处理文件夹数: {}", matchedFolders.length);
        log.info("处理文件数: {}", successCount.get());
        if (failCount.get() > 0) {
            log.warn("失败文件数: {}", failCount.get());
        }
        log.info("总读取数据: {}条", totalRowsRead.get());
        if (filteredCount.get() > 0) {
            log.info("过滤数据: {}条", filteredCount.get());
        }
        log.info("去重后数据: {}条", allUniqueValues.size());
        log.info("去除重复: {}条", totalRowsRead.get() - allUniqueValues.size());

        if (allUniqueValues.isEmpty()) {
            log.warn("没有提取到任何数据!");
            return null;
        }

        // 生成输出路径
        if (outputPath == null || outputPath.trim().isEmpty()) {
            String outputName = folderKeywords.length == 1 ? folderKeywords[0] : String.join("_", folderKeywords);
            outputPath = parentPath + File.separator + outputName + "_合并去重.xls";
        } else {
            // 确保输出路径有正确的扩展名
            outputPath = ensureExcelExtension(outputPath, folderKeywords);
        }

        // 保存结果
        try {
            saveToExcel(allUniqueValues, outputPath, true);
            log.info("\n========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);
            return outputPath;
        } catch (FileNotFoundException e) {
            if (outputPath.startsWith("\\\\")) {
                log.warn("网络路径保存失败,尝试保存到本地桌面...");
                String localPath = System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
                String fileName = new File(outputPath).getName();
                String localOutputPath = localPath + fileName;
                try {
                    saveToExcel(allUniqueValues, localOutputPath, true);
                    log.info("\n========== 处理完成(已保存到本地) ==========");
                    log.info("保存路径: {}", localOutputPath);
                    log.warn("原网络路径不可访问,文件已保存到桌面");
                    return localOutputPath;
                } catch (Exception ex) {
                    log.error("保存到本地也失败", ex);
                    return null;
                }
            } else {
                log.error("保存文件失败", e);
                return null;
            }
        } catch (Exception e) {
            log.error("保存文件失败", e);
            return null;
        }
    }

    /**
     * 确保输出路径有Excel扩展名
     * @param outputPath 原始输出路径
     * @param folderKeywords 文件夹关键词数组(用于生成默认文件名)
     * @return 修正后的路径
     */
    private static String ensureExcelExtension(String outputPath, String[] folderKeywords) {
        // 已经有.xls或.xlsx扩展名,直接返回
        if (outputPath.toLowerCase().endsWith(".xls") || outputPath.toLowerCase().endsWith(".xlsx")) {
            return outputPath;
        }

        File outFile = new File(outputPath);

        // 判断是否为已存在的目录
        if (outFile.exists() && outFile.isDirectory()) {
            // 是目录,在目录下生成文件
            String outputName = folderKeywords.length == 1
                    ? folderKeywords[0]
                    : String.join("_", folderKeywords);
            String result = outputPath + File.separator + outputName + "_合并去重.xls";
            log.info("路径为目录,自动生成文件名: {}", result);
            return result;
        }

        // 不是目录,当作文件名处理
        // 检查父目录是否存在
        File parentDir = outFile.getParentFile();
        if (parentDir == null || !parentDir.exists()) {
            log.warn("父目录不存在: {}, 尝试创建...", parentDir);
            if (parentDir != null) {
                parentDir.mkdirs();
            }
        }

        // 自动添加.xls扩展名
        String result = outputPath + ".xls";
        log.info("路径缺少扩展名,自动添加: {} → {}", outputPath, result);
        return result;
    }

    /**
     * 根据关键词匹配文件夹并处理(多线程版本)
     *
     * @param parentPath 父级路径
     * @param folderKeyword 文件夹名关键词(开头匹配)
     * @param outputPath 输出文件路径(null=自动生成)
     * @return 保存后的文件路径
     */
    public static String processFolderByKeywordParallel(String parentPath, String folderKeyword, String outputPath, int threadCount) {
        log.info("========== 开始匹配文件夹(多线程模式) ==========");
        log.info("父级路径: {}", parentPath);
        log.info("文件夹关键词: {}", folderKeyword);
        log.info("线程数: {}", threadCount);

        File parent = new File(parentPath);
        if (!parent.exists() || !parent.isDirectory()) {
            log.error("父级路径不存在或不是目录: {}", parentPath);
            return null;
        }

        // 匹配文件夹
        File[] matchedFolders = parent.listFiles((dir, name) -> {
            File f = new File(dir, name);
            return f.isDirectory() && name.toLowerCase().startsWith(folderKeyword.toLowerCase());
        });

        if (matchedFolders == null || matchedFolders.length == 0) {
            log.warn("未找到匹配的文件夹: {}", folderKeyword);
            return null;
        }

        log.info("共匹配到 {} 个文件夹:", matchedFolders.length);
        for (File f : matchedFolders) {
            log.info("  - {}", f.getName());
        }

        // 收集所有文件
        List<File> allFiles = new ArrayList<>();
        for (File folder : matchedFolders) {
            File[] files = folder.listFiles((dir, name) -> {
                String lowerName = name.toLowerCase();
                if (name.startsWith("~$")) {
                    return false;
                }
                return lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx");
            });

            if (files != null && files.length > 0) {
                for (File f : files) {
                    allFiles.add(f);
                }
            }
        }

        if (allFiles.isEmpty()) {
            log.warn("所有匹配文件夹内都没有.xls/.xlsx文件");
            return null;
        }

        log.info("总计找到{}个Excel文件,开始多线程处理...", allFiles.size());

        // 使用多线程处理
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        AtomicInteger totalRowsRead = new AtomicInteger(0);
        AtomicInteger filteredCount = new AtomicInteger(0);
        AtomicInteger processedCount = new AtomicInteger(0);

        ConcurrentHashMap<String, String> allUniqueValuesMap = new ConcurrentHashMap<>();

        int totalFiles = allFiles.size();
        List<Future<?>> futures = new ArrayList<>();

        for (File file : allFiles) {
            Future<?> future = executor.submit(() -> {
                try {
                    Object[] result = extractColumnEWithFilter(file.getAbsolutePath());
                    @SuppressWarnings("unchecked")
                    Set<String> fileData = (Set<String>) result[0];
                    int fileFiltered = (int) result[1];

                    for (String value : fileData) {
                        allUniqueValuesMap.put(value, value);
                    }

                    totalRowsRead.addAndGet(fileData.size());
                    filteredCount.addAndGet(fileFiltered);
                    successCount.incrementAndGet();

                    int current = processedCount.incrementAndGet();
                    if (current % 100 == 0 || current == totalFiles) {
                        int percent = (current * 100) / totalFiles;
                        log.info("进度: {}/{} ({}%), 已提取{}条数据",
                                current, totalFiles, percent, totalRowsRead.get());
                    }

                } catch (Exception e) {
                    failCount.incrementAndGet();
                    processedCount.incrementAndGet();
                    log.debug("读取文件失败: {}", file.getName());
                }
            });
            futures.add(future);
        }

        log.info("正在处理,请稍候...");
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                log.error("任务执行失败", e);
            }
        }

        executor.shutdown();

        Set<String> allUniqueValues = new LinkedHashSet<>(allUniqueValuesMap.keySet());

        log.info("\n========== 数据合并完成 ==========");
        log.info("处理文件夹数: {}", matchedFolders.length);
        log.info("处理文件数: {}", successCount.get());
        if (failCount.get() > 0) {
            log.warn("失败文件数: {}", failCount.get());
        }
        log.info("总读取数据: {}条", totalRowsRead.get());
        if (filteredCount.get() > 0) {
            log.info("过滤数据: {}条", filteredCount.get());
        }
        log.info("去重后数据: {}条", allUniqueValues.size());
        log.info("去除重复: {}条", totalRowsRead.get() - allUniqueValues.size());

        if (allUniqueValues.isEmpty()) {
            log.warn("没有提取到任何数据!");
            return null;
        }

        // 生成输出路径
        if (outputPath == null || outputPath.trim().isEmpty()) {
            String folderNames = matchedFolders.length == 1 ? matchedFolders[0].getName() : folderKeyword;
            String parentPathStr = parent.getAbsolutePath();
            outputPath = parentPathStr + File.separator + folderNames + "_合并去重.xls";
        }

        // 保存结果
        try {
            saveToExcel(allUniqueValues, outputPath, true);
            log.info("\n========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);
            return outputPath;
        } catch (FileNotFoundException e) {
            if (outputPath.startsWith("\\\\")) {
                log.warn("网络路径保存失败,尝试保存到本地桌面...");
                String localPath = System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
                String fileName = new File(outputPath).getName();
                String localOutputPath = localPath + fileName;
                try {
                    saveToExcel(allUniqueValues, localOutputPath, true);
                    log.info("\n========== 处理完成(已保存到本地) ==========");
                    log.info("保存路径: {}", localOutputPath);
                    log.warn("原网络路径不可访问,文件已保存到桌面");
                    return localOutputPath;
                } catch (Exception ex) {
                    log.error("保存到本地也失败", ex);
                    return null;
                }
            } else {
                log.error("保存文件失败", e);
                return null;
            }
        } catch (Exception e) {
            log.error("保存文件失败", e);
            return null;
        }
    }

    /**
     * 根据关键词匹配文件夹并处理
     *
     * @param parentPath 父级路径
     * @param folderKeyword 文件夹名关键词(开头匹配)
     * @param outputPath 输出文件路径(null=自动生成)
     * @return 保存后的文件路径
     */
    public static String processFolderByKeyword(String parentPath, String folderKeyword, String outputPath) {
        log.info("========== 开始匹配文件夹 ==========");
        log.info("父级路径: {}", parentPath);
        log.info("文件夹关键词: {}", folderKeyword);

        File parent = new File(parentPath);
        if (!parent.exists() || !parent.isDirectory()) {
            log.error("父级路径不存在或不是目录: {}", parentPath);
            return null;
        }

        // 匹配文件夹
        File[] matchedFolders = parent.listFiles((dir, name) -> {
            File f = new File(dir, name);
            return f.isDirectory() && name.toLowerCase().startsWith(folderKeyword.toLowerCase());
        });

        if (matchedFolders == null || matchedFolders.length == 0) {
            log.warn("未找到匹配的文件夹: {}", folderKeyword);
            return null;
        }

        log.info("共匹配到 {} 个文件夹:", matchedFolders.length);
        for (File f : matchedFolders) {
            log.info("  - {}", f.getName());
        }

        // 合并所有匹配文件夹的数据
        Set<String> allUniqueValues = new LinkedHashSet<>();
        int totalFiles = 0;
        int totalRowsRead = 0;
        int totalFilteredCount = 0;

        for (File folder : matchedFolders) {
            log.info("\n处理文件夹: {}", folder.getName());

            // 获取文件夹内所有.xls和.xlsx文件
            File[] files = folder.listFiles((dir, name) -> {
                String lowerName = name.toLowerCase();
                // 排除Excel临时文件(~$开头)
                if (name.startsWith("~$")) {
                    return false;
                }
                return lowerName.endsWith(".xls") || lowerName.endsWith(".xlsx");
            });

            if (files == null || files.length == 0) {
                log.warn("文件夹 {} 内没有.xls/.xlsx文件", folder.getName());
                continue;
            }

            log.info("找到{}个Excel文件(.xls/.xlsx)", files.length);

            for (File file : files) {
                log.info("读取文件: {}", file.getName());
                try {
                    Object[] result = extractColumnEWithFilter(file.getAbsolutePath());
                    @SuppressWarnings("unchecked")
                    Set<String> fileData = (Set<String>) result[0];
                    int fileFiltered = (int) result[1];

                    int beforeSize = allUniqueValues.size();
                    allUniqueValues.addAll(fileData);
                    int afterSize = allUniqueValues.size();

                    totalRowsRead += fileData.size();
                    totalFilteredCount += fileFiltered;
                    totalFiles++;
                    log.info("✅ 文件: {}, 提取{}条{}, 新增{}条数据",
                            file.getName(), fileData.size(),
                            fileFiltered > 0 ? "(过滤" + fileFiltered + "条)" : "",
                            afterSize - beforeSize);
                } catch (Exception e) {
                    log.error("❌ 读取文件失败: {}", file.getName(), e);
                }
            }
        }

        log.info("\n========== 数据合并完成 ==========");
        log.info("处理文件夹数: {}", matchedFolders.length);
        log.info("处理文件数: {}", totalFiles);
        log.info("总读取数据: {}条", totalRowsRead);
        if (totalFilteredCount > 0) {
            log.info("过滤数据: {}条", totalFilteredCount);
        }
        log.info("去重后数据: {}条", allUniqueValues.size());
        log.info("去除重复: {}条", totalRowsRead - allUniqueValues.size());

        if (allUniqueValues.isEmpty()) {
            log.warn("没有提取到任何数据!");
            return null;
        }

        // 生成输出路径
        if (outputPath == null || outputPath.trim().isEmpty()) {
            String folderNames = matchedFolders.length == 1 ? matchedFolders[0].getName() : folderKeyword;
            String parentPathStr = parent.getAbsolutePath();
            outputPath = parentPathStr + File.separator + folderNames + "_合并去重.xls";
        } else {
            // 判断是否为文件夹
            File outputFile = new File(outputPath);
            if (outputFile.isDirectory()) {
                String folderNames = matchedFolders.length == 1 ? matchedFolders[0].getName() : folderKeyword;
                outputPath = outputPath + File.separator + folderNames + "_合并去重.xls";
            } else if (!outputPath.toLowerCase().endsWith(".xls")) {
                File parentDir = outputFile.getParentFile();
                if (parentDir != null && parentDir.isDirectory()) {
                    outputPath = outputPath + ".xls";
                } else {
                    if (!outputFile.exists()) {
                        outputFile.mkdirs();
                    }
                    String folderNames = matchedFolders.length == 1 ? matchedFolders[0].getName() : folderKeyword;
                    outputPath = outputPath + File.separator + folderNames + "_合并去重.xls";
                }
            }
        }

        // 保存结果
        try {
            saveToExcel(allUniqueValues, outputPath, true);
            log.info("\n========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);
            return outputPath;
        } catch (FileNotFoundException e) {
            // 网络路径保存失败,尝试保存到本地
            if (outputPath.startsWith("\\\\")) {
                log.warn("网络路径保存失败: {}", e.getMessage());
                log.info("尝试保存到本地桌面...");

                String localPath = System.getProperty("user.home") + File.separator + "Desktop" + File.separator;
                String fileName = new File(outputPath).getName();
                String localOutputPath = localPath + fileName;

                try {
                    saveToExcel(allUniqueValues, localOutputPath, true);
                    log.info("\n========== 处理完成(已保存到本地) ==========");
                    log.info("保存路径: {}", localOutputPath);
                    log.warn("原网络路径不可访问,文件已保存到桌面,请手动复制到目标位置");
                    return localOutputPath;
                } catch (Exception ex) {
                    log.error("保存到本地也失败", ex);
                    return null;
                }
            } else {
                log.error("保存文件失败", e);
                return null;
            }
        } catch (Exception e) {
            log.error("保存文件失败", e);
            return null;
        }
    }

    /**
     * 提取E列数据并去重保存(最简化版)
     *
     * @param filePath 输入文件路径
     * @return 保存后的文件路径
     */
    public static String extractAndDeduplicate(String filePath) {
        return extractAndDeduplicate(filePath, null, true);
    }

    /**
     * 提取E列数据并去重保存
     *
     * @param filePath 输入文件路径
     * @param outputPath 输出文件路径(null则自动生成)
     * @return 保存后的文件路径
     */
    public static String extractAndDeduplicate(String filePath, String outputPath) {
        return extractAndDeduplicate(filePath, outputPath, true);
    }

    /**
     * 提取E列数据并去重保存
     * 支持.xls和.xlsx格式
     *
     * @param filePath 输入文件路径
     * @param outputPath 输出文件路径(null则自动生成)
     * @param addDropdown 是否添加下拉框
     * @return 保存后的文件路径
     */
    public static String extractAndDeduplicate(String filePath, String outputPath, boolean addDropdown) {
        log.info("========== 开始处理 ==========");
        log.info("输入文件: {}", filePath);

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = openWorkbook(filePath, fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // 使用LinkedHashSet保证顺序且自动去重
            Set<String> uniqueValues = new LinkedHashSet<>();

            int startRow = 4;  // 从第5行开始(E5)
            int columnE = 4;   // E列索引
            int emptyCount = 0;
            int maxEmpty = 10;

            log.info("从E5开始提取数据...");

            // 读取E列数据
            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    emptyCount++;
                    if (emptyCount >= maxEmpty) {
                        log.info("连续{}行为空,结束读取", maxEmpty);
                        break;
                    }
                    continue;
                }

                Cell cell = row.getCell(columnE);
                String value = getCellValue(cell);

                if (value == null || value.trim().isEmpty()) {
                    emptyCount++;
                    if (emptyCount >= maxEmpty) {
                        log.info("连续{}行为空,结束读取", maxEmpty);
                        break;
                    }
                    continue;
                }

                emptyCount = 0;  // 重置空行计数
                uniqueValues.add(value.trim());
            }

            log.info("========== 读取完成 ==========");
            log.info("原始数据行数: {}", uniqueValues.size());
            log.info("去重后行数: {}", uniqueValues.size());

            // 生成输出路径
            if (outputPath == null) {
                File inputFile = new File(filePath);
                String dir = inputFile.getParent();
                String name = inputFile.getName();
                String baseName = name.substring(0, name.lastIndexOf("."));
                outputPath = dir + File.separator + baseName + "_去重.xls";
            }

            // 保存结果
            saveToExcel(uniqueValues, outputPath, addDropdown);

            log.info("========== 处理完成 ==========");
            log.info("保存路径: {}", outputPath);

            return outputPath;

        } catch (Exception e) {
            log.error("处理失败", e);
            return null;
        }
    }

    /**
     * 保存到Excel(支持下拉框)
     * 根据输出路径自动判断保存为.xls还是.xlsx格式
     */
    private static void saveToExcel(Set<String> data, String outputPath, boolean addDropdown) throws Exception {
        boolean isXlsx = outputPath.toLowerCase().endsWith(".xlsx");

        Workbook workbook = isXlsx ? new XSSFWorkbook() : new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("去重结果");

        // 写入数据
        int rowNum = 0;
        for (String value : data) {
            Row row = sheet.createRow(rowNum++);
            Cell cell = row.createCell(0);
            cell.setCellValue(value);
        }

        // 添加下拉框(数据验证)
        if (addDropdown && data.size() > 0) {
            // 创建数据验证辅助对象
            DataValidationHelper validationHelper = sheet.getDataValidationHelper();

            // 创建数据源(引用已有数据)
            String formula = "$A$1:$A$" + data.size();
            DataValidationConstraint constraint = validationHelper.createFormulaListConstraint(formula);

            // 设置应用范围(B列所有行)
            CellRangeAddressList addressList = new CellRangeAddressList(0, 65535, 1, 1);

            // 创建数据验证
            DataValidation validation = validationHelper.createValidation(constraint, addressList);
            validation.setSuppressDropDownArrow(true);
            validation.setShowErrorBox(true);

            // 应用到sheet
            sheet.addValidationData(validation);

            log.info("已为B列添加下拉框,数据源: {}", formula);
        }

        // 自动调整列宽
        sheet.autoSizeColumn(0);

        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            workbook.write(fos);
        }

        workbook.close();
        log.info("已保存{}行数据{} [格式:{}]", data.size(),
                addDropdown ? "(含下拉框)" : "", isXlsx ? ".xlsx" : ".xls");
    }

    /**
     * 智能打开Workbook,自动检测文件真实格式
     * @param filePath 文件路径
     * @param fis 文件输入流
     * @return Workbook对象
     */
    private static Workbook openWorkbook(String filePath, FileInputStream fis) throws Exception {
        // 先尝试根据扩展名判断
        if (filePath.toLowerCase().endsWith(".xlsx")) {
            try {
                log.debug("尝试使用XSSFWorkbook读取.xlsx文件");
                return new XSSFWorkbook(fis);
            } catch (org.apache.poi.openxml4j.exceptions.OLE2NotOfficeXmlFileException e) {
                // 文件实际是.xls格式,但扩展名是.xlsx
                log.warn("文件 {} 扩展名为.xlsx,但实际格式为.xls,自动切换读取方式", new File(filePath).getName());
                // 重新打开文件流
                fis.close();
                FileInputStream newFis = new FileInputStream(filePath);
                return new HSSFWorkbook(newFis);
            }
        } else {
            log.debug("使用HSSFWorkbook读取.xls文件");
            return new HSSFWorkbook(fis);
        }
    }

    /**
     * 获取单元格值
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 匹配文件夹名并处理
        System.out.print("\n请输入父级路径: ");
        String parentPath = scanner.nextLine().trim();

        System.out.println("请输入文件夹名关键词(开头匹配):");
        System.out.println("支持多个关键词,用逗号或空格分隔");
        System.out.println("示例1: 荣耀            (匹配所有以'荣耀'开头的文件夹)");
        System.out.println("示例2: 荣耀,97H       (匹配'荣耀'或'97H'开头的文件夹)");
        System.out.println("示例3: 荣耀 97H 88015  (匹配这3个开头的文件夹)");
        System.out.print("输入: ");
        String folderKeywordInput = scanner.nextLine().trim();

        if (folderKeywordInput.isEmpty()) {
            System.out.println("文件夹关键词不能为空!");
            scanner.close();
            return;
        }

        // 解析多个关键词(支持逗号和空格分隔)
        String[] folderKeywords = folderKeywordInput.split("[,\\s]+");
        System.out.println("✓ 共设置" + folderKeywords.length + "个匹配关键词: " + String.join(", ", folderKeywords));

        // 询问是否启用数据过滤
        System.out.print("\n是否启用数据过滤? (y/n,默认y): ");
        String enableFilterInput = scanner.nextLine().trim().toLowerCase();

        if ("n".equals(enableFilterInput) || "no".equals(enableFilterInput)) {
            disableFilter();
            System.out.println("✓ 已禁用所有数据过滤");
        } else {
            // 询问是否自定义过滤规则
            System.out.println("\n当前默认过滤规则:");
            System.out.println("  1. 排除纯数字乘法表达式(如 42*22.3*15.36)");
            System.out.println("  2. 排除纯符号数据(如 / . - _ 等)");
            System.out.println("  ✓ 保留包含文字的规格数据(如 23*22*5黑色棉绒)");
            System.out.print("是否自定义过滤规则? (y/n,默认n): ");
            String customRegexInput = scanner.nextLine().trim().toLowerCase();

            if ("y".equals(customRegexInput) || "yes".equals(customRegexInput)) {
                System.out.print("请输入正则表达式(匹配的数据将被排除): ");
                String customRegex = scanner.nextLine().trim();
                if (!customRegex.isEmpty()) {
                    setDataFilterRegex(customRegex);
                    System.out.println("✓ 已设置自定义过滤规则: " + customRegex);
                } else {
                    resetFilterRegex();
                    System.out.println("✓ 使用默认过滤规则");
                }
            } else {
                resetFilterRegex();
                System.out.println("✓ 使用默认过滤规则(乘法表达式 + 纯符号)");
            }
        }

        // 询问是否启用多线程(新增)
        System.out.print("\n是否启用多线程处理? (y/n,默认n): ");
        String enableMultiThread = scanner.nextLine().trim().toLowerCase();
        boolean useMultiThread = "y".equals(enableMultiThread) || "yes".equals(enableMultiThread);
        int threadCount = 4; // 默认线程数

        if (useMultiThread) {
            System.out.print("请输入线程数(推荐4-8,默认" + threadCount + "): ");
            String threadInput = scanner.nextLine().trim();
            if (!threadInput.isEmpty()) {
                try {
                    threadCount = Integer.parseInt(threadInput);
                    if (threadCount < 1) threadCount = 1;
                    if (threadCount > 16) threadCount = 16;
                } catch (NumberFormatException e) {
                    System.out.println("⚠️  输入无效,使用默认线程数: 4");
                    threadCount = 4;
                }
            }
            System.out.println("✓ 已启用多线程处理,线程数: " + threadCount);
            System.out.println("🚀 多线程模式可大幅提升处理速度(约3-5倍)");
        }

        // 询问是否指定输出文件路径
        System.out.print("\n是否指定输出文件路径? (y/n,默认n): ");
        String needOutputPath = scanner.nextLine().trim().toLowerCase();

        String outputPath = null;
        if ("y".equals(needOutputPath) || "yes".equals(needOutputPath)) {
            System.out.println("\n💡 推荐保存到本地路径,避免网络共享路径访问问题");
            System.out.println("   示例1: C:\\BOM处理结果\\");
            System.out.println("   示例2: D:\\工作文件\\BOM去重\\");
            System.out.println("   示例3: " + System.getProperty("user.home") + "\\Desktop\\ (桌面)");
            System.out.print("\n请输入输出路径(文件夹或完整文件路径): ");
            outputPath = scanner.nextLine().trim();

            if (!outputPath.isEmpty()) {
                File outFile = new File(outputPath);
                // 检查是否为网络路径
                if (outputPath.startsWith("\\\\")) {
                    System.out.println("⚠️  警告: 检测到网络共享路径,可能存在访问权限问题");
                    System.out.print("   是否继续使用此路径? (y/n,默认n): ");
                    String confirmNetwork = scanner.nextLine().trim().toLowerCase();
                    if (!"y".equals(confirmNetwork) && !"yes".equals(confirmNetwork)) {
                        // 用户拒绝使用网络路径,改为桌面
                        outputPath = System.getProperty("user.home") + File.separator + "Desktop";
                        System.out.println("✓ 已改为保存到桌面: " + outputPath);
                    } else {
                        System.out.println("✓ 将尝试保存到网络路径(如失败会自动保存到桌面)");
                    }
                } else if (outFile.isDirectory() || outputPath.endsWith("\\") || outputPath.endsWith("/")) {
                    System.out.println("✓ 将保存到文件夹: " + outputPath);
                } else {
                    System.out.println("✓ 将保存为: " + outputPath);
                }
            } else {
                outputPath = null;
            }
        }

        String result;
        if (useMultiThread) {
            // 使用多线程版本
            result = processFolderByKeywordsParallel(parentPath, folderKeywords, outputPath, threadCount);
        } else {
            // 使用单线程版本
            result = processFolderByKeywords(parentPath, folderKeywords, outputPath);
        }

        if (result != null) {
            System.out.println("✅ 处理成功!");
            System.out.println("📁 保存路径: " + result);
        } else {
            System.out.println("❌ 处理失败!");
        }

        scanner.close();
    }
}
