package org.jeecg;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class FilePackager {
    // 定义有效的文件后缀（忽略大小写）
    private static final Set<String> PDF_EXTENSIONS = new HashSet<>(Arrays.asList("pdf"));
    private static final Set<String> MODEL_EXTENSIONS = new HashSet<>(Arrays.asList("step", "stp", "prt"));

    // 3D模型文件可能包含的额外后缀
    private static final Set<String> MODEL_SUFFIXES = new HashSet<>(Arrays.asList("_prt", "_step", "_stp"));

    private String sourceDirectory;
    private String outputDirectory;

    public FilePackager(String sourceDirectory, String outputDirectory) {
        this.sourceDirectory = sourceDirectory;
        this.outputDirectory = outputDirectory;

        // 确保输出目录存在
        File outputDir = new File(outputDirectory);
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
    }

    /**
     * 处理文件：遍历、筛选、匹配并打包
     */
    public void processFiles() throws IOException {
        // 收集所有有效文件
        Map<String, File> pdfFiles = new HashMap<>();
        Map<String, File> modelFiles = new HashMap<>();

        // 遍历目录
        Files.walkFileTree(Paths.get(sourceDirectory), new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                int dotIndex = fileName.lastIndexOf('.');

                // 没有扩展名的文件忽略
                if (dotIndex == -1) {
                    return FileVisitResult.CONTINUE;
                }

                String nameWithoutExt = fileName.substring(0, dotIndex).toLowerCase();
                String extension = fileName.substring(dotIndex + 1).toLowerCase();

                // 检查是否为PDF文件
                if (PDF_EXTENSIONS.contains(extension)) {
                    pdfFiles.put(nameWithoutExt, file.toFile());
                }
                // 检查是否为3D模型文件
                else if (MODEL_EXTENSIONS.contains(extension)) {
                    // 处理可能的额外后缀
                    String normalizedName = normalizeModelFileName(nameWithoutExt);
                    modelFiles.put(normalizedName, file.toFile());
                }

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
                System.err.println("无法访问文件: " + file + " 错误: " + exc.getMessage());
                return FileVisitResult.CONTINUE;
            }
        });

        // 匹配PDF和3D模型文件并打包
        Set<String> processedPdfs = new HashSet<>();
        for (Map.Entry<String, File> modelEntry : modelFiles.entrySet()) {
            String modelKey = modelEntry.getKey();
            File modelFile = modelEntry.getValue();

            // 查找对应的PDF文件
            if (pdfFiles.containsKey(modelKey) && !processedPdfs.contains(modelKey)) {
                File pdfFile = pdfFiles.get(modelKey);
                processedPdfs.add(modelKey);

                // 打包文件
                createZipPackage(pdfFile, modelFile, modelKey);
            }
        }

        // 处理没有对应3D模型的PDF文件
        for (Map.Entry<String, File> pdfEntry : pdfFiles.entrySet()) {
            String pdfKey = pdfEntry.getKey();
            if (!processedPdfs.contains(pdfKey)) {
                System.out.println("警告: 没有找到与PDF文件匹配的3D模型 - " + pdfEntry.getValue().getName());
            }
        }
    }

    /**
     * 标准化3D模型文件名，移除可能的额外后缀
     */
    private String normalizeModelFileName(String fileName) {
        for (String suffix : MODEL_SUFFIXES) {
            if (fileName.endsWith(suffix)) {
                return fileName.substring(0, fileName.length() - suffix.length());
            }
        }
        return fileName;
    }

    /**
     * 创建包含PDF和3D模型文件的ZIP包
     */
    private void createZipPackage(File pdfFile, File modelFile, String baseName) {
        try {
            // 创建ZIP文件
            String zipFileName = outputDirectory + File.separator + baseName + ".zip";
            try (ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(zipFileName))) {

                // 添加PDF文件
                addToZipFile(pdfFile, zipOut);

                // 添加3D模型文件
                addToZipFile(modelFile, zipOut);

                System.out.println("已创建压缩包: " + zipFileName);
            }
        } catch (IOException e) {
            System.err.println("创建压缩包时出错: " + e.getMessage());
        }
    }

    /**
     * 将文件添加到ZIP输出流
     */
    private void addToZipFile(File file, ZipOutputStream zipOut) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            ZipEntry zipEntry = new ZipEntry(file.getName());
            zipOut.putNextEntry(zipEntry);

            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zipOut.write(bytes, 0, length);
            }

            zipOut.closeEntry();
        }
    }

    public static void main(String[] args) {
        // 示例用法 - 实际使用时请替换为实际路径
        String sourceDir = "C:\\Users\\test03\\Desktop\\程序处理\\所在文件夹\\7月21-31日";
        String outputDir = "C:\\Users\\test03\\Desktop\\程序处理\\输出文件夹\\7月21-31日";

        FilePackager packager = new FilePackager(sourceDir, outputDir);
        try {
            packager.processFiles();
            System.out.println("文件处理完成");
        } catch (IOException e) {
            System.err.println("处理文件时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
