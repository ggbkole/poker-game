package org.jeecg.modules.bjConfig.ZtJdcb.controller;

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
import org.jeecg.modules.bjConfig.ZtJdcb.entity.ZtJdcb;
import org.jeecg.modules.bjConfig.ZtJdcb.service.IZtJdcbService;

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
 * @Description: 精度成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="精度成本")
@RestController
@RequestMapping("/ZtJdcb/ztJdcb")
@Slf4j
public class ZtJdcbController extends JeecgController<ZtJdcb, IZtJdcbService> {
	@Autowired
	private IZtJdcbService ztJdcbService;

	/**
	 * 分页列表查询
	 *
	 * @param ztJdcb
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "精度成本-分页列表查询")
	@ApiOperation(value="精度成本-分页列表查询", notes="精度成本-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtJdcb>> queryPageList(ZtJdcb ztJdcb,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtJdcb> queryWrapper = QueryGenerator.initQueryWrapper(ztJdcb, req.getParameterMap());
		Page<ZtJdcb> page = new Page<ZtJdcb>(pageNo, pageSize);
		IPage<ZtJdcb> pageList = ztJdcbService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztJdcb
	 * @return
	 */
	@AutoLog(value = "精度成本-添加")
	@ApiOperation(value="精度成本-添加", notes="精度成本-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_jdcb:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtJdcb ztJdcb) {
		ztJdcbService.save(ztJdcb);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztJdcb
	 * @return
	 */
	@AutoLog(value = "精度成本-编辑")
	@ApiOperation(value="精度成本-编辑", notes="精度成本-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_jdcb:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtJdcb ztJdcb) {
		ztJdcbService.updateById(ztJdcb);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "精度成本-通过id删除")
	@ApiOperation(value="精度成本-通过id删除", notes="精度成本-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_jdcb:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztJdcbService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "精度成本-批量删除")
	@ApiOperation(value="精度成本-批量删除", notes="精度成本-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_jdcb:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztJdcbService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "精度成本-通过id查询")
	@ApiOperation(value="精度成本-通过id查询", notes="精度成本-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtJdcb> queryById(@RequestParam(name="id",required=true) String id) {
		ZtJdcb ztJdcb = ztJdcbService.getById(id);
		if(ztJdcb==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztJdcb);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztJdcb
    */
    //@RequiresPermissions("org.jeecg.modules:zt_jdcb:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtJdcb ztJdcb) {
        return super.exportXls(request, ztJdcb, ZtJdcb.class, "精度成本");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_jdcb:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtJdcb.class);
    }

}
