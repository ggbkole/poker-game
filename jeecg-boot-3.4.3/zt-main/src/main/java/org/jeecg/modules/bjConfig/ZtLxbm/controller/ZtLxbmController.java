package org.jeecg.modules.bjConfig.ZtLxbm.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.ZtKhBj.Enums.BjlxEnum;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.jeecg.modules.bjConfig.ZtLxbm.service.IZtLxbmService;
import org.jeecg.modules.enums.YnEnum;
import org.jeecg.modules.excel.util.ZtExcelExportUtil;
import org.jeecg.modules.util.ServiceImplUtil;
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
  *
  * 存储 材料 和 热处理 表面处理的 所有的别名 根据type 区分对应枚举为 BjlxEnum
 * @Description: 类型别名表
 * @Author: jeecg-boot
 * @Date:   2025-08-07
 * @Version: V1.0
 */
@Api(tags="类型别名表")
@RestController
@RequestMapping("/ZtLxbm/ztLxbm")
@Slf4j
public class ZtLxbmController extends JeecgController<ZtLxbm, IZtLxbmService> {
	@Autowired
	private IZtLxbmService ztLxbmService;

	/**
	 * 分页列表查询
	 *
	 * @param ztLxbm
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "类型别名表-分页列表查询")
	@ApiOperation(value="类型别名表-分页列表查询", notes="类型别名表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtLxbm>> queryPageList(ZtLxbm ztLxbm,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtLxbm> queryWrapper = QueryGenerator.initQueryWrapper(ztLxbm, req.getParameterMap());
		Page<ZtLxbm> page = new Page<ZtLxbm>(pageNo, pageSize);
		IPage<ZtLxbm> pageList = ztLxbmService.page(page, queryWrapper);
		return Result.OK(pageList);
	}



	 /**
	  * 分页列表查询
	  *
	  * @param ztLxbm
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "类型别名表-分页列表查询")
	 @ApiOperation(value="类型别名表-未分类分页列表查询", notes="类型别名表-分页列表查询")
	 @GetMapping(value = "/wflList")
	 public Result<IPage<ZtLxbm>> queryWflList(ZtLxbm ztLxbm,
											   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
												@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
												HttpServletRequest req) {
		 QueryWrapper<ZtLxbm> queryWrapper = QueryGenerator.initQueryWrapper(ztLxbm, req.getParameterMap());
		 queryWrapper.lambda().eq(ZtLxbm::getHasSb, YnEnum.YES.getValue()).and(item->item.isNull(ZtLxbm::getMainId).or().eq(ZtLxbm::getMainId, ""));
		 Page<ZtLxbm> page = new Page<ZtLxbm>(pageNo, pageSize);
		 IPage<ZtLxbm> pageList = ztLxbmService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }



	/**
	 *   添加
	 *
	 * @param ztLxbm
	 * @return
	 */
	@AutoLog(value = "类型别名表-添加")
	@ApiOperation(value="类型别名表-添加", notes="类型别名表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_lxbm:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtLxbm ztLxbm) {
		ztLxbmService.save(ztLxbm);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztLxbm
	 * @return
	 */
	@AutoLog(value = "类型别名表-编辑")
	@ApiOperation(value="类型别名表-编辑", notes="类型别名表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_lxbm:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtLxbm ztLxbm) {
		ztLxbmService.updateById(ztLxbm);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "类型别名表-通过id删除")
	@ApiOperation(value="类型别名表-通过id删除", notes="类型别名表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_lxbm:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztLxbmService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "类型别名表-批量删除")
	@ApiOperation(value="类型别名表-批量删除", notes="类型别名表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_lxbm:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztLxbmService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "类型别名表-通过id查询")
	@ApiOperation(value="类型别名表-通过id查询", notes="类型别名表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtLxbm> queryById(@RequestParam(name="id",required=true) String id) {
		ZtLxbm ztLxbm = ztLxbmService.getById(id);
		if(ztLxbm==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztLxbm);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztLxbm
    */
    //@RequiresPermissions("org.jeecg.modules:zt_lxbm:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtLxbm ztLxbm) {
        return super.exportXls(request, ztLxbm, ZtLxbm.class, "类型别名表");
    }


	 //@AutoLog(value = "类型别名表-分页列表查询")
	 @ApiOperation(value="类型别名表-导出未分类列表", notes="类型别名表-导出未分类列表")
	 @GetMapping(value = "/wflExportXls")
	 public void wflExportXls(ZtLxbm ztLxbm,HttpServletRequest req,HttpServletResponse response) throws IOException {
		 QueryWrapper<ZtLxbm> queryWrapper = QueryGenerator.initQueryWrapper(ztLxbm, req.getParameterMap());
		 queryWrapper.lambda().eq(ZtLxbm::getHasSb, YnEnum.YES.getValue()).and(item->item.isNull(ZtLxbm::getMainId).or().eq(ZtLxbm::getMainId, ""));
		 List<ZtLxbm> list = ztLxbmService.list(queryWrapper);
		 //配置选中数据查询条件
		 String selections = req.getParameter("selections");
		 if (org.apache.commons.lang3.StringUtils.isNotEmpty(selections)) {
			 List<String> selectionList = Arrays.asList(selections.split(","));
			 queryWrapper.in("id", selectionList);
		 }
		 // 导出的字段
		 String exportFields = req.getParameter("exportFields");
		 String[] exportFieldArr = org.apache.commons.lang3.StringUtils.isBlank(exportFields) ? null : exportFields.split(",");
		 // 执行导出
		 ZtExcelExportUtil.exportExcel(response, "未识别类型导出", ZtLxbm.class, list, exportFieldArr);
	 }





    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_lxbm:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtLxbm.class);
    }

}
