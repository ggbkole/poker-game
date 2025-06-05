package org.jeecg.modules.excel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.excel.util.ZtExcelExportUtil;
import org.jeecg.modules.excel.util.ZtExcelImportUtil;
import org.jeecg.modules.excel.vo.ErrorMsg;
import org.jeecg.modules.excel.vo.ZtExcelMsg;
import org.jeecg.modules.util.ServiceImplUtil;
import org.jeecg.modules.util.TableBeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * @author 13603
 */


@Api(tags="excel")
@RestController
@RequestMapping("/excel")
@Slf4j
public class ZtExcelController {
    @Autowired
    private TableBeanUtil tableBeanUtil;


    /**
     * 前端传递错误信息，导出excel表格
     * @param errorMsgList
     */
    @AutoLog(value = "excel错误信息导出")
    @ApiOperation(value="excel错误信息导出", notes="excel错误信息导出")
    @PostMapping(value = "/errorMsgExport")
    public void errorMsgExport(@RequestBody List<ErrorMsg> errorMsgList, HttpServletResponse response) throws IOException {
        errorMsgList =  Optional.ofNullable(errorMsgList).orElse(new ArrayList<>());
        ZtExcelExportUtil.exportExcel(response,"excel错误信息",ErrorMsg.class,errorMsgList, null);
    }

    /**
     * 导出excel 数据表格
     * @param tableName
     * @param title
     * @param request
     * @param response
     * @param <T>
     * @throws IOException
     */
    @AutoLog(value = "excel统一数据导出")
    @ApiOperation(value="excel统一数据导出", notes="excel统一数据导出")
    @PostMapping(value = "/exportXls")
    public <T> void exportXls(@RequestParam(name = "tableName", required = true) String tableName,
                              @RequestParam(name = "title", required = true) String title,
                              HttpServletRequest request, HttpServletResponse response) throws IOException {
        Class<T> clazz = (Class<T>) tableBeanUtil.getClassByTableName(tableName);
        if (clazz == null) {
            throw new RuntimeException("错误该表名不存在");
        }
        T tableBean = null;
        try {
            tableBean = clazz.newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        IService<T> service = (IService<T>) ServiceImplUtil.getServiceImplByEntityClass(clazz);

        // Step.1 组装查询条件查询数据
        QueryWrapper<T> queryWrapper = QueryGenerator.initQueryWrapper(tableBean, request.getParameterMap());

        //配置选中数据查询条件
        String selections = request.getParameter("selections");
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(selections)) {
            List<String> selectionList = Arrays.asList(selections.split(","));
            queryWrapper.in("id", selectionList);
        }

        // Step.2 获取导出数据
        List<T> list = Optional.ofNullable(service.list(queryWrapper)).orElse(new ArrayList<>());

        // 导出的字段
        String exportFields = request.getParameter("exportFields");
        String[] exportFieldArr = org.apache.commons.lang3.StringUtils.isBlank(exportFields) ? null : exportFields.split(",");

        // 执行导出
        ZtExcelExportUtil.exportExcel(response, title, clazz, list, exportFieldArr);
    }


    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @AutoLog(value = "excel统一数据导入")
    @ApiOperation(value="excel统一数据导入", notes="excel统一数据导入")
    @PostMapping(value = "/importExcel")
    public <T> Result<?> importExcel(@RequestParam(name = "tableName", required = true) String tableName,HttpServletRequest request, HttpServletResponse response) {
        Class<T> clazz = (Class<T>) tableBeanUtil.getClassByTableName(tableName);
        if (clazz == null) {
            throw new RuntimeException("错误该表名不存在");
        }
        IService<T> service = (IService<T>) ServiceImplUtil.getServiceImplByEntityClass(clazz);
        ZtExcelMsg<T> excelDate = null;
        try {
            excelDate = ZtExcelImportUtil.getExcelDate(request, clazz);
        } catch (Exception e) {
            throw new JeecgBootException(e.getMessage());
        }
        if (!excelDate.isSuccess()){
            return Result.error("数据格式错误",excelDate.getMsgList());
        }
        List<T> list = excelDate.getDateList();
        Boolean execute = ZtExcelImportUtil.executeTransaction(() -> {
            // 保存或者更新
            service.saveOrUpdateBatch(list);
        });
        return execute?Result.OK("导入成功",list.size()):Result.error("导入失败");
    }


}
