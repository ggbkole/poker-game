<template>
  <a-modal
    :visible="visible"
    title="采购订单打印预览"
    :width="1200"
    :zIndex="1500"
    :footer="null"
    @cancel="handleCancel"
    :destroyOnClose="true"
    class="purchase-order-print-modal"
  >
    <!-- 打印按钮 -->
    <div class="no-print" style="text-align: right; margin-bottom: 16px">
      <a-button v-print="'#purchaseOrderContent'" type="primary" size="large">
        <a-icon type="printer" />
        打印
      </a-button>
      <a-button @click="handleCancel" style="margin-left: 8px"> 关闭 </a-button>
    </div>

    <!-- 打印内容 -->
    <div id="purchaseOrderContent" class="purchase-order-content">
      <!-- 公司头部信息 -->
      <div class="company-header">
        <div class="company-logo">
          <img src="@/assets/logo-small.png" alt="公司Logo" class="logo-img" />
        </div>
        <div class="company-info">
          <h1 class="company-name">深圳市强瑞精密技术股份有限公司</h1>
          <h2 class="document-title">一部外发加工采购单</h2>
        </div>
      </div>

      <!-- 订单基本信息 -->
      <div class="order-basic-info">
        <div class="info-row">
          <div class="info-item">
            <span class="label">采购单号:</span>
            <span class="value">{{ orderData.cgdh || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">请购单号:</span>
            <span class="value"></span>
          </div>
          <div class="info-item">
            <span class="label">委外工单号:</span>
            <span class="value"></span>
          </div>
          <!-- <div class="info-item" style="flex: none; display: flex; justify-content: flex-end">
            <span class="label">页次:</span>
            <span class="value" style="flex: none">1/1</span>
          </div> -->
        </div>
      </div>

      <!-- 供应商和收货信息 -->
      <div class="supplier-info">
        <div class="info-row">
          <div class="info-item wide">
            <span class="label">供应商全称:</span>
            <span class="value">{{ orderData.gysqc || '' }}</span>
          </div>
          <div class="info-item wide">
            <span class="label">收货机构:</span>
            <span class="value">深圳市龙华区五和大道308号侨安科技园C栋</span>
          </div>
        </div>
        <div class="info-row">
          <div class="info-item">
            <span class="label">联系人:</span>
            <span class="value">{{ orderData.lxr || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">采购员:</span>
            <span class="value">{{ orderData.cgy || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">税种:</span>
            <span class="value">{{ orderData.sz || '' }}</span>
          </div>
        </div>
        <div class="info-row">
          <div class="info-item">
            <span class="label">电话:</span>
            <span class="value">{{ orderData.dh || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">电话:</span>
            <span class="value">{{ '' || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">付款条件:</span>
            <span class="value">{{ orderData.fktj || '' }}</span>
          </div>
        </div>
        <div class="info-row" style="margin-bottom: 0px">
          <div class="info-item">
            <span class="label">传真:</span>
            <span class="value">{{ orderData.cz || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">传真:</span>
            <span class="value">{{ '' || '' }}</span>
          </div>
          <div class="info-item">
            <span class="label">订单日期:</span>
            <!-- <span class="value">{{ formatDate(orderData.ddDate) || '' }}</span> -->
            <span class="value">{{ orderData.ddDate || '' }}</span>
          </div>
        </div>
      </div>

      <!-- 商品明细表格 -->
      <div class="goods-table">
        <table class="order-table">
          <thead>
            <tr>
              <th>序号</th>
              <th>品号</th>
              <th>品名</th>
              <th>规格</th>
              <th>数量</th>
              <th>单位</th>
              <th>计价数量</th>
              <th>计价单位</th>
              <th>单价</th>
              <th>未税单价</th>
              <th>金额</th>
              <th>预到货日</th>
              <th>备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in orderData.erpOrderGoodsList" :key="index">
              <td>{{ index + 1 }}</td>
              <td>{{ item.ph || '' }}</td>
              <!-- <td>{{ item.ljbj.name || 'SAE2028-手机-小压力数据压合平台(联网)(原生编码)升级版' }}</td> -->
              <td>{{ item.pm || '' }}</td>
              <!-- <td>{{ getSpecification(item) || '328*170*12/340*180*12' }}</td> -->
              <td>
                <!-- {{ '328*170*12/340*180*12' }} -->
                <div>{{ item.gg }}</div>
              </td>
              <td>{{ item.num || '' }}</td>
              <td>{{ item.dw || '' }}</td>
              <td>{{ item.jjsl || '' }}</td>
              <td>{{ item.jjdw || '' }}</td>
              <td>{{ item.dj || '' }}</td>
              <td>{{ item.msdj ? item.msdj.toFixed(2) : '' || '' }}</td>
              <td>{{ item.money || '' }}</td>
              <td>{{ item.ydhr || '' }}</td>
              <td>{{ item.bz }}</td>
            </tr>
            <tr>
              <td colspan="13" style="">
                <div style="display: flex; gap: 20px; padding-right: 82px; justify-content: flex-end">
                  <span>合计</span>
                  <span style="margin-right: 40px; text-align: center"> {{ totalAmount }}</span>
                </div>
              </td>
            </tr>
          </tbody>
          <!-- <tfoot>
            <tr>
              <td colspan="13" style="">
                <div style="display: flex; gap: 20px; padding-right: 82px; justify-content: flex-end">
                  <span>合计</span>
                  <span style="margin-right: 40px; text-align: center"> {{ totalAmount }}</span>
                </div>
              </td>
            </tr>
          </tfoot> -->
        </table>
      </div>

      <!-- 注意事项 -->
      <div class="notice-section">
        <div class="notice-title">注意事项:请供应商在送货单据上填写品号和品名。</div>
        <div class="terms-section">
          <div class="terms-title">交易条款:</div>
          <div class="terms-content">
            <p>
              1.
              供应商接此订单在4小时内确认交期并加盖公章签字后回传我司，最迟不得超过1个工作日，若不回传，则视为默认，合同生效。
            </p>
            <p>
              2. 所有批量来货必须与我司确认合格的样品一致，所供产品必须符合国家相关标准，否则造成的一切损失由供应商承担.
            </p>
            <p>
              3.
              供应商送货时必须将我公司相对应的采购订单号注明清楚，供应商在送货时对于采购订单中注明通知交送货的必须按照我司
              采购的要求分批交货款，如超过5K的产品，供应商在送货时应多附2%的备品。
            </p>
            <p>4. 不良品处理：（）A:一年包换 （）B:特采扣款 （）C:扣款 （）D:退货</p>
            <p>
              5.
              供应商品延误交货期每逾一日我司扣款该货款的百分之一作为违约金。因批量质量问题，我司有权拒收，由此造成的我司损失，由供应商承担赔偿责任。
            </p>
            <p>
              6.
              乙方提供的产品所涉及的知识产权为甲方所有，乙方须一并向我方提供相应的权属证明。涉及第三方知识产权的，乙方须
              提供合法的授权使用证明。
            </p>
            <p>7. 对于知识产权权利，乙方许可我方在后续的产品制作、使用、销售服务过程中使用，使用范围和期限不限。</p>
            <p>
              8.
              若由于乙方所提供的产品存在知识权瑕疵引起纠纷导致的停机等，乙方应当承担一切经济和法律责任，包括但不限于赔偿
              甲方因参与此类侵权指控的诉讼费用、律师费用、所受损失及弥补纠正侵权产品而支付所有费用。
            </p>
          </div>
        </div>
      </div>

      <!-- 签字区域 -->
      <div class="signature-section">
        <div class="signature-left">
          <div class="signature-item">
            <span class="signature-label">供应商代表签字:</span>
          </div>
          <div class="sign">
            <div class="signature-item">
              <span class="signature-label">批准:</span>
              <!-- <div class="signature-line"></div> -->
            </div>
            <div class="signature-item">
              <span class="signature-label">审核:</span>
              <!-- <div class="signature-line"></div> -->
            </div>
          </div>
        </div>
        <!-- 公司印章位置 -->
        <!-- <div class="signature-right">
          <div class="company-seal">
            <div class="seal-placeholder">
              <span>公司印章</span>
            </div>
          </div>
        </div> -->
      </div>
    </div>
  </a-modal>
</template>

<script>
export default {
  name: 'PurchaseOrderPrint',
  props: {
    visible: {
      type: Boolean,
      default: false,
    },
    orderData: {
      type: Object,
      default: () => ({}),
    },
  },
  computed: {
    // totalAmount() {
    //   if (!this.orderData.items || !Array.isArray(this.orderData.items)) {
    //     return '0.00'
    //   }
    //   const total = this.orderData.items.reduce((sum, item) => {
    //     return sum + item.dj * item.num
    //   }, 0)
    //   return total.toFixed(2)
    // },
    totalAmount() {
      if (!this.orderData.erpOrderGoodsList || !Array.isArray(this.orderData.erpOrderGoodsList)) {
        return '0.00'
      }
      const total = this.orderData.erpOrderGoodsList.reduce((sum, item) => {
        return sum + item.money
      }, 0)
      // return total
      return total.toFixed(2)
      // .replace(/(\d)(?=(\d{3})+\.)/g, '$1,')
    },
  },
  methods: {
    handleCancel() {
      this.$emit('update:visible', false)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toISOString().split('T')[0]
    },
    // getSpecification(item) {
    //   if (!item.ljbj) return ''
    //   const specs = []
    //   if (item.ljbj.bmcl_dictText) specs.push(`表面处理:${item.ljbj.bmcl_dictText}`)
    //   if (item.ljbj.cl_dictText) specs.push(`材料:${item.ljbj.cl_dictText}`)
    //   if (item.ljbj.rcl_dictText) specs.push(`热处理:${item.ljbj.rcl_dictText}`)
    //   if (item.ljbj.jd_dictText) specs.push(`精度:${item.ljbj.jd_dictText}`)
    //   return specs.join(' / ')
    // },
  },
}
</script>

<style scoped lang="less">
// 打印时隐藏不需要的元素
@media print {
  @page {
    // margin: 20mm 20mm 30mm 20mm;
    @top-right {
      content: '页次:' counter(page) ' / ' counter(pages) ' ';
      font-size: 12px;
      font-family: 'Microsoft YaHei', Arial, sans-serif;
    }
  }

  .no-print {
    display: none !important;
  }

  .purchase-order-print-modal {
    .ant-modal-content {
      box-shadow: none !important;
    }
  }
  .order-table {
    font-size: 10px;

    th,
    td {
      padding: 4px 2px;
    }

    th:nth-child(4),
    td:nth-child(4) {
      font-size: 9px;
      line-height: 1.2;
    }
  }

  * {
    color: #000000 !important;
    -webkit-tap-highlight-color: #000000 !important;
  }
}

.purchase-order-print-modal {
  .ant-modal-body {
    padding: 16px;
  }
}

.purchase-order-content {
  background: white;
  padding: 0 20px;

  font-family: 'Microsoft YaHei', Arial, sans-serif;
  font-size: 12px;
  line-height: 1.4;
  color: #000;

  // 公司头部
  .company-header {
    display: flex;
    align-items: center;
    justify-content: center;
    // margin-bottom: 20px;
    margin-bottom: 10px;
    // border-bottom: 2px solid #000;
    padding-bottom: 10px;

    .company-logo {
      margin-right: 20px;

      .logo-img {
        width: 80px;
        height: 80px;
        object-fit: contain;
      }
    }

    .company-info {
      // flex: 1;
      text-align: center;

      .company-name {
        font-size: 18px;
        font-weight: bold;
        margin: 0 0 5px 0;
      }

      .document-title {
        font-size: 16px;
        font-weight: bold;
        margin: 0;
      }
    }
  }

  // 订单基本信息
  .order-basic-info,
  .supplier-info {
    // margin-bottom: 15px;
    border: 1px solid #000;
    border-bottom: 0;
    padding-bottom: 8px;

    .info-row {
      display: flex;
      margin-bottom: 8px;
      //border: 1px solid #000;

      .info-item {
        flex: 1;
        display: flex;
        padding: 4px 8px;
        // border-right: 1px solid #000;

        &:last-child {
          border-right: none;
        }

        &.wide {
          flex: 2;
        }

        .label {
          // font-weight: bold;
          margin-right: 5px;
          white-space: nowrap;
        }

        .value {
          flex: 1;
          // border-bottom: 1px solid #000;
          min-height: 16px;
        }
      }
    }
  }
  .order-basic-info {
    border: none;
    padding-bottom: 0;
    .info-row {
      display: flex;
      margin-bottom: 8px;
      //border: 1px solid #000;

      .info-item {
        flex: 1;
        display: flex;
        padding: 4px 8px;
        // border-right: 1px solid #000;

        &:last-child {
          border-right: none;
        }
        .label {
          // font-weight: bold;
          margin-right: 5px;
          white-space: nowrap;
        }

        .value {
          flex: 1;
          // border-bottom: 1px solid #000;
          min-height: 16px;
        }
      }
    }
  }

  // 商品表格
  .goods-table {
    margin-bottom: 20px;

    .order-table {
      width: 100%;
      border-collapse: collapse;
      border: 1px solid #000;
      thead {
        text-align: center;
      }
      th,
      td {
        border: 1px solid #000;
        padding: 4px 6px;
        text-align: center;
        font-size: 12px;
        vertical-align: middle;
      }

      th {
        background-color: #f5f5f5;
        // font-weight: bold;
      }

      tbody tr:nth-child(even) {
        background-color: #fafafa;
      }
    }
    .order-table {
      width: 100%;
      border-collapse: collapse;
      table-layout: fixed; /* 固定表格布局 */

      th,
      td {
        border: 1px solid #000;
        padding: 6px 4px;
        text-align: center;
        vertical-align: middle;
        word-wrap: break-word;
        font-size: 12px;
      }

      /* 设置各列的固定宽度 */
      th:nth-child(1),
      td:nth-child(1) {
        width: 6%;
      } /* 序号 */
      th:nth-child(2),
      td:nth-child(2) {
        width: 12%;
      } /* 品号 */
      th:nth-child(3),
      td:nth-child(3) {
        width: 15%;
      } /* 品名 */
      th:nth-child(4),
      td:nth-child(4) {
        width: 18%;
      } /* 规格 */
      th:nth-child(5),
      td:nth-child(5) {
        width: 8%;
      } /* 数量 */
      th:nth-child(6),
      td:nth-child(6) {
        width: 8%;
      } /* 单位 */
      th:nth-child(7),
      td:nth-child(7) {
        width: 8%;
      } /* 计划数量 */
      th:nth-child(8),
      td:nth-child(8) {
        width: 8%;
      } /* 计划单位 */
      th:nth-child(9),
      td:nth-child(9) {
        width: 8%;
      } /* 单价 */
      th:nth-child(10),
      td:nth-child(10) {
        width: 8%;
      } /* 未税单价 */
      th:nth-child(11),
      td:nth-child(11) {
        width: 8%;
      } /* 金额 */
      th:nth-child(12),
      td:nth-child(12) {
        width: 9%;
      } /* 预计到货日 */
      th:nth-child(13),
      td:nth-child(13) {
        width: 5%;
      } /* 备注 */

      /* 规格列特殊处理 */
      th:nth-child(4),
      td:nth-child(4) {
        font-size: 10px;
        line-height: 1.3;
        word-break: break-all;
        white-space: normal;
      }
    }
  }

  // 注意事项
  .notice-section {
    margin-bottom: 20px;
    font-size: 12px;

    .notice-title {
      // font-weight: bold;
      margin-bottom: 10px;
    }

    .terms-section {
      .terms-title {
        // font-weight: bold;
        margin-bottom: 5px;
      }

      .terms-content {
        p {
          margin: 3px 0;
          text-align: justify;
        }
      }
    }
  }

  // 签字区域
  .signature-section {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    margin-top: 30px;

    .signature-left {
      flex: 1;
      .sign {
        display: flex;
        justify-content: space-around;
      }
      .signature-item {
        display: flex;
        align-items: center;
        margin-bottom: 15px;

        .signature-label {
          // font-weight: bold;
          margin-right: 10px;
          white-space: nowrap;
        }

        .signature-line {
          width: 150px;
          height: 1px;
          border-bottom: 1px solid #000;
        }
      }
    }

    .signature-right {
      .company-seal {
        .seal-placeholder {
          width: 120px;
          height: 120px;
          border: 2px dashed #ccc;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          color: #999;
          background-color: #fafafa;
        }
      }
    }
  }
}
</style>
