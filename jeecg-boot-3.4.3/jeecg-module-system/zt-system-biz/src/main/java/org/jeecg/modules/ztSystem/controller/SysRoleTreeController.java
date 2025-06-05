package org.jeecg.modules.ztSystem.controller;

import java.util.*;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Param;
import org.apache.shiro.SecurityUtils;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.ComboModel;
import org.jeecg.common.system.vo.LoginUser;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;


import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.config.Bean.ZtDataRuleConfig;
import org.jeecg.modules.ztSystem.entity.SysRoleTag;
import org.jeecg.modules.ztSystem.entity.SysRoleTree;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;
import org.jeecg.modules.ztSystem.enums.TagTreeFixedFieldEnum;
import org.jeecg.modules.ztSystem.enums.TreeTagTypeEnum;
import org.jeecg.modules.ztSystem.service.ISysRoleTreeService;
import org.jeecg.modules.ztSystem.service.ISysTreeTagService;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.ztSystem.util.CommonUtil;
import org.jeecg.modules.ztSystem.vo.ButtonRoleTagVo;
import org.jeecg.modules.ztSystem.vo.ButtonTagVo;
import org.jeecg.modules.ztSystem.vo.SysRoleTreeVo;
import org.jeecg.modules.ztSystem.vo.SysTreeTagVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 角色配置树关联表
 * @Author: jeecg-boot
 * @Date:   2023-05-31
 * @Version: V1.0
 */
@Api(tags="角色配置树关联表")
@RestController
@RequestMapping("/sys/sysRoleTree")
@Slf4j
public class SysRoleTreeController extends JeecgController<SysRoleTree, ISysRoleTreeService> {
	@Autowired
	private ISysRoleTreeService sysRoleTreeService;
	@Autowired
	private ISysTreeTagService sysTreeTagService;

	 @Autowired
	 private ZtDataRuleConfig dataRuleConfig;

	 @Autowired
	 private CommonUtil commonUtil;


