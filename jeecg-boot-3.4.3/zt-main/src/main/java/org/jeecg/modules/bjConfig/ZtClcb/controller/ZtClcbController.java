package org.jeecg.modules.bjConfig.ZtClcb.controller;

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
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtClcb.service.IZtClcbService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.excel.util.ZtExcelExportUtil;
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
 * @Description: 材料成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="材料成本")
@RestController
@RequestMapping("/ZtClcb/ztClcb")
@Slf4j
public class ZtClcbController extends JeecgController<ZtClcb, IZtClcbService> {
	@Autowired
	private IZtClcbService ztClcbService;

	/**
	 * 分页列表查询
	 *
	 * @param ztClcb
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "材料成本-分页列表查询")
	@ApiOperation(value="材料成本-分页列表查询", notes="材料成本-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtClcb>> queryPageList(ZtClcb ztClcb,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtClcb> queryWrapper = QueryGenerator.initQueryWrapper(ztClcb, req.getParameterMap());
		Page<ZtClcb> page = new Page<ZtClcb>(pageNo, pageSize);
		IPage<ZtClcb> pageList = ztClcbService.page(page, queryWrapper);
		List<ZtClcb> records = pageList.getRecords();
		ztClcbService.setClJgmxList(records);
		return Result.OK(pageList);
	}


	 /**
	  * 材料成本 相似度查询
	  * @param name
	  * @return
	  */
	 @ApiOperation(value="材料成本-根据名称相似度查询", notes="材料成本-根据名称相似度查询")
	 @GetMapping(value = "/xsdQuery")
	 public Result<?> xsdQuery(@RequestParam(name="czlx",required = false) String czlx,@RequestParam(name="name",required = false) String name) {
		 List<ZtClcb> list =null;
		 if (StringUtils.isBlank(name)){
			 QueryWrapper<ZtClcb> queryWrapper = new QueryWrapper<>();
			 if (StringUtils.isNotBlank(czlx)){
				 queryWrapper.lambda().eq(ZtClcb::getCzlx,czlx);
			 }
			 list = ztClcbService.list(queryWrapper);
		 }else {
			 list = ztClcbService.xsdQuery(czlx,name);
		 }
		 return Result.OK(list);
	 }



	/**
	 *   添加
	 *
	 * @param ztClcb
	 * @return
	 */
	@AutoLog(value = "材料成本-添加")
	@ApiOperation(value="材料成本-添加", notes="材料成本-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_clcb:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtClcb ztClcb) {
		Boolean b = ztClcbService.saveInfo(ztClcb);
		return b?Result.OK("添加成功！"):Result.error("添加 失败");
	}

	/**
	 *  编辑
	 *
	 * @param ztClcb
	 * @return
	 */
	@AutoLog(value = "材料成本-编辑")
	@ApiOperation(value="材料成本-编辑", notes="材料成本-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_clcb:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtClcb ztClcb) {
		ztClcbService.updateById(ztClcb);
		return  Result.OK("编辑成功!");
	}


	 /**
	  *  编辑
	  *
	  * @param ztClcb
	  * @return
	  */
	 @AutoLog(value = "材料成本-详细信息整体编辑")
	 @ApiOperation(value="材料成本-详细信息整体编辑", notes="材料成本-详细信息整体编辑")
	 //@RequiresPermissions("org.jeecg.modules:zt_clcb:edit")
	 @RequestMapping(value = "/infoEdit", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> infoEdit(@RequestBody ZtClcb ztClcb) {
		 Boolean b = ztClcbService.updateInfoById(ztClcb);
		 return  b?Result.OK("编辑成功!"):Result.error("编辑错误");
	 }

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "材料成本-通过id删除")
	@ApiOperation(value="材料成本-通过id删除", notes="材料成本-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_clcb:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztClcbService.myRemoveById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "材料成本-批量删除")
	@ApiOperation(value="材料成本-批量删除", notes="材料成本-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_clcb:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztClcbService.myRemoveByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "材料成本-通过id查询")
	@ApiOperation(value="材料成本-通过id查询", notes="材料成本-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtClcb> queryById(@RequestParam(name="id",required=true) String id) {
		ZtClcb ztClcb = ztClcbService.getInfoById(id);
		if(ztClcb==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztClcb);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztClcb
    */
    //@RequiresPermissions("org.jeecg.modules:zt_clcb:exportXls")
    @RequestMapping(value = "/exportXls")
    public void exportXls(HttpServletRequest request,HttpServletResponse response,ZtClcb ztClcb) throws IOException {
		//  导出数据
		QueryWrapper<ZtClcb> queryWrapper = QueryGenerator.initQueryWrapper(ztClcb, request.getParameterMap());
		//配置选中数据查询条件
		String selections = request.getParameter("selections");
		if (StringUtils.isNotEmpty(selections)) {
			List<String> selectionList = Arrays.asList(selections.split(","));
			queryWrapper.in("id", selectionList);
		}
		List<ZtClcb> list =  Optional.ofNullable(ztClcbService.list(queryWrapper)).orElse(new ArrayList<>());
		ztClcbService.setClJgmxList(list);
		// 导出的字段
		String exportFields = request.getParameter("exportFields");
		String[] exportFieldArr = StringUtils.isBlank(exportFields) ? null : exportFields.split(",");
		// 执行导出
		ZtExcelExportUtil.exportExcel(response, "材料成本", ZtClcb.class, list, exportFieldArr);
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_clcb:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtClcb.class);
    }

}
