package org.jeecg.modules.layerManage.controller;

import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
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
import org.jeecg.modules.layerManage.entity.ZtFwLayer;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.service.IZtFwLayerService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.layerManage.service.IZtLayerService;
import org.jeecg.modules.layerManage.service.RequestProxyService;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.validation.AddAction;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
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
 * @Description: 服务图层
 * @Author: jeecg-boot
 * @Date:   2025-04-29
 * @Version: V1.0
 */
@Api(tags="服务图层")
@RestController
@RequestMapping("/layerManage/ztFwLayer")
@Slf4j
public class ZtFwLayerController extends JeecgController<ZtFwLayer, IZtFwLayerService> {
	@Autowired
	private IZtFwLayerService ztFwLayerService;

	@Autowired
	private IZtLayerService ztLayerService;

	@Value("${zt.server.url}")
	private String ip;
	 @Value("${server.port}")
	 private String port;



	/**
	 * 分页列表查询
	 *
	 * @param ztFwLayer
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "服务图层-分页列表查询")
	@ApiOperation(value="服务图层-分页列表查询", notes="服务图层-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtFwLayer>> queryPageList(ZtFwLayer ztFwLayer,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtFwLayer> queryWrapper = QueryGenerator.initQueryWrapper(ztFwLayer, req.getParameterMap());
		Page<ZtFwLayer> page = new Page<ZtFwLayer>(pageNo, pageSize);
		IPage<ZtFwLayer> pageList = ztFwLayerService.page(page, queryWrapper);
		List<ZtFwLayer> records =  Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>());
		List<String> layerIds = records.stream().map(ZtFwLayer::getLayerId).distinct().collect(Collectors.toList());
		if (layerIds.size()==0){
			return Result.OK(pageList);
		}
		QueryWrapper<ZtLayer> queryLayer =new QueryWrapper<>();
		queryLayer.lambda().in(ZtLayer::getId,layerIds);
		List<ZtLayer> list = ztLayerService.list(queryLayer);
		// 分组
		Map<String, ZtLayer> groupedByLayerId = list.stream().collect(Collectors.toMap(ZtLayer::getId,fwLayer -> fwLayer,(existing, replacement) -> existing));
		for (ZtFwLayer record : records) {
			String layerId = record.getLayerId();
			ZtLayer ztLayer = groupedByLayerId.get(layerId);
			if (ztLayer==null){
				continue;
			}
			record.setName(ztLayer.getName());
			String url= "http://"+ip+":"+port+"/ztsis/mapServer/"+layerId;
			record.setResourceUrl(url);
		}
		pageList.setRecords(records);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param ztFwLayer
	 * @return
	 */
	@AutoLog(value = "服务图层-添加")
	@ApiOperation(value="服务图层-添加", notes="服务图层-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_layer:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody @Validated({AddAction.class}) ZtFwLayer ztFwLayer) {
		List<String> layerIds = StrCommonUtil.split(ztFwLayer.getLayerId());
		String userName = ztFwLayer.getUserName();
		QueryWrapper<ZtFwLayer> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(ZtFwLayer::getUserName,userName).in(ZtFwLayer::getLayerId,layerIds);
		List<ZtFwLayer> oldList = Optional.ofNullable(ztFwLayerService.list(queryWrapper)).orElse(new ArrayList<>()) ;
		Map<String, ZtFwLayer> groupedByLayerId = oldList.stream().collect(Collectors.toMap(ZtFwLayer::getLayerId,fwLayer -> fwLayer,(existing, replacement) -> existing));

		List<ZtFwLayer> list = new ArrayList<>();
		for (String layerId : layerIds) {
			ZtFwLayer item = new ZtFwLayer();
			ZtFwLayer oldZtFwLayer = groupedByLayerId.get(layerId);
			if (oldZtFwLayer!=null){
				continue;
			}
			item.setLayerId(layerId);
			item.setUserName(userName);
			list.add(item);
		}

		ztFwLayerService.saveBatch(list);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztFwLayer
	 * @return
	 */
//	@AutoLog(value = "服务图层-编辑")
//	@ApiOperation(value="服务图层-编辑", notes="服务图层-编辑")
//	//@RequiresPermissions("org.jeecg.modules:zt_fw_layer:edit")
//	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
//	public Result<String> edit(@RequestBody ZtFwLayer ztFwLayer) {
//		ztFwLayerService.updateById(ztFwLayer);
//		return Result.OK("编辑成功!");
//	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "服务图层-通过id删除")
	@ApiOperation(value="服务图层-通过id删除", notes="服务图层-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_layer:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztFwLayerService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "服务图层-批量删除")
	@ApiOperation(value="服务图层-批量删除", notes="服务图层-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_fw_layer:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztFwLayerService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "服务图层-通过id查询")
	@ApiOperation(value="服务图层-通过id查询", notes="服务图层-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtFwLayer> queryById(@RequestParam(name="id",required=true) String id) {
		ZtFwLayer ztFwLayer = ztFwLayerService.getById(id);
		if(ztFwLayer==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztFwLayer);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztFwLayer
    */
    //@RequiresPermissions("org.jeecg.modules:zt_fw_layer:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtFwLayer ztFwLayer) {
        return super.exportXls(request, ztFwLayer, ZtFwLayer.class, "服务图层");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_fw_layer:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtFwLayer.class);
    }

}
