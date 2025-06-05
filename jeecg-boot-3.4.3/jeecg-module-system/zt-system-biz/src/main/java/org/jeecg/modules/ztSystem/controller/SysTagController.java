package org.jeecg.modules.ztSystem.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.service.ISysTagService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.ztSystem.strategy.MenuTagStrategy;
import org.jeecg.modules.ztSystem.vo.SysTagSortVo;
import org.jeecg.modules.ztSystem.vo.SysTagVo;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/sysMenu/sysTag")
@Slf4j
public class SysTagController extends JeecgController<SysTag, ISysTagService> {
	@Autowired
	private ISysTagService sysTagService;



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
	public Result<?> queryPageList(SysTag sysTag,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SysTag> queryWrapper = QueryGenerator.initQueryWrapper(sysTag, req.getParameterMap());
		Page<SysTag> page = new Page<SysTag>(pageNo, pageSize);
		IPage<SysTag> pageList = sysTagService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 根据模板code 和父节点查询 构建整 颗树
	  * @param id  返回指定节点id 的树结构
	  * @param templateCode 模板code
	  * @return
	  */
	 @AutoLog(value = "树形分类表-查询树形结构列表")
	 @ApiOperation(value="树形分类表-查询树形结构列表", notes="树形分类表-查询树形结构列表")
	 @PostMapping(value = "/queryTreeList")
	 public Result<?> queryTreeList(@RequestParam(name="id",required=false,defaultValue ="0") String id,
									@RequestParam(name="templateCode",required=false) String templateCode) {
		 List<SysTag> treeList = sysTagService.queryTreeList(id,templateCode);
		 return Result.OK(treeList);
	 }


	 @AutoLog(value = "树形分类表-查询与表关联的树形结构")
	 @ApiOperation(value="树形分类表-查询与表关联的树形结构", notes="树形分类表-查询与表关联的树形结构")
	 @PostMapping(value = "/queryTreeTableList")
	 public Result< ? > queryTreeTableList(@RequestParam(name="id",required=false,defaultValue ="0") String id,
									   		@RequestParam(name="templateCode",required=false) String templateCode,
										   	@RequestParam(name="typeCode",required=false,defaultValue ="") String typeCode,
										   	@RequestParam(name="type",required=false,defaultValue ="0") String type,
										   @RequestBody HashMap<String,String> params){
		 List<? extends SysTag> tree = sysTagService.queryTreeTableList(id,templateCode,typeCode,type,params);
		 return Result.ok(tree);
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
						 @RequestParam(name="name",required=true) String name,
						 @RequestParam(name="sort",required=false) Integer sort) {
		// TODO  添加数据检查
		if (StringUtils.isBlank(pid) && StringUtils.isBlank(templateCode)){
			Result.error("数据错误!");
		}
		SysTag sysTag = new SysTag();
		if (StringUtils.isBlank(pid) || "0".equals(pid)){
			pid="0";
			sysTag.setTemplateCode(templateCode);
		}
		sysTag.setPid(pid);
		sysTag.setName(name);
		sysTag.setSort(sort);
		Boolean b = sysTagService.treeSave(sysTag);
		return b?Result.OK("添加成功!"):Result.error("添加失败!");
	}


	 /**
	  * 批量节点添加
	  * @param sysTagVo
	  * @return
	  */
	 @AutoLog(value = "树形分类表-添加")
	 @ApiOperation(value="树形分类表-添加", notes="树形分类表-添加")
	 @PostMapping(value = "/addBatch")
	 @RequiresRoles({"admin"})
	 public Result<?> addBatch(@RequestBody SysTagVo sysTagVo) {
		 if (StringUtils.isBlank(sysTagVo.getId()) || sysTagVo.getTagList()==null || sysTagVo.getTagList().size() == 0){
			 return Result.error("数据错误!");
		 }
		 Boolean b =false;
		 return b?Result.OK("添加成功!"):Result.error("添加失败（未开发）!");
	 }

	/**
	 *  编辑
	 *
	 * @param
	 * @return
	 */
	@AutoLog(value = "树形分类表-编辑")
	@ApiOperation(value="树形分类表-编辑", notes="树形分类表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestParam(name="id",required=true) String id,
						  @RequestParam(name="pid",required=false) String pid,
						  @RequestParam(name="name",required=false) String name,
						  @RequestParam(name="sort",required=false) Integer sort) {
		// TODO  编辑数据检查
		if (id==null || id==""){
			return Result.error("参数传递错误！");
		}
		SysTag archivesTag = new SysTag();
		archivesTag.setId(id);
		archivesTag.setPid(pid);
		archivesTag.setName(name);
		archivesTag.setSort(sort);
		Boolean b = sysTagService.treeUpdateById(archivesTag);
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
		List<SysTag> sysTags = new ArrayList<>();
		for (SysTagSortVo sysTagSortVo : list) {
			SysTag sysTag = new SysTag();
			sysTag.setId(sysTagSortVo.getId());
			sysTag.setSort(sysTagSortVo.getSort());
			sysTags.add(sysTag);
		}
		boolean b = sysTagService.updateBatchById(sysTags);
		return b?Result.OK("更新成功!"):Result.error("更新失败!");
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
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		// TODO  删除 需要级联删除
		Boolean b = sysTagService.treeRemoveById(id);
		return Result.OK("删除成功!");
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
		SysTag sysTag = sysTagService.getById(id);
		if(sysTag==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(sysTag);
	}


}
