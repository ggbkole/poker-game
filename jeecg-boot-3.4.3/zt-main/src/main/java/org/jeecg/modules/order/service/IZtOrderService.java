package org.jeecg.modules.order.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.order.entity.ZtGoodsJf;
import org.jeecg.modules.order.entity.ZtOrderGoods;
import org.jeecg.modules.order.entity.ZtOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.order.vo.OrderSh;
import org.jeecg.modules.order.vo.ZtOrderNum;
import org.jeecg.modules.order.vo.ZtOrderPage;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 订单表
 * @Author: jeecg-boot
 * @Date:   2025-08-19
 * @Version: V1.0
 */
public interface IZtOrderService extends IService<ZtOrder> {

	/**
	 * 添加一对多
	 *
	 * @param ztOrder
	 * @param ztOrderGoodsList
	 */
	public void saveMain(ZtOrder ztOrder,List<ZtOrderGoods> ztOrderGoodsList) ;
	
	/**
	 * 修改一对多
	 *
   * @param ztOrder
   * @param ztOrderGoodsList
	 */
	public void updateMain(ZtOrder ztOrder,List<ZtOrderGoods> ztOrderGoodsList);
	
	/**
	 * 删除一对多
	 *
	 * @param id
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 *
	 * @param idList
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

	/**
	 * 通过id 获取详细的信息
	 * @param id
	 * @return
	 */
	ZtOrderPage getInfoById(String id);

	/**
	 * 根据id 接单
	 * @param id
	 */
	void acceptOrder(String id);

	/**
	 * 查询当前用户供应商接单的订单
	 * @return
	 */
	List<ZtOrder> supplierOrderList();

	List<ZtOrder> supplierConfirmOrderList();


	/**
	 * 保存订单 信息 并且校验 是否订单中的零件是否合法
	 * @param ztOrder
	 * @param ztOrderGoodsList
	 */
	void saveOrder(ZtOrder ztOrder, List<ZtOrderGoods> ztOrderGoodsList);

	/**
	 * 批量提交订单发布
	 * @param list
	 */
	void submitFb(List<String> list);

	/**
	 * 提交发布审核
	 * @param list
	 */
	void submitFbSh(List<String> list);

	void submitFb(String id);

	/**
	 * 给订单确认最后的供应商
	 * @param order
	 */
	void confirmGys(ZtOrder order);


	/**
	 * 检查是否 可以交付  交付订单状态必须是 已确定订单 并且零件存在
	 * @param goodId
	 */
	void checkJfByGoodId(String goodId);

	/**
	 * 提交交付
	 * @param ztGoodsJf
	 */
	void submitJfInfo(ZtGoodsJf ztGoodsJf);

	/**
	 * 供应商失效的订单
	 * @return
	 */
	List<ZtOrder> supplierExpireOrderList();

	/**
	 * erp 系统的 分页查询
	 * @param page
	 * @param queryWrapper
	 * @return
	 */
	IPage<ZtOrderNum> erpPage(Page<ZtOrderNum> page, QueryWrapper<ZtOrderNum> queryWrapper);

	/**
	 * 根据采购单号 获取详细信息
	 * @param orderId
	 * @return
	 */
	ZtOrderNum getOrderNumByOrderId(String orderId);

	/**
	 * 更新订单数据
	 * @param ztOrder
	 * @param ztOrderGoodsList
	 */
	void updateOrder(ZtOrder ztOrder, List<ZtOrderGoods> ztOrderGoodsList);

	/**
	 * 提交供应商的审核
	 * @param order
	 */
	void confirmGysSh(ZtOrder order);

	/**
	 * 组装审核信息
	 * @param records
	 */
	void setShMsg(List<ZtOrder> records);


	/**
	 * 订单发布 和订单确认供应商的审核
	 * @param orderSh
	 */
	void orderSh(OrderSh orderSh);
}
