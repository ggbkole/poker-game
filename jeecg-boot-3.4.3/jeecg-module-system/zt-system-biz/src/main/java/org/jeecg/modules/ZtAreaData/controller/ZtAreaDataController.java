package org.jeecg.modules.ZtAreaData.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.ZtAreaData.entity.AreaBean;
import org.jeecg.modules.ZtAreaData.entity.ZtAreaData;
import org.jeecg.modules.ZtAreaData.service.IZtAreaDataService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 省市县区域
 * @Author: jeecg-boot
 * @Date:   2025-04-13
 * @Version: V1.0
 */
@Api(tags="省市县区域")
@RestController
@RequestMapping("/ZtAreaData/ztAreaData")
@Slf4j
public class ZtAreaDataController extends JeecgController<ZtAreaData, IZtAreaDataService> {
	@Autowired
	private IZtAreaDataService ztAreaDataService;

	/**
	 * 分页列表查询
	 *
	 * @param ztAreaData
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "省市县区域-分页列表查询")
	@ApiOperation(value="省市县区域-列表查询", notes="省市县区域-列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryList(ZtAreaData ztAreaData,HttpServletRequest req) {
		QueryWrapper<ZtAreaData> queryWrapper = QueryGenerator.initQueryWrapper(ztAreaData, req.getParameterMap());
		queryWrapper.lambda().orderByAsc(ZtAreaData::getSort);
		List<ZtAreaData> list = ztAreaDataService.list(queryWrapper);
		return Result.OK(list);
	}

	 /**
	  * 根据模板code 和父节点查询 构建整 颗树
	  * @param id  返回指定节点id 的树结构
	  * @return
	  */
	 @AutoLog(value = "省市县区域-查询树形结构列表")
	 @ApiOperation(value="省市县区域-查询树形结构列表", notes="树形分类表-查询树形结构列表")
	 @PostMapping(value = "/queryTreeList")
	 public Result<?> queryTreeList(@RequestParam(name="id",required=false,defaultValue ="0") String id,
									@RequestParam(name="cj",required=false,defaultValue = "3") Integer cj) {
		 List<ZtAreaData> treeList = ztAreaDataService.queryTreeList(id,cj);
		 return Result.OK(treeList);
	 }



	 /**
	  * 更新 省 市 县 镇 乡 五级联动数据   先清空表单 然后按顺序导入文件数据即可
	  * https://github.com/modood/Administrative-divisions-of-China?tab=readme-ov-file
	  * provinces(省).json   cities(市).json  areas(县).json streets(镇).json   villages(村).json
	  * @param request
	  * @param response
	  * @return
	  */
	 @PostMapping(value = "/upload")
	 public Result<?> upload(HttpServletRequest request, HttpServletResponse response) {
		 StringBuilder jsonString = new StringBuilder();
		 try {
			 // 将请求转换为多部分请求
			 MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
			 // 获取上传的文件
			 MultipartFile file = multipartRequest.getFile("file");
			 // 检查文件是否为空
			 if (file == null || file.isEmpty()) {
				return Result.error("文件不能为空！");
			 }
			 // 检查文件是否为.json文件
			 String fileName = file.getOriginalFilename();
			 if (fileName == null ||!fileName.endsWith(".json")) {
				 return Result.error("文件必须是.json文件");
			 }
			 // 读取文件内容为字符串
			 jsonString  = new StringBuilder();
			 try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
				 String line;
				 while ((line = reader.readLine()) != null) {
					 jsonString.append(line);
				 }
			 }

		 } catch (Exception e) {
			return Result.error(e.getMessage());
		 }
		 // 使用 TypeToken 获取泛型类型
		 Gson gson = new Gson();
		 Type type = new TypeToken<List<AreaBean>>() {}.getType();
		 List<AreaBean> list = gson.fromJson(jsonString.toString(), type);
		 for (int i = 0; i < list.size(); i++) {
			 AreaBean areaBean = list.get(i);
			 ZtAreaData item = new ZtAreaData();
			 item.setId(areaBean.getCode());
			 item.setName(areaBean.getName());
			 item.setPid(areaBean.getPCode());
			 item.setSort(i);
			 ztAreaDataService.treeSave(item);
		 }
		 return Result.OK("成功");
	 }



	/**
	 *   添加
	 *
	 * @param ztAreaData
	 * @return
	 */
	@AutoLog(value = "省市县区域-添加")
	@ApiOperation(value="省市县区域-添加", notes="省市县区域-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_area_data:add")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZtAreaData ztAreaData) {
		if (StringUtils.isBlank(ztAreaData.getPid()) || "0".equals(ztAreaData.getPid())){
			ztAreaData.setPid("0");
		}
		Boolean b = ztAreaDataService.treeSave(ztAreaData);
		return b?Result.OK("添加成功!"):Result.error("添加失败!");
	}

	/**
	 *  编辑
	 *
	 * @param ztAreaData
	 * @return
	 */
	@AutoLog(value = "省市县区域-编辑")
	@ApiOperation(value="省市县区域-编辑", notes="省市县区域-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_area_data:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<?> edit(@RequestBody ZtAreaData ztAreaData) {
		// TODO  编辑数据检查
		if (ztAreaData==null || StringUtils.isBlank(ztAreaData.getId())){
			return Result.error("参数传递错误！");
		}
		Boolean b = ztAreaDataService.treeUpdateById(ztAreaData);
		return b?Result.OK("编辑成功!"):Result.error("编辑失败!");
	}


	 /**
	  * 更新排序
	  * @param list
	  * @return
	  */
	 @AutoLog(value = "省市县区域-更新排序")
	 @ApiOperation(value="省市县区域-更新排序", notes="树形分类表-更新排序")
	 @PutMapping(value = "/updateSort")
	 public Result<?> updateSort(@RequestBody List<ZtAreaData> list){
		 List<ZtAreaData> ztAreaDataList = new ArrayList<>();
		 for (ZtAreaData sysTagSortVo : list) {
			 ZtAreaData ztAreaData = new ZtAreaData();
			 ztAreaData.setId(sysTagSortVo.getId());
			 ztAreaData.setSort(sysTagSortVo.getSort());
			 ztAreaDataList.add(ztAreaData);
		 }
		 boolean b = ztAreaDataService.updateBatchById(ztAreaDataList);
		 return b?Result.OK("更新成功!"):Result.error("更新失败!");
	 }



	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "省市县区域-通过id删除")
	@ApiOperation(value="省市县区域-通过id删除", notes="省市县区域-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_area_data:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		// TODO  删除 需要级联删除
		Boolean b = ztAreaDataService.treeRemoveById(id);
		return Result.OK("删除成功!");
	}



	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "省市县区域-通过id查询")
	@ApiOperation(value="省市县区域-通过id查询", notes="省市县区域-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZtAreaData ztAreaData = ztAreaDataService.getById(id);
		if(ztAreaData==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztAreaData);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztAreaData
    */
    //@RequiresPermissions("org.jeecg.modules:zt_area_data:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtAreaData ztAreaData) {
        return super.exportXls(request, ztAreaData, ZtAreaData.class, "省市县区域");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_area_data:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtAreaData.class);
    }

}
