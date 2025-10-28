package org.jeecg.modules.erpPullRecord.controller;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.erpPullRecord.entity.ZtErpPullRecord;
import org.jeecg.modules.erpPullRecord.service.IZtErpPullRecordService;
import org.jeecg.modules.thirdparty.util.AutoPullTz;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.concurrent.CompletableFuture;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: ERP数据拉取记录表
 * @Author: jeecg-boot
 * @Date:   2025-10-28
 * @Version: V1.0
 */
@Api(tags="ERP数据拉取记录表")
@RestController
@RequestMapping("/erpPullRecord/ztErpPullRecord")
@Slf4j
public class ZtErpPullRecordController extends JeecgController<ZtErpPullRecord, IZtErpPullRecordService> {
	@Autowired
	private IZtErpPullRecordService ztErpPullRecordService;
	 @Autowired
	 private AutoPullTz autoPullTz;

	 /**
	  * 根据时间范围手动拉取并处理ERP数据
	  * @param params 包含 startTimeStr 和 endTimeStr 的请求体 JSON 对象
	  * @return 操作结果
	  */
	 @PostMapping("/pullByDateRange")
	 public Result<?> pullByDateRange(@RequestBody Map<String, String> params) {
		 // 【关键修改】在 try 块外部提前声明变量
		 Date startTime;
		 Date endTime;

		 try {
			 String startTimeStr = params.get("startTimeStr");
			 String endTimeStr = params.get("endTimeStr");

			 if (startTimeStr == null || endTimeStr == null) {
				 return Result.error("参数不完整，必须提供 startTimeStr 和 endTimeStr");
			 }

			 SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

			 // 【修改】这里只是给已声明的变量赋值，而不是重新声明
			 startTime = sdf.parse(startTimeStr);

			 endTime = sdf.parse(endTimeStr);
			 Calendar calendar = Calendar.getInstance();
			 calendar.setTime(endTime);
			 calendar.set(Calendar.HOUR_OF_DAY, 23);
			 calendar.set(Calendar.MINUTE, 59);
			 calendar.set(Calendar.SECOND, 59);
			 endTime = calendar.getTime();

			 if (startTime.after(endTime)) {
				 return Result.error("开始时间不能晚于结束时间");
			 }

			 // 【关键修改】将 lambda 表达式的调用移到 try 块外面
			 // 这样可以确保只有在所有参数都正确解析后，才会启动异步任务
			 Date finalStartTime = startTime; // 为了绝对安全，可以创建一个final副本
			 Date finalEndTime = endTime;
			 CompletableFuture.runAsync(() -> {
				 // 调用 AutoPullTz 中新增的方法
				 autoPullTz.pullTzByCustomRange(finalStartTime, finalEndTime);
			 });

			 return Result.ok("任务已成功提交，正在后台处理，请稍后查看日志或数据变化。");

		 } catch (ParseException e) {
			 log.error("时间格式解析失败: {}", e.getMessage());
			 return Result.error("时间格式错误，请使用 'YYYY-MM-DD' 格式，例如 '2025-10-28'");
		 } catch (Exception e) {
			 log.error("提交手动拉取ERP数据任务失败", e);
			 return Result.error("任务提交失败，请检查服务器日志或联系管理员。错误信息: " + e.getMessage());
		 }
	 }
//	 /**
//	  * 数据初始化接口
//	  * 从ERP视图同步所有数据到本地系统
//	  */
//	 @PostMapping(value = "/initializeAllData")
//	 public Result<?> initializeAllData() {
//		 // 使用异步执行，避免长时间阻塞HTTP请求
//		 // 对于大数据量的初始化，这是最佳实践
//		 CompletableFuture.runAsync(() -> autoPullTz.initializeAllErpData());
//		 return Result.ok("数据初始化任务已提交，正在后台执行，请稍后查看数据。");
//	 }




	/**
	 * 分页列表查询
	 *
	 * @param ztErpPullRecord
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "ERP数据拉取记录表-分页列表查询")
	@ApiOperation(value="ERP数据拉取记录表-分页列表查询", notes="ERP数据拉取记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtErpPullRecord>> queryPageList(ZtErpPullRecord ztErpPullRecord,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtErpPullRecord> queryWrapper = QueryGenerator.initQueryWrapper(ztErpPullRecord, req.getParameterMap());
		Page<ZtErpPullRecord> page = new Page<ZtErpPullRecord>(pageNo, pageSize);
		IPage<ZtErpPullRecord> pageList = ztErpPullRecordService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param ztErpPullRecord
	 * @return
	 */
	@AutoLog(value = "ERP数据拉取记录表-添加")
	@ApiOperation(value="ERP数据拉取记录表-添加", notes="ERP数据拉取记录表-添加")
	//@RequiresPermissions("org.jeecg.modules:zt_erp_pull_record:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtErpPullRecord ztErpPullRecord) {
		ztErpPullRecordService.save(ztErpPullRecord);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param ztErpPullRecord
	 * @return
	 */
	@AutoLog(value = "ERP数据拉取记录表-编辑")
	@ApiOperation(value="ERP数据拉取记录表-编辑", notes="ERP数据拉取记录表-编辑")
	//@RequiresPermissions("org.jeecg.modules:zt_erp_pull_record:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtErpPullRecord ztErpPullRecord) {
		ztErpPullRecordService.updateById(ztErpPullRecord);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "ERP数据拉取记录表-通过id删除")
	@ApiOperation(value="ERP数据拉取记录表-通过id删除", notes="ERP数据拉取记录表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules:zt_erp_pull_record:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		ztErpPullRecordService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "ERP数据拉取记录表-批量删除")
	@ApiOperation(value="ERP数据拉取记录表-批量删除", notes="ERP数据拉取记录表-批量删除")
	//@RequiresPermissions("org.jeecg.modules:zt_erp_pull_record:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztErpPullRecordService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "ERP数据拉取记录表-通过id查询")
	@ApiOperation(value="ERP数据拉取记录表-通过id查询", notes="ERP数据拉取记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtErpPullRecord> queryById(@RequestParam(name="id",required=true) String id) {
		ZtErpPullRecord ztErpPullRecord = ztErpPullRecordService.getById(id);
		if(ztErpPullRecord==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztErpPullRecord);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztErpPullRecord
    */
    //@RequiresPermissions("org.jeecg.modules:zt_erp_pull_record:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtErpPullRecord ztErpPullRecord) {
        return super.exportXls(request, ztErpPullRecord, ZtErpPullRecord.class, "ERP数据拉取记录表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("zt_erp_pull_record:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ZtErpPullRecord.class);
    }

}
