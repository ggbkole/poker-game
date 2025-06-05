package org.jeecg.modules.excel.util;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.ExcelExportUtil;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.enmus.ExcelType;
import org.jeecgframework.poi.excel.export.ExcelExportServer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
@Component
public class ZtExcelExportUtil {

    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    private static String staticUploadPath;

    @PostConstruct
    public void init() {
        staticUploadPath = this.upLoadPath;
    }

    public static String getStaticUploadPath() {
        return staticUploadPath;
    }

    /**
     * 导出文件
     * @param response
     * @param entity  new ExportParams("xxxx报表", "导出人:" + sysUser.getRealname(), "xxx表")
     * @param pojoClass  实体类class
     * @param dataSet 数据列表
     * @param exportFields 控制导出的字段
     * @throws IOException
     */
    public static void exportExcel(HttpServletResponse response, ExportParams entity, Class<?> pojoClass, Collection<?> dataSet, String[] exportFields) throws IOException {
        Workbook wb =null;
        if (exportFields==null){
            wb = ExcelExportUtil.exportExcel(entity, pojoClass,dataSet);
        }else {
            wb = ExcelExportUtil.exportExcel(entity, pojoClass,dataSet,exportFields);
        };
        response.setContentType("application/force-download");
        response.addHeader("Content-Disposition", "attachment;fileName=" + new String(entity.getTitle().getBytes("UTF-8"),"iso-8859-1"));
        ServletOutputStream outputStream = response.getOutputStream();
        wb.write(outputStream);
        outputStream.flush();
    }

    /**
     *
     * @param response
     * @param title  文件标题
     * @param pojoClass  实体类class
     * @param dataSet  数据列表
     * @param exportFields 控制导出的字段
     * @throws IOException
     */
    public static void exportExcel(HttpServletResponse response, String title, Class<?> pojoClass, Collection<?> dataSet, String[] exportFields) throws IOException {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ExportParams  params = new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);
        params.setImageBasePath(staticUploadPath);
        ZtExcelExportUtil.exportExcel(response,params, pojoClass,dataSet,exportFields);
    }

    /**
     * 导出多sheet
     * @param response
     * @param list  [{title:"文件描述","entity":"实体类.class","data":"List<实体类.class> 数据","exportFields":String[],导出的字段数组}]
     * @throws IOException
     */
    public static void exportExcel(HttpServletResponse response,List<Map<String, Object>> list) throws IOException{
        Object workbook;
        ExcelType type = ExcelType.XSSF;
        if (ExcelType.HSSF.equals(type)) {
            workbook = new HSSFWorkbook();
        } else {
            workbook = new XSSFWorkbook();
        }
        Iterator var3 = list.iterator();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        while(var3.hasNext()) {
            Map<String, Object> map = (Map)var3.next();
            ExcelExportServer server = new ExcelExportServer();
            String title = (String)map.get("title");
            ExportParams  params = new ExportParams(title + "报表",title,ExcelType.XSSF);
            params.setImageBasePath(staticUploadPath);
            server.createSheet((Workbook)workbook, params, (Class)map.get("entity"), (Collection)map.get("data"), (String[])map.get("exportFields"));
        }
        Workbook wb = (Workbook)workbook;
        response.setContentType("application/force-download");
        response.addHeader("Content-Disposition", "attachment;fileName=" + new String("导出文件".getBytes("UTF-8"),"iso-8859-1"));
        ServletOutputStream outputStream = response.getOutputStream();
        wb.write(outputStream);
        outputStream.flush();
    }




}
