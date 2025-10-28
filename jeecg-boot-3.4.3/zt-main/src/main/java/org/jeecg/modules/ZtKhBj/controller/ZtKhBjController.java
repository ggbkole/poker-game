package org.jeecg.modules.ZtKhBj.controller;

import java.time.LocalDate;
import java.time.ZoneId;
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
import org.jeecg.modules.ZtKhBj.Enums.BjzbztEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbjExport;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.ZtKhBj.util.SzhUtil;
import org.jeecg.modules.ZtKhBj.vo.LjbjExVo;
import org.jeecg.modules.ZtKhBj.vo.ZtKhBjExVo;
import org.jeecg.modules.aspect.annotation.ZtAutoDict;
import org.jeecg.modules.bjConfig.util.OrderNumberGenerator;
import org.jeecg.modules.excel.util.ZtExcelExportUtil;
import org.jeecg.modules.validation.AddAction;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.BeanUtils;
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

//	 @Autowired
//	 private SzhUtil szhUtil;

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
								   @RequestParam(name="isSb",defaultValue="false") Boolean isSb,
								   HttpServletRequest req) {
		QueryWrapper<ZtKhBj> queryWrapper = QueryGenerator.initQueryWrapper(ztKhBj, req.getParameterMap());
		if (isSb){
			List<String> spIdList = Optional.ofNullable(ztKhBjService.getSpIdList()).orElse(new ArrayList<>()) ;
			if (spIdList.isEmpty()){
				spIdList.add("1");
			}
			queryWrapper.lambda().in(ZtKhBj::getId, spIdList);
		}
		Page<ZtKhBj> page = new Page<ZtKhBj>(pageNo, pageSize);
		IPage<ZtKhBj> pageList = ztKhBjService.page(page, queryWrapper);

		List<ZtKhBj> records = Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>());
		for (ZtKhBj record : records) {
			ztKhBjService.setInfo(record);
		}
		return Result.OK(pageList);
	}

	// ztKhBjService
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
	 @ApiOperation(value="客户报价主表-分页列表查询错误的数据列表", notes="客户报价主表-分页列表查询错误的数据列表")
	 @GetMapping(value = "/errorList")
	 @ZtAutoDict
	 public Result<IPage<ZtKhBj>> queryErrorList(ZtKhBj ztKhBj,
												@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
												@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
												HttpServletRequest req) {
		 List<String> ids = Optional.ofNullable(ztKhBjService.getErrorList()).orElse(new ArrayList<>());
		 if (ids.isEmpty()){
			 ids.add("1");
		 }
		 QueryWrapper<ZtKhBj> queryWrapper = QueryGenerator.initQueryWrapper(ztKhBj, req.getParameterMap());
		 queryWrapper.lambda().in(ZtKhBj::getId, ids);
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
		ztKhBjService.mySave(ztKhBj);
		return Result.OK("添加成功！");
	}


	 /**
	  *
	  * @return
	  */
	 @AutoLog(value = "客户报价主表-检查试制号是否重复")
	 @ApiOperation(value="客户报价主表-检查试制号是否重复", notes="客户报价主表-检查试制号是否重复")
	 //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:add")
	 @PostMapping(value = "/checkSzh")
	 public Result<?> checkSzh(@RequestParam(name="str", required = true) String str){
//		 Boolean b = szhUtil.checkSzhs(str);
//		 if (!b){
//			 return Result.OK("试制号错误！");
//		 }
		 ZtKhBj ztKhBj = ztKhBjService.getSzh(str);
		 if (ztKhBj!=null){
			 return Result.error("错误试制号不能重复");
		 }
		 return Result.OK();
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
	  * 导出每天的数据
	  * @param request
	  * @param ztKhBj
	  */
	 //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:exportXls")
	 @RequestMapping(value = "/exportXls")
	 public void exportInfo(HttpServletRequest request,HttpServletResponse response,ZtKhBj ztKhBj) throws IOException {
		 // 导出管理
		 QueryWrapper<ZtKhBj> queryWrapper = QueryGenerator.initQueryWrapper(ztKhBj, request.getParameterMap());
		 List<ZtKhBj> list =  Optional.ofNullable(ztKhBjService.list(queryWrapper)).orElse(new ArrayList<>());
		 List<ZtKhBjExVo> voList = new ArrayList<>();
		 for (ZtKhBj khBj : list) {
			 ztKhBjService.setInfo(khBj);
			 ZtKhBjExVo ztKhBjExVo = new ZtKhBjExVo();
			 BeanUtils.copyProperties(khBj, ztKhBjExVo);
			 List<ZtLjbj> ljList = khBj.getList();
			 List<LjbjExVo> ljVoList = new ArrayList<>();
			 for (ZtLjbj ljbj : ljList) {
				 LjbjExVo ljVo = new LjbjExVo();
				 BeanUtils.copyProperties(ljbj, ljVo);
				 ljVoList.add(ljVo);
			 }
			 ztKhBjExVo.setLjbjExVoList(ljVoList);
			 voList.add(ztKhBjExVo);
		 }
		 // 执行导出
		 ZtExcelExportUtil.exportExcel(response, "零件数据", ZtKhBjExVo.class, voList, null);
	 }


//    /**
//    * 导出excel
//    *
//    * @param request
//    * @param ztKhBj
//    */
//    //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:exportXls")
//    @RequestMapping(value = "/exportXls")
//    public ModelAndView exportXls(HttpServletRequest request, ZtKhBj ztKhBj) {
//        return super.exportXls(request, ztKhBj, ZtKhBj.class, "客户报价主表");
//    }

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
