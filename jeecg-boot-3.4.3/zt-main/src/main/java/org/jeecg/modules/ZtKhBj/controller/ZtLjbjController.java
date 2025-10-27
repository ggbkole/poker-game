package org.jeecg.modules.ZtKhBj.controller;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.GisSystem.entity.GeoJson;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbjExport;
import org.jeecg.modules.ZtKhBj.service.IZtFileUploadService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.ZtKhBj.util.FileProcessUtil;
import org.jeecg.modules.ZtKhBj.vo.MsgJson;
import org.jeecg.modules.ZtKhBj.vo.QueryZtLjbjVo;
import org.jeecg.modules.aspect.annotation.ZtAutoDict;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.JmUtil;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.config.TaskRecognize;
import org.jeecg.modules.enums.SocketLinkTypeEnum;
import org.jeecg.modules.excel.util.ZtExcelExportUtil;
import org.jeecg.modules.message.websocket.WebSocketSendUtil;
import org.jeecg.modules.thirdparty.util.QrXtHttp;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.util.BjZipUtil;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Api(tags="零件报价附表")
@RestController
@RequestMapping("/ZtKhBj/ztLjbj")
@Slf4j
public class ZtLjbjController extends JeecgController<ZtLjbj, IZtLjbjService> {
	@Autowired
	private IZtLjbjService ztLjbjService;

	 @Autowired
	 private WebSocketSendUtil webSocketSendUtil;

	 @Autowired
	 private JmUtil jmUtil;

	 @Autowired
	 private IZtFileUploadService ztFileUploadService;

	/**
	 * 分页列表查询
	 *
	 * @param queryZtLjbjVo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "零件报价附表-分页列表查询")
	@ApiOperation(value="零件报价附表-分页列表查询", notes="零件报价附表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtLjbj>> queryPageList(QueryZtLjbjVo queryZtLjbjVo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		ZtLjbj  ljbj = new ZtLjbj();
		BeanUtils.copyProperties(queryZtLjbjVo,ljbj);
		QueryWrapper<ZtLjbj> queryWrapper = QueryGenerator.initQueryWrapper(ljbj, req.getParameterMap());
		if (queryZtLjbjVo.getJgTimeMin()!=null){
			Integer start = queryZtLjbjVo.getJgTimeMin();
			queryWrapper.lambda().ge(ZtLjbj::getJgTime, start);
		}
		if ( queryZtLjbjVo.getJgTimeMax()!=null){
			Integer end = queryZtLjbjVo.getJgTimeMax();
			queryWrapper.lambda().le(ZtLjbj::getJgTime, end);
		}
		Boolean clBlank = queryZtLjbjVo.getClBlank();
		if (clBlank!=null && clBlank){
			queryWrapper.lambda().and(query-> query.eq(ZtLjbj::getCl,"").or().isNull(ZtLjbj::getCl).or().notInSql(ZtLjbj::getCl, "SELECT id FROM zt_clcb"));
		}
		String ids = queryZtLjbjVo.getIds();
		if (StringUtils.isNotBlank(ids)){
			List<String> idList = StrCommonUtil.split(ids);
			queryWrapper.lambda().in(ZtLjbj::getId, idList);
		}
		Page<ZtLjbj> page = new Page<ZtLjbj>(pageNo, pageSize);
		IPage<ZtLjbj> pageList = ztLjbjService.page(page, queryWrapper);
		// 设置费用明细
		ztLjbjService.setFymxList(pageList.getRecords());
		// 设置重新识别的状态
		ztLjbjService.setRecognizeState(pageList.getRecords());
		return Result.OK(pageList);
	}


//	 /**
//	  * 更多查询
//	  * @param queryZtLjbjVo
//	  * @param req
//	  * @return
//	  */
//	 //@AutoLog(value = "零件报价附表-更多查询")
//	 @ApiOperation(value="零件报价附表-更多查询", notes="零件报价附表-更多查询")
//	 @GetMapping(value = "/moreQuery")
//	 @ZtAutoDict
//	 public Result<IPage<ZtLjbj>> moreQuery(@RequestBody QueryZtLjbjVo queryZtLjbjVo,HttpServletRequest req) {
//
//		 QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
//		 // 加工时长范围查询
//		 QueryZtLjbjVo.FwInteger jgTimeFw = queryZtLjbjVo.getJgTimeFw();
//		 if (jgTimeFw!=null && jgTimeFw.getStart()!=null &&  jgTimeFw.getEnd()!=null){
//			 Integer start = jgTimeFw.getStart();
//			 Integer end = jgTimeFw.getEnd();
//			 queryWrapper.lambda().ge(ZtLjbj::getJgTime, start).le(ZtLjbj::getJgTime, end);
//		 }
//		 //
//		 Boolean clBlank = queryZtLjbjVo.getClBlank();
//		 if (clBlank!=null && clBlank){
//			 queryWrapper.lambda().and(query-> query.eq(ZtLjbj::getCl,"").or().isNull(ZtLjbj::getCl).or().notInSql(ZtLjbj::getCl, "SELECT id FROM zt_clcb"));
//		 }
//		 String ids = queryZtLjbjVo.getIds();
//		 if (StringUtils.isNotBlank(ids)){
//			 List<String> idList = StrCommonUtil.split(ids);
//			 queryWrapper.lambda().in(ZtLjbj::getId, idList);
//		 }
//
//		 Integer pageNo = queryZtLjbjVo.getPageNo()==null ? 1 : queryZtLjbjVo.getPageNo() ;
//		 Integer pageSize = queryZtLjbjVo.getPageSize()==null ? 10 : queryZtLjbjVo.getPageSize();
//		 Page<ZtLjbj> page = new Page<ZtLjbj>(pageNo, pageSize);
//		 IPage<ZtLjbj> pageList = ztLjbjService.page(page, queryWrapper);
//		 // 设置费用明细
//		 ztLjbjService.setFymxList(pageList.getRecords());
//		 // 设置重新识别的状态
//		 ztLjbjService.setRecognizeState(pageList.getRecords());
//		 return Result.OK(pageList);
//	 }





