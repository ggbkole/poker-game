<template>
  <div>
    <a-modal
      :visible="visible"
      :title="modalTitle"
      :width="1000"
      :footer="null"
      @cancel="handleCancel"
      :destroyOnClose="true"
      class="cart-modal"
    >
      <div class="cart-modal-content">
        <!-- 空购物车状态 -->
        <div v-if="isEmpty" class="empty-cart">
          <a-empty description="购物车为空">
            <template #image>
              <a-icon type="shopping-cart" style="font-size: 64px; color: #d9d9d9" />
            </template>
            <a-button type="primary" @click="handleCancel"> 关闭 </a-button>
          </a-empty>
        </div>

        <!-- 购物车商品列表 -->
        <div v-else>
          <!-- 商品列表表格 -->
          <a-table
            :columns="columns"
            :dataSource="items"
            :pagination="false"
            :scroll="{ y: 400 }"
            rowKey="id"
            class="cart-table"
          >
            <!-- 商品信息列 -->
            <template slot="product" slot-scope="text, record">
              <div class="product-info">
                <!-- <div class="product-image">
                <img v-if="record.image" :src="getImgView(record.image)" :alt="record.name" @error="handleImageError" />
                <div v-else class="no-image">
                  <a-icon type="picture" />
                </div>
              </div> -->
                <div class="product-image-wrapper">
                  <div class="product-image">
                    <img
                      v-if="record.image"
                      @click.stop.prevent="preview(record)"
                      :src="getImgView(record.image)"
                      :alt="record.name"
                      @error="handleImageError"
                      class="product-img"
                    />
                    <div v-else class="no-image">
                      <a-icon type="picture" />
                    </div>
                  </div>
                </div>
                <div class="product-details">
                  <!-- <div class="product-name" :title="record.ljbj.name">
                  {{ record.ljbj.name }}
                </div> -->
                  <!-- <div class="product-name" :title="record.ljbj.title">
                  {{ record.ljbj.title }}
                </div> -->
                  <div class="product-name" :title="record.ljbj.title" style="margin-bottom: 0">
                    零件名称:{{ record.ljbj.title }}
                  </div>
                  <div class="product-name" :title="record.ljbj.idCode">试制号:{{ record.ljbj.idCode }}</div>
                  <!-- <div class="product-name" :title="record.ljbj.idCode">
                  {{ record.ljbj.idCode }}
                </div> -->
                  <div class="product-specs">
                    <div v-if="record.ljbj.bmcl_dictText" class="spec-item">
                      <span class="spec-label">表面处理:</span>
                      <span class="spec-value">{{ record.ljbj.bmcl_dictText }}</span>
                    </div>
                    <div v-if="record.ljbj.cl_dictText" class="spec-item">
                      <span class="spec-label">材料:</span>
                      <span class="spec-value">{{ record.ljbj.cl_dictText }}</span>
                    </div>

                    <div v-if="record.ljbj.rcl_dictText" class="spec-item">
                      <span class="spec-label">热处理:</span>
                      <span class="spec-value">{{ record.ljbj.rcl_dictText }}</span>
                    </div>
                    <div v-if="record.ljbj.jd_dictText" class="spec-item">
                      <span class="spec-label">精度:</span>
                      <span class="spec-value">{{ record.ljbj.jd_dictText }}</span>
                    </div>
                    <div v-if="record.ljbj.bmccd_dictText" class="spec-item">
                      <span class="spec-label">表面粗糙度:</span>
                      <span class="spec-value">{{ record.ljbj.bmccd_dictText }}</span>
                    </div>
                    <div v-if="record.ljbj.bz" class="spec-item">
                      <span class="spec-label">备注:</span>
                      <span class="spec-value">{{ record.ljbj.bz }}</span>
                    </div>
                    <div v-if="record.ljbj.zzJg" class="spec-item">
                      <span class="spec-label">单价（￥）:</span>
                      <span class="spec-value">{{ record.ljbj.zzJg }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </template>

            <!-- 单价列 -->
            <template slot="price" slot-scope="text, record">
              <!-- :disabled="Disabled" -->
              <a-input-number
                disabled
                :value="record.dj"
                :min="0"
                :max="999999"
                :precision="2"
                size="small"
                @change="(value) => updatePrice(record.id, value)"
                class="price-input"
                :formatter="(value) => `¥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')"
                :parser="(value) => value.replace(/¥\s?|(,*)/g, '')"
                placeholder="0.00"
              />
              <!-- @blur="(e) => handlePriceBlur(record.id, e.target.value)" -->
            </template>

            <!-- 数量列 -->
            <template slot="quantity" slot-scope="text, record">
              <div class="quantity-control">
                <a-button size="small" :disabled="Disabled || record.num <= 1" @click="decreaseQuantity(record.id)">
                  <a-icon type="minus" />
                </a-button>
                <a-input-number
                  :disabled="Disabled"
                  :value="record.num"
                  :min="1"
                  :max="999"
                  size="small"
                  @change="(value) => updateQuantityByInput(record.id, value)"
                  class="quantity-input"
                />
                <a-button :disabled="Disabled" size="small" @click="increaseQuantity(record.id)">
                  <a-icon type="plus" />
                </a-button>
              </div>
            </template>

            <!-- 小计列 -->
            <template slot="subtotal" slot-scope="text, record">
              <span class="subtotal-text">¥{{ (record.dj * record.num).toFixed(2) }}</span>
            </template>
            <!-- 操作列 -->
            <template slot="action" slot-scope="text, record">
              <a-popconfirm
                v-if="!Disabled"
                title="确定要删除这个商品吗？"
                @confirm="removeItem(record.id)"
                okText="确定"
                cancelText="取消"
              >
                <a-button type="link" size="small" class="remove-btn">
                  <a-icon type="delete" />
                  删除
                </a-button>
              </a-popconfirm>
            </template>
          </a-table>

          <!-- 购物车统计信息 -->
          <div class="cart-summary">
            <!-- 确认供应商 -->
            <template v-if="orderDisabled">
              <div class="summary-info" style="width: 63%">
                <div class="summary-item">
                  <span class="label">订单号:</span>
                  <!-- <a-select v-model="model.orderNum" showSearch :filterOption="filterOption" style="width: 120px">
                  <a-select-option :value="item.orderNum" v-for="item in erpOrderList" :key="item.orderNum">
                    {{ item.orderNum }}
                  </a-select-option>
                </a-select> -->
                  <a-input v-model="model.orderNum" size="small" placeholder="请输入订单号" class="summary-input" />
                  <a-button type="primary" size="small" @click="handleSelectOrder">
                    <a-icon type="unordered-list" />
                    选择订单
                  </a-button>
                  <!-- <a-button type="primary" size="small" @click="handlePrintPurchaseOrder"> -->
                  <a-button type="primary" size="small" @click="handlePrintPurchaseOrder2">
                    <a-icon type="printer" />
                    查看采购单
                  </a-button>
                </div>
              </div>
              <div class="summary-info" style="width: 32%">
                <div class="summary-item">
                  <span class="label">供应商:</span>
                  <a-select v-model="model.zdGys" showSearch :filterOption="filterOption" style="min-width: 200px">
                    <a-select-option v-for="item in gysList" :key="item.orderNum" :value="item.id" :label="item.name">
                      <div :class="{ select_text: item.has }" class="option-text">
                        {{ item.name }}
                      </div>
                    </a-select-option>
                  </a-select>
                  <!-- <a-date-picker
                  v-model="model.jfTime"
                  size="small"
                  placeholder="请选择交付时间"
                  class="summary-input"
                  :showTime="true"
                  format="YYYY-MM-DD"
                  valueFormat="YYYY-MM-DD"
                /> -->
                </div>
              </div>
            </template>
            <template v-else>
              <div class="summary-info">
                <div class="summary-item">
                  <span class="label">订单号:</span>
                  <a-input disabled v-model="model.orderNum" size="small" placeholder="" class="summary-input" />
                  <a-button type="primary" size="small" :disabled="!model.orderNum" @click="handlePrintPurchaseOrder2">
                    <a-icon type="printer" />
                    查看采购单
                  </a-button>
                </div>
              </div>
            </template>
            <div class="summary-info">
              <div class="summary-item">
                <span class="label">交付时间:</span>
                <a-date-picker
                  :disabled="Disabled"
                  v-model="model.jfTime"
                  size="small"
                  placeholder="请选择交付时间"
                  class="summary-input"
                  :showTime="true"
                  format="YYYY-MM-DD"
                  valueFormat="YYYY-MM-DD"
                />
              </div>
            </div>

            <div class="summary-info">
              <div class="summary-item">
                <span class="label">备注:</span>
                <a-textarea
                  :disabled="Disabled"
                  v-model="model.bz"
                  size="small"
                  placeholder="请输入备注信息"
                  class="summary-textarea"
                  :rows="2"
                  :maxLength="200"
                />
              </div>
            </div>
            <div class="summary-info">
              <div class="summary-item">
                <span class="label">商品总数:</span>
                <span class="value">{{ totalCount }} 件</span>
              </div>
              <div class="summary-item total">
                <span class="label">总计:</span>
                <span class="value">¥{{ totalPrice.toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <!-- 底部操作按钮 -->
          <div class="cart-footer">
            <div class="footer-left">
              <!-- <a-popconfirm title="确定要清空购物车吗？" @confirm="handleClearCart" okText="确定" cancelText="取消">
              <a-button>
                <a-icon type="delete" />
                清空购物车
              </a-button>
            </a-popconfirm> -->
            </div>
            <div class="footer-right">
              <a-button @click="handleCancel" style="margin-right: 8px"> 关闭 </a-button>
              <a-button v-if="!Disabled" type="primary" @click="handleSubmit" :loading="submitting" :disabled="isEmpty">
                <!-- <a-icon type="check" /> -->
                编辑订单
              </a-button>
              <template v-if="orderDisabled">
                <a-button type="primary" @click="handleSubmit" :loading="submitting" :disabled="!model.zdGys">
                  提交订单
                </a-button>
              </template>
            </div>
          </div>
        </div>
      </div>
    </a-modal>

    <!-- 采购订单打印组件 -->
    <purchase-order-print :visible.sync="printModalVisible" :orderData="printOrderData" />

    <!-- 选择弹框 -->
    <a-modal
      title="选择订单"
      width="90vw"
      :zIndex="1002"
      :visible="dialogVisible"
      :destroyOnClose="false"
      @cancel="handleOrderCancel"
      @ok="handleOrderOk"
    >
      <ErpOrderList v-if="dialogVisible" :Reuse="true" ref="erpOrderListRef" />
    </a-modal>
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex'
import { submitOrder, editOrder, confirmGys } from '@/api/cart'
import { deleteAction, getAction, downFile, getFileAccessHttpUrl } from '@/api/manage'
import PurchaseOrderPrint from './PurchaseOrderPrint.vue'
import ErpOrderList from '@/components/erpList/ErpOrderList.vue'

export default {
  name: 'CartModal',
  components: {
    PurchaseOrderPrint,
    ErpOrderList,
  },
  props: {
    Disabled: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      visible: false,
      dialogVisible: false,
      orderDisabled: false,
      submitting: false,
      orderNum: '', // 订单号
      jfTime: null, // 交付时间
      bz: '', // 备注
      // totalPrice: 0,
      // totalCount: 0,
      isEmpty: false,
      items: [],
      model: {},
      columns: [
        {
          title: '商品信息',
          dataIndex: 'product',
          key: 'product',
          width: 270,
          scopedSlots: { customRender: 'product' },
        },
        {
          title: '单价',
          dataIndex: 'price',
          key: 'price',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'price' },
        },
        {
          title: '数量',
          dataIndex: 'quantity',
          key: 'quantity',
          width: 150,
          align: 'center',
          scopedSlots: { customRender: 'quantity' },
        },
        {
          title: '小计',
          dataIndex: 'subtotal',
          key: 'subtotal',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'subtotal' },
        },
        {
          title: '备注',
          dataIndex: 'bz',
          key: 'bz',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'bz' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          key: 'action',
          width: 80,
          align: 'center',
          scopedSlots: { customRender: 'action' },
        },
      ],
      erpOrderList: [],
      gysList: [],
      // 打印相关数据
      printModalVisible: false,
      printOrderData: {},
    }
  },
  computed: {
    // ...mapState('cart', ['items']),
    // ...mapGetters('cart', ['totalCount', 'totalPrice', 'isEmpty']),
    // 购物车商品总数量
    totalCount() {
      return this.items.reduce((total, item) => total + item.num, 0)
    },

    // 购物车总价格
    totalPrice() {
      return this.items.reduce((total, item) => total + item.dj * item.num, 0)
    },
    modalTitle() {
      return `购物车 (${this.totalCount}件商品)`
    },
  },
  methods: {
    // ...mapActions('cart', ['updateQuantity', 'removeItem', 'clearCart']),
    init(id, order = false) {
      // 获取订单信息
      getAction('/order/ztOrder/getInfoById', { id }).then((res) => {
        if (res.success) {
          if (res.result) {
            this.model = res.result
            if (order) {
              //确认供应商清空订单号
              this.model.orderNum = ''
            }
            const list = res.result.ztOrderGoodsList
            // this.getGysList(this.model.gysId)
            this.getGysList(this.model.gysId)
            if (list && list.length > 0) {
              this.items = list.map((item) => {
                console.log('item', item)
                const image = item.ljbj.tuzFile
                  .split(',')
                  .filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
                item.ljbj.threeDFile = item.ljbj.files
                item.ljbj.mc = image
                this.filterData(item.ljbj)
                return {
                  ...item,
                  image,
                  threeDFile: item.ljbj.files,
                }
              })
              console.log('items', this.items)
            } else {
              this.items = []
            }
          }
        } else {
          this.items = []
        }
      })
      // // 获取Erp订单列表
      // getAction('/order/ztOrder/getErpOrderList').then((res) => {
      //   console.log('res', res)
      //   if (res.success) {
      //     this.erpOrderList = res.result
      //     console.log('erpOrderList', this.erpOrderList)
      //   } else {
      //     this.erpOrderList = []
      //     this.$message.error(res.message)
      //   }
      // })
      console.log('11111111')
      this.visible = true
    },
    // 数据处理
    filterData(item) {
      if (item.sbJson) {
        const tuzhi = this.showTooltip(null, item)
        if (tuzhi && tuzhi.idCode) {
          item.idCode = tuzhi.idCode
        } else {
          item.idCode = ''
        }
      }
    },
    showTooltip(event, record) {
      try {
        const obj = JSON.parse(record.sbJson)
        return obj.tuZhi
      } catch (error) {
        console.error('解析AI数据失败:', error)
      }
    },
    // 获取供应商列表
    getGysList(gysId) {
      const params = {
        pageNo: 1,
        pageSize: 9999,
      }
      getAction('/supplier/ztSupplier/list?column=createTime&order=desc', params).then((res) => {
        console.log('res-------------', res)
        if (res.success) {
          const list = res.result.records
          let gysIds
          if (gysId) {
            gysIds = gysId.split(',')
          }
          this.gysList = list
          console.log('gysList', this.gysList)
          if (list.length > 0) {
            this.gysList = list.map((item) => {
              let has
              if (gysIds) {
                has = gysIds.includes(item.id)
              } else {
                false
              }
              return {
                ...item,
                has,
              }
            })
          } else {
            this.gysList = []
          }
          // console.log('gysList', this.gysList)
        } else {
          this.gysList = []
          this.$message.error(res.message)
        }
      })
    },

    preview(record) {
      this.$emit('preview', record.ljbj, true, true)
      // preview(record.ljbj, true, true)
    },
    filterOption(input, option) {
      var label =
        (option.componentOptions && option.componentOptions.propsData && option.componentOptions.propsData.label) || ''
      return label.toLowerCase().includes(input.toLowerCase())
    },
    handleCancel() {
      this.visible = false
      this.model = {}
      this.$emit('update:visible', false)
    },
    increaseQuantity(productId) {
      const item = this.items.find((item) => item.id === productId)
      if (item) {
        item.num = ++item.num
        // this.updateQuantity({
        //   productId,
        //   quantity: item.quantity + 1,
        // })
      }
    },

    decreaseQuantity(productId) {
      const item = this.items.find((item) => item.id === productId)
      if (item && item.num > 1) {
        // const index = this.items.findIndex((item) => item.id === productId)
        // if (index > -1) {
        //   this.items[index].dj = validPrice
        // }
        item.num = --item.num

        // this.updateQuantity({
        //   productId,
        //   quantity: item.quantity - 1,
        // })
      }
    },

    updateQuantityByInput(productId, num) {
      if (num && num > 0) {
        const index = this.items.findIndex((item) => item.id === productId)

        if (index > -1) {
          this.items[index].num = num
        }
        // this.updateQuantity({
        //   productId,
        //   quantity: parseInt(quantity),
        // })
      }
    },

    updatePrice(productId, price) {
      // 处理无效输入，自动转换为0
      let validPrice = 0

      if (price !== null && price !== undefined) {
        const parsedPrice = parseFloat(price)
        if (isFinite(parsedPrice) && parsedPrice >= 0) {
          validPrice = parsedPrice
        }
      }
      const index = this.items.findIndex((item) => item.id === productId)

      if (index > -1) {
        this.items[index].dj = validPrice
      }
      // this.$store.dispatch('cart/updatePrice', {
      //   productId,
      //   price: validPrice,
      // })
    },
    removeItem(productId) {
      const index = this.items.findIndex((item) => item.id === productId)
      if (index > -1) {
        this.items.splice(index, 1)
        // Vue.ls.set('shopping_cart', state.items)
      }
    },
    async handleSubmit() {
      // if (this.isEmpty) {
      //   this.$message.warning('购物车为空，无法提交订单')
      //   return
      // }
      if (this.orderDisabled && !this.model.orderNum) {
        this.$message.warning('订单号不能为空')
        return
      }

      if (this.orderDisabled && !this.model.zdGys) {
        this.$message.warning('供应商不能为空')
        return
      }
      if (!this.model.jfTime) {
        this.$message.warning('交付时间不能为空')
        return
      }
      this.submitting = true
      // 构建订单数据
      console.log('items', this.items)
      const orderData = {
        id: this.model.id,
        ztOrderGoodsList: [...this.items],
        // totalCount: this.totalCount,
        // totalPrice: this.totalPrice,
        // orderTime: new Date().toISOString(),
        orderNum: this.model.orderNum, // 订单号
        jfTime: this.model.jfTime, // 交付时间
        bz: this.model.bz, // 订单备注
        version: this.model.version,
      }
      if (this.model.zdGys) {
        orderData.zdGys = this.model.zdGys
      } else {
        orderData.zdGys = ''
      }
      this.orderDisabled ? this.handleConfirmGys(orderData) : this.handleEditOrder(orderData)
      console.log('order', orderData)
    },
    handleEditOrder(orderData) {
      console.log('handleEditOrder', orderData)
      editOrder(orderData)
        .then((res) => {
          console.log('res', res)
          if (res.success) {
            this.$message.success(res.message)
            // 清空订单信息  -- 提交成功后才会去除填写的信息
            this.model.orderNum = ''
            this.model.jfTime = null
            this.model.bz = ''
            this.zdGys = ''
            this.model = {}
            // 关闭模态框
            this.handleCancel()
            // 触发订单提交事件
            this.$emit('order-submitted', orderData)
          } else {
            this.$message.error(res.message)
          }
        })
        .catch((err) => {
          console.log('err', err)
        })
        .finally(() => {
          this.submitting = false
        })
    },
    handleConfirmGys(orderData) {
      confirmGys(orderData)
        .then((res) => {
          console.log('res', res)
          if (res.success) {
            this.$message.success(res.message)
            // 清空订单信息  -- 提交成功后才会去除填写的信息
            this.model.orderNum = ''
            this.model.jfTime = null
            this.model.bz = ''
            this.model.zdGys = ''
            this.model = {}
            // 关闭模态框
            this.handleCancel()
            // 触发订单提交事件
            this.$emit('order-submitted', orderData)
          } else {
            this.$message.error(res.message)
          }
        })
        .catch((err) => {
          console.log('err', err)
        })
        .finally(() => {
          this.submitting = false
        })
    },
    getImgView(text) {
      if (text && text.indexOf(',') > 0) {
        text = text.substring(0, text.indexOf(','))
      }
      return getFileAccessHttpUrl(text)
    },

    handleImageError(event) {
      event.target.style.display = 'none'
      event.target.parentNode.innerHTML = '<div class="no-image"><i class="anticon anticon-picture"></i></div>'
    },
    // handleCancel(e) {
    //   console.log('dialogVisible cancel button')
    //   this.dialogVisible = false
    // },
    handleOrderOk() {
      const keys = this.$refs.erpOrderListRef.selectedRowKeys
      const Rows = this.$refs.erpOrderListRef.selectionRows
      if (keys.length) {
        this.model.orderNum = Rows[0].cgdh
        this.getErpOrderInfo(this.model.orderNum)
      } else {
        this.$message.warning('请选择一条订单')
        return
      }
      this.dialogVisible = false
    },
    getErpOrderInfo(orderNum, fn) {
      getAction('/order/ztOrder/getErpOrderInfo', { orderNum }).then((res) => {
        if (res.success) {
          this.printOrderData = res.result
          console.log('erpOrderInfo', this.printOrderData)
          fn && fn()
        } else {
          this.$message.error(res.message)
        }
      })
    },
    handleOrderCancel() {
      this.dialogVisible = false
    },
    // 选择订单
    handleSelectOrder() {
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.erpOrderListRef.selectedRowKeys = []
        this.$refs.erpOrderListRef.selectionRows = []
      })
    },
    // 处理采购订单打印
    handlePrintPurchaseOrder() {
      if (!this.model.orderNum) {
        this.$message.warning('请先输入订单号')
        return
      }
      // 显示打印预览
      this.printModalVisible = true
    },
    // 处理采购订单打印
    handlePrintPurchaseOrder2() {
      if (!this.model.orderNum) {
        this.$message.warning('请先输入订单号')
        return
      }
      this.getErpOrderInfo(this.model.orderNum, () => {
        // 显示打印预览
        this.printModalVisible = true
      })
    },

    // 获取供应商名称
    getSupplierName() {
      if (!this.model.zdGys || !this.gysList.length) {
        return ''
      }
      const supplier = this.gysList.find((item) => item.id === this.model.zdGys)
      return supplier ? supplier.name : ''
    },
  },
}
</script>

