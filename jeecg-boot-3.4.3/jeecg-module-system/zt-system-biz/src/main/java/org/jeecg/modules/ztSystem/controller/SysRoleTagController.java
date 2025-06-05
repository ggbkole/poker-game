package org.jeecg.modules.ztSystem.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.ComboModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.UpdateAction;
import org.jeecg.modules.ztSystem.entity.SysRoleTag;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.service.ISysRoleTagService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.ztSystem.service.ISysTagService;
import org.jeecg.modules.ztSystem.vo.SysRoleTagVo;
import org.jeecg.modules.ztSystem.vo.SysRoleTreeVo;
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
 * @Description: 角色分类菜单关联表
 * @Author: jeecg-boot
 * @Date:   2023-08-15
 * @Version: V1.0
 */
@Api(tags="角色分类菜单关联表")
@RestController
@RequestMapping("/ztSystem/sysRoleTag")
@Slf4j
public class SysRoleTagController extends JeecgController<SysRoleTag, ISysRoleTagService> {
	@Autowired
	private ISysRoleTagService sysRoleTagService;

	 /**
	  * 分页列表查询
	  * @param roleId
	  * @param code
	  * @return
	  */
	//@AutoLog(value = "角色分类菜单关联表-分页列表查询")
	@ApiOperation(value="角色分类菜单关联表-分页列表查询", notes="角色分类菜单关联表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(
									@RequestParam(name="roleId",required=true) String roleId,
									@RequestParam(name="code",required=true) String code) {
		QueryWrapper<SysRoleTag> queryWrap =new QueryWrapper<>();
		queryWrap.lambda().eq(SysRoleTag::getRoleId,roleId).eq(SysRoleTag::getCode,code);
		List<SysRoleTag> list = sysRoleTagService.list(queryWrap);
		return Result.OK(list);
	}