	 /**
	  * 获取重新识别的列表
	  * @param ztLjbj
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "零件报价附表-分页列表查询")
	 @ApiOperation(value="零件报价附表-获取重新识别中的列表", notes="零件报价附表-获取重新识别的列表")
	 @GetMapping(value = "/sbList")
	 public Result<?> sbList(ZtLjbj ztLjbj,HttpServletRequest req) {
		 List<TaskRecognize> sbTaskList = ztLjbjService.getSbTaskList();
		 if (sbTaskList.isEmpty()) {
			 return Result.OK(new ArrayList<>());
		 }
		 List<String> ids = sbTaskList.stream().map(TaskRecognize::getLjId).distinct().collect(Collectors.toList());
		 QueryWrapper<ZtLjbj> queryWrapper = QueryGenerator.initQueryWrapper(ztLjbj, req.getParameterMap());
		 queryWrapper.lambda().in(ZtLjbj::getId, ids);
		 List<ZtLjbj> list = Optional.ofNullable(ztLjbjService.list(queryWrapper)).orElse(new ArrayList<>()) ;
		 // 设置费用明细
		 //ztLjbjService.setFymxList(list);
		 // 设置重新识别的状态
		 ztLjbjService.setRecognizeState(list);
		 return Result.OK(list);
	 }







	 /**
	  * 查询当前分组下的所有的文件名
	  * @return
	  */
	 @ApiOperation(value="零件报价文件名-查询当前分组下的所有文件名", notes="零件报价文件名-查询当前分组下的所有文件名")
	 @GetMapping(value = "/queryFileNameListByMainId")
	 public Result<?> queryFileNameListByMainId( @RequestParam(name="mainId",required=true) String mainId ) {
		 QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
		 queryWrapper.lambda().eq(ZtLjbj::getMainId,mainId);
		 List<ZtLjbj> list = Optional.ofNullable(ztLjbjService.list(queryWrapper)).orElse(new ArrayList<>());
		 List<String> fileList = list.stream().map(ZtLjbj::getName).collect(Collectors.toList());
		 return Result.OK(fileList);
	 }



