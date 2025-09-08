<template>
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
          <a-button type="primary" @click="handleCancel"> 继续添加 </a-button>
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
              <div class="product-image">
                <img
                  v-if="record.image"
                  @click="preview(record)"
                  :src="getImgView(record.image)"
                  :alt="record.name"
                  @error="handleImageError"
                />
                <div v-else class="no-image">
                  <a-icon type="picture" />
                </div>
              </div>
              <div class="product-details">
                <div class="product-name" :title="record.title" style="margin-bottom: 0">
                  零件名称:{{ record.title }}
                </div>
                <div class="product-name" :title="record.idCode">试制号:{{ record.idCode }}</div>
                <div class="product-specs">
                  <div v-if="record.specifications.bmcl_dictText" class="spec-item">
                    <span class="spec-label">表面处理:</span>
                    <span class="spec-value" style="color: rgb(82, 196, 26)">{{
                      record.specifications.bmcl_dictText
                    }}</span>
                  </div>
                  <div v-if="record.specifications.cl_dictText" class="spec-item">
                    <span class="spec-label">材料:</span>
                    <span class="spec-value" style="color: rgb(82, 196, 26)">{{
                      record.specifications.cl_dictText
                    }}</span>
                  </div>
                  <div v-if="record.specifications.rcl_dictText" class="spec-item">
                    <span class="spec-label">热处理:</span>
                    <span class="spec-value">{{ record.specifications.rcl_dictText }}</span>
                  </div>
                  <div v-if="record.specifications.jd_dictText" class="spec-item">
                    <span class="spec-label">精度:</span>
                    <span class="spec-value">{{ record.specifications.jd_dictText }}</span>
                  </div>
                  <div v-if="record.specifications.bmccd_dictText" class="spec-item">
                    <span class="spec-label">表面粗糙度:</span>
                    <span class="spec-value">{{ record.specifications.bmccd_dictText }}</span>
                  </div>
                  <div v-if="record.specifications.bz" class="spec-item">
                    <span class="spec-label">备注:</span>
                    <span class="spec-value">{{ record.specifications.bz }}</span>
                  </div>
                  <div v-if="record.originalData.zzJg" class="spec-item">
                    <span class="spec-label">单价（￥）:</span>
                    <span class="spec-value">{{ record.originalData.zzJg }}</span>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <!-- 单价列 -->
          <template slot="price" slot-scope="text, record">
            <a-input-number
              disabled
              :value="record.price"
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
              <a-button size="small" @click="decreaseQuantity(record.id)" :disabled="record.quantity <= 1">
                <a-icon type="minus" />
              </a-button>
              <a-input-number
                :value="record.quantity"
                :min="1"
                :max="999"
                size="small"
                @change="(value) => updateQuantityByInput(record.id, value)"
                class="quantity-input"
              />
              <a-button size="small" @click="increaseQuantity(record.id)">
                <a-icon type="plus" />
              </a-button>
            </div>
          </template>

          <!-- 小计列 -->
          <template slot="subtotal" slot-scope="text, record">
            <span class="subtotal-text">¥{{ (record.price * record.quantity).toFixed(2) }}</span>
          </template>
          <!-- 备注 -->
          <template slot="bz" slot-scope="text, record">
            <a-input v-model="record.bz" size="small" class="quantity-input" />
          </template>
          <!-- 操作列 -->
          <template slot="action" slot-scope="text, record">
            <a-popconfirm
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
          <div class="summary-info">
            <div class="summary-item">
              <span class="label">订单号:</span>
              <a-input v-model="orderNum" disabled size="small" placeholder="" class="summary-input" />
            </div>
          </div>
          <div class="summary-info">
            <div class="summary-item">
              <span class="label">交付时间:</span>
              <a-date-picker
                v-model="jfTime"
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
                v-model="bz"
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
            <a-popconfirm title="确定要清空购物车吗？" @confirm="handleClearCart" okText="确定" cancelText="取消">
              <a-button>
                <a-icon type="delete" />
                清空购物车
              </a-button>
            </a-popconfirm>
          </div>
          <div class="footer-right">
            <a-button @click="handleCancel" style="margin-right: 8px"> 继续添加 </a-button>
            <a-button type="primary" @click="handleSubmit" :loading="submitting" :disabled="isEmpty">
              <a-icon type="check" />
              提交订单
            </a-button>
          </div>
        </div>
      </div>
    </div>
  </a-modal>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex'
