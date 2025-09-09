package org.jeecg.modules.bjConfig.ZtJccb.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccb;
import org.jeecg.modules.bjConfig.ZtJccb.service.IZtJccbService;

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
 * @Description: 机床成本表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="机床成本表")
@RestController
@RequestMapping("/ZtJccb/ztJccb")
@Slf4j
public class ZtJccbController extends JeecgController<ZtJccb, IZtJccbService> {
	@Autowired
	private IZtJccbService ztJccbService;

	/**
	 * 分页列表查询
	 *
	 * @param ztJccb
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "机床成本表-分页列表查询")
	@ApiOperation(value="机床成本表-分页列表查询", notes="机床成本表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtJccb>> queryPageList(ZtJccb ztJccb,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtJccb> queryWrapper = QueryGenerator.initQueryWrapper(ztJccb, req.getParameterMap());
		Page<ZtJccb> page = new Page<ZtJccb>(pageNo, pageSize);
		IPage<ZtJccb> pageList = ztJccbService.page(page, queryWrapper);
		List<ZtJccb> records = Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>());
		ztJccbService.setInfo(records);
		return Result.OK(pageList);
	}

	 /**
	  * 根据尺寸和材料获取可以加工的机床
	  * @param mpcc
	  * @param clId
	  * @return
	  */
	 @ApiOperation(value="机床成本表-根据尺寸和材料获取可以加工的机床", notes="机床成本表-根据尺寸和材料获取可以加工的机床")
	 @GetMapping(value = "/matchJcList")
	 public Result<?> matchJcList(@RequestParam(name="mpcc") String mpcc, @RequestParam(name="clId") String clId) {
		 if (StringUtils.isBlank(mpcc) || StringUtils.isBlank(clId)){
			 return Result.error("错误参数！");
		 }
		 List<ZtJccb> ztJccbs = ztJccbService.matchJcList(mpcc, clId);
		 return Result.OK(ztJccbs);
	 }



	/**
	 *   添加
	 *
	 * @param ztJccb
	 * @return
	 */
	@AutoLog(value = "机床成本表-添加")
	@ApiOperation(value="机床成本表-添加", notes="机床成本表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtJccb ztJccb) {
		ztJccbService.saveInfo(ztJccb);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztJccb
	 * @return
	 */
	@AutoLog(value = "机床成本表-编辑")
	@ApiOperation(value="机床成本表-编辑", notes="机床成本表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtJccb ztJccb) {
		ztJccbService.updateInfoById(ztJccb);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "机床成本表-通过id删除")
	@ApiOperation(value="机床成本表-通过id删除", notes="机床成本表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztJccbService.myRemoveById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "机床成本表-批量删除")
	@ApiOperation(value="机床成本表-批量删除", notes="机床成本表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztJccbService.myRemoveByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "机床成本表-通过id查询")
	@ApiOperation(value="机床成本表-通过id查询", notes="机床成本表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtJccb> queryById(@RequestParam(name="id",required=true) String id) {
		ZtJccb ztJccb = ztJccbService.getInfoById(id);
		if(ztJccb==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztJccb);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztJccb
    */
    //@RequiresPermissions("org.jeecg.modules:zt_jccb:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtJccb ztJccb) {
        return super.exportXls(request, ztJccb, ZtJccb.class, "机床成本表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_jccb:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtJccb.class);
    }

}