	 /**
	  * 角色配置树关联表-根据角色id 和 code 查询list数据
	  * @param roleId
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-根据角色id 和 code 查询list数据")
	 @ApiOperation(value="角色配置树关联表-根据角色id 和 code 查询list数据", notes="角色配置树关联表-根据角色id 和 code 查询list数据")
	 @GetMapping(value = "/list")
	 public Result<?> queryList(@RequestParam(name="roleId",required=true) String roleId,@RequestParam(name="code",required=true) String code) {
		 QueryWrapper<SysRoleTree> queryWrap =new QueryWrapper<>();
		 queryWrap.lambda().eq(SysRoleTree::getRoleId,roleId).eq(SysRoleTree::getCode,code);
		 List<SysRoleTree> list = sysRoleTreeService.list(queryWrap);
		 return  Result.OK(list);
	 }


	 /**
	  * 角色配置树关联表-根据角色id 和 code 查询TreeTag List 数据
	  * @param roleId
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-根据角色id 和 code 查询treeTag 树结构数据")
	 @ApiOperation(value="角色配置树关联表-根据角色id 和 code 查询c 树结构数据", notes="角色配置树关联表-根据角色id 和 code 查询treeTag树结构数据")
	 @GetMapping(value = "/treeTagList")
	 public Result<?> queryTreeTagList(@RequestParam(name="roleId",required=true) String roleId,@RequestParam(name="code",required=true) String code) {
		 List<Map<String, Object>> mapList = sysRoleTreeService.treeListByRoIdAndCode(roleId, code,null);
		 return  Result.OK(mapList);
	 }

	 /**
	  * 根据TreeTag的Id 查询授权的角色列表
	  * @param treeTagId
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-根据TreeTag的Id 查询授权的角色列表")
	 @ApiOperation(value="角色配置树关联表-根据TreeTag的Id 查询授权的角色列表", notes="角色配置树关联表-根据TreeTag的Id 查询授权的角色列表")
	 @GetMapping(value = "/queryRoleListByTagId")
	 public Result<?> queryRoleListByTagId(@RequestParam(name="treeTagId",required=true) String treeTagId,@RequestParam(name="code",required=true) String code) {

		 List<ComboModel> comboModels = sysRoleTreeService.queryRoleListByTagId(treeTagId,code);

		 return  Result.OK(comboModels);
	 }


	 /**
	  * 查询当前用户的TreeTag List 数据 根据code
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表- 查询当前用户的treeTag 树结构数据")
	 @ApiOperation(value="角色配置树关联表-查询当前用户的treeTag 树结构数据", notes="角色配置树关联表-查询当前用户的treeTag 树结构数据")
	 @GetMapping(value = "/queryUserTreeTagList")
	 public Result<?> queryUserTreeTagList(@RequestParam(name="code",required=true) String code) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 // 当前用户是否是管理员角色
		 Boolean bool = commonUtil.checkLoginUserContainsOneAdminRoles();
		 if (bool){
			 // hasOpen 是否打开的 0否 1是
			 List<Map<String, Object>> list = sysTreeTagService.queryTreeListExpandById("0",code,"1");
			 return  Result.OK(list);
		 }

		 List<Map<String, Object>> mapList = sysRoleTreeService.treeListByUsernameAndCode(sysUser.getUsername(), code);
		 return  Result.OK(mapList);
	 }

	 /**
	  *
	  * @param targetId
	  * @param roleId
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-通过关联的targetId和roleId查询templateCode分类 ")
	 @ApiOperation(value="角色配置树关联表-通过关联的targetId和roleId查询templateCode分类 ", notes="角色配置树关联表-通过关联的targetId和roleId查询templateCode分类 ")
	 @GetMapping(value = "/queryConfigMapByTargetIdInRoId")
	 public Result<?> queryConfigMapByTargetIdInRoId(
			 @RequestParam(name="targetId",required=true)String targetId,
			 @RequestParam(name="roleId",required=true)String roleId){
		 Map<String, List<SysTreeTagVo>> map = sysRoleTreeService.getConfigMapByTargetIdInRoId(targetId, roleId);
		 return Result.OK(map);
	 }

	 /**
	  * 查询指定节点下 该角色授权的指定类型的数据
	  * @param pid
	  * @param roleId
	  * @param type
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-查询指定节点下 该角色授权的指定类型的数据 ")
	 @ApiOperation(value="角色配置树关联表-查询指定节点下 该角色授权的指定类型的数据", notes="角色配置树关联表-查询指定节点下 该角色授权的指定类型的数据")
	 @GetMapping(value = "/queryListByRoleAndPidType")
	 public Result<?> queryListByRoleAndPidType( @RequestParam(name="pid",required=true)String pid,
			 											@RequestParam(name="roleId",required=true)String roleId,
			 											@RequestParam(name="type",required=true)String type){
		 // 如果是按钮类型 需要特殊处理
		 if (TreeTagTypeEnum.BUTTON.getValue().equals(type)){
			 List<SysTreeTagVo> sysTreeTagVos = sysRoleTreeService.queryButtonListByRoleId(roleId, pid);
			 return Result.OK(sysTreeTagVos);
		 }
		 // 其他类型
		 List<SysTreeTagVo> sysTreeTagVos = sysRoleTreeService.queryListByRoleId(roleId, pid, type);
		 return Result.OK(sysTreeTagVos);
	 }

	 /**
	  * 查询指定节点下 该角色授权的指定类型的数据
	  */
	 @AutoLog(value = "角色配置树关联表-该用户授权的指定类型的数据 ")
	 @ApiOperation(value="角色配置树关联表-该用户授权的指定类型的数据", notes="角色配置树关联表-该用户授权的指定类型的数据")
	 @GetMapping(value = "/queryListByUser")
	 public Result<?> queryListByUser(){
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 Map<String,Object>  map= new HashMap<>();
		 List<SysTreeTagVo> sysTreeTagVos = sysRoleTreeService.queryButtonListByUserName(sysUser.getUsername());
		 List<SysTreeTag> list = sysRoleTreeService.buttonList();
		 map.put("allAuth",list);
		 map.put("auth",sysTreeTagVos);
		 return Result.OK(map);
	 }



	 /**
	 *   添加
	 *
	 * @param sysRoleTree
	 * @return
	 */
	@AutoLog(value = "角色配置树关联表-添加")
	@ApiOperation(value="角色配置树关联表-添加", notes="角色配置树关联表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody @Validated({AddAction.class}) SysRoleTree sysRoleTree) {
		boolean save = sysRoleTreeService.save(sysRoleTree);
		return save?Result.OK("添加成功！"):Result.error("添加失败！");
	}


