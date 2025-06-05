package org.jeecg.modules.commonTj.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.stream.Stream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.commonTj.entity.ZtTjInfo;
import org.jeecg.modules.commonTj.service.IZtTjInfoService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.commonTj.service.ZtCommonTjService;
import org.jeecg.modules.commonTj.vo.TjVo;
import org.jeecg.modules.commonTj.vo.ZtTjInfoVo;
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
 * @Description: 全局统计条件记录表
 * @Author: jeecg-boot
 * @Date:   2024-12-25
 * @Version: V1.0
 */
@Api(tags="全局统计条件记录表")
@RestController
@RequestMapping("/commonTj/ztTjInfo")
@Slf4j
public class ZtTjInfoController extends JeecgController<ZtTjInfo, IZtTjInfoService> {
	@Autowired
	private IZtTjInfoService ztTjInfoService;

	 @Autowired
	 private ZtCommonTjService commonTjService;

	/**
	 * 分页列表查询 需修改
	 *
	 * @param ztTjInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "全局统计条件记录表-分页列表查询")
	@ApiOperation(value="全局统计条件记录表-分页列表查询", notes="全局统计条件记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtTjInfoVo>> queryPageList(ZtTjInfo ztTjInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtTjInfo> queryWrapper = QueryGenerator.initQueryWrapper(ztTjInfo, req.getParameterMap());
		Page<ZtTjInfo> page = new Page<ZtTjInfo>(pageNo, pageSize);
		IPage<ZtTjInfo> pageList = ztTjInfoService.page(page, queryWrapper);
		List<ZtTjInfoVo> list = ztTjInfoService.transform(pageList.getRecords());
		IPage<ZtTjInfoVo> page1 = this.getPage(pageList, ZtTjInfoVo.class);
		page1.setRecords(list);
		return Result.OK(page1);
	}

	private<T,K> IPage<K> getPage(IPage<T> pageList,Class<K> clazz){
		List<T> list = Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>());
		IPage<K> pageList2 = new Page<K>(pageList.getCurrent(), pageList.getPages());
		if (list.size()==0){
			return pageList2;
		}
		pageList2.setTotal(pageList.getTotal());
		pageList2.setPages(pageList.getPages());
		pageList2.setSize(pageList.getSize());
		pageList2.setCurrent(pageList.getCurrent());
		pageList2.setRecords(new ArrayList<>());
		return pageList2;
	}

	 /**
	  * 根据多个codes 获取数据
	  * @return
	  */
	 @ApiOperation(value = "获取多个统计项-根据codes", notes = "获取多个统计项-根据codes")
	 @PostMapping(value = "/getTjListByCodes")
	 public Result<?> getGroupBy(@RequestBody Map<String,Map<String,String>> paramMap){
		 if (paramMap==null){
			return Result.error("参数错误");
		 }
		 List<String> codeList = new ArrayList<>(paramMap.keySet());
		 List<ZtTjInfoVo> list = ztTjInfoService.getByCodes(codeList);
		 Map<String,Object> allMap = new HashMap<>();
		 for (ZtTjInfoVo item : list) {
			 String code = item.getCode();
			 List<ZtTjInfoVo.ParamOne> paramOneList =new ArrayList<>();
			 Map<String, String> param = paramMap.get(code);
			 if (param!=null){
				 for (String key : param.keySet()) {
					 ZtTjInfoVo.ParamOne paramOne = new ZtTjInfoVo.ParamOne();
					 paramOne.setKey(key);
					 paramOne.setValue(param.get(key));
					 paramOneList.add(paramOne);
				 }
			 }
			 if ( paramOneList.size()==0){
				 // 获取默认查询参数
				 paramOneList = item.getParamList();
			 }
			 Map<String, Object> map = commonTjService.get(item.getTjVoList(),paramOneList);
			 allMap.put(code,map);
		 }
		 return Result.OK(allMap);
	 }

