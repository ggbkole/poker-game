package org.jeecg.modules.thirdparty.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONParser;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.thirdparty.vo.QrResult;
import org.jeecg.modules.thirdparty.vo.SignVo;

import java.io.*;
import java.net.URLDecoder;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.ArrayList;
import java.util.List;

public class QrXtHttp {


    public static void main(String[] args) throws NoSuchAlgorithmException, NoSuchProviderException {

//        SignVo signVo = SignUtil.getSign();
//        String s = HttpRequest.get(signVo.getBaseUrl()+"/biz/part/partBase/thumbnailDocsByCodeVer?partCode=20100616025&partVer=A01&ak=" + signVo.getAk() + "&ts=" + signVo.getTs() + "&sign=" + signVo.getSign()).execute().body();
//        System.out.println(s);

        // 1980160574147076097-->stp   1980426694187884544-->pdf
        QrResult<String> qrResult = downloadFile("1980617320690950144", "E:\\cssc\\");
        System.out.println(JSON.toJSONString(qrResult));
    }

    public static void save(){
        QrResult<String> qrResult1 = downloadFile("1980426694187884544", "E:\\cssc\\");
        QrResult<String> qrResult2 = downloadFile("1980160574147076097", "E:\\cssc\\");
        File file1 = new File(qrResult1.getData());
        File file2 = new File(qrResult2.getData());

        List<File> fileList = new ArrayList<>();
        fileList.add(file1);
        fileList.add(file2);

        try {
            File file = ShpFileUtil.zipFiles(fileList, "压缩", "ce11111111111");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }



    /**
     * 通过文件id 将文件保存到对应的磁盘路径
     * @param fileId
     * @param savePath
     * @return
     */
    public static QrResult<String> downloadFile(String fileId, String savePath){
        SignVo signVo = SignUtil.getSign();
        String url = signVo.getBaseUrl()+"/files/download?id="+fileId+"&ak=" + signVo.getAk() + "&ts=" + signVo.getTs() + "&sign=" + signVo.getSign();
        // 4. 发送GET请求并获取响应
        String fullFilePath =null;
        try (
            HttpResponse response = HttpRequest.get(url).execute();
        ) {

            int statusCode = response.getStatus();
            // 直接获取Content-Type，不操作map
            String contentType = response.header("Content-Type");
            // 处理空值情况
            contentType = (contentType == null) ? "" : contentType;

            String fileName = getFileNameFromHeader(response.header("Content-Disposition"));
            fullFilePath = savePath + fileName;

            // 创建文件对象
            File file = new File(fullFilePath);
            // 获取父目录
            File parentDir = file.getParentFile();

            // 处理目录不存在的情况：创建所有需要的父目录
            if (parentDir != null && !parentDir.exists()) {
                boolean dirCreated = parentDir.mkdirs();
                if (!dirCreated) {
                    QrResult<String> result = new QrResult<>();
                    result.setSuccess(false);
                    result.setMsg("无法创建目录：" + parentDir.getAbsolutePath());
                    result.setCode(500);
                    return result;
                }
            }


            // 5. 判断响应类型：如果是JSON则可能是错误信息
            if (contentType.contains("application/json") || statusCode != 200) {
                String responseBody = response.body();
                // 尝试解析为JSON
                if (JSONUtil.isJson(responseBody)) {
                    QrResult result = JSON.parseObject(responseBody, QrResult.class);
                    // 判断是否为错误响应
                    if (!result.getSuccess()) {
                        return result; // 终止流程，不下载文件
                    }
                }
                QrResult result  = new QrResult();
                result.setSuccess(false);
                result.setMsg("下载失败，状态码：" + statusCode + "，响应：" + responseBody);
                result.setCode(statusCode);
                return result;
            }

            // 6. 正常文件流，保存到本地
            try (InputStream in = response.bodyStream();
                 FileOutputStream out = new FileOutputStream(file)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                //System.out.println("文件下载成功，保存路径：" + savePath);
            }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // 下载成功
        QrResult<String> result  = new QrResult();
        result.setSuccess(true);
        result.setCode(200);
        result.setData(fullFilePath);
        return result;
    }


    /**
     * 从Content-Disposition头中解析文件名
     * Content-Disposition格式通常为：attachment; filename="xxx.txt" 或 attachment; filename=xxx.txt
     * attachment;filename*=utf-8''0243AARJ-603-01-002_JIG.pdf
     */
    private static String getFileNameFromHeader(String contentDisposition) {
        if (contentDisposition == null || contentDisposition.trim().isEmpty()) {
            return null;
        }
        // 分割头信息（按分号分割）
        String[] parts = contentDisposition.split(";");
        for (String part : parts) {
            part = part.trim(); // 去除前后空格
            // 匹配 filename*=utf-8'' 开头的格式
            if (part.startsWith("filename*=utf-8''")) {
                // 截取 "filename*=utf-8''" 之后的部分（即文件名）
                String fileName = part.substring("filename*=utf-8''".length());
                // 处理可能的 URL 编码（虽然此处示例没有，但兼容中文编码场景）
                try {
                    fileName = URLDecoder.decode(fileName, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    // 编码异常时直接返回原始值（示例中无需解码，可正常返回）
                }
                return fileName;
            }
            // 兼容常规格式（如 filename=xxx 或 filename="xxx"）
            else if (part.startsWith("filename=")) {
                String fileName = part.substring("filename=".length());
                // 去除可能的引号（单引号或双引号）
                fileName = fileName.replaceAll("^[\"']|['\"]$", "");
                return fileName;
            }
        }
        return null; // 未匹配到文件名格式
    }
}
