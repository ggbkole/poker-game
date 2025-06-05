package org.jeecg.modules.ztSystem.controller;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;
import javax.servlet.http.HttpServletRequest;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.google.gson.Gson;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.QueryAction;
import org.jeecg.modules.ztSystem.constant.SysTreeTagConstant;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.entity.SysVariableRecord;
import org.jeecg.modules.ztSystem.enums.TreeTagTypeEnum;
import org.jeecg.modules.ztSystem.service.ISysTreeTagService;
import org.jeecg.modules.ztSystem.service.ISysVariableRecordService;
import org.jeecg.modules.ztSystem.vo.ButtonTagVo;
import org.jeecg.modules.ztSystem.vo.GroupSysTreeTagVo;
import org.jeecg.modules.ztSystem.vo.SysTagSortVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 树形分类表
 * @Author: jeecg-boot
 * @Date:   2023-02-27
 * @Version: V1.0
 */
@Api(tags="树形分类表")
@RestController
@RequestMapping("/sys/sysTreeTag")
@Slf4j
public class SysTreeTagController extends JeecgController<SysTreeTag, ISysTreeTagService> {
	@Autowired
	private ISysTreeTagService sysTreeTagService;

	 @Autowired
	 private ISysVariableRecordService sysVariableRecordService;

	 private Gson gson = new Gson();

	/**
	 * 分页列表查询
	 *
	 * @param sysTag
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "树形分类表-分页列表查询")
	@ApiOperation(value="树形分类表-分页列表查询", notes="树形分类表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SysTreeTag sysTag,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SysTreeTag> queryWrapper = QueryGenerator.initQueryWrapper(sysTag, req.getParameterMap());
		Page<SysTreeTag> page = new Page<SysTreeTag>(pageNo, pageSize);
		IPage<SysTreeTag> pageList = sysTreeTagService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 @AutoLog(value = "树形分类表-不分页列表查询")
	 @ApiOperation(value="树形分类表-不分页列表查询", notes="树形分类表-不分页列表查询")
	 @GetMapping(value = "/queryList")
	 public Result<?> queryList(SysTreeTag sysTag,HttpServletRequest req) {
		 QueryWrapper<SysTreeTag> queryWrapper = QueryGenerator.initQueryWrapper(sysTag, req.getParameterMap());
		 List<SysTreeTag> list = sysTreeTagService.list(queryWrapper);
		 return Result.OK(list);
	 }




	 /**
	  * 高级查询参数查询 兼容json 查询
	  *
	  * 对应前端文件  sysTreeTagUtil--> queryWrapperTreeList 方法（看到这里可以叫前端用封装好的方法）
	  * @param sysTag
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "树形分类表-高级查询参数查询")
	 @ApiOperation(value="树形分类表-高级查询参数查询", notes="树形分类表-高级查询参数查询")
	 @GetMapping(value = "/queryWrapperTreeList")
	 public Result<?> queryWrapperTreeList(@Validated({QueryAction.class})  SysTreeTag sysTag,
										   HttpServletRequest req) {
		 String json = sysTag.getFieldJson();
		 String jsonType = req.getParameter("jsonType");
		 sysTag.setFieldJson(null);
		 QueryWrapper<SysTreeTag> queryWrapper = QueryGenerator.initQueryWrapper(sysTag, req.getParameterMap());
		 if (StringUtils.isNotBlank(json)){
			 HashMap<String,Object> hashMap = gson.fromJson(json, HashMap.class);
			 if ("or".equals(jsonType)){
				 queryWrapper.or();
				 queryWrapper.lambda().eq(SysTreeTag::getTemplateCode,sysTag.getTemplateCode());
			 }
			 for (String key : hashMap.keySet()) {
				 Object value = hashMap.get(key);
				 if (value == null){
					 continue;
				 }
				 queryWrapper.apply("field_json ->'$."+key+"' = "+value);
			 }
		 }
		 List<SysTreeTag> list = sysTreeTagService.list(queryWrapper);
		 List<Map<String, Object>> mapList = sysTreeTagService.creatExpandTreeList(list, sysTag.getPid() == null ? "0" : sysTag.getPid());
		 return Result.OK(mapList);
	 }




	 /**
	  * 根据模板code 和父节点查询 构建整 颗树   hasOpen(1是授权打开的  0 是关闭的  null 查询查询两种)
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "树形分类表-查询树形结构列表")
	 @ApiOperation(value="树形分类表-查询树形结构列表", notes="树形分类表-查询树形结构列表")
	 @PostMapping(value = "/queryTreeList")
	 public Result<?> queryTreeList(@RequestParam(name="id",required=false,defaultValue ="0") String id,
									@RequestParam(name="templateCode",required=false) String templateCode,
									@RequestParam(name="hasOpen",required=false) String hasOpen,
									@RequestParam(name="expand",required=false,defaultValue ="false") Boolean expand) {
		 if (expand){
			 List<Map<String, Object>> mapList = sysTreeTagService.queryTreeListExpandById(id, templateCode,hasOpen);
			 return Result.OK(mapList);
		 }
		 List<SysTreeTag> treeList = sysTreeTagService.queryTreeListById(id, templateCode,hasOpen);
		 return Result.OK(treeList);
	 }

	 /**
	  * 获取系统配置的树列表
	  * @return
	  */
	 @AutoLog(value = "树形分类表-查询树形结构列表")
	 @ApiOperation(value="树形分类表-查询树形结构列表", notes="树形分类表-查询树形结构列表")
	 @GetMapping(value = "/querySystemTreeList")
	 public Result<?> querySystemTreeList() {
		 List<Map<String, Object>> mapList = sysTreeTagService.queryTreeListExpandById("0", SysTreeTagConstant.SYS_CONFIG,null);
		 return Result.OK(mapList);
	 }



