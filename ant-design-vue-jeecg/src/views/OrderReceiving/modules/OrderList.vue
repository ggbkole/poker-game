<template>
  <!-- table区域-begin -->
  <div style="margin-right: 10px">
    <!-- <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div> -->
    <!-- <a-table
      ref="table"
      size="middle"
      :scroll="{ x: true }"
      bordered
      rowKey="id"
      :columns="columns"
      :dataSource="dataSource"
      :pagination="ipagination"
      :loading="loading"
      :rowSelection="{ selectedRowKeys: selectedRowKeys, type: 'radio' }"
      :customRow="customRow"
      class="j-table-force-nowrap"
      @change="handleTableChange"
    >
    </a-table> -->

    <template v-if="dataSource.length > 0">
      <a-menu
        mode="vertical"
        :selectedKeys="selectedKeys"
        @click="handleClick"
        style="border: none"
        class="custom-menu"
      >
        <a-menu-item v-for="item in dataSource" :key="item.id" class="order-menu-item">
          <div class="order-item-content">
            <div class="order-header">
              <div class="order-number">
                <a-icon type="file-text" class="order-icon" />
                <!-- <span class="order-text ellipsis">{{ item.dh || '暂无订单号' }}</span> -->
                <JEllipsis class="order-text ellipsis" :value="item.dh" :length="99" />
              </div>
              <!-- <div class="order-status">
                <a-tag :color="getStatusColor(item)" size="small">
                  {{ getStatusText(item) }}
                </a-tag>
              </div> -->
            </div>
            <div class="customer-info">
              <a-icon type="user" class="customer-icon" />
              <span class="customer-text">{{ item.kh_dictText || '暂无客户信息' }}</span>
            </div>
            <!-- <div class="order-meta" v-if="item.createTime || item.updateTime">
              <div class="meta-item">
                <a-icon type="clock-circle" class="meta-icon" />
                <span class="meta-text">
                  {{ formatTime(item.createTime || item.updateTime) }}
                </span>
              </div>
            </div> -->
          </div>
        </a-menu-item>
      </a-menu>
    </template>
    <template v-else>
      <a-empty />
    </template>
  </div>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction } from '@/api/manage'
export default {
  name: 'OrderList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {},
  data() {
    return {
      description: '接单大厅主表管理页面',
      disableMixinCreated: true,
      selectedKeys: [],
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
        {
          title: '单号',
          align: 'center',
          dataIndex: 'dh',
        },
        {
          title: '客户信息',
          align: 'center',
          dataIndex: 'kh_dictText',
        },
      ],
      url: {
        list: '/ZtKhBj/ztKhBj/list',
        delete: '/ZtKhBj/ztKhBj/delete',
        deleteBatch: '/ZtKhBj/ztKhBj/deleteBatch',
        exportXlsUrl: '/ZtKhBj/ztKhBj/exportXls',
        importExcelUrl: 'ZtKhBj/ztKhBj/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  activated() {
    this.queryParam.state = '1'
    this.loadData()
  },
  created() {
    // this.queryParam.state = '1'
    // this.loadData()
  },
  watch: {
    // dataSource: {
    //   handler(val) {
    //     console.log('121212', val)
    //     if (val.length > 0 && this.selectedRowKeys.length === 0) {
    //       this.selectedRowKeys = [val[0].id]
    //       this.selectionRows = [val[0].id]
    //       this.$emit('change', val[0].id)
    //     }
    //   },
    //   deep: true,
    // },
  },

  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    username() {
      return this.$store.state.user.info.username
    },
  },
  methods: {
    handleClick(record, field = 'key') {
      if (record) {
        console.log('record', record)
        this.selectedKeys = [record[field]]
        console.log('selectedKeys', this.selectedKeys)
        this.$emit('change', record[field])
      } else {
        this.selectedKeys = []
        this.$emit('change', false)
      }
    },
    handleDetail(item) {
      //   window.localStorage.setItem('itemInfo', JSON.stringify(item))
      //   this.$router.push({ name: 'QuotationDetails', params: { id: item.id } })
    },
    // 获取状态文本
    getStatusText(item) {
      if (item.state_dictText) {
        return item.state_dictText
      }
      // 根据state字段值返回对应文本
      switch (item.state) {
        case '0':
          return '待处理'
        case '1':
          return '进行中'
        case '2':
          return '已完成'
        case '3':
          return '已取消'
        default:
          return '待处理'
      }
    },
    // 获取状态颜色
    getStatusColor(item) {
      if (item.state_dictText) {
        // 根据状态文本返回颜色
        const statusText = item.state_dictText
        if (statusText.includes('完成')) return 'green'
        if (statusText.includes('进行') || statusText.includes('处理中')) return 'orange'
        if (statusText.includes('取消') || statusText.includes('失败')) return 'red'
        return 'blue'
      }
      // 根据state字段值返回对应颜色
      switch (item.state) {
        case '0':
          return 'blue'
        case '1':
          return 'orange'
        case '2':
          return 'green'
        case '3':
          return 'red'
        default:
          return 'blue'
      }
    },
    // 格式化时间
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))

      if (days === 0) {
        const hours = Math.floor(diff / (1000 * 60 * 60))
        if (hours === 0) {
          const minutes = Math.floor(diff / (1000 * 60))
          return minutes <= 0 ? '刚刚' : `${minutes}分钟前`
        }
        return `${hours}小时前`
      } else if (days === 1) {
        return '昨天'
      } else if (days < 7) {
        return `${days}天前`
      } else {
        return time.length > 10 ? time.substr(0, 10) : time
      }
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'dh', text: '单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'kh', text: '客户信息', dictCode: '' })
      this.superFieldList = fieldList
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      var params = this.getQueryParams() //查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
          // this.dataSource = []
          if (this.dataSource && this.dataSource.length > 0) {
            this.handleClick(this.dataSource[0], 'id')
          } else {
            this.handleClick('', 'id')
          }
          if (res.result.total) {
            this.ipagination.total = res.result.total
          } else {
            this.ipagination.total = 0
          }
          //update-end---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';

