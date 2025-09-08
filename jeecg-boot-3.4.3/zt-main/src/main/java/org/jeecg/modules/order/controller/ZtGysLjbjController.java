package org.jeecg.modules.order.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.order.entity.ZtGysLjbj;
import org.jeecg.modules.order.service.IZtGysLjbjService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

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
 * @Description: 供应商零件报价
 * @Author: jeecg-boot
 * @Date:   2025-08-28
 * @Version: V1.0
 */
@Api(tags="供应商零件报价")
@RestController
@RequestMapping("/order/ztGysLjbj")
@Slf4j
public class ZtGysLjbjController extends JeecgController<ZtGysLjbj, IZtGysLjbjService> {
	@Autowired
	private IZtGysLjbjService ztGysLjbjService;
	
	/**
	 * 分页列表查询
	 *
	 * @param ztGysLjbj
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "供应商零件报价-分页列表查询")
	@ApiOperation(value="供应商零件报价-分页列表查询", notes="供应商零件报价-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZtGysLjbj ztGysLjbj,HttpServletRequest req) {
		QueryWrapper<ZtGysLjbj> queryWrapper = QueryGenerator.initQueryWrapper(ztGysLjbj, req.getParameterMap());
		List<ZtGysLjbj> list = ztGysLjbjService.list(queryWrapper);
		return Result.OK(list);
	}

	/**
	 *  编辑
	 *
	 * @param ztGysLjbj
	 * @return
	 */
	@AutoLog(value = "供应商零件报价-编辑")
	@ApiOperation(value="供应商零件报价-编辑", notes="供应商零件报价-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_gys_ljbj:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtGysLjbj ztGysLjbj) {
		ztGysLjbjService.updateById(ztGysLjbj);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "供应商零件报价-通过id删除")
	@ApiOperation(value="供应商零件报价-通过id删除", notes="供应商零件报价-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_gys_ljbj:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztGysLjbjService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "供应商零件报价-批量删除")
	@ApiOperation(value="供应商零件报价-批量删除", notes="供应商零件报价-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_gys_ljbj:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztGysLjbjService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "供应商零件报价-通过id查询")
	@ApiOperation(value="供应商零件报价-通过id查询", notes="供应商零件报价-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtGysLjbj> queryById(@RequestParam(name="id",required=true) String id) {
		ZtGysLjbj ztGysLjbj = ztGysLjbjService.getById(id);
		if(ztGysLjbj==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztGysLjbj);
	}



}
