package org.jeecg.modules.layerManage.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.commons.math3.ml.neuralnet.UpdateAction;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.layerManage.entity.ZtFwKey;
import org.jeecg.modules.layerManage.service.IZtFwKeyService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.layerManage.service.IZtLayerService;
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
 * @Description: 图层服务key
 * @Author: jeecg-boot
 * @Date:   2025-04-29
 * @Version: V1.0
 */
@Api(tags="图层服务key")
@RestController
@RequestMapping("/layerManage/ztFwKey")
@Slf4j
public class ZtFwKeyController extends JeecgController<ZtFwKey, IZtFwKeyService> {
	@Autowired
	private IZtFwKeyService ztFwKeyService;


	/**
	 * 分页列表查询
	 *
	 * @param ztFwKey
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "图层服务key-分页列表查询")
	@ApiOperation(value="图层服务key-分页列表查询", notes="图层服务key-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtFwKey>> queryPageList(ZtFwKey ztFwKey,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtFwKey> queryWrapper = QueryGenerator.initQueryWrapper(ztFwKey, req.getParameterMap());
		Page<ZtFwKey> page = new Page<ZtFwKey>(pageNo, pageSize);
		IPage<ZtFwKey> pageList = ztFwKeyService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztFwKey
	 * @return
	 */
	@AutoLog(value = "图层服务key-添加")
	@ApiOperation(value="图层服务key-添加", notes="图层服务key-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_key:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody @Validated({AddAction.class}) ZtFwKey ztFwKey) {
		String uid= "layerKey_"+IdWorker.getIdStr();
		ztFwKey.setMapKey(uid);
		ztFwKey.setAvailableNum(ztFwKey.getTotalNum());
		ztFwKeyService.save(ztFwKey);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztFwKey
	 * @return
	 */
	@AutoLog(value = "图层服务key-编辑")
	@ApiOperation(value="图层服务key-编辑", notes="图层服务key-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_key:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody @Validated({UpdateAction.class}) ZtFwKey ztFwKey) {
		ztFwKeyService.updateById(ztFwKey);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "图层服务key-通过id删除")
	@ApiOperation(value="图层服务key-通过id删除", notes="图层服务key-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_key:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztFwKeyService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "图层服务key-批量删除")
	@ApiOperation(value="图层服务key-批量删除", notes="图层服务key-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_key:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztFwKeyService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "图层服务key-通过id查询")
	@ApiOperation(value="图层服务key-通过id查询", notes="图层服务key-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtFwKey> queryById(@RequestParam(name="id",required=true) String id) {
		ZtFwKey ztFwKey = ztFwKeyService.getById(id);
		if(ztFwKey==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztFwKey);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztFwKey
    */
    //@RequiresPermissions("org.jeecg.modules:zt_fw_key:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtFwKey ztFwKey) {
        return super.exportXls(request, ztFwKey, ZtFwKey.class, "图层服务key");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_fw_key:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtFwKey.class);
    }

}
