package org.jeecg.modules.config.controller;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.config.JmUtil;
import org.jeecg.modules.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@Api(tags="解密接口")
@RestController
@RequestMapping("/jm")
@Slf4j
public class JmController {

    @Autowired
    private JmUtil jmUtil;


    @Autowired
    ISysUserService sysUserService;

    /**
     * 文件解析  等待上传4 上传中3  等待识别2  识别中1  识别完成5
     * @param request
     * @param response
     * @return
     */
    @PostMapping(value = "/zip")
    @ApiOperation(value = "压缩包", notes = "")
    @RequiresRoles("jmRoot")
    public Result<?> zipJm(HttpServletRequest request, HttpServletResponse response) {
        Boolean aBoolean = sysUserService.checkOpenLogin();
        if (!aBoolean) {
            throw  new JeecgBootException("错误无权限调用");
        }
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile file = multipartRequest.getFile("file");
        try {
            String bizPath ="jmTemp";
            // 转换上传文件为临时文件
            File zipfile  = ShpFileUtil.convert(file, bizPath);
            // 解密操作
            Boolean flag = jmUtil.jmZip(zipfile.getAbsolutePath());
            String filepath =  bizPath + File.separator + zipfile.getName();;
            if (flag) {
                return Result.ok(filepath);
            }
        } catch (IOException e) {
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "处理文件时发生错误: " + e.getMessage());
            } catch (IOException ex) {
                // 记录日志
                log.error("响应错误信息时发生异常", ex);
            }
            log.error("处理zip文件解密时发生异常", e);
        }
        return Result.error("错误！");
    }



}