	 /**
	  *   级联授权
	  *
	  * @param sysRoleTree
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-级联授权添加")
	 @ApiOperation(value="角色配置树关联表-级联授权添加", notes="角色配置树关联表-级联授权添加")
	 @PostMapping(value = "/cascadeAdd")
	 public Result<?> cascadeAdd(@RequestBody @Validated({AddAction.class}) SysRoleTree sysRoleTree) {
		 boolean save = sysRoleTreeService.cascadeAdd(sysRoleTree);
		 return save?Result.OK("添加成功！"):Result.error("添加失败！");
	 }

	 /**
	  *   更新 某角色id 下的角色配置树的关联表数据
	  *
	  * @param sysRoleTree
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-更新")
	 @ApiOperation(value="角色配置树关联表-更新", notes="角色配置树关联表-更新")
	 @PutMapping(value = "/update")
	 public Result<?> updateRoleTree(@RequestBody @Validated SysRoleTreeVo sysRoleTree) {
		 Boolean bool = sysRoleTreeService.updateRoleTree(sysRoleTree);
		 return bool ? Result.OK("添加成功！") : Result.error("添加失败！");
	 }

	 /**
	  *   更新 某角色id 下的指定菜单id 下的的关联表 按钮类型的权限
	  *
	  * @param buttonRoleTagVo
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-更新按钮类型的权限")
	 @ApiOperation(value="角色配置树关联表-更新按钮类型的权限", notes="角色配置树关联表-更新按钮类型的权限")
	 @PutMapping(value = "/updateButton")
	 public Result<?> updateRoleButtonTree(@RequestBody @Validated ButtonRoleTagVo buttonRoleTagVo) {
		 // TODO xue 获取codelist  判断是否在该菜单下已经存在 若存在 直接过滤 将不存在的授权且添加
		 List<String> codeList = Optional.ofNullable(buttonRoleTagVo.getCodeList()).orElse(new ArrayList<>()) ;
		 buttonRoleTagVo.setTreeIdList(Optional.ofNullable(buttonRoleTagVo.getTreeIdList()).orElse(new ArrayList<>()));
		 for (String code : codeList) {
			 ZtDataRuleConfig.Button buttonByCode = dataRuleConfig.getButtonByCode(code);
			 if (buttonByCode == null){
				 continue;
			 }
			 ButtonTagVo buttonTagVo = new ButtonTagVo();
			 buttonTagVo.setName(buttonByCode.getName());
			 buttonTagVo.setChildCode(buttonByCode.getCode());
			 buttonTagVo.setPid(buttonRoleTagVo.getMenuId());
			 Boolean aBoolean = sysTreeTagService.saveOrUpdateButtonType(buttonTagVo);
			 if (aBoolean){
				 buttonRoleTagVo.getTreeIdList().add(buttonTagVo.getId());
			 }
		 }
		 Boolean bool = sysRoleTreeService.updateRoleButtonTree(buttonRoleTagVo);
		 return bool ? Result.OK("添加成功！") : Result.error("添加失败！");
	 }

	/**
	 *   通过id删除
	 * @param id
	 * @return
	 */
	@AutoLog(value = "角色配置树关联表-通过id删除")
	@ApiOperation(value="角色配置树关联表-通过id删除", notes="角色配置树关联表-通过id删除")
	@DeleteMapping(value = "/deleteById")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		sysRoleTreeService.removeById(id);
		return Result.OK("删除成功!");
	}

	 /**
	  * 通过roleId 和treeId删除
	  * @param roleId
	  * @param treeId
	  * @return
	  */
	 @AutoLog(value = "角色配置树关联表-通过roleId 和treeId删除")
	 @ApiOperation(value="角色配置树关联表-通过roleId 和treeId删除", notes="角色配置树关联表-通过roleId 和treeId删除")
	 @DeleteMapping(value = "/delete")
	 public Result<?> delete(@RequestParam(name="roleId",required=true) String roleId,
							 @RequestParam(name="treeId",required=true) String treeId) {
		 QueryWrapper<SysRoleTree> deleteWrapper = new QueryWrapper<>();
		 deleteWrapper.lambda().eq(SysRoleTree::getRoleId,roleId).eq(SysRoleTree::getTreeId,treeId);
		 boolean remove = sysRoleTreeService.remove(deleteWrapper);
		 return remove?Result.OK("删除成功!"):Result.error("删除失败!");
	 }


	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "角色配置树关联表-批量删除")
	@ApiOperation(value="角色配置树关联表-批量删除", notes="角色配置树关联表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.sysRoleTreeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "角色配置树关联表-通过id查询")
	@ApiOperation(value="角色配置树关联表-通过id查询", notes="角色配置树关联表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SysRoleTree sysRoleTree = sysRoleTreeService.getById(id);
		if(sysRoleTree==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(sysRoleTree);
	}


}
