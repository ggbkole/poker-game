package org.jeecg.modules.order.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.jeecg.common.aspect.annotation.ZtOutSideUser;
import org.jeecg.common.aspect.annotation.ZtPermissionData;
import org.jeecg.modules.enums.YnEnum;
import org.jeecg.modules.order.Enums.OrderStateEnums;
import org.jeecg.modules.order.vo.OrderSh;
import org.jeecg.modules.order.vo.ZtOrderNum;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.order.entity.ZtOrderGoods;
import org.jeecg.modules.order.entity.ZtOrder;
import org.jeecg.modules.order.vo.ZtOrderPage;
import org.jeecg.modules.order.service.IZtOrderService;
import org.jeecg.modules.order.service.IZtOrderGoodsService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 订单表
 * @Author: jeecg-boot
 * @Date:   2025-08-19
 * @Version: V1.0
 */
@Api(tags="订单表")
@RestController
@RequestMapping("/order/ztOrder")
@Slf4j
public class ZtOrderController {
	@Autowired
	private IZtOrderService ztOrderService;
	@Autowired
	private IZtOrderGoodsService ztOrderGoodsService;
	
	/**
	 * 分页列表查询
	 *
	 * @param ztOrder
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "订单表-分页列表查询")
	@ApiOperation(value="订单表-分页列表查询", notes="订单表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ZtOrder>> queryPageList(ZtOrder ztOrder,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ZtOrder> queryWrapper = QueryGenerator.initQueryWrapper(ztOrder, req.getParameterMap());
		Page<ZtOrder> page = new Page<ZtOrder>(pageNo, pageSize);
		IPage<ZtOrder> pageList = ztOrderService.page(page, queryWrapper);
		// 查询数据
		List<ZtOrder> records = Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>());
		// 组装审核信息
		ztOrderService.setShMsg(records);
		return Result.OK(pageList);
	}


	
	/**
	 *   添加
	 *
	 * @param ztOrderPage
	 * @return
	 */
	@AutoLog(value = "订单表-添加")
	@ApiOperation(value="订单表-添加", notes="订单表-添加")
    //@RequiresPermissions("org.jeecg.modules:zt_order:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ZtOrderPage ztOrderPage) {
		ZtOrder ztOrder = new ZtOrder();
		BeanUtils.copyProperties(ztOrderPage, ztOrder);
		// 未发布
		ztOrder.setState(OrderStateEnums.WFB.getValue());
		// 保存订单 并校验订单的零件是否重复
		ztOrderService.saveOrder(ztOrder, ztOrderPage.getZtOrderGoodsList());
		return Result.OK("添加成功！");
	}



	 /**
	  *  批量提交发布订单
	  *
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "订单表-批量提交发布订单")
	 @ApiOperation(value="订单表-批量提交发布订单", notes="订单表-批量提交发布订单")
	 //@RequiresPermissions("org.jeecg.modules:zt_order:deleteBatch")
	 @PostMapping(value = "/submitFb")
	 public Result<String> submitFb(@RequestParam(name="ids",required=true) String ids,
									@ZtPermissionData(id = "1",pageComponent="orderCenter/ReviewOrder/ReviewOrder") String isSh) {
		 if (YnEnum.YES.getValue().equals(isSh)) {
			 this.ztOrderService.submitFb(Arrays.asList(ids.split(",")));
			 return Result.OK("批量提交发布订单成功！");
		 }
		 this.ztOrderService.submitFbSh(Arrays.asList(ids.split(",")));
		 return Result.OK("批量提交发布订单审核成功！");
	 }

	 /**
	  *  批量提交发布订单
	  *
	  * @param ids
	  * @return
	  */
	 @AutoLog(value = "订单表-批量提交发布审核")
	 @ApiOperation(value="订单表-批量提交发布审核", notes="订单表-批量提交发布审核")
	 //@RequiresPermissions("org.jeecg.modules:zt_order:deleteBatch")
	 @PostMapping(value = "/submitFbSh")
	 public Result<String> submitFbSh(@RequestParam(name="ids",required=true) String ids) {
		 this.ztOrderService.submitFbSh(Arrays.asList(ids.split(",")));
		 return Result.OK("批量提交发布订单审核成功！");
	 }



	 /**
	  *
	  * @param order
	  * @return
	  */
	 @AutoLog(value = "订单表-确认供应商")
	 @ApiOperation(value="订单表-确认供应商", notes="订单表-确认供应商")
	 //@RequiresPermissions("org.jeecg.modules:zt_order:deleteBatch")
	 @PostMapping(value = "/confirmGys")
	 public Result<String> confirmGys(@RequestBody ZtOrder order,@ZtPermissionData(id = "1",pageComponent="orderCenter/ReviewOrder/ReviewOrder") String isSh) {
		 // 校验订单
		 ZtOrder item = ztOrderService.getById(order.getId());
		 if (item== null){
			 return Result.error("错误不存在该订单");
		 }
		 if (YnEnum.YES.getValue().equals(isSh)) {
			 this.ztOrderService.confirmGys(order);
			 return Result.OK("提交确认供应商成功！");
		 }

		 this.ztOrderService.confirmGysSh(order);
		 return Result.OK("提交确认供应商成功，待审核！");
	 }

	 /**
	  *
	  * @param order
	  * @return
	  */
	 @AutoLog(value = "订单表-确认供应商提交审核")
	 @ApiOperation(value="订单表-确认供应商提交审核", notes="订单表-确认供应商提交审核")
	 //@RequiresPermissions("org.jeecg.modules:zt_order:deleteBatch")
	 @PostMapping(value = "/confirmGysSh")
	 public Result<String> confirmGysSh(@RequestBody ZtOrder order) {
		 // 校验订单
		 ZtOrder item = ztOrderService.getById(order.getId());
		 if (item== null){
			 return Result.error("错误不存在该订单");
		 }
		 this.ztOrderService.confirmGysSh(order);
		 return Result.OK("提交成功！");
	 }


	 /**
	  * 订单审核
	  * @param orderSh
	  * @return
	  */
	 @AutoLog(value = "订单表-审核订单")
	 @ApiOperation(value="订单表-审核订单", notes="订单表-审核订单")
	 //@RequiresPermissions("org.jeecg.modules:zt_order:deleteBatch")
	 @PostMapping(value = "/orderSh")
	 public Result<String> orderSh(@RequestBody OrderSh orderSh,@ZtPermissionData(id = "1",pageComponent="orderCenter/ReviewOrder/ReviewOrder") String isSh) {
		 if (!YnEnum.YES.getValue().equals(isSh)) {
			 return Result.OK("无审核权限");
		 }
		 // 订单发布 和订单确认供应商的审核
		 ztOrderService.orderSh(orderSh);
		 return Result.OK("审核成功");
	 }





	
	/**
	 *  编辑
	 *
	 * @param ztOrderPage
	 * @return
	 */
	@AutoLog(value = "订单表-编辑")
	@ApiOperation(value="订单表-编辑", notes="订单表-编辑")
    //@RequiresPermissions("org.jeecg.modules:zt_order:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ZtOrderPage ztOrderPage) {
		ZtOrder ztOrder = new ZtOrder();
		BeanUtils.copyProperties(ztOrderPage, ztOrder);
		ZtOrder ztOrderEntity = ztOrderService.getById(ztOrder.getId());
		if(ztOrderEntity==null) {
			return Result.error("未找到对应数据");
		}
		ztOrder.setCreateTime(ztOrderEntity.getCreateTime());
		if (StringUtils.isEmpty(ztOrderEntity.getState())) {
			ztOrder.setState(ztOrderEntity.getState());
		}
		ztOrder.setUpdateTime(new Date());
		ztOrderService.updateOrder(ztOrder, ztOrderPage.getZtOrderGoodsList());
		//ztOrderService.updateMain(ztOrder, ztOrderPage.getZtOrderGoodsList());
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单表-通过id删除")
	@ApiOperation(value="订单表-通过id删除", notes="订单表-通过id删除")
    //@RequiresPermissions("org.jeecg.modules:zt_order:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		// 检查是否可以删除状态
		ZtOrder byId = ztOrderService.getById(id);
		if (byId==null) {
			return Result.error("错误该订单不存在！");
		}
		if (!OrderStateEnums.WFB.getValue().equals(byId.getState())) {
			return Result.error("已发布的订单无法直接删除！");
		}
		ztOrderService.delMain(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "订单表-批量删除")
	@ApiOperation(value="订单表-批量删除", notes="订单表-批量删除")
    //@RequiresPermissions("org.jeecg.modules:zt_order:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.ztOrderService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "订单表-通过id查询")
	@ApiOperation(value="订单表-通过id查询", notes="订单表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ZtOrder> queryById(@RequestParam(name="id",required=true) String id) {
		ZtOrder ztOrder = ztOrderService.getById(id);
		if(ztOrder==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(ztOrder);

	}


	 /**
	  * 通过id查询详细信息
	  *
	  * @param id
	  * @return
	  */
	 //@AutoLog(value = "订单表-通过id查询详细信息")
	 @ApiOperation(value="订单表-通过id查询详细信息", notes="订单表-通过id查询详细信息")
	 @GetMapping(value = "/getInfoById")
	 @ZtOutSideUser
	 public Result<?> getInfoById(@RequestParam(name="id",required=true) String id) {
		 ZtOrderPage ztOrder = ztOrderService.getInfoById(id);
		 if(ztOrder==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(ztOrder);
	 }


	 /**
	  * 获取erp 系统的订单号
	  * @return
	  */
	 @ApiOperation(value="订单表-获取erp系统的订单号", notes="订单表-获取erp系统的订单号")
	 @GetMapping(value = "/getErpOrderList")
	 public Result<?> getErpOrderList(ZtOrderNum orderNum,
									  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									  HttpServletRequest req) {

		 QueryWrapper<ZtOrderNum> queryWrapper = QueryGenerator.initQueryWrapper(orderNum, req.getParameterMap());
		 Page<ZtOrderNum> page = new Page<ZtOrderNum>(pageNo, pageSize);
		 IPage<ZtOrderNum> pageList = ztOrderService.erpPage(page, queryWrapper);
		 List<ZtOrderNum> records = Optional.ofNullable(pageList.getRecords()).orElse(new ArrayList<>()) ;
		 if (records.isEmpty()) {
			 return Result.OK(pageList);
		 }
		 List<String> cgOrderIds = records.stream().map(ZtOrderNum::getCgdh).collect(Collectors.toList());

		 // 本系统的订单列表
		 QueryWrapper<ZtOrder> orderQueryWrapper = new QueryWrapper<>();
		 orderQueryWrapper.lambda().eq(ZtOrder::getState,OrderStateEnums.QRDD.getValue()).in(ZtOrder::getOrderNum,cgOrderIds);
		 List<ZtOrder> orderList = Optional.ofNullable(ztOrderService.list(orderQueryWrapper)).orElse(new ArrayList<>());
		 Set<String> orderSet = orderList.stream().map(ZtOrder::getOrderNum).collect(Collectors.toSet());

		 // 如果本系统已绑定单号
		 for (ZtOrderNum record : records) {
			 boolean contains = orderSet.contains(record.getCgdh());
			 record.setFlag(contains);
		 }
		 return Result.OK(pageList);
	 }


	 /**
	  * 获取erp 系统的订单号
	  * @return
	  */
	 @ApiOperation(value="订单表-根据订单号获取erp系统采购单详细信息", notes="订单表-根据订单号获取erp系统采购单详细信息")
	 @GetMapping(value = "/getErpOrderInfo")
	 @ZtOutSideUser
	 public Result<?> getErpOrderInfo(@RequestParam(name="orderNum",required=true) String orderNum) {
		 ZtOrderNum orderNumItem = ztOrderService.getOrderNumByOrderId(orderNum);
		 return Result.OK(orderNumItem);
	 }


	 /**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "订单物品子表通过主表ID查询")
	@ApiOperation(value="订单物品子表主表ID查询", notes="订单物品子表-通主表ID查询")
	@GetMapping(value = "/queryZtOrderGoodsByMainId")
	public Result<List<ZtOrderGoods>> queryZtOrderGoodsListByMainId(@RequestParam(name="id",required=true) String id) {
		List<ZtOrderGoods> ztOrderGoodsList = ztOrderGoodsService.selectByMainId(id);
		return Result.OK(ztOrderGoodsList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param ztOrder
    */
    //@RequiresPermissions("org.jeecg.modules:zt_order:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZtOrder ztOrder) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<ZtOrder> queryWrapper = QueryGenerator.initQueryWrapper(ztOrder, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //配置选中数据查询条件
      String selections = request.getParameter("selections");
      if(oConvertUtils.isNotEmpty(selections)) {
         List<String> selectionList = Arrays.asList(selections.split(","));
         queryWrapper.in("id",selectionList);
      }
      //Step.2 获取导出数据
      List<ZtOrder> ztOrderList = ztOrderService.list(queryWrapper);

      // Step.3 组装pageList
      List<ZtOrderPage> pageList = new ArrayList<ZtOrderPage>();
      for (ZtOrder main : ztOrderList) {
          ZtOrderPage vo = new ZtOrderPage();
          BeanUtils.copyProperties(main, vo);
          List<ZtOrderGoods> ztOrderGoodsList = ztOrderGoodsService.selectByMainId(main.getId());
          vo.setZtOrderGoodsList(ztOrderGoodsList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "订单表列表");
      mv.addObject(NormalExcelConstants.CLASS, ZtOrderPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("订单表数据", "导出人:"+sysUser.getRealname(), "订单表"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
    }

    /**
    * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("org.jeecg.modules:zt_order:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
          // 获取上传文件对象
          MultipartFile file = entity.getValue();
          ImportParams params = new ImportParams();
          params.setTitleRows(2);
          params.setHeadRows(1);
          params.setNeedSave(true);
          try {
              List<ZtOrderPage> list = ExcelImportUtil.importExcel(file.getInputStream(), ZtOrderPage.class, params);
              for (ZtOrderPage page : list) {
                  ZtOrder po = new ZtOrder();
                  BeanUtils.copyProperties(page, po);
                  ztOrderService.saveMain(po, page.getZtOrderGoodsList());
              }
              return Result.OK("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("文件导入失败:"+e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.OK("文件导入失败！");
    }

}
