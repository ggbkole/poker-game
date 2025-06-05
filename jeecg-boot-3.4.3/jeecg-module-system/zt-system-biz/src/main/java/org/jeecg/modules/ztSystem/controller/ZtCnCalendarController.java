package org.jeecg.modules.ztSystem.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.date.DateUtil;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.ztSystem.entity.ZtCnCalendar;
import org.jeecg.modules.ztSystem.enums.HolidayEnum;
import org.jeecg.modules.ztSystem.service.IZtCnCalendarService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.ztSystem.util.HolidayUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 中国日历表
 * @Author: jeecg-boot
 * @Date:   2024-10-10
 * @Version: V1.0
 */
@Api(tags="中国日历表")
@RestController
@RequestMapping("/ztSystem/ztCnCalendar")
@Slf4j
public class ZtCnCalendarController extends JeecgController<ZtCnCalendar, IZtCnCalendarService> {
	@Autowired
	private IZtCnCalendarService ztCnCalendarService;


	/**
	 * 分页列表查询
	 *
	 * @param ztCnCalendar
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "中国日历表-分页列表查询")
	@ApiOperation(value="中国日历表-分页列表查询", notes="中国日历表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtCnCalendar>> queryPageList(ZtCnCalendar ztCnCalendar,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtCnCalendar> queryWrapper = QueryGenerator.initQueryWrapper(ztCnCalendar, req.getParameterMap());
		Page<ZtCnCalendar> page = new Page<ZtCnCalendar>(pageNo, pageSize);
		IPage<ZtCnCalendar> pageList = ztCnCalendarService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztCnCalendar
	 * @return
	 */
	@AutoLog(value = "中国日历表-添加")
	@ApiOperation(value="中国日历表-添加", notes="中国日历表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_cn_calendar:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtCnCalendar ztCnCalendar) {
		ztCnCalendarService.save(ztCnCalendar);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztCnCalendar
	 * @return
	 */
	@AutoLog(value = "中国日历表-编辑")
	@ApiOperation(value="中国日历表-编辑", notes="中国日历表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_cn_calendar:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtCnCalendar ztCnCalendar) {
		ztCnCalendarService.updateById(ztCnCalendar);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "中国日历表-通过id删除")
	@ApiOperation(value="中国日历表-通过id删除", notes="中国日历表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_cn_calendar:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztCnCalendarService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "中国日历表-批量删除")
	@ApiOperation(value="中国日历表-批量删除", notes="中国日历表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_cn_calendar:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztCnCalendarService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "中国日历表-通过id查询")
	@ApiOperation(value="中国日历表-通过id查询", notes="中国日历表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtCnCalendar> queryById(@RequestParam(name="id",required=true) String id) {
		ZtCnCalendar ztCnCalendar = ztCnCalendarService.getById(id);
		if(ztCnCalendar==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztCnCalendar);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztCnCalendar
    */
    //@RequiresPermissions("org.jeecg.modules:zt_cn_calendar:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtCnCalendar ztCnCalendar) {
        return super.exportXls(request, ztCnCalendar, ZtCnCalendar.class, "中国日历表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_cn_calendar:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtCnCalendar.class);
    }

}