	 /**
	  * 通过id查询
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "树形分类表-通过id查询")
	 @ApiOperation(value="树形分类表-通过id查询", notes="树形分类表-通过id查询")
	 @GetMapping(value = "/queryById")
	 public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		 SysTreeTag sysTag = sysTreeTagService.getById(id);
		 if(sysTag==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(sysTag);
	 }

	 /**
	  * 通过关联的targetId和templateCode查询
	  * @param targetId
	  * @return
	  */
	 @AutoLog(value = "树形分类表-通过关联的targetId和templateCode查询 ")
	 @ApiOperation(value="树形分类表-通过关联的targetId和templateCode查询 ", notes="树形分类表-通过关联的targetId和templateCode查询 ")
	 @GetMapping(value = "/queryByTargetIdAndtemplateCode")
	 public Result<?> queryByTargetIdAndtemplateCode(
			 @RequestParam(name="targetId",required=true) String targetId,
			 @RequestParam(name="templateCode",required=true) String templateCode) {

		 QueryWrapper<SysTreeTag> queryWrapper =new QueryWrapper<>();
		 queryWrapper.lambda().eq(SysTreeTag::getTargetId,targetId).eq(SysTreeTag::getTemplateCode,templateCode);
		 SysTreeTag sysTag = sysTreeTagService.getOne(queryWrapper);
		 if(sysTag==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(sysTag);
	 }

	 /**
	  * 通过关联的targetId 查询列表
	  * @param targetId
	  * @return
	  */
	 @AutoLog(value = "树形分类表-通过关联的targetId查询templateCode分类 ")
	 @ApiOperation(value="树形分类表-通过关联的targetId查询templateCode分类 ", notes="树形分类表-通过关联的targetId查询templateCode分类 ")
	 @GetMapping(value = "/queryConfigMapByTargetId")
	 public Result<?> queryConfigMapByTargetId(@RequestParam(name="targetId",required=true) String targetId) {
		 List<GroupSysTreeTagVo> list = sysTreeTagService.getConfigMapByTargetId(targetId);
		 return Result.OK(list);
	 }



	/**
	 *   添加
	 *
	 * @param
	 * @return
	 */
	@AutoLog(value = "树形分类表-添加")
	@ApiOperation(value="树形分类表-添加", notes="树形分类表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestParam(name="pid",required=false) String pid,
						 @RequestParam(name="templateId",required=false) String templateCode,
						 @RequestParam(name="childCode",required=false) String childCode,
						 @RequestParam(name="name",required=true) String name,
						 @RequestParam(name="hasChild",required=true) String hasChild,
						 @RequestParam(name="fieldJson",required=false) String fieldJson,
						 @RequestParam(name="sort",required=false) Integer sort) throws UnsupportedEncodingException {
		// TODO  添加数据检查
		if (StringUtils.isBlank(pid) && StringUtils.isBlank(templateCode)){
			return Result.error("数据错误! pid,templateCode不能为空!");
		}
		// 处理特殊字符 前端使用encodeURIComponent  编码 传递fieldJson 字段字符串
		if (StringUtils.isNotBlank(fieldJson)){
			fieldJson = URLDecoder.decode(fieldJson,"UTF-8");
		}

		// TODO  如果是 templateCode 是'sys:config'且是叶子节点 字符串是 管理其他节点的 添加code 时候自动帮忙插入sysVariableRecord 表数据
		if (SysTreeTagConstant.SYS_CONFIG.equals(templateCode) && TreeTagTypeEnum.LEAF.getValue().equals(hasChild)){
			String templateId = childCode;
			if (StringUtils.isBlank(templateId) || SysTreeTagConstant.SYS_CONFIG.equals(templateId) ){
				return Result.error("数据错误! childCode，不能是和系统code相同");
			}
			SysVariableRecord sysVariableRecord = new SysVariableRecord();
			sysVariableRecord.setCode(templateId);
			sysVariableRecord.setModel(name);
			sysVariableRecord.setType("0");
			sysVariableRecord.setRemarks(name);
			sysVariableRecord.setJson("{\"menu\":[],\"leaf\":[]}");
			sysVariableRecord.setMenuId("1680856983934025729");
			Boolean aBoolean = sysVariableRecordService.saveOne(sysVariableRecord);
			if ( !aBoolean ){
				return Result.error("数据错误!变量表插入失败");
			}
		}

		// 插入正常节点
		SysTreeTag sysTag = new SysTreeTag();
		if (StringUtils.isBlank(pid) || "0".equals(pid)){
			pid="0";
			sysTag.setTemplateCode(templateCode);
		}
		sysTag.setPid(pid);
		sysTag.setName(name);
		sysTag.setSort(sort);
		sysTag.setFieldJson(fieldJson);
		sysTag.setHasChild(hasChild);
		sysTag.setChildCode(childCode);
		Boolean b = sysTreeTagService.treeSave(sysTag);
		return b?Result.OK("添加成功!"):Result.error("添加失败!");
	}

	 /**
	  * TODO xue 按钮类型节点的 添加待完善
	  * @return
	  */
	 @AutoLog(value = "树形分类表-按钮节点类型的添加")
	 @ApiOperation(value="树形分类表-按钮节点类型的添加", notes="树形分类表-按钮节点类型的添加")
	 @PostMapping(value = "/buttonTypeAddOrUpdate")
	 public Result<?> buttonTypeAddOrUpdate(@RequestBody @Validated({AddAction.class}) ButtonTagVo buttonTagVo){
		 Boolean b = sysTreeTagService.saveOrUpdateButtonType(buttonTagVo);
		 return b?Result.OK("添加成功!"):Result.error("添加失败!");
	 }


	/**
	 *  编辑
	 * @param
	 * @return
	 */
	@AutoLog(value = "树形分类表-编辑")
	@ApiOperation(value="树形分类表-编辑", notes="树形分类表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestParam(name="id",required=true) String id,
						  @RequestParam(name="pid",required=false) String pid,
						  @RequestParam(name="name",required=false) String name,
						  @RequestParam(name="childCode",required=false) String childCode,
						  @RequestParam(name="fieldJson",required=false) String fieldJson,
						  @RequestParam(name="hasOpen",required=false) String hasOpen,
						  @RequestParam(name="sort",required=false) Integer sort) throws UnsupportedEncodingException {
		// TODO  编辑数据检查
		if (id==null || id==""){
			return Result.error("参数传递错误！");
		}
		SysTreeTag byId = sysTreeTagService.getById(id);
		if (byId==null){
			return Result.error("不存在该id数据无法更新！");
		}
		// 处理特殊字符 前端使用encodeURIComponent  编码 传递fieldJson 字段字符串
		if (StringUtils.isNotBlank(fieldJson)){
			fieldJson = URLDecoder.decode(fieldJson,"UTF-8");
		}

		SysTreeTag archivesTag = new SysTreeTag();
		archivesTag.setId(id);
		archivesTag.setPid(pid);
		archivesTag.setName(name);
		archivesTag.setSort(sort);
		archivesTag.setTemplateCode(byId.getTemplateCode());
		archivesTag.setChildCode(childCode);
		archivesTag.setFieldJson(fieldJson);
		archivesTag.setHasOpen(hasOpen);

		Boolean b = sysTreeTagService.treeUpdateById(archivesTag);
		return b?Result.OK("编辑成功!"):Result.error("编辑失败!");
	}


	 /**
	  * 更新排序
	  * @param list
	  * @return
	  */
	 @AutoLog(value = "树形分类表-更新排序")
	 @ApiOperation(value="树形分类表-更新排序", notes="树形分类表-更新排序")
	 @PutMapping(value = "/updateSort")
	 public Result<?> updateSort(@RequestBody List<SysTagSortVo> list){
		 List<SysTreeTag> sysTags = new ArrayList<>();
		 for (SysTagSortVo sysTagSortVo : list) {
			 SysTreeTag sysTag = new SysTreeTag();
			 sysTag.setId(sysTagSortVo.getId());
			 sysTag.setSort(sysTagSortVo.getSort());
			 sysTags.add(sysTag);
		 }
		 boolean b = sysTreeTagService.updateBatchById(sysTags);
		 return b?Result.OK("更新成功!"):Result.error("更新失败!");
	 }

	 /**
	  * 根据ids 更新名称
	  * @param targetName
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "根据目标id-更新名称")
	 @ApiOperation(value="根据目标id-更新名称", notes="根据目标id-更新名称")
	 @PutMapping(value = "/syncTargetName")
	 public Result<?> syncTargetName(@RequestParam(name = "targetName", required = true) String targetName,
									 @RequestParam(name = "ids", required = true) String ids){
		 if (ids == null || "".equals(ids.trim())) {
			 return Result.error("参数不识别！");
		 }
		 List<SysTreeTag> sysTags = new ArrayList<>();
		 for (String id : Arrays.asList(ids.split(","))) {
			 SysTreeTag sysTreeTag = new SysTreeTag();
			 sysTreeTag.setId(id);
			 sysTreeTag.setName(targetName);
			 sysTags.add(sysTreeTag);
		 }
		 boolean b = sysTreeTagService.updateBatchById(sysTags);
		 return b?Result.OK("更新成功!"):Result.error("更新失败!");
	 }


	 /**
	  *
	  * @param id  拷贝节点id
	  * @param num 拷贝的数量
	  * @return
	  */
	@AutoLog(value = "树形分类表-拷贝节点")
	@ApiOperation(value="树形分类表-拷贝节点", notes="树形分类表-拷贝节点")
	@PutMapping(value = "/copyNode")
	public Result<?> copyNode(@RequestParam(name="id",required=true) String id,@RequestParam(name="num",required=true ) int num){
		SysTreeTag targetTree = sysTreeTagService.getById(id);
		// 如果查询到的节点是配置系统节点 不允许拷贝
		if (targetTree == null || SysTreeTagConstant.SYS_CONFIG.equals(targetTree.getTemplateCode())){
			return Result.error("配置节点不允许拷贝!");
		}
		boolean b = sysTreeTagService.copyNode(targetTree,num);
		return b?Result.OK("拷贝成功!"):Result.error("拷贝失败!");
	}



	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "树形分类表-通过id删除")
	@ApiOperation(value="树形分类表-通过id删除", notes="树形分类表-通过id删除")
	@DeleteMapping(value = "/delete")
	@RequiresRoles("admin")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		// TODO  删除 需要级联删除 并删除授权的角色 关联表数据
		Boolean b = sysTreeTagService.treeRemoveById(id);
		return Result.OK("删除成功!");
	}


}
