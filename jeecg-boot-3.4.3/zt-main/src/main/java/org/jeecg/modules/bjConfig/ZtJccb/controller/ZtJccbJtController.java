package org.jeecg.modules.bjConfig.ZtJccb.controller;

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
import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccbJt;
import org.jeecg.modules.bjConfig.ZtJccb.service.IZtJccbJtService;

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
 * @Description: 机床成本阶梯
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Api(tags="机床成本阶梯")
@RestController
@RequestMapping("/bjConfig/ztJccbJt")
@Slf4j
public class ZtJccbJtController extends JeecgController<ZtJccbJt, IZtJccbJtService> {
	@Autowired
	private IZtJccbJtService ztJccbJtService;
	
	/**
	 * 分页列表查询
	 *
	 * @param ztJccbJt
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "机床成本阶梯-分页列表查询")
	@ApiOperation(value="机床成本阶梯-分页列表查询", notes="机床成本阶梯-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtJccbJt>> queryPageList(ZtJccbJt ztJccbJt,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtJccbJt> queryWrapper = QueryGenerator.initQueryWrapper(ztJccbJt, req.getParameterMap());
		Page<ZtJccbJt> page = new Page<ZtJccbJt>(pageNo, pageSize);
		IPage<ZtJccbJt> pageList = ztJccbJtService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param ztJccbJt
	 * @return
	 */
	@AutoLog(value = "机床成本阶梯-添加")
	@ApiOperation(value="机床成本阶梯-添加", notes="机床成本阶梯-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb_jt:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtJccbJt ztJccbJt) {
		ztJccbJtService.save(ztJccbJt);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param ztJccbJt
	 * @return
	 */
	@AutoLog(value = "机床成本阶梯-编辑")
	@ApiOperation(value="机床成本阶梯-编辑", notes="机床成本阶梯-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb_jt:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtJccbJt ztJccbJt) {
		ztJccbJtService.updateById(ztJccbJt);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "机床成本阶梯-通过id删除")
	@ApiOperation(value="机床成本阶梯-通过id删除", notes="机床成本阶梯-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb_jt:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztJccbJtService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "机床成本阶梯-批量删除")
	@ApiOperation(value="机床成本阶梯-批量删除", notes="机床成本阶梯-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_jccb_jt:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztJccbJtService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "机床成本阶梯-通过id查询")
	@ApiOperation(value="机床成本阶梯-通过id查询", notes="机床成本阶梯-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtJccbJt> queryById(@RequestParam(name="id",required=true) String id) {
		ZtJccbJt ztJccbJt = ztJccbJtService.getById(id);
		if(ztJccbJt==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztJccbJt);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztJccbJt
    */
    //@RequiresPermissions("org.jeecg.modules:zt_jccb_jt:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtJccbJt ztJccbJt) {
        return super.exportXls(request, ztJccbJt, ZtJccbJt.class, "机床成本阶梯");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_jccb_jt:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtJccbJt.class);
    }

}
