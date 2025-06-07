package org.jeecg.modules.ZtKhBj.controller;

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
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;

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
 * @Description: 零件报价费用明细
 * @Author: jeecg-boot
 * @Date:   2025-06-07
 * @Version: V1.0
 */
@Api(tags="零件报价费用明细")
@RestController
@RequestMapping("/ZtKhBj/ztFymx")
@Slf4j
public class ZtFymxController extends JeecgController<ZtFymx, IZtFymxService> {
	@Autowired
	private IZtFymxService ztFymxService;
	
	/**
	 * 分页列表查询
	 *
	 * @param ztFymx
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "零件报价费用明细-分页列表查询")
	@ApiOperation(value="零件报价费用明细-分页列表查询", notes="零件报价费用明细-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtFymx>> queryPageList(ZtFymx ztFymx,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtFymx> queryWrapper = QueryGenerator.initQueryWrapper(ztFymx, req.getParameterMap());
		Page<ZtFymx> page = new Page<ZtFymx>(pageNo, pageSize);
		IPage<ZtFymx> pageList = ztFymxService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param ztFymx
	 * @return
	 */
	@AutoLog(value = "零件报价费用明细-添加")
	@ApiOperation(value="零件报价费用明细-添加", notes="零件报价费用明细-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_fymx:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtFymx ztFymx) {
		ztFymxService.save(ztFymx);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param ztFymx
	 * @return
	 */
	@AutoLog(value = "零件报价费用明细-编辑")
	@ApiOperation(value="零件报价费用明细-编辑", notes="零件报价费用明细-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_fymx:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtFymx ztFymx) {
		ztFymxService.updateById(ztFymx);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "零件报价费用明细-通过id删除")
	@ApiOperation(value="零件报价费用明细-通过id删除", notes="零件报价费用明细-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_fymx:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztFymxService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "零件报价费用明细-批量删除")
	@ApiOperation(value="零件报价费用明细-批量删除", notes="零件报价费用明细-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_fymx:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztFymxService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "零件报价费用明细-通过id查询")
	@ApiOperation(value="零件报价费用明细-通过id查询", notes="零件报价费用明细-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtFymx> queryById(@RequestParam(name="id",required=true) String id) {
		ZtFymx ztFymx = ztFymxService.getById(id);
		if(ztFymx==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztFymx);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztFymx
    */
    //@RequiresPermissions("org.jeecg.modules:zt_fymx:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtFymx ztFymx) {
        return super.exportXls(request, ztFymx, ZtFymx.class, "零件报价费用明细");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_fymx:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtFymx.class);
    }

}
