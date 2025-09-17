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
import org.jeecg.modules.ZtKhBj.entity.ZtFileUpload;
import org.jeecg.modules.ZtKhBj.service.IZtFileUploadService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.config.TaskData;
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
 * @Description: 文件上传记录表
 * @Author: jeecg-boot
 * @Date:   2025-09-16
 * @Version: V1.0
 */
@Api(tags="文件上传记录表")
@RestController
@RequestMapping("/ZtKhBj/ztFileUpload")
@Slf4j
public class ZtFileUploadController extends JeecgController<ZtFileUpload, IZtFileUploadService> {
	@Autowired
	private IZtFileUploadService ztFileUploadService;
	
	/**
	 * 分页列表查询
	 *
	 * @param ztFileUpload
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "文件上传记录表-分页列表查询")
	@ApiOperation(value="文件上传记录表-分页列表查询", notes="文件上传记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtFileUpload>> queryPageList(ZtFileUpload ztFileUpload,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtFileUpload> queryWrapper = QueryGenerator.initQueryWrapper(ztFileUpload, req.getParameterMap());
		Page<ZtFileUpload> page = new Page<ZtFileUpload>(pageNo, pageSize);
		IPage<ZtFileUpload> pageList = ztFileUploadService.page(page, queryWrapper);
		return Result.OK(pageList);
	}


	 /**
	  * 上传文件记录
	  * @param ztFileUpload
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "文件上传记录表-分页列表查询")
	 @ApiOperation(value="文件上传记录表-分页列表查询", notes="文件上传记录表-分页列表查询")
	 @GetMapping(value = "/queryList")
	 public Result<?> queryList(ZtFileUpload ztFileUpload,HttpServletRequest req) {
		 QueryWrapper<ZtFileUpload> queryWrapper = QueryGenerator.initQueryWrapper(ztFileUpload, req.getParameterMap());
		 List<ZtFileUpload> list = ztFileUploadService.list(queryWrapper);
		 return Result.OK(list);
	 }


	
	/**
	 *   添加
	 *
	 * @param ztFileUpload
	 * @return
	 */
	@AutoLog(value = "文件上传记录表-添加")
	@ApiOperation(value="文件上传记录表-添加", notes="文件上传记录表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_file_upload:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtFileUpload ztFileUpload) {
		ztFileUploadService.save(ztFileUpload);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param ztFileUpload
	 * @return
	 */
	@AutoLog(value = "文件上传记录表-编辑")
	@ApiOperation(value="文件上传记录表-编辑", notes="文件上传记录表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_file_upload:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtFileUpload ztFileUpload) {
		ztFileUploadService.updateById(ztFileUpload);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "文件上传记录表-通过id删除")
	@ApiOperation(value="文件上传记录表-通过id删除", notes="文件上传记录表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_file_upload:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztFileUploadService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "文件上传记录表-批量删除")
	@ApiOperation(value="文件上传记录表-批量删除", notes="文件上传记录表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_file_upload:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztFileUploadService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "文件上传记录表-通过id查询")
	@ApiOperation(value="文件上传记录表-通过id查询", notes="文件上传记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtFileUpload> queryById(@RequestParam(name="id",required=true) String id) {
		ZtFileUpload ztFileUpload = ztFileUploadService.getById(id);
		if(ztFileUpload==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztFileUpload);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztFileUpload
    */
    //@RequiresPermissions("org.jeecg.modules:zt_file_upload:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtFileUpload ztFileUpload) {
        return super.exportXls(request, ztFileUpload, ZtFileUpload.class, "文件上传记录表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_file_upload:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtFileUpload.class);
    }

}
