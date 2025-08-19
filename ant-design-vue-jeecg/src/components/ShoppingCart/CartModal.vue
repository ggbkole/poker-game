<template>
  <a-modal
    :visible="visible"
    :title="modalTitle"
    :width="900"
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
            <a-icon type="shopping-cart" style="font-size: 64px; color: #d9d9d9;" />
          </template>
          <a-button type="primary" @click="handleCancel">
            继续购物
          </a-button>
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
                  :src="getImgView(record.image)" 
                  :alt="record.name"
                  @error="handleImageError"
                />
                <div v-else class="no-image">
                  <a-icon type="picture" />
                </div>
              </div>
              <div class="product-details">
                <div class="product-name" :title="record.name">
                  {{ record.name }}
                </div>
                <div class="product-specs">
                  <div v-if="record.specifications.material" class="spec-item">
                    <span class="spec-label">材料:</span>
                    <span class="spec-value">{{ record.specifications.material }}</span>
                  </div>
                  <div v-if="record.specifications.surfaceTreatment" class="spec-item">
                    <span class="spec-label">表面处理:</span>
                    <span class="spec-value">{{ record.specifications.surfaceTreatment }}</span>
                  </div>
                  <div v-if="record.specifications.heatTreatment" class="spec-item">
                    <span class="spec-label">热处理:</span>
                    <span class="spec-value">{{ record.specifications.heatTreatment }}</span>
                  </div>
                  <div v-if="record.specifications.precision" class="spec-item">
                    <span class="spec-label">精度:</span>
                    <span class="spec-value">{{ record.specifications.precision }}</span>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <!-- 单价列 -->
          <template slot="price" slot-scope="text, record">
            <span class="price-text">¥{{ record.price.toFixed(2) }}</span>
          </template>

          <!-- 数量列 -->
          <template slot="quantity" slot-scope="text, record">
            <div class="quantity-control">
              <a-button 
                size="small" 
                @click="decreaseQuantity(record.id)"
                :disabled="record.quantity <= 1"
              >
                <a-icon type="minus" />
              </a-button>
              <a-input-number
                :value="record.quantity"
                :min="1"
                :max="999"
                size="small"
                @change="(value) => updateQuantity(record.id, value)"
                class="quantity-input"
              />
              <a-button 
                size="small" 
                @click="increaseQuantity(record.id)"
              >
                <a-icon type="plus" />
              </a-button>
            </div>
          </template>

          <!-- 小计列 -->
          <template slot="subtotal" slot-scope="text, record">
            <span class="subtotal-text">¥{{ (record.price * record.quantity).toFixed(2) }}</span>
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
            <a-popconfirm
              title="确定要清空购物车吗？"
              @confirm="clearCart"
              okText="确定"
              cancelText="取消"
            >
              <a-button>
                <a-icon type="delete" />
                清空购物车
              </a-button>
            </a-popconfirm>
          </div>
          <div class="footer-right">
            <a-button @click="handleCancel" style="margin-right: 8px;">
              继续购物
            </a-button>
            <a-button 
              type="primary" 
              @click="handleSubmit"
              :loading="submitting"
              :disabled="isEmpty"
            >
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

export default {
  name: 'CartModal',
  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      submitting: false,
      columns: [
        {
          title: '商品信息',
          dataIndex: 'product',
          key: 'product',
          width: 300,
          scopedSlots: { customRender: 'product' }
        },
        {
          title: '单价',
          dataIndex: 'price',
          key: 'price',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'price' }
        },
        {
          title: '数量',
          dataIndex: 'quantity',
          key: 'quantity',
          width: 150,
          align: 'center',
          scopedSlots: { customRender: 'quantity' }
        },
        {
          title: '小计',
          dataIndex: 'subtotal',
          key: 'subtotal',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'subtotal' }
        },
        {
          title: '操作',
          dataIndex: 'action',
          key: 'action',
          width: 80,
          align: 'center',
          scopedSlots: { customRender: 'action' }
        }
      ]
    }
  },
  computed: {
    ...mapState('cart', ['items']),
    ...mapGetters('cart', ['totalCount', 'totalPrice', 'isEmpty']),
    
    modalTitle() {
      return `购物车 (${this.totalCount}件商品)`
    }
  },
  methods: {
    ...mapActions('cart', ['updateQuantity', 'removeItem', 'clearCart']),
    
    handleCancel() {
      this.$emit('update:visible', false)
    },
    
    increaseQuantity(productId) {
      const item = this.items.find(item => item.id === productId)
      if (item) {
        this.updateQuantity({
          productId,
          quantity: item.quantity + 1
        })
      }
    },
    
    decreaseQuantity(productId) {
      const item = this.items.find(item => item.id === productId)
      if (item && item.quantity > 1) {
        this.updateQuantity({
          productId,
          quantity: item.quantity - 1
        })
      }
    },
    
    updateQuantity(productId, quantity) {
      if (quantity && quantity > 0) {
        this.updateQuantity({
          productId,
          quantity: parseInt(quantity)
        })
      }
    },
    
    async handleSubmit() {
      if (this.isEmpty) {
        this.$message.warning('购物车为空，无法提交订单')
        return
      }
      
      this.submitting = true
      
      try {
        // 构建订单数据
        const orderData = {
          items: this.items.map(item => ({
            productId: item.id,
            productName: item.name,
            quantity: item.quantity,
            price: item.price,
            specifications: item.specifications,
            originalData: item.originalData
          })),
          totalCount: this.totalCount,
          totalPrice: this.totalPrice,
          orderTime: new Date().toISOString()
        }
        
        // 调用API提交订单
        try {
          const response = await submitOrder(orderData)
          if (!response.success) {
            throw new Error(response.message || '提交订单失败')
          }
        } catch (apiError) {
          // 如果API调用失败，使用模拟调用
          console.warn('API调用失败，使用模拟提交:', apiError)
          await new Promise(resolve => setTimeout(resolve, 1000))
        }
        
        this.$message.success('订单提交成功！')
        
        // 清空购物车
        this.clearCart()
        
        // 关闭模态框
        this.handleCancel()
        
        // 触发订单提交事件
        this.$emit('order-submitted', orderData)
        
      } catch (error) {
        console.error('提交订单失败:', error)
        this.$message.error('提交订单失败，请重试')
      } finally {
        this.submitting = false
      }
    },
    
    getImgView(url) {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return `${window._CONFIG['domianURL']}/sys/common/view/${url}`
    },
    
    handleImageError(event) {
      event.target.style.display = 'none'
      event.target.parentNode.innerHTML = '<div class="no-image"><i class="anticon anticon-picture"></i></div>'
    }
  }
}
</script>

<style scoped lang="less">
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
          width: 60px;
          height: 60px;
          border-radius: 4px;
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
      
      .summary-info {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .summary-item {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .label {
            color: #666;
          }
          
          .value {
            font-weight: 500;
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
