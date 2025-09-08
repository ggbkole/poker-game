package org.jeecg.modules.order.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.enums.YnEnum;
import org.jeecg.modules.order.Enums.OrderShTypeEnums;
import org.jeecg.modules.order.Enums.OrderStateEnums;
import org.jeecg.modules.order.entity.ZtGoodsJf;
import org.jeecg.modules.order.entity.ZtOrder;
import org.jeecg.modules.order.entity.ZtOrderGoods;
import org.jeecg.modules.order.entity.ZtOrderShMsg;
import org.jeecg.modules.order.mapper.ErpOrderGoodsMapper;
import org.jeecg.modules.order.mapper.ErpOrderMapper;
import org.jeecg.modules.order.mapper.ZtOrderGoodsMapper;
import org.jeecg.modules.order.mapper.ZtOrderMapper;
import org.jeecg.modules.order.service.IZtGoodsJfService;
import org.jeecg.modules.order.service.IZtOrderGoodsService;
import org.jeecg.modules.order.service.IZtOrderService;
import org.jeecg.modules.order.service.IZtOrderShMsgService;
import org.jeecg.modules.order.vo.ErpOrderGoods;
import org.jeecg.modules.order.vo.OrderSh;
import org.jeecg.modules.order.vo.ZtOrderNum;
import org.jeecg.modules.order.vo.ZtOrderPage;
import org.jeecg.modules.supplier.entity.ZtSupplier;
import org.jeecg.modules.supplier.service.IZtSupplierService;
import org.jeecg.modules.util.DictTranslateUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * @Description: 订单表
 * @Author: jeecg-boot
 * @Date:   2025-08-19
 * @Version: V1.0
 */
@Service
public class ZtOrderServiceImpl extends ServiceImpl<ZtOrderMapper, ZtOrder> implements IZtOrderService {

	@Autowired
	private ZtOrderMapper ztOrderMapper;
	@Autowired
	private IZtOrderGoodsService ztOrderGoodsService;

	@Autowired
	private IZtGoodsJfService ztGoodsJfService;

	@Autowired
	private IZtSupplierService ztSupplierService;

	@Autowired
	private DictTranslateUtil dictTranslateUtil;
	/**
	 * 零件
	 */
	@Autowired
	private IZtLjbjService ztLjbjService;

	// 在 ZtOrderService 中添加锁对象
	private final Lock lock = new ReentrantLock();

	/**
	 * erp 系统数据源的库
	 */
	@Autowired
	private ErpOrderMapper erpOrderMapper;
	@Autowired
	private ErpOrderGoodsMapper erpOrderGoodsMapper;


