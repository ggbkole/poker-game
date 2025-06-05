package org.jeecg.modules.bjConfig.ZtCcd.controller;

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
import org.jeecg.modules.bjConfig.ZtCcd.entity.ZtCcd;
import org.jeecg.modules.bjConfig.ZtCcd.service.IZtCcdService;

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
 * @Description: 粗糙度成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="粗糙度成本")
@RestController
@RequestMapping("/ZtCcd/ztCcd")
@Slf4j
public class ZtCcdController extends JeecgController<ZtCcd, IZtCcdService> {
	@Autowired
	private IZtCcdService ztCcdService;

	/**
	 * 分页列表查询
	 *
	 * @param ztCcd
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "粗糙度成本-分页列表查询")
	@ApiOperation(value="粗糙度成本-分页列表查询", notes="粗糙度成本-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtCcd>> queryPageList(ZtCcd ztCcd,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtCcd> queryWrapper = QueryGenerator.initQueryWrapper(ztCcd, req.getParameterMap());
		Page<ZtCcd> page = new Page<ZtCcd>(pageNo, pageSize);
		IPage<ZtCcd> pageList = ztCcdService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztCcd
	 * @return
	 */
	@AutoLog(value = "粗糙度成本-添加")
	@ApiOperation(value="粗糙度成本-添加", notes="粗糙度成本-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_ccd:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtCcd ztCcd) {
		ztCcdService.save(ztCcd);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztCcd
	 * @return
	 */
	@AutoLog(value = "粗糙度成本-编辑")
	@ApiOperation(value="粗糙度成本-编辑", notes="粗糙度成本-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_ccd:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtCcd ztCcd) {
		ztCcdService.updateById(ztCcd);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "粗糙度成本-通过id删除")
	@ApiOperation(value="粗糙度成本-通过id删除", notes="粗糙度成本-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_ccd:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztCcdService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "粗糙度成本-批量删除")
	@ApiOperation(value="粗糙度成本-批量删除", notes="粗糙度成本-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_ccd:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztCcdService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "粗糙度成本-通过id查询")
	@ApiOperation(value="粗糙度成本-通过id查询", notes="粗糙度成本-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtCcd> queryById(@RequestParam(name="id",required=true) String id) {
		ZtCcd ztCcd = ztCcdService.getById(id);
		if(ztCcd==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztCcd);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztCcd
    */
    //@RequiresPermissions("org.jeecg.modules:zt_ccd:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtCcd ztCcd) {
        return super.exportXls(request, ztCcd, ZtCcd.class, "粗糙度成本");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_ccd:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtCcd.class);
    }

}
