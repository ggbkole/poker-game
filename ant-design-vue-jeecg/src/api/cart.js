import { getAction, postAction, putAction, deleteAction } from '@/api/manage'

// /**
//  * 购物车相关API接口
//  */

// 提交订单
export const submitOrder = (params) => postAction('/order/ztOrder/add', params)
// 编辑订单
export const  editOrder = (params) => putAction('/order/ztOrder/edit', params) 
// 确认供应商
export const confirmGys = (params) => postAction('/order/ztOrder/confirmGys', params)
// // 获取订单列表
// export const getOrderList = (params) => getAction('/cart/order/list', params)

// // 获取订单详情
// export const getOrderDetail = (orderId) => getAction(`/cart/order/detail/${orderId}`)

// // 取消订单
// export const cancelOrder = (orderId) => putAction(`/cart/order/cancel/${orderId}`)

// // 删除订单
// export const deleteOrder = (orderId) => deleteAction(`/cart/order/delete/${orderId}`)

// // 批量删除订单
// export const batchDeleteOrders = (orderIds) => deleteAction('/cart/order/batch-delete', { ids: orderIds })

// // 更新订单状态
// export const updateOrderStatus = (orderId, status) => putAction(`/cart/order/status/${orderId}`, { status })

// // 获取订单统计信息
// export const getOrderStatistics = (params) => getAction('/cart/order/statistics', params)

// // 导出订单
// export const exportOrders = (params) => getAction('/cart/order/export', params)

// // 获取购物车同步数据（如果需要服务端同步）
// export const syncCartData = (params) => postAction('/cart/sync', params)

// // 保存购物车到服务端
// export const saveCartToServer = (cartData) => postAction('/cart/save', cartData)

// // 从服务端加载购物车
// export const loadCartFromServer = () => getAction('/cart/load')

// // 清空服务端购物车
// export const clearServerCart = () => deleteAction('/cart/clear')

export default {
  submitOrder,
//   getOrderList,
//   getOrderDetail,
//   cancelOrder,
//   deleteOrder,
//   batchDeleteOrders,
//   updateOrderStatus,
//   getOrderStatistics,
//   exportOrders,
//   syncCartData,
//   saveCartToServer,
//   loadCartFromServer,
//   clearServerCart
}
