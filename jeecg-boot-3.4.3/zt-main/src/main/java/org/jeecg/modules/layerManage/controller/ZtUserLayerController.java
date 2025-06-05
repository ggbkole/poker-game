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
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.layerManage.entity.ZtUserLayer;
import org.jeecg.modules.layerManage.service.IZtUserLayerService;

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
 * @Description: 用户图层表
 * @Author: jeecg-boot
 * @Date:   2023-09-25
 * @Version: V1.0
 */
@Api(tags="用户图层表")
@RestController
@RequestMapping("/layerManage/ztUserLayer")
@Slf4j
public class ZtUserLayerController extends JeecgController<ZtUserLayer, IZtUserLayerService> {
	@Autowired
	private IZtUserLayerService ztUserLayerService;

	/**
	 * 分页列表查询
	 *
	 * @param ztUserLayer
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "用户图层表-分页列表查询")
	@ApiOperation(value="用户图层表-分页列表查询", notes="用户图层表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtUserLayer>> queryPageList(ZtUserLayer ztUserLayer,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtUserLayer> queryWrapper = QueryGenerator.initQueryWrapper(ztUserLayer, req.getParameterMap());
		Page<ZtUserLayer> page = new Page<ZtUserLayer>(pageNo, pageSize);
		IPage<ZtUserLayer> pageList = ztUserLayerService.page(page, queryWrapper);
		List<ZtUserLayer> records = pageList.getRecords();
		records.forEach(item->{
			if (item.getEndTime()==null || item.getEndTime().getTime()<= System.currentTimeMillis()){
				item.setStatus("已过期");
			}else {
				ZtUserLayer userLayerById = ztUserLayerService.getUserLayerById(item.getId());
				if (userLayerById != null) {
					item.setResidueNum(userLayerById.getResidueNum());
				}
				item.setStatus("生效中");
			}
		});

		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztUserLayer
	 * @return
	 */
	@AutoLog(value = "用户图层表-添加")
	@ApiOperation(value="用户图层表-添加", notes="用户图层表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_user_layer:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtUserLayer ztUserLayer) {
		ztUserLayerService.save(ztUserLayer);
		ztUserLayerService.deleteAllCache();
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztUserLayer
	 * @return
	 */
	@AutoLog(value = "用户图层表-编辑")
	@ApiOperation(value="用户图层表-编辑", notes="用户图层表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_user_layer:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtUserLayer ztUserLayer) {
		ztUserLayerService.deleteAllCache();
		ztUserLayerService.updateById(ztUserLayer);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户图层表-通过id删除")
	@ApiOperation(value="用户图层表-通过id删除", notes="用户图层表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_user_layer:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztUserLayerService.removeById(id);
		ztUserLayerService.deleteAllCache();
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用户图层表-批量删除")
	@ApiOperation(value="用户图层表-批量删除", notes="用户图层表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_user_layer:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztUserLayerService.removeByIds(Arrays.asList(ids.split(",")));
		ztUserLayerService.deleteAllCache();
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "用户图层表-通过id查询")
	@ApiOperation(value="用户图层表-通过id查询", notes="用户图层表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtUserLayer> queryById(@RequestParam(name="id",required=true) String id) {
		ZtUserLayer ztUserLayer = ztUserLayerService.getById(id);
		if(ztUserLayer==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztUserLayer);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztUserLayer
    */
    //@RequiresPermissions("org.jeecg.modules:zt_user_layer:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtUserLayer ztUserLayer) {
        return super.exportXls(request, ztUserLayer, ZtUserLayer.class, "用户图层表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_user_layer:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtUserLayer.class);
    }

}
