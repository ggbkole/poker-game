<template>
  <div class="floating-cart" v-if="visible">
    <!-- 收起状态的购物车图标 -->
    <div 
      class="cart-icon" 
      v-if="!expanded"
      @click="toggleCart"
      :class="{ 'has-items': !isEmpty }"
    >
      <a-icon type="shopping-cart" class="icon" />
      <a-badge 
        :count="totalCount" 
        :show-zero="false"
        class="cart-badge"
        :number-style="{ backgroundColor: '#52c41a' }"
      />
    </div>

    <!-- 展开状态的购物车面板 -->
    <div 
      class="cart-panel" 
      v-if="expanded"
    >
      <div class="cart-header">
        <div class="cart-title">
          <a-icon type="shopping-cart" />
          <span>购物车</span>
          <a-badge 
            :count="totalCount" 
            :show-zero="false"
            :number-style="{ backgroundColor: '#52c41a' }"
          />
        </div>
        <a-button 
          type="text" 
          size="small" 
          @click="toggleCart"
          class="close-btn"
        >
          <a-icon type="close" />
        </a-button>
      </div>

      <div class="cart-content">
        <!-- 空购物车状态 -->
        <div v-if="isEmpty" class="empty-cart">
          <a-empty 
            description="购物车为空"
          >
            <template #image>
              <a-icon type="shopping-cart" style="font-size: 48px; color: #d9d9d9;" />
            </template>
          </a-empty>
        </div>

        <!-- 购物车商品列表 -->
        <div v-else class="cart-items">
          <div 
            v-for="item in items" 
            :key="item.id"
            class="cart-item"
          >
            <div class="item-image">
              <img 
                v-if="item.image" 
                :src="getImgView(item.image)" 
                :alt="item.name"
                @error="handleImageError"
              />
              <div v-else class="no-image">
                <a-icon type="picture" />
              </div>
            </div>

            <div class="item-info">
              <div class="item-name" :title="item.name">
                {{ item.name }}
              </div>
              <div class="item-specs">
                <span v-if="item.specifications.material">
                  材料: {{ item.specifications.material }}
                </span>
                <span v-if="item.specifications.surfaceTreatment">
                  表面处理: {{ item.specifications.surfaceTreatment }}
                </span>
              </div>
              <div class="item-price">
                ¥{{ item.price.toFixed(2) }}
                <!-- <a-input-number
                  :value="item.price"
                  :min="0"
                  :max="999999"
                  :precision="2"
                  size="small"
                  @change="(value) => updatePrice(item.id, value)"
                  @blur="(e) => handlePriceBlur(item.id, e.target.value)"
                  class="price-input-small"
                  :formatter="value => `¥${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')"
                  :parser="value => value.replace(/¥\s?|(,*)/g, '')"
                  placeholder="0.00"
                /> -->
              </div>
            </div>

            <div class="item-actions">
              <div class="quantity-control">
                <a-button 
                  size="small" 
                  @click="decreaseQuantity(item.id)"
                  :disabled="item.quantity <= 1"
                >
                  <a-icon type="minus" />
                </a-button>
                <span class="quantity">{{ item.quantity }}</span>
                <a-button 
                  size="small" 
                  @click="increaseQuantity(item.id)"
                >
                  <a-icon type="plus" />
                </a-button>
              </div>
              <a-button 
                type="text" 
                size="small" 
                @click="removeItem(item.id)"
                class="remove-btn"
              >
                <a-icon type="delete" />
              </a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 购物车底部 -->
      <div class="cart-footer" v-if="!isEmpty">
        <div class="total-info">
          <div class="total-price">
            总计: ¥{{ totalPrice.toFixed(2) }}
          </div>
          <div class="total-count">
            共 {{ totalCount }} 件商品
          </div>
        </div>
        
        <div class="cart-actions">
          <a-button 
            @click="clearCart" 
            size="small"
            class="clear-btn"
          >
            清空
          </a-button>
          <a-button 
            type="primary" 
            @click="showCartModal"
            size="small"
            class="checkout-btn"
          >
            查看详情
          </a-button>
        </div>
      </div>
    </div>

    <!-- 点击遮罩关闭购物车 -->
    <!-- <div 
      v-if="expanded" 
      class="cart-overlay"
      @click="toggleCart"
    ></div> -->
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from 'vuex'

