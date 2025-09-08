<template>
  <a-modal :title="title" :width="1000" :visible="visible" :footer="null" @cancel="handleCancel" :destroyOnClose="true">
    <div class="quote-view-container">
      <!-- 报价列表 -->
      <div class="quote-list">
        <a-table
          :columns="columns"
          :dataSource="filteredQuoteList"
          :pagination="false"
          :loading="loading"
          rowKey="id"
          size="middle"
          bordered
        >
          <!-- 供应商列 -->
          <template slot="supplier" slot-scope="text, record">
            <div class="supplier-info">
              <a-avatar :size="32" icon="user" />
              <div class="supplier-details">
                <div class="supplier-name">{{ record.supplierId_dictText || '未知供应商' }}</div>
                <!-- <div class="supplier-id">ID: {{ record.supplierId }}</div> -->
              </div>
            </div>
          </template>

          <!-- 报价金额列 -->
          <template slot="price" slot-scope="text, record">
            <div class="price-display">
              <span class="price-symbol">¥</span>
              <span class="price-amount">{{ record.bj || 0 }}</span>
            </div>
          </template>

          <!-- 报价内容列 -->
          <template slot="content" slot-scope="text, record">
            <div class="quote-content">
              <a-tooltip :title="record.bz" placement="topLeft">
                <div class="content-text">{{ record.bz || '暂无备注' }}</div>
              </a-tooltip>
            </div>
          </template>

          <!-- 报价时间列 -->
          <template slot="time" slot-scope="text, record">
            <div class="quote-time">
              <a-icon type="clock-circle" />
              <span>{{ formatTime(record.createTime) }}</span>
            </div>
          </template>

          <!-- 操作列 -->
          <template slot="action" slot-scope="text, record">
            <a-space>
              <a-button type="primary" size="small" @click="selectQuote(record)"> 选择此报价 </a-button>
              <a-button size="small" @click="viewDetails(record)"> 查看详情 </a-button>
            </a-space>
          </template>
        </a-table>
      </div>

      <!-- 空状态 -->
      <!-- <div v-if="quoteList.length === 0" class="empty-state">
        <a-empty description="暂无报价信息">
          <a-button type="primary" @click="handleCancel">关闭</a-button>
        </a-empty>
      </div> -->

      <!-- 筛选后无数据 -->
      <!-- <div v-else-if="filteredQuoteList.length === 0" class="empty-state">
        <a-empty description="没有符合条件的报价">
          <a-button @click="resetFilters">重置筛选条件</a-button>
        </a-empty>
      </div> -->
    </div>
  </a-modal>
</template>

<script>
import moment from 'moment'

