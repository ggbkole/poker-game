<template>
  <div>
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24"> </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('erp订单表')">导出</a-button> -->
      <!-- 高级查询区域 -->
      <!-- <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div
        class="ant-alert ant-alert-info"
        style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
      >
        <div class="info-left" style="display: flex; flex: 1">
          <j-input style="width: 20%; margin-right: 10px" placeholder="模糊查询" v-model="queryParam.cgdh"></j-input>
          <a-button type="primary" @click="loadData(1)">查询</a-button>
          <a-button style="margin-left: 8px; margin-right: 10px" @click="searchReset">重置</a-button>

          <a-radio-group default-value="7" v-model="currentDate" button-style="solid" @change="handleChange">
            <a-radio-button value="全部">全部</a-radio-button>
            <a-radio-button value="7">最近七天</a-radio-button>
            <a-radio-button value="15">最近半月</a-radio-button>
            <a-radio-button value="30">最近一月</a-radio-button>
            <a-radio-button value="90">最近三月</a-radio-button>
          </a-radio-group>
        </div>
        <!-- <div class="info-right">
          <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
          <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
          >项
          <a style="margin-left: 24px" @click="onClearSelected">清空</a>
        </div> -->
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="cgdh"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="rowSelection"
        class="j-table-force-nowrap"
        @change="handleTableChange"
        :customRow="rowClick"
        :rowClassName="getRowClassName"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text, record">
          <span v-if="!text" style="font-size: 12px; font-style: italic">无图片</span>
          <img
            v-else
            :src="getImgView(text)"
            :preview="record.id"
            height="25px"
            alt=""
            style="max-width: 80px; font-size: 12px; font-style: italic"
          />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px; font-style: italic">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handlePreviewOrder(record)">查看采购单</a>
        </span>
      </a-table>
    </div>

    <purchase-order-print :visible.sync="printModalVisible" :orderData="printOrderData" :supplierName="'test'" />
  </div>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { deleteAction, getAction, downFile, getFileAccessHttpUrl } from '@/api/manage'
import PurchaseOrderPrint from '@/views/orderCenter/OrderList/modules/PurchaseOrderPrint.vue'
import * as dayjs from 'dayjs'
import { SuperQuery } from '@/utils/superQueryUtil'

