import Vue from 'vue'
import { message } from 'ant-design-vue'

const cart = {
  namespaced: true,
  state: {
    // 购物车零件列表
    items: [],
    // 购物车是否展开
    expanded: false,
    // 购物车是否可见
    visible: true
  },

  getters: {
    // 购物车零件总数量
    totalCount: state => {
      return state.items.reduce((total, item) => total + item.quantity, 0)
    },

    // 购物车总价格
    totalPrice: state => {
      return state.items.reduce((total, item) => total + (item.price * item.quantity), 0)
    },

    // 购物车是否为空
    isEmpty: state => {
      return state.items.length === 0
    },

    // 根据ID获取零件
    getItemById: state => id => {
      return state.items.find(item => item.id === id)
    },
    // 获取所有的零件key
    getAllKeys: state => {
      return state.items.map(item => item.id)
    }
  },

  mutations: {
    // 添加零件到购物车
    ADD_ITEM(state, product) {
      const existingItem = state.items.find(item => item.id === product.id)
      console.log('message', message)
      if (existingItem) {
        // 如果零件已存在，增加数量
        // existingItem.quantity += product.quantity || 1
        message.warning('该零件已存在购物车中')
      } else {
        // 如果零件不存在，添加新零件
        state.items.push({
          id: product.id,
          name: product.name,
          title: product.title,
          idCode: product.idCode,
          szh: product.szh,
          price: product.zzJg || product.price || 0,
          quantity: product.num || 1,
          image: product.mc || product.threeDFileLst,
          specifications: {
            bmcl_dictText: product.bmcl_dictText, //表面处理
            cl_dictText: product.cl_dictText, //材料
            rcl_dictText: product.rcl_dictText, //热处理
            jd_dictText: product.jd_dictText, //精度
            bmccd_dictText: product.bmccd_dictText, //表面粗糙度
            bz: product.bz, //备注要求
            // material: product.cl_dictText,
            // surfaceTreatment: product.bmcl_dictText,
            // heatTreatment: product.rcl_dictText,
            // precision: product.jd_dictText,
            // roughness: product.bmccd_dictText
          },
          originalData: product
        })
        message.success(`"${product.name}" 已加入购物车`)
      }

      // 保存到本地存储
      // Vue.ls.set('shopping_cart', state.items)
    },

    // 从购物车移除零件
    REMOVE_ITEM(state, productId) {
      const index = state.items.findIndex(item => item.id === productId)
      if (index > -1) {
        state.items.splice(index, 1)
        // Vue.ls.set('shopping_cart', state.items)
      }
    },

    // 更新零件数量
    UPDATE_QUANTITY(state, { productId, quantity }) {
      const item = state.items.find(item => item.id === productId)
      if (item) {
        if (quantity <= 0) {
          // 如果数量为0或负数，移除零件
          const index = state.items.findIndex(item => item.id === productId)
          state.items.splice(index, 1)
        } else {
          item.quantity = quantity
        }
        // Vue.ls.set('shopping_cart', state.items)
      }
    },

    // 更新零件价格
    UPDATE_PRICE(state, { productId, price }) {
      const item = state.items.find(item => item.id === productId)
      if (item) {
        item.price = price
        // Vue.ls.set('shopping_cart', state.items)
      }
    },

    // 清空购物车
    CLEAR_CART(state) {
      state.items = []
      // Vue.ls.remove('shopping_cart')
    },

    // 设置购物车展开状态
    SET_EXPANDED(state, expanded) {
      state.expanded = expanded
    },

    // 设置购物车可见性
    SET_VISIBLE(state, visible) {
      state.visible = visible
    },

    // 从本地存储加载购物车数据
    LOAD_CART(state) {
      const savedCart = Vue.ls.get('shopping_cart')
      if (savedCart && Array.isArray(savedCart)) {
        state.items = savedCart
      }
    }
  },

  actions: {
    // 添加零件到购物车
    addItem({ commit }, product) {
      commit('ADD_ITEM', product)
    },

    // 从购物车移除零件
    removeItem({ commit }, productId) {
      commit('REMOVE_ITEM', productId)
    },

    // 更新零件数量
    updateQuantity({ commit }, payload) {
      commit('UPDATE_QUANTITY', payload)
    },

    // 更新零件价格
    updatePrice({ commit }, payload) {
      commit('UPDATE_PRICE', payload)
    },

    // 清空购物车
    clearCart({ commit }) {
      commit('CLEAR_CART')
    },

    // 切换购物车展开状态
    toggleExpanded({ commit, state }) {
      console.log('!state.expanded', !state.expanded)
      commit('SET_EXPANDED', !state.expanded)
    },

    // 设置购物车可见性
    setVisible({ commit }, visible) {
      commit('SET_VISIBLE', visible)
    },

    // 初始化购物车（从本地存储加载）
    initCart({ commit }) {
      // commit('LOAD_CART')
    }
  }
}

export default cart