export default {
  name: 'ViewQuoteModal',
  data() {
    return {
      title: '查看报价信息',
      visible: false,
      loading: false,
      quoteList: [],
      mainId: '',
      searchText: '',
      sortBy: 'price_asc',
      maxPrice: null,
      filteredQuoteList: [],
      columns: [
        {
          title: '供应商',
          dataIndex: 'createBy',
          key: 'createBy',
          align: 'center',
          scopedSlots: { customRender: 'createBy' },
        },
        {
          title: '报价金额（元）',
          dataIndex: 'bj',
          key: 'bj',
          width: 200,
          align: 'center',
          // scopedSlots: { customRender: 'price' },
          sorter: (a, b) => (a.bj || 0) - (b.bj || 0),
        },
        {
          title: '报价内容',
          dataIndex: 'content',
          key: 'content',
          width: 300,
          align: 'center',
          scopedSlots: { customRender: 'content' },
        },
        {
          title: '报价时间',
          dataIndex: 'time',
          key: 'time',
          width: 150,
          align: 'center',
          scopedSlots: { customRender: 'time' },
          // sorter: (a, b) => moment(a.createTime).unix() - moment(b.createTime).unix(),
        },
        // {
        //   title: '操作',
        //   dataIndex: 'action',
        //   key: 'action',
        //   width: 180,
        //   align: 'center',
        //   scopedSlots: { customRender: 'action' },
        // },
      ],
    }
  },
  computed: {},
  methods: {
    show(quoteList, mainId) {
      this.visible = true
      this.quoteList = quoteList || []
      this.filteredQuoteList = quoteList
      this.mainId = mainId
      console.log('查看报价数据:', this.quoteList)
    },

    handleCancel() {
      this.visible = false
      this.quoteList = []
      this.mainId = ''
    },

    formatTime(time) {
      if (!time) return '未知时间'
      return moment(time).format('YYYY-MM-DD HH:mm')
    },

    selectQuote(record) {
      this.$confirm({
        title: '确认选择',
        content: `确定选择供应商 "${record.supplierId_dictText}" 的报价 ¥${record.bj} 吗？`,
        onOk: () => {
          this.$message.success('已选择该报价')
          this.$emit('select', record)
          this.handleCancel()
        },
      })
    },

    viewDetails(record) {
      this.$info({
        title: '报价详情',
        width: 600,
        content: (
          <div>
            <p>
              <strong>供应商：</strong>
              {record.supplierId_dictText}
            </p>
            <p>
              <strong>报价金额：</strong>¥{record.bj}
            </p>
            <p>
              <strong>报价时间：</strong>
              {this.formatTime(record.createTime)}
            </p>
            <p>
              <strong>报价内容：</strong>
            </p>
            <div style="background: #f5f5f5; padding: 12px; border-radius: 4px; margin-top: 8px;">
              {record.bz || '暂无备注'}
            </div>
          </div>
        ),
      })
    },
  },
}
</script>

<style scoped lang="less">
.quote-view-container {
  .quote-summary {
    margin-bottom: 24px;
    padding: 16px;
    background: #f8f9fa;
    border-radius: 6px;
    border: 1px solid #e9ecef;

    .summary-card {
      display: flex;
      align-items: center;
      padding: 12px 16px;
      background: white;
      border-radius: 6px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
      transition: all 0.2s ease;
      border-left: 4px solid #1890ff;

      &:hover {
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
        transform: translateY(-1px);
      }

      .summary-icon {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: #e6f7ff;
        color: #1890ff;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 12px;
        font-size: 18px;
      }

      .summary-content {
        flex: 1;

        .summary-label {
          font-size: 12px;
          color: #8c8c8c;
          margin-bottom: 4px;
          font-weight: 500;
        }

        .summary-value {
          font-size: 18px;
          font-weight: 600;
          color: #262626;
          line-height: 1;
        }
      }
    }
  }

  .quote-list {
    .supplier-info {
      display: flex;
      align-items: center;
      gap: 12px;

      .supplier-details {
        .supplier-name {
          font-weight: 500;
          color: #262626;
          margin-bottom: 2px;
        }

        .supplier-id {
          font-size: 12px;
          color: #8c8c8c;
        }
      }
    }

    .price-display {
      display: flex;
      align-items: center;
      justify-content: center;
      background: #1890ff;
      color: white;
      padding: 6px 12px;
      border-radius: 4px;
      font-weight: 600;

      .price-symbol {
        font-size: 14px;
        margin-right: 2px;
      }

      .price-amount {
        font-size: 16px;
      }
    }

    .quote-content {
      .content-text {
        max-width: 300px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        color: #595959;
        line-height: 1.5;
      }
    }

    .quote-time {
      display: flex;
      align-items: center;
      gap: 6px;
      color: #595959;
      font-size: 13px;
    }
  }

  .empty-state {
    text-align: center;
    padding: 40px 0;
  }
}

/deep/ .ant-table-thead > tr > th {
  background: #fafafa;
  font-weight: 600;
}

/deep/ .ant-table-tbody > tr:hover > td {
  background: #f5f6fa;
}
</style>