	 /**
	  * 根据TreeTag的Id 查询授权的角色列表
	  * @param tagId
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "角色分类菜单关联表-根据Tag的Id 查询授权的角色列表")
	 @ApiOperation(value="角色分类菜单关联表-根据Tag的Id 查询授权的角色列表", notes="角色分类菜单关联表-根据Tag的Id 查询授权的角色列表")
	 @GetMapping(value = "/queryRoleListByTagId")
	 public Result<?> queryRoleListByTagId(@RequestParam(name="tagId",required=true) String tagId,@RequestParam(name="code",required=true) String code) {
		 List<ComboModel> comboModels = sysRoleTagService.queryRoleListByTagId(tagId,code);
		 return  Result.OK(comboModels);
	 }

	 /**
	  * 查询当前用户的Tag List数据 根据code
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "角色分类菜单关联表- 查询当前用户的Tag 数据")
	 @ApiOperation(value="角色分类菜单关联表-查询当前用户的Tag 数据", notes="角色分类菜单关联表-查询当前用户的Tag数据")
	 @GetMapping(value = "/queryUserTagList")
	 public Result<?> queryUserTreeTagList(@RequestParam(name="code",required=true) String code) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 List<SysTag> list = sysRoleTagService.listByUsernameAndCode(sysUser.getUsername(), code);
		 return  Result.OK(list);
	 }


	/**
	 *   添加
	 *
	 * @param sysRoleTag
	 * @return
	 */
	@AutoLog(value = "角色分类菜单关联表-添加")
	@ApiOperation(value="角色分类菜单关联表-添加", notes="角色分类菜单关联表-添加")
	//@RequiresPermissions("org.jeecg.modules:sys_role_tag:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody @Validated({AddAction.class}) SysRoleTag sysRoleTag) {
		boolean save=sysRoleTagService.save(sysRoleTag);
		return save?Result.OK("添加成功！"):Result.error("添加失败！");
	}

	 /**
	  *   级联授权添加
	  *
	  * @param sysRoleTag
	  * @return
	  */
	 @AutoLog(value = "角色分类菜单关联表-级联授权添加")
	 @ApiOperation(value="角色分类菜单关联表-级联授权添加", notes="角色分类菜单关联表-级联授权添加")
	 //@RequiresPermissions("org.jeecg.modules:sys_role_tag:add")
	 @PostMapping(value = "/cascadeAdd")
	 public Result<String> cascadeAdd(@RequestBody @Validated({AddAction.class}) SysRoleTag sysRoleTag,
									  @RequestParam(name ="menuId",required = true) String menuId,
									  @RequestParam(name ="menuTableName",required = true) String menuTableName) {
		 boolean save = sysRoleTagService.cascadeAdd(sysRoleTag,menuId,menuTableName);
		 return save?Result.OK("添加成功！"):Result.error("添加失败！");
	 }



	 /**
	  *   更新 某角色id 下的角色分类树的关联表数据
	  * @param sysRoleTagVo
	  * @return
	  */
	 @AutoLog(value = "角色分类菜单关联表-更新")
	 @ApiOperation(value="角色分类菜单关联表-更新", notes="角色分类菜单关联表-更新")
	 @PutMapping(value = "/update")
	 public Result<?> updateRoleTree(@RequestBody @Validated SysRoleTagVo sysRoleTagVo) {
		 Boolean bool = sysRoleTagService.updateRoleTree(sysRoleTagVo);
		 return bool ? Result.OK("添加成功！") : Result.error("添加失败！");
	 }

	 /**
	 *  编辑
	 *
	 * @param sysRoleTag
	 * @return
	 */
	@AutoLog(value = "角色分类菜单关联表-编辑")
	@ApiOperation(value="角色分类菜单关联表-编辑", notes="角色分类菜单关联表-编辑")
	//@RequiresPermissions("org.jeecg.modules:sys_role_tag:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody @Validated({UpdateAction.class}) SysRoleTag sysRoleTag) {
		sysRoleTagService.updateById(sysRoleTag);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "角色分类菜单关联表-通过id删除")
	@ApiOperation(value="角色分类菜单关联表-通过id删除", notes="角色分类菜单关联表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:sys_role_tag:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		sysRoleTagService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "角色分类菜单关联表-批量删除")
	@ApiOperation(value="角色分类菜单关联表-批量删除", notes="角色分类菜单关联表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:sys_role_tag:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.sysRoleTagService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "角色分类菜单关联表-通过id查询")
	@ApiOperation(value="角色分类菜单关联表-通过id查询", notes="角色分类菜单关联表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<SysRoleTag> queryById(@RequestParam(name="id",required=true) String id) {
		SysRoleTag sysRoleTag = sysRoleTagService.getById(id);
		if(sysRoleTag==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(sysRoleTag);
	}

	 /**
	  * 通过roleId 和treeId删除
	  * @param roleId
	  * @param tagId
	  * @return
	  */
	 @AutoLog(value = "角色分类菜单关联表-通过roleId 和tagId删除")
	 @ApiOperation(value="角色分类菜单关联表-通过roleId 和tagId删除", notes="角色分类菜单关联表-通过roleId 和tagId删除")
	 @DeleteMapping(value = "/deleteBy")
	 public Result<?> delete(@RequestParam(name="roleId",required=true) String roleId,
							 @RequestParam(name="tagId",required=true) String tagId) {
		 QueryWrapper<SysRoleTag> deleteWrapper = new QueryWrapper<>();
		 deleteWrapper.lambda().eq(SysRoleTag::getRoleId,roleId).eq(SysRoleTag::getTagId,tagId);
		 boolean remove = sysRoleTagService.remove(deleteWrapper);
		 return remove?Result.OK("删除成功!"):Result.error("删除失败!");
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param sysRoleTag
    */
    //@RequiresPermissions("org.jeecg.modules:sys_role_tag:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SysRoleTag sysRoleTag) {
        return super.exportXls(request, sysRoleTag, SysRoleTag.class, "角色分类菜单关联表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("sys_role_tag:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, SysRoleTag.class);
    }

}