<style scoped lang="less">
/deep/ .ant-input-number-sm input {
  text-align: center;
}
.cart-modal {
  .cart-modal-content {
    .empty-cart {
      padding: 60px 20px;
      text-align: center;
    }

    .cart-table {
      margin-bottom: 20px;

      .product-info {
        display: flex;
        gap: 12px;

        .product-image {
          // width: 60px;
          height: 95px;
          border-radius: 4px;
          border: 1px solid #ccc;
          overflow: hidden;
          flex-shrink: 0;

          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }

          .no-image {
            width: 100%;
            height: 100%;
            background: #f5f5f5;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #d9d9d9;
            font-size: 24px;
          }
        }
        .product-details {
          flex: 1;
          min-width: 0;

          .product-name {
            font-weight: 500;
            margin-bottom: 8px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .product-specs {
            .spec-item {
              display: flex;
              margin-bottom: 2px;
              font-size: 12px;

              .spec-label {
                color: #666;
                margin-right: 4px;
                min-width: 60px;
              }

              .spec-value {
                color: #333;
                flex: 1;
              }
            }
          }
        }
      }

      .price-text {
        color: #1890ff;
        font-weight: 500;
      }

      .price-input {
        width: 100px;

        .ant-input-number-input {
          color: #1890ff;
          font-weight: 500;
        }
      }

      .quantity-control {
        display: flex;
        align-items: center;
        gap: 4px;

        .quantity-input {
          width: 60px;
          text-align: center;
        }
      }

      .subtotal-text {
        color: #1890ff;
        font-weight: 600;
      }

      .remove-btn {
        color: #ff4d4f;
      }
    }

    .cart-summary {
      padding: 16px;
      background: #fafafa;
      border-radius: 4px;
      margin-bottom: 20px;
      display: flex;
      flex-wrap: wrap;
      gap: 5%;
      .summary-info {
        width: 45%;
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;

        .summary-item {
          display: flex;
          align-items: center;
          gap: 8px;
          width: 100%;

          .label {
            color: #666;
            min-width: 80px;
            flex-shrink: 0;
          }

          .value {
            font-weight: 500;
          }

          .summary-input {
            flex: 1;
            max-width: 200px;
          }

          .summary-textarea {
            flex: 1;
            // max-width: 300px;
          }

          &.total {
            .label {
              font-size: 16px;
              color: #333;
            }

            .value {
              font-size: 18px;
              color: #1890ff;
              font-weight: 600;
            }
          }
        }
      }
      .summary-info:nth-child(3) {
        width: 100%;
      }
      .summary-info:nth-child(4) {
        width: 100%;
      }
    }

    .cart-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 16px;
      border-top: 1px solid #f0f0f0;

      .footer-left {
        // 左侧按钮样式
      }

      .footer-right {
        display: flex;
        align-items: center;
      }
    }
  }
}
.select_text {
  color: #00a3ff;
}
.option-text {
  overflow: hidden; /* 超出隐藏 */
  text-overflow: ellipsis; /* 省略号 */
  white-space: nowrap; /* 不换行 */
  max-width: 180px; /* 给个最大宽度 */
}
</style>
