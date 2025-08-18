package org.jeecg.modules.bjConfig.ZtRcl.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.bjConfig.ZtBmcl.entity.ZtBmcl;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.bjConfig.ZtRcl.service.IZtRclService;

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
 * @Description: 热处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="热处理成本")
@RestController
@RequestMapping("/ZtRcl/ztRcl")
@Slf4j
public class ZtRclController extends JeecgController<ZtRcl, IZtRclService> {
	@Autowired
	private IZtRclService ztRclService;

	/**
	 * 分页列表查询
	 *
	 * @param ztRcl
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "热处理成本-分页列表查询")
	@ApiOperation(value="热处理成本-分页列表查询", notes="热处理成本-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtRcl>> queryPageList(ZtRcl ztRcl,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtRcl> queryWrapper = QueryGenerator.initQueryWrapper(ztRcl, req.getParameterMap());
		Page<ZtRcl> page = new Page<ZtRcl>(pageNo, pageSize);
		IPage<ZtRcl> pageList = ztRclService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 材料成本 相似度查询
	  * @param name
	  * @return
	  */
	 @ApiOperation(value="热处理成本-根据名称相似度查询", notes="热处理成本-根据名称相似度查询")
	 @GetMapping(value = "/xsdQuery")
	 public Result<?> xsdQuery(@RequestParam(name="name",required = false) String name) {
		 List<ZtRcl> list =null;
		 if (StringUtils.isBlank(name)){
			 list = ztRclService.list();
		 }else {
			 list = ztRclService.xsdQuery(name);
		 }
		 return Result.OK(list);
	 }

	/**
	 *   添加
	 *
	 * @param ztRcl
	 * @return
	 */
	@AutoLog(value = "热处理成本-添加")
	@ApiOperation(value="热处理成本-添加", notes="热处理成本-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_rcl:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtRcl ztRcl) {
		ztRclService.save(ztRcl);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztRcl
	 * @return
	 */
	@AutoLog(value = "热处理成本-编辑")
	@ApiOperation(value="热处理成本-编辑", notes="热处理成本-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_rcl:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtRcl ztRcl) {
		ztRclService.updateById(ztRcl);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "热处理成本-通过id删除")
	@ApiOperation(value="热处理成本-通过id删除", notes="热处理成本-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_rcl:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztRclService.myRemoveById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "热处理成本-批量删除")
	@ApiOperation(value="热处理成本-批量删除", notes="热处理成本-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_rcl:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztRclService.myRemoveByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "热处理成本-通过id查询")
	@ApiOperation(value="热处理成本-通过id查询", notes="热处理成本-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtRcl> queryById(@RequestParam(name="id",required=true) String id) {
		ZtRcl ztRcl = ztRclService.getById(id);
		if(ztRcl==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztRcl);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztRcl
    */
    //@RequiresPermissions("org.jeecg.modules:zt_rcl:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtRcl ztRcl) {
        return super.exportXls(request, ztRcl, ZtRcl.class, "热处理成本");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_rcl:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtRcl.class);
    }

}
