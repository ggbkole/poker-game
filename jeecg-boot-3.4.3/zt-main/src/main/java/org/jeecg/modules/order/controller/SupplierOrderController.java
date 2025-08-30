package org.jeecg.modules.order.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.ZtOutSideUser;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.aspect.annotation.ZtAutoDict;
import org.jeecg.modules.order.Enums.OrderStateEnums;
import org.jeecg.modules.order.entity.ZtGoodsJf;
import org.jeecg.modules.order.entity.ZtGysLjbj;
import org.jeecg.modules.order.entity.ZtOrder;
import org.jeecg.modules.order.service.IZtGysLjbjService;
import org.jeecg.modules.order.service.IZtOrderService;
import org.jeecg.modules.order.vo.ZtOrderNum;
import org.jeecg.modules.supplier.entity.ZtSupplier;
import org.jeecg.modules.supplier.service.IZtSupplierService;
import org.jeecg.modules.validation.AddAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Api(tags="订单表")
@RestController
@RequestMapping("/supplier/order")
@Slf4j
public class SupplierOrderController {

    @Autowired
    private IZtOrderService ztOrderService;

    @Autowired
    private IZtSupplierService ztSupplierService;

    /**
     * 供应商 零件报价
     */
    @Autowired
    private IZtGysLjbjService ztGysLjbjService;

    /**
     * 供应商-获取已发布的订单列表
     * @param ztOrder
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @ApiOperation(value="供应商-获取已发布的订单列表", notes="供应商-获取已发布的订单列表")
    @GetMapping(value = "/getYfbOrderList")
    @ZtOutSideUser
    @AutoDict
    public Result<IPage<ZtOrder>> getYfbOrderList(ZtOrder ztOrder,
                                                @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                                @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                                HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
        IPage<ZtOrder> pageListTemp = new Page<>(pageNo, pageSize);
        if (supplier==null){
            return Result.OK(pageListTemp);
        }
        QueryWrapper<ZtOrder> queryWrapper = QueryGenerator.initQueryWrapper(ztOrder, req.getParameterMap());
        // 查询已发布状态的数据 且排除掉我接过单的
        queryWrapper.lambda().eq(ZtOrder::getState,OrderStateEnums.YFB.getValue()).and(wrapper -> wrapper.apply("FIND_IN_SET ('"+supplier.getId()+"',gys_id) = 0").or().isNull(ZtOrder::getGysId).or().eq(ZtOrder::getGysId, "") );
        Page<ZtOrder> page = new Page<ZtOrder>(pageNo, pageSize);
        IPage<ZtOrder> pageList = ztOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }


    /**
     * 查询当前用户供应商接单的 订单
     *
     * @return
     */
    //@AutoLog(value = "订单表-通过id查询")
    @ApiOperation(value="供应商-查询当前用户供应商,有意向的订单", notes="供应商-查询当前用户供应商,有意向的订单")
    @GetMapping(value = "/supplierOrderList")
    @ZtOutSideUser
    @ZtAutoDict
    public Result<?> supplierOrderList() {
        List<ZtOrder> orderList =  ztOrderService.supplierOrderList();
        return Result.OK(orderList);
    }

    /**
     * 查询当前用户对应的供应商 是他做的订单
     *
     * @return
     */
    //@AutoLog(value = "订单表-通过id查询")
    @ApiOperation(value="供应商-查询当前用户供应商,确认的订单", notes="供应商-查询当前用户供应商,确认的订单")
    @GetMapping(value = "/supplierConfirmOrderList")
    @ZtOutSideUser
    @ZtAutoDict
    public Result<?> supplierConfirmOrderList() {
        List<ZtOrder> orderList =  ztOrderService.supplierConfirmOrderList();
        return Result.OK(orderList);
    }


    /**
     * 供应商-查询当前用户供应商,失效的订单
     *
     * @return
     */
    //@AutoLog(value = "订单表-通过id查询")
    @ApiOperation(value="供应商-查询当前用户供应商,失效的订单", notes="供应商-查询当前用户供应商,失效的订单")
    @GetMapping(value = "/supplierExpireOrderList")
    @ZtOutSideUser
    @ZtAutoDict
    public Result<?> supplierExpireOrderList() {
        List<ZtOrder> orderList =  ztOrderService.supplierExpireOrderList();
        return Result.OK(orderList);
    }




    /**
     * 用户通过订单id接单
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "订单表-通过id查询")
    @ApiOperation(value="供应商-用户通过订单id接单", notes="供应商-用户通过订单id接单")
    @GetMapping(value = "/acceptOrder")
    @ZtOutSideUser
    public Result<?> acceptOrder(@RequestParam(name="id",required=true) String id) {
        ztOrderService.acceptOrder(id);
        return Result.OK("接单成功！");
    }



    /**
     * 提交交付信息
     * @param ztGoodsJf
     * @return
     */
    @ApiOperation(value="订单物品交付详细信息-提交交付信息", notes="订单物品交付详细信息-提交交付信息")
    @PostMapping(value = "/submitJfInfo")
    @ZtOutSideUser
    public Result<?> submitJfInfo(@RequestBody @Validated({AddAction.class}) ZtGoodsJf ztGoodsJf) {
        // 检查是否可以交付
         ztOrderService.submitJfInfo(ztGoodsJf);
        return Result.OK();
    }


    /**
     *   添加
     *
     * @param ztGysLjbj
     * @return
     */
    @AutoLog(value = "供应商零件报价-添加")
    @ApiOperation(value="供应商零件报价-添加", notes="供应商零件报价-添加")
    //@RequiresPermissions("org.jeecg.modules:zt_gys_ljbj:add")
    @PostMapping(value = "/goodsBjAdd")
    @ZtOutSideUser
    public Result<String> goodsBjAdd(@RequestBody @Validated({AddAction.class}) ZtGysLjbj ztGysLjbj) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
        if (supplier==null){
            return Result.error("错误当前用户，不是供应商");
        }
        ztGysLjbj.setSupplierId(supplier.getId());
        ztGysLjbjService.save(ztGysLjbj);
        return Result.OK("添加成功！");
    }



    /**
     * 分页列表查询
     *
     * @param ztGysLjbj
     * @param req
     * @return
     */
    //@AutoLog(value = "供应商零件报价-分页列表查询")
    @ApiOperation(value="供应商零件报价-查询自己用户的报价信息", notes="供应商零件报价-查询自己用户的报价信息")
    @GetMapping(value = "/userlist")
    @ZtOutSideUser
    public Result<?> userlist(ZtGysLjbj ztGysLjbj,HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
        if (supplier==null){
            return Result.OK(new ArrayList<>());
        }
        QueryWrapper<ZtGysLjbj> queryWrapper = QueryGenerator.initQueryWrapper(ztGysLjbj, req.getParameterMap());
        queryWrapper.lambda().eq(ZtGysLjbj::getSupplierId, supplier.getId());
        List<ZtGysLjbj> list = ztGysLjbjService.list(queryWrapper);
        return Result.OK(list);
    }




    /**
     * 获取当前用户的供应商
     * @return
     */
    @ApiOperation(value="供应商-获取当前用户供应商", notes="供应商-获取当前用户供应商")
    @GetMapping(value = "/getUserSupplier")
    @ZtOutSideUser
    public Result<?> getUserSupplier() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
        return Result.OK(supplier);
    }




}
