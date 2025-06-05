package org.jeecg.modules.ztSystem.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;

import org.apache.shiro.authz.annotation.RequiresRoles;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.system.constant.ZtCacheConstant;
import org.jeecg.modules.ztSystem.entity.SysVariableRecord;
import org.jeecg.modules.ztSystem.service.ISysVariableRecordService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.ztSystem.util.VariableRecordUtil;
import org.jeecg.modules.ztSystem.vo.FieldConfigVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 系统变量记录表
 * @Author: jeecg-boot
 * @Date:   2023-01-31
 * @Version: V1.0
 */
@Api(tags="系统变量记录表")
@RestController
@RequestMapping("/variableRescord/sysVariableRecord")
@Slf4j
public class SysVariableRecordController extends JeecgController<SysVariableRecord, ISysVariableRecordService> {
	@Autowired
	private ISysVariableRecordService sysVariableRecordService;
	@Autowired
	VariableRecordUtil variableRecordUtil;
	/**
	 * 分页列表查询
	 *
	 * @param sysVariableRecord
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "系统变量记录表-分页列表查询")
	@ApiOperation(value="系统变量记录表-分页列表查询", notes="系统变量记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SysVariableRecord sysVariableRecord,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SysVariableRecord> queryWrapper = QueryGenerator.initQueryWrapper(sysVariableRecord, req.getParameterMap());
		Page<SysVariableRecord> page = new Page<SysVariableRecord>(pageNo, pageSize);
		IPage<SysVariableRecord> pageList = sysVariableRecordService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 查询前端类型的所有的数据
	  * @return
	  */
	 @AutoLog(value = "系统变量记录表-查询前端类型所有数据")
	 @ApiOperation(value="系统变量记录表-查询前端类型所有数据", notes="系统变量记录表-查询前端类型所有数据")
	 @GetMapping(value = "/queryFrontTypeList")
	 public Result<?> queryFrontTypeList() {
		 // 查询非后端类型的变量数据
		 QueryWrapper<SysVariableRecord> queryWrapper = new QueryWrapper<>();
		 queryWrapper.lambda().ne(SysVariableRecord::getType,"2");
		 List<SysVariableRecord> list = sysVariableRecordService.list(queryWrapper);
		 return Result.OK(list);
	 }

	/**
	 *   添加
	 *
	 * @param sysVariableRecord
	 * @return
	 */
	@AutoLog(value = "系统变量记录表-添加")
	@ApiOperation(value="系统变量记录表-添加", notes="系统变量记录表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody @Validated({AddAction.class}) SysVariableRecord sysVariableRecord) {
		Boolean b = sysVariableRecordService.saveOne(sysVariableRecord);
		return b ? Result.OK("添加成功！"):Result.error("添加失败！");
	}

	/**
	 *  编辑
	 *
	 * @param sysVariableRecord
	 * @return
	 */
	@AutoLog(value = "系统变量记录表-编辑")
	@ApiOperation(value="系统变量记录表-编辑", notes="系统变量记录表-编辑")
	@PutMapping(value = "/edit")
//	@RequiresRoles("admin")
	public Result<?> edit(@RequestBody SysVariableRecord sysVariableRecord) {
		boolean b = sysVariableRecordService.updateById(sysVariableRecord);
		if (b){
			SysVariableRecord variable = sysVariableRecordService.getById(sysVariableRecord.getId());
			variableRecordUtil.deleteCacheable();
			variableRecordUtil.updateVariableObj(variable);
		}
		return b?Result.OK("编辑成功!"):Result.error("编辑失败!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "系统变量记录表-通过id删除")
	@ApiOperation(value="系统变量记录表-通过id删除", notes="系统变量记录表-通过id删除")
	@DeleteMapping(value = "/delete")
	@RequiresRoles("admin")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		sysVariableRecordService.removeById(id);
		variableRecordUtil.deleteCacheable();
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "系统变量记录表-批量删除")
	@ApiOperation(value="系统变量记录表-批量删除", notes="系统变量记录表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	@RequiresRoles("admin")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.sysVariableRecordService.removeByIds(Arrays.asList(ids.split(",")));
		variableRecordUtil.deleteCacheable();
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "系统变量记录表-通过id查询")
	@ApiOperation(value="系统变量记录表-通过id查询", notes="系统变量记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SysVariableRecord sysVariableRecord = sysVariableRecordService.getById(id);
		if(sysVariableRecord==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(sysVariableRecord);
	}

	 /**
	  * 通过code查询
	  *
	  * @param code
	  * @return
	  */
	 @AutoLog(value = "系统变量记录表-通过code查询")
	 @ApiOperation(value="系统变量记录表-通过code查询", notes="系统变量记录表-通过code查询")
	 @GetMapping(value = "/queryByCode")
	 public Result<?> queryByCode(@RequestParam(name="code",required=true) String code) {
		 QueryWrapper<SysVariableRecord> queryWrapper = new QueryWrapper<>();
		 queryWrapper.lambda().eq(SysVariableRecord::getCode,code);
		 SysVariableRecord sysVariableRecord = sysVariableRecordService.getOne(queryWrapper);
		 if(sysVariableRecord==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(sysVariableRecord);
	 }

}