	 /**
	  * 分页列表查询
	  *
	  * @param ztLjbj
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 //@AutoLog(value = "零件报价附表-分页列表查询")
	 @AutoDict
	 @ApiOperation(value="零件报价附表-分页列表查询", notes="零件报价附表-分页列表查询")
	 @GetMapping(value = "/queryHasOrderList")
	 public Result<IPage<ZtLjbj>> queryHasOrderList(ZtLjbj ztLjbj,
												@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
												@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
												HttpServletRequest req) {
		 QueryWrapper<ZtLjbj> queryWrapper = QueryGenerator.initQueryWrapper(ztLjbj, req.getParameterMap());
		 Page<ZtLjbj> page = new Page<ZtLjbj>(pageNo, pageSize);
		 IPage<ZtLjbj> pageList = ztLjbjService.getLjbjHasOrderList(page, queryWrapper);
		 // 设置费用明细
		 ztLjbjService.setFymxList(pageList.getRecords());
		 return Result.OK(pageList);
	 }



	/**
	 *   添加
	 *
	 * @param ztLjbj
	 * @return
	 */
	@AutoLog(value = "零件报价附表-添加")
	@ApiOperation(value="零件报价附表-添加", notes="零件报价附表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_ljbj:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtLjbj ztLjbj) {
		ztLjbjService.save(ztLjbj);
		return Result.OK("添加成功！");
	}

	 /**
	  * 文件解析  等待上传4 上传中3  等待识别2  识别中1  识别完成5
	  * @param request
	  * @param response
	  * @return
	  */
	 @PostMapping(value = "/aiZipUpload2")
	 @ApiOperation(value = "zip文件解析,并添加数据", notes = "")
	 public Result<?> zipUpload2(HttpServletRequest request, HttpServletResponse response) throws IOException {
		 MsgJson msgJson = new MsgJson();
		 msgJson.setSuccess(false);
		 // 获取当前用户
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 List<String> userIds = StrCommonUtil.split(sysUser.getId());
		 // 获取上传文件对象
		 String id = request.getParameter("id");
		 String msgId = request.getParameter("msgId");
		 msgJson.setMsgId(msgId);
		 if (StringUtils.isBlank(id) || StringUtils.isBlank(msgId)){
			 msgJson.setMsg("id 和 msgId 不能为空");
			 msgJson.setState(5);
			 String jsonString = JSONObject.toJSONString(msgJson);
			 return Result.error(jsonString);
		 }

		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 MultipartFile file = multipartRequest.getFile("file");
		 if (file == null){
			 msgJson.setMsg("文件不能为空");
			 msgJson.setState(5);
			 String jsonString = JSONObject.toJSONString(msgJson);
			 return Result.error(jsonString);
		 }
//		 ztLjbjService.sbZipData(file,id);
		 File zipfile = null;
		 try {
			 zipfile = ShpFileUtil.convert(file,id);
		 } catch (IOException e) {
			 //throw new RuntimeException(e);
			 e.printStackTrace();

			 msgJson.setMsg("文件错误");
			 msgJson.setState(5);
			 String jsonString = JSONObject.toJSONString(msgJson);
			 return Result.error(jsonString);
		 }
		 String type="aiZipUpload";
		 // 文件绝对路径
		 String absolutePath = zipfile.getAbsolutePath();
		 Long time = 30L;

		 msgJson.setSuccess(true);
		 msgJson.setMsg("等待识别");
		 msgJson.setState(2);
		 String ddsbJson = JSONObject.toJSONString(msgJson);
		 webSocketSendUtil.relayMessageSend(ddsbJson, type, SocketLinkTypeEnum.HT, userIds,time);

		 ztLjbjService.sbZipDataAsyncExecutor(absolutePath,id, ()->{
			 MsgJson websocket = new MsgJson();
			 websocket.setSuccess(true);
			 websocket.setMsg("开始识别");
			 websocket.setState(1);
			 websocket.setMsgId(msgId);
			 String jsonString = JSONObject.toJSONString(websocket);
			 webSocketSendUtil.relayMessageSend(jsonString, type, SocketLinkTypeEnum.HT, userIds,time);
		 },(bool,msg)->{
			 if (bool){
				 MsgJson websocket = new MsgJson();
				 websocket.setSuccess(true);
				 websocket.setMsg("识别成功");
				 websocket.setState(5);
				 websocket.setMsgId(msgId);
				 String jsonString = JSONObject.toJSONString(websocket);
				 webSocketSendUtil.relayMessageSend(jsonString, type, SocketLinkTypeEnum.HT, userIds,time);
			 }else {
				 MsgJson websocket = new MsgJson();
				 websocket.setSuccess(false);
				 websocket.setMsg("识别错误");
				 websocket.setState(5);
				 websocket.setMsgId(msgId);
				 String jsonString = JSONObject.toJSONString(websocket);
				 webSocketSendUtil.relayMessageSend(jsonString, type, SocketLinkTypeEnum.HT, userIds,time);
			 }
		 });
		 return Result.ok();
	 }



