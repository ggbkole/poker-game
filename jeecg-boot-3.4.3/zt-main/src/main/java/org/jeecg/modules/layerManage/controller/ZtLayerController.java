package org.jeecg.modules.layerManage.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.aspect.annotation.ZtDelectRoleTag;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.service.IZtLayerService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.service.ISysTagService;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 图层属性表
 * @Author: jeecg-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Api(tags="图层属性表")
@RestController
@RequestMapping("/layerManage/ztLayer")
@Slf4j
public class ZtLayerController extends JeecgController<ZtLayer, IZtLayerService> {
	@Autowired
	private IZtLayerService ztLayerService;

	 @Autowired
	 private ISysTagService sysTagService;



	 /**
	 * 分页列表查询
	 *
	 * @param ztLayer
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "图层属性表-分页列表查询")
	@ApiOperation(value="图层属性表-分页列表查询", notes="图层属性表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtLayer>> queryPageList(ZtLayer ztLayer,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									@RequestParam(name="flag", defaultValue="true") Boolean flag,
								   HttpServletRequest req) {
		String menuId = ztLayer.getMenuId();
		boolean bool = StringUtils.isNotEmpty(menuId) && flag;
		if (bool){
			ztLayer.setMenuId(null);
		}
		QueryWrapper<ZtLayer> queryWrapper = QueryGenerator.initQueryWrapper(ztLayer, req.getParameterMap());
		Page<ZtLayer> page = new Page<ZtLayer>(pageNo, pageSize);
		if (bool){
			queryWrapper.lambda().apply("FIND_IN_SET ('"+menuId+"',menu_ids)");
		}
		IPage<ZtLayer> pageList = ztLayerService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 @ApiOperation(value="图层属性表-列表查询", notes="图层属性表-列表查询")
	 @GetMapping(value = "/allList")
	 public Result<?> allList(ZtLayer ztLayer, HttpServletRequest req) {
		 QueryWrapper<ZtLayer> queryWrapper = QueryGenerator.initQueryWrapper(ztLayer, req.getParameterMap());
		 List<ZtLayer> list = ztLayerService.list(queryWrapper);
		 return Result.OK(list);
	 }



	 /**
	  * 查询当前用户的ZtLayer数据
	  * @return
	  */
	 @AutoLog(value = "图层属性表- 查询当前用户的ZtLayer数据")
	 @ApiOperation(value="图层属性表-查询当前用户的ZtLayer数据", notes="图层属性表-查询当前用户的ZtLayer数据")
	 @GetMapping(value = "/queryUserList")
	 public Result<?> queryUserList() {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 List<ZtLayer> list = ztLayerService.listByUsername(sysUser.getUsername());
		 return  Result.OK(list);
	 }

	/**
	 *   添加
	 *
	 * @param ztLayer
	 * @return
	 */
	@AutoLog(value = "图层属性表-添加")
	@ApiOperation(value="图层属性表-添加", notes="图层属性表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_layer:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtLayer ztLayer) {

		//过滤掉 http地址多余的空格
		String url = ztLayer.getResourceUrl();
		if (StringUtils.isNotBlank(url)){
			url = url.replaceAll("\\s*", "");
			ztLayer.setResourceUrl(url);
		}
		// 如果选择了分类菜单 赋值祖先节点id
		String menuId = ztLayer.getMenuId();
		if (StringUtils.isNotBlank(menuId)){
			SysTag sysTag = sysTagService.getById(menuId);
			if (sysTag != null) {
				ztLayer.setMenuIds(sysTag.getPids());
			}
		}
		ztLayerService.save(ztLayer);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param ztLayer
	 * @return
	 */
	@AutoLog(value = "图层属性表-编辑")
	@ApiOperation(value="图层属性表-编辑", notes="图层属性表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_layer:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtLayer ztLayer) {
		String menuId = ztLayer.getMenuId();
		if (StringUtils.isNotBlank(menuId)){
			SysTag sysTag = sysTagService.getById(menuId);
			if (sysTag != null) {
				ztLayer.setMenuIds(sysTag.getPids());
			}
		}

		ztLayerService.updateById(ztLayer);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *  TODO 注解实现删除数据是否 删除关联的授权表数据
	 * @param id
	 * @return
	 */
	@AutoLog(value = "图层属性表-通过id删除")
	@ApiOperation(value="图层属性表-通过id删除", notes="图层属性表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_layer:delete")
	@DeleteMapping(value = "/delete")
	@ZtDelectRoleTag
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztLayerService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "图层属性表-批量删除")
	@ApiOperation(value="图层属性表-批量删除", notes="图层属性表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_layer:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	@ZtDelectRoleTag
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztLayerService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "图层属性表-通过id查询")
	@ApiOperation(value="图层属性表-通过id查询", notes="图层属性表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtLayer> queryById(@RequestParam(name="id",required=true) String id) {
		ZtLayer ztLayer = ztLayerService.getById(id);
		if(ztLayer==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztLayer);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztLayer
    */
    //@RequiresPermissions("org.jeecg.modules:zt_layer:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtLayer ztLayer) {
        return super.exportXls(request, ztLayer, ZtLayer.class, "图层属性表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_layer:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtLayer.class);
    }

}
