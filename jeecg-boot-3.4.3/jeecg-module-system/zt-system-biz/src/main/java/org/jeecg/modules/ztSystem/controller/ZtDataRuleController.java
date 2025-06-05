package org.jeecg.modules.ztSystem.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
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


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.constant.ZtCacheConstant;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.DeleteAction;
import org.jeecg.modules.ztSystem.config.Bean.SysTreeTagRoleConfig;
import org.jeecg.modules.ztSystem.entity.ZtDataRule;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.IZtDataRuleService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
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
 * @Description: 数据规则表
 * @Author: jeecg-boot
 * @Date:   2024-01-24
 * @Version: V1.0
 */
@Api(tags="数据规则表")
@RestController
@RequestMapping("/sys/ztDataRule")
@Slf4j
public class ZtDataRuleController extends JeecgController<ZtDataRule, IZtDataRuleService> {
	@Autowired
	private IZtDataRuleService ztDataRuleService;

	 /**
	  * 添加角色 数据规则的关联
	  * @return
	  */
	 @AutoLog(value = "数据规则表-添加或者更新角色与数据规则的关联")
	 @ApiOperation(value="数据规则表-添加或者更新角色与数据规则的关联", notes="数据规则表-添加或者更新角色与数据规则的关联")
	 @PostMapping(value = "/addOrUpdateLink")
	 public Result<?> addOrUpdateLink(@RequestParam(name="roleId",required=true) String roleId,
									  @RequestParam(name="oldRuleId") String oldRuleId,
									  @RequestParam(name="newRuleId") String newRuleId ){
		 if (StringUtils.isBlank(newRuleId)){
			 return Result.error("参数传递错误！");
		 }
		 Boolean aBoolean  = ztDataRuleService.addOrUpdateLink(roleId,oldRuleId,newRuleId);
		 return aBoolean ? Result.OK("添加成功！"): Result.error("添加失败！");
	 }

	 @AutoLog(value = "数据规则表-删除关联")
	 @ApiOperation(value="数据规则表-删除关联", notes="数据规则表-删除关联")
	 @PostMapping(value = "/deleteLink")
	 public Result<?> deleteLink(@RequestBody @Validated({DeleteAction.class}) SysTreeTagRoleConfig sysTreeTagRoleConfig){
		 Boolean aBoolean = ztDataRuleService.deleteLink(sysTreeTagRoleConfig.getRoleId(),sysTreeTagRoleConfig.getDataRuleId());
		 return aBoolean ? Result.OK("添加成功！"): Result.error("添加失败！");
	 }

	 /**
	  * 根据角色查询规则列表
	  * @param roleId
	  * @return
	  */
	 @ApiOperation(value="数据规则表-根据角色和菜单id查询规则列表", notes="数据规则表-根据角色和菜单id查询规则列表")
	 @GetMapping(value = "/queryRuleListByRoleIdAndMenuId")
	 public Result<?> queryRuleListByRoleId(@RequestParam(name="roleId",required=true) String roleId,@RequestParam(name="menuId",required=true) String menuId){
		 List<ZtDataRule> list = ztDataRuleService.queryRuleListByRoleId(roleId,menuId);
		 return Result.OK(list);
	 }

	/**
	 * 列表查询
	 *
	 * @param ztDataRule
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "数据规则表-分页列表查询")
	@ApiOperation(value="数据规则表-分页列表查询", notes="数据规则表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryList(ZtDataRule ztDataRule, HttpServletRequest req) {
		QueryWrapper<ZtDataRule> queryWrapper = QueryGenerator.initQueryWrapper(ztDataRule, req.getParameterMap());
		List<ZtDataRule> list= ztDataRuleService.list(queryWrapper);
		return Result.OK(list);
	}

	/**
	 *   添加
	 *
	 * @param ztDataRule
	 * @return
	 */
	@AutoLog(value = "数据规则表-添加或者更新")
	@ApiOperation(value="数据规则表-添加或者更新", notes="数据规则表-添加或者更新")
	//@RequiresPermissions("org.jeecg.modules:zt_data_rule:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody @Validated({AddAction.class})ZtDataRule ztDataRule) {
		ztDataRuleService.saveOrUpdate(ztDataRule);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztDataRule
	 * @return
	 */
	@AutoLog(value = "数据规则表-编辑")
	@ApiOperation(value="数据规则表-编辑", notes="数据规则表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_data_rule:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtDataRule ztDataRule) {
		ztDataRuleService.updateById(ztDataRule);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "数据规则表-通过id删除")
	@ApiOperation(value="数据规则表-通过id删除", notes="数据规则表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_data_rule:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztDataRuleService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "数据规则表-批量删除")
	@ApiOperation(value="数据规则表-批量删除", notes="数据规则表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_data_rule:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztDataRuleService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "数据规则表-通过id查询")
	@ApiOperation(value="数据规则表-通过id查询", notes="数据规则表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtDataRule> queryById(@RequestParam(name="id",required=true) String id) {
		ZtDataRule ztDataRule = ztDataRuleService.getById(id);
		if(ztDataRule==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztDataRule);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztDataRule
    */
    //@RequiresPermissions("org.jeecg.modules:zt_data_rule:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtDataRule ztDataRule) {
        return super.exportXls(request, ztDataRule, ZtDataRule.class, "数据规则表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_data_rule:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtDataRule.class);
    }

}