	 /**
	  * 文件解析  等待上传4 上传中3  等待识别2  识别中1  识别完成5
	  * @param request
	  * @param response
	  * @return
	  */
	 @PostMapping(value = "/aiZipUpload")
	 @ApiOperation(value = "zip文件解析,并添加数据", notes = "")
	 public Result<?> aiZipUpload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		 MsgJson msgJson = new MsgJson();
		 msgJson.setSuccess(false);
		 // 获取当前用户
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 List<String> userIds = StrCommonUtil.split(sysUser.getId());
		 // 获取上传文件对象
		 String id = request.getParameter("id");
		 String msgId = request.getParameter("msgId");
		 msgJson.setMsgId(msgId);
		 if (StringUtils.isBlank(id) || StringUtils.isBlank(msgId)){
			 msgJson.setMsg("id 和 msgId 不能为空");
			 msgJson.setState(5);
			 String jsonString = JSONObject.toJSONString(msgJson);
			 return Result.error(jsonString);
		 }

		 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		 MultipartFile file = multipartRequest.getFile("file");
		 if (file == null){
			 msgJson.setMsg("文件不能为空");
			 msgJson.setState(5);
			 String jsonString = JSONObject.toJSONString(msgJson);
			 return Result.error(jsonString);
		 }
		 String originalFileName = file.getOriginalFilename();
		 if (!originalFileName.toLowerCase().endsWith(".zip")) {
			 return Result.error("错误：请上传.zip格式的文件");
		 }
		 String fileName = originalFileName.substring(0, originalFileName.length() - 4);
		 // 获取上传的文件列表 并且去重
		 List<String> uploadList = ztLjbjService.getHistoryFileNames(id);
		 Set<String> uploadSetList = new HashSet<>(uploadList);
		 // 如果已经存在就无需重复提交
		 if (uploadSetList.contains(fileName)) {
			 return Result.error("识别列表中文件名已经存在，添加到识别队列失败");
		 }

		 File zipfile = null;
		 try {
			 zipfile = ShpFileUtil.convert(file,id);
			 // 解密压缩包
			 Boolean flag = jmUtil.jmZip(zipfile.getAbsolutePath());
			 if (!flag){
				 msgJson.setMsg("文件解密错误");
				 msgJson.setState(5);
				 String jsonString = JSONObject.toJSONString(msgJson);
				 return Result.error(jsonString);
			 }
		 } catch (IOException e) {
			 //throw new RuntimeException(e);
			 e.printStackTrace();
			 msgJson.setMsg("文件错误");
			 msgJson.setState(5);
			 String jsonString = JSONObject.toJSONString(msgJson);
			 return Result.error(jsonString);
		 }

