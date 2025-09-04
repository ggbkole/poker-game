package org.jeecg.modules.ZtKhBj.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.ZtKhBj.Enums.BjzbztEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbjExport;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.bjConfig.util.OrderNumberGenerator;
import org.jeecg.modules.excel.util.ZtExcelExportUtil;
import org.jeecg.modules.validation.AddAction;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 客户报价主表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="客户报价主表")
@RestController
@RequestMapping("/ZtKhBj/ztKhBj")
@Slf4j
public class ZtKhBjController extends JeecgController<ZtKhBj, IZtKhBjService> {
	@Autowired
	private IZtKhBjService ztKhBjService;

	/**
	 * 分页列表查询
	 *
	 * @param ztKhBj
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "客户报价主表-分页列表查询")
	@ApiOperation(value="客户报价主表-分页列表查询", notes="客户报价主表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtKhBj>> queryPageList(ZtKhBj ztKhBj,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtKhBj> queryWrapper = QueryGenerator.initQueryWrapper(ztKhBj, req.getParameterMap());
		Page<ZtKhBj> page = new Page<ZtKhBj>(pageNo, pageSize);
		IPage<ZtKhBj> pageList = ztKhBjService.page(page, queryWrapper);

		List<ZtKhBj> records = Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>());
		for (ZtKhBj record : records) {
			ztKhBjService.setInfo(record);
		}
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztKhBj
	 * @return
	 */
	@AutoLog(value = "客户报价主表-添加")
	@ApiOperation(value="客户报价主表-添加", notes="客户报价主表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_kh_bj:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody @Validated({AddAction.class}) ZtKhBj ztKhBj) {
		// 设置单号
		String orderId = OrderNumberGenerator.generateOrderNumber();
		ztKhBj.setId(orderId);
		ztKhBjService.save(ztKhBj);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztKhBj
	 * @return
	 */
	@AutoLog(value = "客户报价主表-编辑")
	@ApiOperation(value="客户报价主表-编辑", notes="客户报价主表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_kh_bj:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtKhBj ztKhBj) {
//		ztKhBj.setDh(null);
		ztKhBjService.updateById(ztKhBj);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户报价主表-通过id删除")
	@ApiOperation(value="客户报价主表-通过id删除", notes="客户报价主表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_kh_bj:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztKhBjService.myRemoveById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "客户报价主表-批量删除")
	@ApiOperation(value="客户报价主表-批量删除", notes="客户报价主表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_kh_bj:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztKhBjService.myRemoveByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "客户报价主表-通过id查询")
	@ApiOperation(value="客户报价主表-通过id查询", notes="客户报价主表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtKhBj> queryById(@RequestParam(name="id",required=true) String id) {
		ZtKhBj ztKhBj = ztKhBjService.getById(id);
		if(ztKhBj==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztKhBj);
	}

	 /**
	  * 归档
	  * @param id
	  * @return
	  */
	 @ApiOperation(value="客户报价主表-改变状态", notes="客户报价主表-改变状态")
	 @GetMapping(value = "/changeById")
	 public Result<?> changeById(@RequestParam(name="id",required=true) String id,
								 @RequestParam(name="state",required=true) String state) {

		 ZtKhBj ztKhBj = ztKhBjService.getById(id);
		 if(ztKhBj==null) {
			 return Result.error("未找到对应数据");
		 }
		 Boolean b = BjzbztEnum.checkValueExist(state);
		 if (!b){
			 return Result.error("该状态不存在");
		 }
		 ztKhBj.setState(state);
		 ztKhBjService.updateById(ztKhBj);
		 return Result.OK("归档成功");
	 }


    /**
    * 导出excel
    *
    * @param request
    * @param ztKhBj
    */
    //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtKhBj ztKhBj) {
        return super.exportXls(request, ztKhBj, ZtKhBj.class, "客户报价主表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_kh_bj:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtKhBj.class);
    }

}