export default {
  name: 'ErpOrderList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PurchaseOrderPrint,
  },
  props: {
    Reuse: {
      type: Boolean,
      default: () => false,
    },
  },
  data() {
    return {
      description: 'erp订单表管理页面',
      disableMixinCreated: true,
      printModalVisible: false,
      printOrderData: {},
      erpOrderInfo: {},
      currentDate: '7',
      queryParam: {
        // ddDate: this.getDaysAgo(7), // 默认七天
      },
      // 表头
      columnsDefault: [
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
          title: '单据类型',
          align: 'center',
          dataIndex: 'djlx',
        },
        {
          title: '采购单号',
          align: 'center',
          dataIndex: 'cgdh',
        },
        {
          title: '供应商简称',
          align: 'center',
          dataIndex: 'gysjc',
        },
        {
          title: '供应商全称',
          align: 'center',
          dataIndex: 'gysqc',
        },
        {
          title: '采购员',
          align: 'center',
          dataIndex: 'cgy',
        },
        {
          title: '单据日期',
          align: 'center',
          dataIndex: 'djDate',
        },
        {
          title: '订单日期',
          align: 'center',
          dataIndex: 'ddDate',
        },
        {
          title: '联系人',
          align: 'center',
          dataIndex: 'lxr',
        },
        {
          title: '电话',
          align: 'center',
          dataIndex: 'dh',
        },
        {
          title: '传真',
          align: 'center',
          dataIndex: 'cz',
        },
        {
          title: '税种',
          align: 'center',
          dataIndex: 'sz',
        },
        {
          title: '付款条件',
          align: 'center',
          dataIndex: 'fktj',
        },
        {
          title: '收货机构',
          align: 'center',
          dataIndex: 'shjg',
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 50,
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/order/ztOrder/getErpOrderList',
      },
      dictOptions: {},
      superFieldList: [],
      isorter: {
        column: '',
        order: '',
      },
    }
  },
  created() {
    this.getSuperFieldList()
    console.log('created')
    this.handleChange()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    rowSelection() {
      if (this.Reuse) {
        return {
          type: 'radio',
          selectedRowKeys: this.selectedRowKeys,
          getCheckboxProps: (record) => ({
            props: {
              disabled: record.flag,
            },
          }),
        }
      }
      return {
        selectedRowKeys: this.selectedRowKeys,
        onChange: this.onSelectChange,
      }
    },
    columns() {
      if (this.Reuse) {
        // return this.columnsDefault.filter((item) => item.dataIndex !== 'action')
        return this.columnsDefault
      }
      return this.columnsDefault
    },
  },
  methods: {
    handlePreviewOrder(record) {
      this.getErpOrderInfo(record.cgdh)
      this.printOrderData = {}
    },
    getErpOrderInfo(orderNum) {
      getAction('/order/ztOrder/getErpOrderInfo', { orderNum }).then((res) => {
        if (res.success) {
          // this.erpOrderInfo = res.result
          this.printOrderData = res.result
          console.log('printOrderData', this.printOrderData)
          this.printModalVisible = true
        } else {
          this.$message.error(res.message)
        }
      })
    },
    loadData(arg, str) {
      console.log('loadData')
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
      getAction(str ? this.url.list + `?${str}` : this.url.list, params)
      // getAction(this.url.list, params)
        .then((res) => {
          if (res.success) {
            //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
            this.dataSource = res.result.records || res.result
            // this.dataSource = this.dataSource.map((item, index) => {
            //   if (index === 0) {
            //     item.flag = true
            //   }
            //   return item
            // })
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
        .catch((err) => {
          console.log('err', err)
          this.$message.error('查询失败')
          this.loading = false
        })
    },
    getRowClassName(record, index) {
      // 如果 flag 为 true，返回禁用样式类名
      if (record.flag) {
        return 'disabled-row'
      }
      return ''
    },
    rowClick(record, index) {
      let that = this
      return {
        on: {
          click: () => {
            if (this.Reuse) {
              // 禁用状态的订单不能选择
              if (record.flag) {
                return
              }
              console.log('record', record)
              this.selectedRowKeys = [record.cgdh]
              this.selectionRows = [record]
              that.$emit('selectMaterial', record)
            }
          },
        },
      }
    },
    searchReset() {
      this.queryParam = {}
      this.currentDate = '7'
      this.loadData(1)
    },
    handleChange(e) {
      // console.log('日期筛选改变:', e.target.value)
      if (this.currentDate === '全部') {
        // this.queryParam.ddDate = ''
        this.loadData(1)
        return
      }
      // this.queryParam.ddDate = this.getDaysAgo(this.currentDate)

      let str = SuperQuery.getSuperQuery(
        SuperQuery.QueryType.and, //  查询类型 下发所有都满足and  下发任何一条满足 OR
        SuperQuery.queryItem(
          'ddDate',
          this.getDaysAgo(this.currentDate),
          SuperQuery.FieldType.Date,
          SuperQuery.FieldRule.大于等于
        ) // 
      )

      // 自动触发查询
      this.loadData(1, str)
    },
    getDaysAgo(days, format = 'YYYY-MM-DD') {
      return dayjs().subtract(days, 'day').format(format)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'djlx', text: '单据类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cgdh', text: '采购单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'gysjc', text: '供应商简称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'gysqc', text: '供应商全称', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cgy', text: '采购员', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'djDate', text: '单据日期' })
      fieldList.push({ type: 'datetime', value: 'ddDate', text: '订单日期' })
      fieldList.push({ type: 'string', value: 'lxr', text: '联系人', dictCode: '' })
      fieldList.push({ type: 'string', value: 'dh', text: '电话', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cz', text: '传真', dictCode: '' })
      fieldList.push({ type: 'string', value: 'sz', text: '税种', dictCode: '' })
      fieldList.push({ type: 'string', value: 'fktj', text: '付款条件', dictCode: '' })
      fieldList.push({ type: 'string', value: 'shjg', text: '收货机构', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';

/* 禁用行的样式 */
/deep/ .disabled-row {
  background-color: #f5f5f5 !important;
  color: #bfbfbf !important;
  cursor: not-allowed !important;
}

/deep/ .disabled-row:hover {
  background-color: #f5f5f5 !important;
}

/* 禁用行中的文本颜色 */
/deep/ .disabled-row td {
  color: #bfbfbf !important;
}

/* 禁用行中的链接样式 */
/deep/ .disabled-row a {
  color: #bfbfbf !important;
  cursor: not-allowed !important;
  pointer-events: none;
}
</style>