		 // 文件绝对路径
		 String absolutePath = zipfile.getAbsolutePath();
		 TaskData taskData =new TaskData();
		 // 等待识别
		 taskData.setStatus(TaskEnum.DDSB.getValue());
		 taskData.setAbsolutePath(absolutePath);
		 taskData.setId(id);
		 taskData.setMsgId(msgId);
		 taskData.setName(zipfile.getName());
		 taskData.setUserId(sysUser.getId());
		 ztLjbjService.addSbZipData(taskData);
		 // 增加提交记录
		 ztFileUploadService.add(taskData);
		 return Result.ok("添加成功");
	 }




	 /**
	  * 获取解析的列表
	  *
	  * @param id
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-获取解析的列表", notes="零件报价附表-获取解析的列表")
	 @GetMapping(value = "/getAiZipUploadList")
	 public Result<?> getAiZipUploadList(@RequestParam(name="id",required=true) String id) {
		 List<TaskData> list = ztLjbjService.getAiZipUploadList(id);
		 return Result.ok(list);
	 }

	 /**
	  * 停止识别列表
	  *
	  * @param id
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-停止识别列表", notes="零件报价附表-停止识别列表")
	 @GetMapping(value = "/stopAiZipUpload")
	 public Result<?> stopAiZipUpload(@RequestParam(name="id",required=true) String id,@RequestParam(name="msgId",required=false) String msgId) {
		 ztLjbjService.stopAiZipUpload(id,msgId);
		 List<TaskData> list = ztLjbjService.getAiZipUploadList(id);
		 return Result.ok(list);
	 }




	 /**
	 *  编辑
	 *
	 * @param ztLjbj
	 * @return
	 */
	@AutoLog(value = "零件报价附表-编辑")
	@ApiOperation(value="零件报价附表-编辑", notes="零件报价附表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_ljbj:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtLjbj ztLjbj) {
		ztLjbjService.updateById(ztLjbj);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "零件报价附表-通过id删除")
	@ApiOperation(value="零件报价附表-通过id删除", notes="零件报价附表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_ljbj:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztLjbjService.myRemoveById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "零件报价附表-批量删除")
	@ApiOperation(value="零件报价附表-批量删除", notes="零件报价附表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_ljbj:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztLjbjService.myRemoveByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "零件报价附表-通过id查询")
	@ApiOperation(value="零件报价附表-通过id查询", notes="零件报价附表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtLjbj> queryById(@RequestParam(name="id",required=true) String id) {
		ZtLjbj ztLjbj = ztLjbjService.getInfoById(id);
		if(ztLjbj==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztLjbj);
	}

	 /**
	  * 更新报价
	  *
	  * @param id
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-根据id更新报价", notes="零件报价附表-根据id更新报价")
	 @GetMapping(value = "/updateBjById")
	 public Result<?> updateBjById(@RequestParam(name="id",required=true) String id) {
		 ztLjbjService.updateBjById(id, BJStateEnum.RGSHWC);
		 return Result.OK();
	 }

	 /**
	  *  编辑
	  *
	  * @param ztLjbj
	  * @return
	  */
	 @AutoLog(value = "零件报价附表-实体数据保存并更新报价")
	 @ApiOperation(value="零件报价附表-实体数据保存并更新报价", notes="零件报价附表-实体数据保存并更新报价")
	 //@RequiresPermissions("org.jeecg.modules:zt_ljbj:edit")
	 @RequestMapping(value = "/updateBj", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<?> updateBj(@RequestBody ZtLjbj ztLjbj) {
		 String id = ztLjbj.getId();
		 ZtLjbj byId = ztLjbjService.getById(id);
		 if (byId==null){
			 return Result.error("错误不存在该数据!");
		 }
		 // 保存数据
		 ztLjbjService.updateById(ztLjbj);
		 // 计算报价
		 ztLjbjService.updateBjById(id,BJStateEnum.RGSHWC);
		 // 获取计算报价的信息
		 ZtLjbj infoById = ztLjbjService.getInfoById(id);
		 return Result.OK("计算报价成功!",infoById);
	 }

	 /**
	  *  编辑
	  *
	  * @param ztLjbj
	  * @return
	  */
	 @AutoLog(value = "零件报价附表-实体数据保存并更新报价-不修改状态数据")
	 @ApiOperation(value="零件报价附表-实体数据保存并更新报价-不修改状态数据", notes="零件报价附表-实体数据保存并更新报价-不修改状态数据")
	 //@RequiresPermissions("org.jeecg.modules:zt_ljbj:edit")
	 @RequestMapping(value = "/roleUpdateBj", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<?> roleUpdateBj(@RequestBody ZtLjbj ztLjbj) {
		 String id = ztLjbj.getId();
		 ZtLjbj byId = ztLjbjService.getById(id);
		 if (byId==null){
			 return Result.error("错误不存在该数据!");
		 }
		 BJStateEnum enumByValue = BJStateEnum.getEnumByValue(byId.getState());
		 if (enumByValue==null){
			 enumByValue  =  BJStateEnum.WBJ;
		 }
		 // 保存数据
		 ztLjbjService.updateById(ztLjbj);
		 // 计算报价
		 ztLjbjService.updateBjById(id,enumByValue);
		 // 获取计算报价的信息
		 ZtLjbj infoById = ztLjbjService.getInfoById(id);
		 return Result.OK("计算报价成功!",infoById);
	 }


	 /**
	  *  计算报价信息不保存
	  *
	  * @param ztLjbj
	  * @return
	  */
	 @AutoLog(value = "零件报价附表-计算报价信息不保存")
	 @ApiOperation(value="零件报价附表-计算报价信息不保存", notes="零件报价附表-计算报价信息不保存")
	 //@RequiresPermissions("org.jeecg.modules:zt_ljbj:edit")
	 @RequestMapping(value = "/computeBj", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<?> computeBj(@RequestBody ZtLjbj ztLjbj) {
		 String id = ztLjbj.getId();
		 ZtLjbj byId = ztLjbjService.getById(id);
		 if (byId==null){
			 return Result.error("错误不存在该数据!");
		 }
		 // 计算报价
		 ZtLjbj infoById  = ztLjbjService.computeBj(ztLjbj);
		 return Result.OK("成功!",infoById);
	 }


	 /**
	  *  根据ai识别的旧json数据进行重新匹配计算
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "零件报价附表-根据ai识别的旧json数据进行重新匹配计算")
	 @ApiOperation(value="零件报价附表-根据ai识别的旧json数据进行重新匹配计算", notes="零件报价附表-根据ai识别的旧json数据进行重新匹配计算")
	 //@RequiresPermissions("org.jeecg.modules:zt_ljbj:edit")
	 @GetMapping(value = "/rematchBj")
	 public Result<?> rematchBj(@RequestParam(name="id",required=true) String id) {
		 ztLjbjService.rematchBj(id);
		 return Result.OK("成功!");
	 }


	 /**
	  * 根据ai识别的旧json数据进行批量重新匹配计算
	  *
	  * @param ids
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-根据ai识别的旧json数据进行批量重新匹配计算", notes="零件报价附表-根据ai识别的旧json数据进行批量重新匹配计算")
	 @PostMapping(value = "/batchRematchBj")
	 public Result<?> batchRematchBj(@RequestParam(name="ids",required=true) String ids){
		 List<String> idList = StrCommonUtil.split(ids);
		 if (idList == null || idList.isEmpty()){
			 return Result.error("错误没有数据");
		 }
		 ztLjbjService.batchRematchBj(idList);
		 return Result.OK("成功!");
	 }


	 /**
	  *
	  * @param id 零件id
	  * @param sbType 0 识别全部 1识别 stp
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-重新识别", notes="零件报价附表-重新识别")
	 @PostMapping(value = "/recognize")
	 public Result<?> recognize(@RequestParam(name="id",required=true) String id,@RequestParam(name="sbType",defaultValue = "1") Integer sbType){
		 String type="recognize";
		 // 重新识别
//		 ztLjbjService.recognize(id);
		 ztLjbjService.addRecognizeTask(id,sbType);
		 return Result.ok();
	 }



	 /**
	  * 批量重新识别
	  *
	  * @param ids
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-批量重新识别", notes="零件报价附表-批量重新识别")
	 @PostMapping(value = "/batchRecognize")
	 public Result<?> batchRecognize(@RequestParam(name="ids",required=true) String ids,@RequestParam(name="sbType",defaultValue = "1") Integer sbType){
		 List<String> idList = StrCommonUtil.split(ids);
		 if (idList == null || idList.isEmpty()){
			 return Result.error("错误没有数据");
		 }
		 for (String id : idList) {
			 ztLjbjService.addRecognizeTask(id,sbType);
		 }
		 return Result.ok();
	 }

	 /**
	  * 查询重复的历史数据
	  * @return
	  */
	 @ApiOperation(value="零件报价附表-查询【试制号】和【零件名称】重复的列表数据", notes="零件报价附表-查询【试制号】和【零件名称】重复的列表数据")
	 @PostMapping(value = "/queryCf")
	 public Result<?> queryCf(){
		 List<Map<String,String>> mapList = ztLjbjService.queryCf();
		 Map<String,List<Map<String,String>>> map = new HashMap<>();
		 for (Map<String, String> item : mapList) {
			 String dh = item.get("main_id");
             List<Map<String, String>> itemList = map.computeIfAbsent(dh, k -> new ArrayList<>());
             itemList.add(item);
		 }
		 return Result.ok(map);
	 }



	 /**
    * 导出excel
    *
    * @param request
    * @param ztLjbj
    */
    //@RequiresPermissions("org.jeecg.modules:zt_ljbj:exportXls")
    @RequestMapping(value = "/exportXls")
    public void exportXls(HttpServletRequest request, ZtLjbj ztLjbj,HttpServletResponse response) throws IOException {
		// Step.1 组装查询条件查询数据
		QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(ZtLjbj::getMainId,ztLjbj.getMainId());

		//配置选中数据查询条件
		String selections = request.getParameter("selections");
		if (org.apache.commons.lang3.StringUtils.isNotEmpty(selections)) {
			List<String> selectionList = Arrays.asList(selections.split(","));
			queryWrapper.in("id", selectionList);
		}
		// Step.2 获取导出数据
		List<ZtLjbj> list = Optional.ofNullable(service.list(queryWrapper)).orElse(new ArrayList<>());
		ztLjbjService.setFymxList(list);
		// 转化为  ZtLjbjExport
		List<ZtLjbjExport> exportList = new ArrayList<>();
		int index = 0;
		for (ZtLjbj ljbj : list) {
			ZtLjbjExport item = ljbjToExport(ljbj);
			index++;
			item.setXh(index);
			exportList.add(item);
		}
		ZtExcelExportUtil.exportExcel(response,"零件报价单", ZtLjbjExport.class,exportList,null);
    }

	 /**
	  * ljbj 转化为导出的格式实体类
	  * @param ljbj
	  * @return
	  */
	 private ZtLjbjExport ljbjToExport(ZtLjbj ljbj) {
		 ZtLjbjExport item = new ZtLjbjExport();
		 item.setName(ljbj.getName());
		 item.setSjtj(ljbj.getSjtj());
		 item.setBmj(ljbj.getBmj());
		 item.setMpcc(ljbj.getMpcc());
		 item.setMz(ljbj.getMz());
		 item.setJz(ljbj.getJz());

		 BigDecimal bd = BigDecimal.valueOf(ljbj.getZzJg()).setScale(2, RoundingMode.HALF_UP);
		 double dj = bd.doubleValue();
		 item.setDj(dj);

		 // 设置图片
		 String files = ljbj.getFiles();
		 String jpgPath ="";
		 List<String> list = StrCommonUtil.split(files);
		 for (String path : list) {
			 boolean bool = path.contains(".jpg");
			 if (bool){
				 jpgPath = path;
				 break;
			 }
		 }
		 item.setMxPng(jpgPath);

		 item.setCl(ljbj.getCl());
		 item.setBmcl(ljbj.getBmcl());
		 item.setRcl(ljbj.getRcl());
		 item.setJc(ljbj.getJc());
		 item.setJd(ljbj.getJd());
		 item.setBmccd(ljbj.getBmccd());

//		 List<ZtFymx> fymxList = Optional.ofNullable(ljbj.getFymxList()).orElse(new ArrayList<>());
//		 StringBuilder fyInfo = new StringBuilder();

		 Double zfy = ljbj.getZzJg() * ljbj.getNum();



//		 for (ZtFymx ztFymx : fymxList) {
//			 String name = FyTypeEnum.getTextByValue(ztFymx.getType());
//			 ztFymx.setName(name);
//			 zfy += ztFymx.getFy();
//
//			String temp = ztFymx.getName()+": "+ztFymx.getFy()+";\n";
//			fyInfo.append(temp);
//		 }
//		 item.setFyxq(fyInfo.toString());

		 // 计算总费用
//		 item.setZfy(zfy);
//		 if (zfy>0){
//			 item.setDj(ljbj.getZfy()/ljbj.getNum());
//		 }else {
//			 item.setDj(0.0);
//		 }
		 zfy = BigDecimal.valueOf(zfy).setScale(2, RoundingMode.HALF_UP).doubleValue();
		 item.setNum(ljbj.getNum());
		 item.setZfy(zfy);
		 return item;
	 }

	 /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_ljbj:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtLjbj.class);
    }

}