import { submitOrder } from '@/api/cart'
import { deleteAction, getAction, downFile, getFileAccessHttpUrl } from '@/api/manage'

export default {
  name: 'CartModal',
  props: {
    visible: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      submitting: false,
      orderNum: '', // 订单号
      jfTime: null, // 交付时间
      bz: '', // 备注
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
    }
  },
  computed: {
    ...mapState('cart', ['items']),
    ...mapGetters('cart', ['totalCount', 'totalPrice', 'isEmpty']),

    modalTitle() {
      return `购物车 (${this.totalCount}件商品)`
    },
  },
  methods: {
    ...mapActions('cart', ['updateQuantity', 'removeItem', 'clearCart']),
    preview(item) {
      console.log('item', item)
      this.$bus.$emit('previewFile', item.originalData, true, true)
    },
    handleCancel() {
      this.$emit('update:visible', false)
    },

    handleClearCart() {
      // 清空购物车
      this.clearCart()
      // 清空订单信息
      this.orderNum = ''
      this.jfTime = null
      this.bz = ''
    },

    increaseQuantity(productId) {
      const item = this.items.find((item) => item.id === productId)
      if (item) {
        this.updateQuantity({
          productId,
          quantity: item.quantity + 1,
        })
      }
    },

    decreaseQuantity(productId) {
      const item = this.items.find((item) => item.id === productId)
      if (item && item.quantity > 1) {
        this.updateQuantity({
          productId,
          quantity: item.quantity - 1,
        })
      }
    },

    updateQuantityByInput(productId, quantity) {
      if (quantity && quantity > 0) {
        this.updateQuantity({
          productId,
          quantity: parseInt(quantity),
        })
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

      this.$store.dispatch('cart/updatePrice', {
        productId,
        price: validPrice,
      })
    },

    // handlePriceBlur(productId, value) {
    //   // 失焦时处理空值或无效值
    //   if (!value || value.trim() === '' || isNaN(parseFloat(value))) {
    //     this.updatePrice(productId, 0)
    //   }
    // },

    async handleSubmit() {
      if (this.isEmpty) {
        this.$message.warning('购物车为空，无法提交订单')
        return
      }
      // if (!this.orderNum) {
      //   this.$message.warning('订单号不能为空')
      //   return
      // }
      if (!this.jfTime) {
        this.$message.warning('交付时间不能为空')
        return
      }
      this.submitting = true

      // 构建订单数据
      const orderData = {
        ztOrderGoodsList: this.items.map((item) => ({
          goodsId: item.id,
          num: item.quantity,
          dj: item.price,
          bz: item.bz || '', // 商品备注
        })),
        orderNum: this.orderNum, // 订单号
        jfTime: this.jfTime, // 交付时间
        bz: this.bz, // 订单备注
      }

      submitOrder(orderData)
        .then((res) => {
          console.log('res', res)
          if (res.success) {
            this.$message.success(res.message)
            // 清空订单信息  -- 提交成功后才会去除填写的信息
            this.orderNum = ''
            this.jfTime = null
            this.bz = ''
            // 关闭模态框
            this.handleClearCart()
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
  },
}
</script>

<style scoped lang="less">
/deep/ .ant-input-number-sm input {
  text-align: center;
}
/deep/ .ant-table-fixed-header > .ant-table-content > .ant-table-scroll > .ant-table-body {
  background: #00000008 !important;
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
        align-items: center;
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
</style>