	@Autowired
	private IZtOrderShMsgService ztOrderShMsgService;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveMain(ZtOrder ztOrder, List<ZtOrderGoods> ztOrderGoodsList) {
		ztOrderMapper.insert(ztOrder);
		if(ztOrderGoodsList!=null && ztOrderGoodsList.size()>0) {
			for(ZtOrderGoods entity:ztOrderGoodsList) {
				//外键设置
				entity.setOrderId(ztOrder.getId());
				ztOrderGoodsService.save(entity);
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateMain(ZtOrder ztOrder,List<ZtOrderGoods> ztOrderGoodsList) {
		int updateBool = ztOrderMapper.updateById(ztOrder);
		if(updateBool == 0) {
			throw new JeecgBootException("数据被修改，请刷新后重新提交");
		}

		//1.先删除子表数据
		ztOrderGoodsService.deleteByMainId(ztOrder.getId());
		
		//2.子表数据重新插入
		if(ztOrderGoodsList!=null && ztOrderGoodsList.size()>0) {
			for(ZtOrderGoods entity:ztOrderGoodsList) {
				//外键设置
				entity.setOrderId(ztOrder.getId());
				ztOrderGoodsService.save(entity);
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delMain(String id) {
		ztOrderGoodsService.deleteByMainId(id);
		ztOrderMapper.deleteById(id);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			ztOrderGoodsService.deleteByMainId(id.toString());
			ztOrderMapper.deleteById(id);
		}
	}


	/**
	 * 通过id 获取详细的信息
	 * @param id
	 * @return
	 */
	@Override
	public ZtOrderPage getInfoById(String id) {
		ZtOrderPage orderPage = new ZtOrderPage();
		ZtOrder byId = this.getById(id);
		if (byId == null) {
			return null;
		}
		BeanUtils.copyProperties(byId, orderPage);
		// 开始组装数据
		List<ZtOrderGoods> ztOrderGoods = Optional.ofNullable(ztOrderGoodsService.selectByMainId(id)).orElse(new ArrayList<>());
		orderPage.setZtOrderGoodsList(ztOrderGoods);
		if (ztOrderGoods.isEmpty()) {
			return orderPage;
		}
		List<String> ljIds = ztOrderGoods.stream().map(ZtOrderGoods::getGoodsId).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());

		List<String> goodsIds = ztOrderGoods.stream().map(ZtOrderGoods::getId).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
		QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().in(ZtLjbj::getId, ljIds);
		List<ZtLjbj> list =  Optional.ofNullable(ztLjbjService.list(queryWrapper)).orElse(new ArrayList<>());
		Map<String, ZtLjbj> ljMap = list.stream().collect(Collectors.toMap(ZtLjbj::getId, item -> item));

		Map<String, List<ZtGoodsJf>> mapList = ztGoodsJfService.getMapList(goodsIds);
		for (ZtOrderGoods ztOrderGood : ztOrderGoods) {
			String ljId = ztOrderGood.getGoodsId();
			ZtLjbj ztLjbj = ljMap.get(ljId);
			if (ztLjbj == null) {
				continue;
			}
			List<Object> tempList = new ArrayList<>();
			tempList.add(ztLjbj);
			List<?> tempFyList = dictTranslateUtil.parseDictList(tempList);
			ztOrderGood.setLjbj(tempFyList.get(0));
			// 设置 查询
			List<ZtGoodsJf> goodsJfList = mapList.get(ztOrderGood.getId());
			ztOrderGood.setZtGoodsJfList(goodsJfList);
		}
		return orderPage;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void acceptOrder(String id) {
		ZtOrder ztOrder = this.getById(id);
		if(ztOrder == null) {
			throw new JeecgBootException("未找到该订单");
		}
		if (!OrderStateEnums.YFB.getValue().equals(ztOrder.getState())) {
			throw new JeecgBootException("错误，已发布的订单才能被接单");
		}
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
		if (supplier==null){
			throw new JeecgBootException("该用户，未归属某个供应商，接单失败");
		}
		String gysIds = StrCommonUtil.stringSplitAdd(ztOrder.getGysId(), supplier.getId());
		ztOrder.setGysId(gysIds);
		boolean updateSuccess = this.updateById(ztOrder);
		// 5. 检查更新是否成功
		if (!updateSuccess) {
			throw new JeecgBootException("订单更新失败！");
		}
	}

	@Override
	public List<ZtOrder> supplierOrderList() {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
		if (supplier==null){
			return Collections.emptyList();
		}
		String id = supplier.getId();
		return this.listByGysId(id);
	}

	/**
	 * 获取最终确认的订单
	 * @return
	 */
	@Override
	public List<ZtOrder> supplierConfirmOrderList() {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
		if (supplier==null){
			return Collections.emptyList();
		}
		String id = supplier.getId();
		QueryWrapper<ZtOrder> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(ZtOrder::getZdGys, id);
		List<ZtOrder> list = this.list(queryWrapper);
		return Optional.ofNullable(list).orElse(new ArrayList<>());
	}

	/**
	 * 保存订单 并且校验
	 * @param ztOrder
	 * @param ztOrderGoodsList
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveOrder(ZtOrder ztOrder, List<ZtOrderGoods> ztOrderGoodsList) {
		if (ztOrderGoodsList==null || ztOrderGoodsList.isEmpty()) {
			throw new JeecgBootException("增加订单错误");
		}
		List<String> goodIds = ztOrderGoodsList.stream().map(ZtOrderGoods::getGoodsId).collect(Collectors.toList());
		List<String> distinctIds = goodIds.stream().distinct().collect(Collectors.toList());
		if (distinctIds.size() != goodIds.size()) {
			throw new JeecgBootException("错误存在同一个零件被同时添加");
		}
		// 加锁
		lock.lock();
		try {
			QueryWrapper<ZtLjbj>  queryWrapper = new QueryWrapper<>();
			queryWrapper.lambda().in(ZtLjbj::getId, distinctIds);
			List<ZtLjbj> ljbjHasOrderList = Optional.ofNullable(ztLjbjService.getLjbjHasOrderList(queryWrapper)).orElse(new ArrayList<>()) ;
			ljbjHasOrderList = ljbjHasOrderList.stream().filter(item -> YnEnum.YES.getValue().equals(item.getHasOrder())).collect(Collectors.toList());
			if (!ljbjHasOrderList.isEmpty()) {
				throw new JeecgBootException("错误,存在同一个零件被同时添加");
			}
			this.saveMain(ztOrder, ztOrderGoodsList);
		} finally {
			// 确保锁释放
			lock.unlock();
		}
	}

	@Override
	public void submitFb(List<String> ids) {
		for (String id : ids) {
			this.submitFb(id);
		}
	}

	/**
	 * 提交发布审核
	 * @param ids
	 */
	@Override
	public void submitFbSh(List<String> ids) {
		for (String id : ids) {
			this.submitFbSh(id);
		}
	}

	/**
	 * 提交发布
	 * @param id
	 */
	@Override
	public void submitFb(String id) {
		ZtOrder updateOrder = new ZtOrder();
		updateOrder.setState(OrderStateEnums.YFB.getValue());
		updateOrder.setId(id);
		updateOrder.setShNode("");
		this.updateById(updateOrder);
	}

	/**
	 * 提交发布审核
	 * @param id
	 */
	@Transactional(rollbackFor = Exception.class)
    public void submitFbSh(String id) {
		// 提交审核订单
		// 修改订单的审核节点是发布审核
		ZtOrder order = this.getById(id);
		order.setShNode(OrderShTypeEnums.FB.getValue());
		this.updateById(order);
		ztOrderShMsgService.addSh(OrderShTypeEnums.FB,id,null);
	}


	/**
	 * 确认最终供应商
	 * @param order
	 */
	@Override
	public void confirmGys(ZtOrder order) {
		String gysId = order.getZdGys();
		ZtSupplier supplier = ztSupplierService.getById(gysId);
		if (supplier==null){
			throw  new JeecgBootException("不存在该供应商，错误");
		}
		ZtOrder updateOrder = new ZtOrder();
		updateOrder.setId(order.getId());
		// 设置最终确认的供应商
		updateOrder.setZdGys(gysId);
		updateOrder.setState(OrderStateEnums.QRDD.getValue());
		updateOrder.setOrderNum(order.getOrderNum());
		updateOrder.setShNode(order.getShNode());
		boolean updateSuccess = this.updateById(updateOrder);
		if (!updateSuccess) {
			throw  new JeecgBootException("错误，订单修改错误！");
		}
	}


	/**
	 * 提交供应商的审核
	 * @param order
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void confirmGysSh(ZtOrder order) {
		String gysId = order.getZdGys();
		ZtSupplier supplier = ztSupplierService.getById(gysId);
		if (supplier==null){
			throw  new JeecgBootException("不存在该供应商，错误");
		}
		String orderId = order.getId();
		// 修改订单节点位置
		ZtOrder orderItem = this.getById(orderId);
		orderItem.setShNode(OrderShTypeEnums.QRGYS.getValue());
		String orderNum = order.getOrderNum();
		this.updateById(orderItem);
		String expand = StrCommonUtil.stringSplitAdd(gysId, orderNum);
		ztOrderShMsgService.addSh(OrderShTypeEnums.QRGYS,orderId,expand);
	}

	/**
	 * 组装审核信息
	 * @param records
	 */
	@Override
	public void setShMsg(List<ZtOrder> records) {
		List<String> orderIds = records.stream().map(ZtOrder::getId).collect(Collectors.toList());
		if (orderIds.isEmpty()){
			return;
		}
		QueryWrapper<ZtOrderShMsg> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().in(ZtOrderShMsg::getOrderId, orderIds);
		List<ZtOrderShMsg> shList = Optional.ofNullable(ztOrderShMsgService.list(queryWrapper)).orElse(new ArrayList<>()) ;
		Map<String, List<ZtOrderShMsg>> shMap = shList.stream().collect(Collectors.groupingBy(ZtOrderShMsg::getOrderId));
		for (ZtOrder record : records) {
			String id = record.getId();
			List<ZtOrderShMsg> ztOrderShMsgs = shMap.get(id);
			record.setShList(ztOrderShMsgs);
		}
	}


	/**
	 * 订单发布 和订单确认供应商的审核
	 * @param orderSh
	 */
	@Override
	public void orderSh(OrderSh orderSh) {
		// 查询订单是否 处于需审核状态 OrderShTypeEnums
		String shType = orderSh.getShType();
		ZtOrder orderItem = this.getById(orderSh.getOrderId());
		if (orderItem==null){
			throw new JeecgBootException("错误，未找到该订单");
		}
		// 目前的审核节点
		String shNode = orderItem.getShNode();
		OrderShTypeEnums byValue = OrderShTypeEnums.getByValue(shNode);
		if (byValue ==null){
			throw new JeecgBootException("错误，该数据未提交审核");
		}
		ZtOrderShMsg shMsg = ztOrderShMsgService.getNowDateMsgbyOrderId(orderSh.getOrderId());
		if (shMsg ==null){
			throw new JeecgBootException("错误，该数据未提交审核");
		}
		if (StringUtils.isNotBlank(shMsg.getState())){
			throw new JeecgBootException("错误，该数据已审核");
		}

		shMsg.setBz(orderSh.getBz());
		shMsg.setState(orderSh.getState());
		ztOrderShMsgService.updateById(shMsg);
		// 如果是不通过 直接就
		if (YnEnum.NO.getValue().equals(orderSh.getState())){
			return;
		}
		// 如果是发布审核
		if (OrderShTypeEnums.FB.equals(byValue)){
			this.submitFb(orderSh.getOrderId());
		}else if (OrderShTypeEnums.QRGYS.equals(byValue)){
			// 获取拓展字段
			String expand = shMsg.getExpand();
			// 第一个是供应商id 第二个 是订单编号
			List<String> split = StrCommonUtil.split(expand);
			String gys = split.get(0);
			String orderNum = split.get(1);

			ZtOrder orderGys  = new ZtOrder();
			orderGys.setId(orderSh.getOrderId());
			orderGys.setZdGys(gys);
			orderGys.setOrderNum(orderNum);
			orderGys.setShNode("");
			// 确认供应商
			this.confirmGys(orderGys);
		}
	}

	/**
	 * 根据供应商id 查询订单列表
	 * @param id
	 * @return
	 */
	private List<ZtOrder> listByGysId(String id) {
		QueryWrapper<ZtOrder> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().apply("FIND_IN_SET ('"+id+"',gys_id)").and(wrapper -> wrapper
				.isNull(ZtOrder::getZdGys) .or() .eq(ZtOrder::getZdGys, "")  // 替换为实际字段名
		);
		List<ZtOrder> list = this.list(queryWrapper);
		return Optional.ofNullable(list).orElse(new ArrayList<>());
	}


	/**
	 * 检查是否可以 交付部分零件
	 * @param goodId
	 */
	@Override
	public void checkJfByGoodId(String goodId) {
		// 检查该订单状态是否可以交付
		ZtOrderGoods item = ztOrderGoodsService.getById(goodId);
		if (item == null) {
			throw new JeecgBootException("错误，不存在该订单零件明细");
		}
		String orderId = item.getOrderId();
		ZtOrder order = this.getById(orderId);
		if (order == null) {
			throw new JeecgBootException("错误，不存在该订单");
		}
		String state = order.getState();
		// 如果不是确认订单的 就不能交付
		if (!OrderStateEnums.QRDD.getValue().equals(state)){
			throw new JeecgBootException("错误，该订单状态下，不能提交交付");
		}
	}

	/**
	 * 提交交付
	 * @param ztGoodsJf
	 */
	@Override
	public void submitJfInfo(ZtGoodsJf ztGoodsJf) {
		String goodId = ztGoodsJf.getGoodId();
		// 检查该订单状态是否可以交付
		ZtOrderGoods item = ztOrderGoodsService.getById(goodId);
		if (item == null) {
			throw new JeecgBootException("错误，不存在该订单零件明细");
		}
		String orderId = item.getOrderId();
		ZtOrder order = this.getById(orderId);
		if (order == null) {
			throw new JeecgBootException("错误，不存在该订单");
		}
		String state = order.getState();
		// 如果不是确认订单的 就不能交付
		if (!OrderStateEnums.QRDD.getValue().equals(state)){
			throw new JeecgBootException("错误，该订单状态下，不能提交交付");
		}
		// 检查数量是否
		QueryWrapper<ZtGoodsJf> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(ZtGoodsJf::getGoodId,goodId);
		List<ZtGoodsJf> list = ztGoodsJfService.list(queryWrapper);
		Integer historyNum =0;
		for (ZtGoodsJf goodsJf : list) {
			historyNum += goodsJf.getNum();
		}
		// 需要交付的数量
		Integer num = item.getNum();
		if (num <= historyNum) {
			throw new JeecgBootException("该订单交付数量已经达上限");
		}
		historyNum += ztGoodsJf.getNum();
		if (num < historyNum){
			throw new JeecgBootException("提交的交付数量超过上限数量");
		}
		// 等于或者小于均可以 提交交付
		boolean save = ztGoodsJfService.save(ztGoodsJf);
		if (!save) {
			throw new JeecgBootException("提交保存错误");
		}
		// 检查该orderId订单下所有的数据是否均完成 完成就交付完成
		List<ZtOrderGoods> ztOrderGoods = Optional.ofNullable(ztOrderGoodsService.selectByMainId(orderId)).orElse(new ArrayList<>()) ;
		for (ZtOrderGoods ztOrderGood : ztOrderGoods) {
			QueryWrapper<ZtGoodsJf> query = new QueryWrapper<>();
			query.lambda().eq(ZtGoodsJf::getGoodId,ztOrderGood.getId());
			List<ZtGoodsJf> tempList = ztGoodsJfService.list(query);

			Integer historyCount =0;
			for (ZtGoodsJf goodsJf : tempList) {
				historyCount += goodsJf.getNum();
			}
			if (historyCount < ztOrderGood.getNum()) {
				return;
			}
		}
		// 代表已经全部交付完成 修改订单状态
		ZtOrder updateOrder = new ZtOrder();
		updateOrder.setId(orderId);
		updateOrder.setState(OrderStateEnums.YJF.getValue());
		this.updateById(updateOrder);
	}

	@Override
	public List<ZtOrder> supplierExpireOrderList() {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		ZtSupplier supplier = ztSupplierService.getSupplierByUserId(sysUser.getId());
		if (supplier==null){
			return Collections.emptyList();
		}
		String id = supplier.getId();
		// 我的失效
		QueryWrapper<ZtOrder> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().isNotNull(ZtOrder::getZdGys).ne(ZtOrder::getZdGys,id).apply("FIND_IN_SET ('"+id+"',gys_id)");
		List<ZtOrder> list = this.list(queryWrapper);
		return Optional.ofNullable(list).orElse(new ArrayList<>());
	}

	/**
	 * erp系统的分页查询
	 * @param page
	 * @param queryWrapper
	 * @return
	 */
	@Override
	public IPage<ZtOrderNum> erpPage(Page<ZtOrderNum> page, QueryWrapper<ZtOrderNum> queryWrapper) {
		return erpOrderMapper.selectPage(page, queryWrapper);
	}

	@Override
	public ZtOrderNum getOrderNumByOrderId(String orderId) {
		QueryWrapper<ZtOrderNum> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(ZtOrderNum::getCgdh,orderId);
		ZtOrderNum ztOrderNum = erpOrderMapper.selectOne(queryWrapper);
		if (ztOrderNum==null){
			return null;
		}
		// 查询 子列表的信息
		QueryWrapper<ErpOrderGoods> queryGoodsWrapper = new QueryWrapper<>();
		queryGoodsWrapper.lambda().eq(ErpOrderGoods::getCgdh,orderId);
		List<ErpOrderGoods> erpOrderGoods = erpOrderGoodsMapper.selectList(queryGoodsWrapper);
		ztOrderNum.setErpOrderGoodsList(erpOrderGoods);
		return ztOrderNum;
	}

	/**
	 * 更新订单数据
	 * @param ztOrder
	 * @param ztOrderGoodsList
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateOrder(ZtOrder ztOrder, List<ZtOrderGoods> ztOrderGoodsList) {
		// 删除订单 后重新添加订单
		String id = ztOrder.getId();
		ztOrderGoodsService.deleteByMainId(id);
		ztOrderMapper.deleteById(id);
		this.saveOrder(ztOrder, ztOrderGoodsList);
	}


}