	 /**
	  * 根据codes 获取请求示例
	  * @param codeList
	  * @return
	  */
	 @ApiOperation(value = "根据codes获取请求示例", notes = "根据codes获取请求示例")
	 @PostMapping(value = "/getReqExample")
	 public Result<?> getReqExample(@RequestBody List<String> codeList){
		 if (codeList==null || codeList.size()==0){
			 return Result.error("参数错误");
		 }
		 List<ZtTjInfoVo> list = ztTjInfoService.getByCodes(codeList);
		 Map<String,List<ZtTjInfoVo.ParamOne>> paramMap = new HashMap<>();
		 Map<String,Map<String,String>> reqParamMap = new HashMap<>();
		 for (ZtTjInfoVo item : list) {
			 String code = item.getCode();
			 List<ZtTjInfoVo.ParamOne> paramOneList = item.getParamList();
			 paramMap.put(code,paramOneList);
			 // 格式转化
			 Map<String, String> reqMap = paramOneList.stream().collect(Collectors.toMap(ZtTjInfoVo.ParamOne::getKey, ZtTjInfoVo.ParamOne::getValue));
			 reqParamMap.put(code,reqMap);
		 }

		 // 请求格式
		 Map<String,Object> map = new HashMap<>();
		 map.put("请求方式","post");
		 map.put("请求数据类型","application/json");
		 map.put("地址","/commonTj/ztTjInfo/getTjListByCodes");
		 map.put("请求参数",reqParamMap);
		 return Result.OK(map);
	 }




	/**
	 *   添加
	 *
	 * @return
	 */
	@AutoLog(value = "全局统计条件记录表-添加")
	@ApiOperation(value="全局统计条件记录表-添加", notes="全局统计条件记录表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_tj_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody @Validated ZtTjInfoVo tjInfoVo) {
		String code = tjInfoVo.getCode();
		ZtTjInfoVo byCode = ztTjInfoService.getByCode(code);
		if (byCode!=null){
			return Result.error("添加失败！该code在数据库已经存在");
		}
		ZtTjInfo item = new ZtTjInfo();
		BeanUtils.copyProperties(tjInfoVo,item);
		List<TjVo> tjVoList = tjInfoVo.getTjVoList();
		// 数据校验
		for (TjVo tjVo : tjVoList) {
			commonTjService.check(tjVo);
			tjVo.setQueryWrapper(null);
		}
		// 数据转化
		String json = JSONObject.toJSONString(tjVoList);
		item.setJson(json);

		List<ZtTjInfoVo.ParamOne> paramList = Optional.ofNullable(tjInfoVo.getParamList()).orElse(new ArrayList<>());
		paramList = paramList.stream().filter(one -> StringUtils.isNotBlank(one.getKey())).collect(Collectors.toList());
		String param = JSONObject.toJSONString(paramList);
		item.setParamArr(param);
		ztTjInfoService.save(item);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑需修改
	 *
	 * @param tjInfoVo
	 * @return
	 */
	@AutoLog(value = "全局统计条件记录表-编辑")
	@ApiOperation(value="全局统计条件记录表-编辑", notes="全局统计条件记录表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_tj_info:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody @Validated ZtTjInfoVo tjInfoVo) {
		ZtTjInfo item = new ZtTjInfo();
		BeanUtils.copyProperties(tjInfoVo,item);
		List<TjVo> tjVoList = tjInfoVo.getTjVoList();
		// 数据校验
		for (TjVo tjVo : tjVoList) {
			commonTjService.check(tjVo);
			tjVo.setQueryWrapper(null);
		}
		// 数据转化
		String json = JSONObject.toJSONString(tjVoList);
		item.setJson(json);
		List<ZtTjInfoVo.ParamOne> paramList = tjInfoVo.getParamList();
		String param = JSONObject.toJSONString(paramList);
		item.setParamArr(param);

		ztTjInfoService.updateById(item);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "全局统计条件记录表-通过id删除")
	@ApiOperation(value="全局统计条件记录表-通过id删除", notes="全局统计条件记录表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_tj_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztTjInfoService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "全局统计条件记录表-批量删除")
	@ApiOperation(value="全局统计条件记录表-批量删除", notes="全局统计条件记录表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_tj_info:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztTjInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "全局统计条件记录表-通过id查询")
	@ApiOperation(value="全局统计条件记录表-通过id查询", notes="全局统计条件记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtTjInfoVo> queryById(@RequestParam(name="id",required=true) String id) {
		ZtTjInfo ztTjInfo = ztTjInfoService.getById(id);
		if(ztTjInfo==null) {
			return Result.error("未找到对应数据");
		}
		// 转化 查询数据
		ZtTjInfoVo transform = ztTjInfoService.transform(ztTjInfo);
		List<TjVo> tjVoList = transform.getTjVoList();
		Map<String, Object> map = commonTjService.get(tjVoList);
		for (TjVo tjVo : tjVoList) {
			tjVo.setQueryWrapper(null);
		}
		transform.setInfo(map);
		return Result.OK(transform);
	}


}