export default {
  name: 'FloatingCart',
  computed: {
    ...mapState('cart', ['items', 'expanded', 'visible']),
    ...mapGetters('cart', ['totalCount', 'totalPrice', 'isEmpty'])
  },
  methods: {
    ...mapActions('cart', [
      'toggleExpanded', 
      'updateQuantity', 
      'removeItem', 
      'clearCart',
      'initCart'
    ]),
    
    toggleCart() {
      console.log('1111111111111')
      this.toggleExpanded()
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

    handlePriceBlur(productId, value) {
      // 失焦时处理空值或无效值
      if (!value || value.trim() === '' || isNaN(parseFloat(value))) {
        this.updatePrice(productId, 0)
      }
    },
    
    showCartModal() {
      this.$emit('show-cart-modal')
      this.toggleCart() // 关闭悬浮面板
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
  },
  
  mounted() {
    // 初始化购物车数据
    this.initCart()
  }
}
</script>

<style scoped lang="less">
.floating-cart {
  position: fixed;
  top: 50%;
  right: 20px;
  transform: translateY(-50%);
  z-index: 1000;
  
  .cart-icon {
    width: 56px;
    height: 56px;
    background: #1890ff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-shadow: 0 4px 12px rgba(24, 144, 255, 0.3);
    transition: all 0.3s ease;
    position: relative;
    
    &:hover {
      background: #40a9ff;
      transform: scale(1.1);
    }
    
    &.has-items {
      // animation: bounce 2s infinite;
    }
    
    .icon {
      font-size: 24px;
      color: white;
    }
    
    .cart-badge {
      position: absolute;
      top: -5px;
      right: -5px;
    }
  }
  
  .cart-panel {
    width: 380px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
    max-height: 600px;
    display: flex;
    flex-direction: column;
    margin-right: 20px;
    
    .cart-header {
      padding: 16px;
      border-bottom: 1px solid #f0f0f0;
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .cart-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 500;
        font-size: 16px;
      }
      
      .close-btn {
        padding: 4px;
      }
    }
    
    .cart-content {
      flex: 1;
      overflow-y: auto;
      max-height: 400px;
      
      .empty-cart {
        padding: 40px 20px;
        text-align: center;
      }
      
      .cart-items {
        padding: 8px;
        
        .cart-item {
          display: flex;
          padding: 12px;
          border-bottom: 1px solid #f5f5f5;
          gap: 12px;
          
          &:last-child {
            border-bottom: none;
          }
          
          .item-image {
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
          
          .item-info {
            flex: 1;
            min-width: 0;
            
            .item-name {
              font-weight: 500;
              margin-bottom: 4px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
            
            .item-specs {
              font-size: 12px;
              color: #666;
              margin-bottom: 4px;
              
              span {
                display: block;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
              }
            }
            
            .item-price {
              color: #1890ff;
              font-weight: 500;

              .price-input-small {
                width: 80px;

                .ant-input-number-input {
                  font-size: 12px;
                  padding: 2px 4px;
                }
              }
            }
          }
          
          .item-actions {
            display: flex;
            flex-direction: column;
            align-items: flex-end;
            gap: 8px;
            
            .quantity-control {
              display: flex;
              align-items: center;
              gap: 8px;
              
              .quantity {
                min-width: 20px;
                text-align: center;
                font-weight: 500;
              }
            }
            
            .remove-btn {
              color: #ff4d4f;
              padding: 4px;
            }
          }
        }
      }
    }
    
    .cart-footer {
      padding: 16px;
      border-top: 1px solid #f0f0f0;
      
      .total-info {
        margin-bottom: 12px;
        
        .total-price {
          font-size: 16px;
          font-weight: 600;
          color: #1890ff;
        }
        
        .total-count {
          font-size: 12px;
          color: #666;
        }
      }
      
      .cart-actions {
        display: flex;
        gap: 8px;
        
        .clear-btn {
          flex: 1;
        }
        
        .checkout-btn {
          flex: 2;
        }
      }
    }
  }
  
  .cart-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    //background: rgba(0, 0, 0, 0.3);
    z-index: -1;
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-10px);
  }
  60% {
    transform: translateY(-5px);
  }
}
</style>