/* 优化菜单整体 */
.custom-menu {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background: #fff;
  border: 1px solid #f0f0f0;
  overflow: hidden;
}

/* 订单菜单项 */
.custom-menu .order-menu-item {
  padding: 0 !important;
  margin: 0 !important;
  border-radius: 0;
  height: auto !important;
  line-height: normal !important;
  border-bottom: 1px solid #f5f5f5;
  transition: all 0.3s ease;
}

.custom-menu .order-menu-item:last-child {
  border-bottom: none;
}

/* 订单项内容容器 */
.order-item-content {
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 订单头部信息 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 订单号样式 */
.order-number {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.order-icon {
  color: #1890ff;
  font-size: 16px;
}

.order-text {
  font-weight: 600;
  font-size: 15px;
  color: #262626;
}

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 69%;
}

/* 订单状态 */
.order-status {
  flex-shrink: 0;
}

/* 客户信息样式 */
.customer-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-left: 24px;
}

.customer-icon {
  color: #52c41a;
  font-size: 14px;
}

.customer-text {
  color: #595959;
  font-size: 14px;
}

/* 订单元数据样式 */
.order-meta {
  padding-left: 24px;
  border-top: 1px solid #f5f5f5;
  padding-top: 8px;
  margin-top: 4px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-icon {
  color: #8c8c8c;
  font-size: 12px;
}

.meta-text {
  color: #8c8c8c;
  font-size: 12px;
}

/* 悬停效果 */
.custom-menu .order-menu-item:hover {
  background: linear-gradient(135deg, #e6f7ff 0%, #e6f7ff 100%) !important;
  transform: translateX(2px);
  box-shadow: inset 4px 0 0 #1890ff;
}

.custom-menu .order-menu-item:hover .order-text {
  color: #1890ff;
}

.custom-menu .order-menu-item:hover .customer-text {
  color: #262626;
}

/* 选中效果 */
.custom-menu .ant-menu-item-selected {
  background: linear-gradient(135deg, #e6f7ff 0%, #e6f7ff 100%) !important;
  border-left: 4px solid #1890ff !important;
  transform: translateX(2px);
}

.custom-menu .ant-menu-item-selected .order-text {
  color: #1890ff !important;
  font-weight: 700;
}

.custom-menu .ant-menu-item-selected .customer-text {
  color: #262626 !important;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-item-content {
    padding: 12px 16px;
    gap: 8px;
  }

  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .customer-info {
    padding-left: 0;
  }
}
</style>
