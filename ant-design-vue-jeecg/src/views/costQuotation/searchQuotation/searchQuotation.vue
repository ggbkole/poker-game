<template>
  <a-card :bordered="false" style="min-height: 100%">
    <!-- 查询区域 -->
    <a-spin :spinning="loading">
      <div class="table-page-search-wrapper">
        <a-form layout="inline" @keyup.enter.native="searchQuery">
          <a-row :gutter="24">
            <a-col :span="5">
              <!-- <a-form-item label="创建时间">
              <j-date
                :show-time="true"
                date-format="YYYY-MM-DD HH:mm:ss"
                placeholder="请选择创建时间"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
              ></j-date>
            </a-form-item> -->
              <a-form-item label="试制号">
                <a-input style="width: 200px" allow-clear v-model="queryParam.szh" placeholder="试制号" />
              </a-form-item>
            </a-col>
            <a-col :span="5">
              <a-form-item label="零件名称">
                <a-input
                  style="width: 200px; margin: 0 10px"
                  allow-clear
                  v-model="queryParam.title"
                  placeholder="零件名称"
                />
              </a-form-item>
            </a-col>

            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
                <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
                <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              </span>
            </a-col>
          </a-row>
        </a-form>
      </div>
      <!-- 查询区域-END -->

      <!-- 数据展示区域 -->
      <div v-if="Object.keys(quotationInfo).length > 0" class="compact-layout">
        <!-- 报价基本信息 - 紧凑布局 -->
        <a-card title="报价信息" class="compact-card" :bordered="false">
          <a-row :gutter="16">
            <a-col :span="4">
              <div class="info-item">
                <div class="info-label">试制号</div>
                <div class="info-value">{{ quotationInfo.szh }}</div>
              </div>
            </a-col>
            <a-col :span="4">
              <div class="info-item">
                <div class="info-label">零件名称</div>
                <div class="info-value">{{ quotationInfo.title }}</div>
              </div>
            </a-col>
            <a-col :span="3">
              <div class="info-item">
                <div class="info-label">数量</div>
                <div class="info-value">{{ quotationInfo.num }}件</div>
              </div>
            </a-col>
            <a-col :span="3">
              <div class="info-item">
                <div class="info-label">单价</div>
                <div class="info-value">¥{{ quotationInfo.dj.toFixed(2) }}</div>
              </div>
            </a-col>
            <a-col :span="3">
              <div class="info-item">
                <div class="info-label">加工时间</div>
                <div class="info-value">{{ quotationInfo.jgTime }}min</div>
              </div>
            </a-col>
            <a-col :span="3">
              <div class="info-item">
                <div class="info-label">总金额</div>
                <div class="info-value total-amount">¥{{ (quotationInfo.dj * quotationInfo.num).toFixed(2) }}</div>
              </div>
            </a-col>
            <a-col :span="4">
              <div class="info-item">
                <div class="info-label">状态</div>
                <a-tag :color="quotationInfo.state === '1' ? 'green' : 'orange'" class="status-tag">
                  {{ quotationInfo.state_dictText }}
                </a-tag>
              </div>
            </a-col>
          </a-row>
        </a-card>

        <!-- 费用明细和加工信息 - 并排显示 -->
        <a-row :gutter="16" style="margin-top: 12px; width: 99%">
          <a-col :span="12">
            <a-card title="费用明细" class="compact-card" :bordered="false">
              <a-table
                class="compact-table"
                :columns="fymxColumns"
                :dataSource="quotationInfo.fymxList"
                :pagination="false"
                size="small"
              >
                <template slot="dj" slot-scope="text, record">
                  <template v-if="record.name === '机加费'">
                    <div style="position: relative">
                      <span class="money-text">¥{{ text.toFixed(2) }}</span>
                      <div style="position: absolute; width: 100%">
                        <!-- top: -19px; left: 19vw;  -->
                        <div>
                          <div
                            class="ant-popover ant-popover-placement-right"
                            style="left: 0px; transform-origin: -4px 50%; transform: translate(80%, -53%)"
                          >
                            <div class="ant-popover-content">
                              <div class="ant-popover-arrow"></div>
                              <div role="tooltip" class="ant-popover-inner">
                                <div>
                                  <div class="ant-popover-title">加工信息</div>
                                  <div class="ant-popover-inner-content">
                                    <a-card class="compact-card" :bordered="false">
                                      <a-table
                                        class="compact-table"
                                        :columns="ljJcColumns"
                                        :dataSource="quotationInfo.ljJcList"
                                        :pagination="false"
                                        size="small"
                                      >
                                        <template slot="jgTime" slot-scope="text">
                                          <span class="time-text">{{ text }}</span>
                                        </template>
                                        <template slot="money" slot-scope="text">
                                          <span class="money-text">¥{{ text.toFixed(2) }}</span>
                                        </template>
                                      </a-table>
                                      <div class="total-summary">
                                        总时间:
                                        <span class="total-time"
                                          >{{
                                            quotationInfo.ljJcList
                                              .reduce((sum, item) => sum + item.jgTime, 0)
                                              .toFixed(2)
                                          }}min</span
                                        >
                                        | 总费用(单价*数量 {{ text }}*{{ quotationInfo.num }}):
                                        <span class="total-fee"
                                          >¥{{
                                            quotationInfo.ljJcList.reduce((sum, item) => sum + item.money, 0).toFixed(2)
                                          }}</span
                                        >
                                      </div>
                                    </a-card>
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </template>
                  <span v-else class="money-text">¥{{ text.toFixed(2) }}</span>
                </template>
              </a-table>
              <!-- <div class="total-summary">
              费用总计:
              <span class="total-amount"
                >¥
                {{
                  floor(
                    quotationInfo.fymxList.reduce((sum, item) => sum + item.dj, 0),
                    2
                  )
                }}</span
              >
            </div> -->
            </a-card>
          </a-col>
          <!-- <a-col :span="12">
          <a-card title="加工信息" class="compact-card" :bordered="false">
            <a-table
              class="compact-table"
              :columns="ljJcColumns"
              :dataSource="quotationInfo.ljJcList"
              :pagination="false"
              size="small"
            >
              <template slot="jgTime" slot-scope="text">
                <span class="time-text">{{ text }}</span>
              </template>
              <template slot="money" slot-scope="text">
                <span class="money-text">¥{{ text.toFixed(2) }}</span>
              </template>
            </a-table>
            <div class="total-summary">
              总时间:
              <span class="total-time"
                >{{ quotationInfo.ljJcList.reduce((sum, item) => sum + item.jgTime, 0).toFixed(2) }}min</span
              >
              | 总费用:
              <span class="total-fee"
                >¥{{ quotationInfo.ljJcList.reduce((sum, item) => sum + item.money, 0).toFixed(2) }}</span
              >
            </div>
          </a-card>
        </a-col> -->
        </a-row>
      </div>

      <!-- 空状态 -->
      <a-empty v-else description="暂无数据，请先查询报价信息" />
    </a-spin>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { SuperQuery } from '@/utils/superQueryUtil'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
// import ZtKhBjModal from './modules/ZtKhBjModal'
import { getAction, postAction, putAction } from '@/api/manage'
import { whiteName } from '@/utils/util'
import { floor } from 'lodash-es'

export default {
  name: 'ZtKhBjList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    // ZtKhBjModal,
  },
  data() {
    return {
      whiteName,
      floor,
      visible: true,
      loading: false,
      queryDate: '',
      description: '客户报价主表管理页面',
      disableMixinCreated: true,
      queryParam: {
        szh: '',
        title: '',
        // szh: '97H00314408',
        // title: '转轴固定座',
      },
      quotationInfo: {},
      url: {
        list: '/ZtKhBj/ztKhBj/list',
        delete: '/ZtKhBj/ztKhBj/delete',
        deleteBatch: '/ZtKhBj/ztKhBj/deleteBatch',
        exportXlsUrl: '/ZtKhBj/ztKhBj/exportXls',
        importExcelUrl: 'ZtKhBj/ztKhBj/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      disableUpdateUser: false,
      // 费用明细表格列定义
      fymxColumns: [
        {
          title: '费用类型',
          dataIndex: 'name',
          key: 'name',
          width: 120,
          align: 'center',
        },
        {
          title: '单价',
          dataIndex: 'dj',
          key: 'dj',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'dj' },
        },
      ],
      // 零件加工表格列定义
      ljJcColumns: [
        {
          title: '加工面',
          dataIndex: 'name',
          key: 'name',
          width: 120,
          align: 'center',
        },
        {
          title: '加工时间(分)',
          dataIndex: 'jgTime',
          key: 'jgTime',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'jgTime' },
        },
        {
          title: '费用',
          dataIndex: 'money',
          key: 'money',
          width: 120,
          align: 'center',
          scopedSlots: { customRender: 'money' },
        },
      ],
    }
  },
  created() {
    // this.queryParam.state = '0'
    this.getSuperFieldList()
    // this.init()
  },
  activated() {
    // this.init()
  },

  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    username() {
      return this.$store.state.user.info.username
    },
    // 人工审核完成状态才能归档
    filterDisabled: function () {
      if (!this.selectionRows.length) return false
      return this.selectionRows.every((item) => {
        const value = isFinite(item.totalNum / item.ybjNum) ? item.totalNum / item.ybjNum === 1 : false
        console.log(value)
        return value
      })
    },
    disabledDelete() {
      if (this.username === whiteName) {
        return false
      } else {
        return !this.selectionRows.every((item) => item.state === '0')
      }
    },
  },
  methods: {
    searchQuery() {
      console.log('this.queryParam', this.queryParam)
      this.loading = true
      postAction('/external/api/queryLjbjInfo', this.queryParam)
        .then((res) => {
          console.log('res', res)
          if (res.success) {
            console.log('res.reslut', res.result)
            this.quotationInfo = res.result || {}
            //   this.quotationInfo = {
            //     id: '1963142221858533377',
            //     szh: '297180844153-4',
            //     title: '按扣帽',
            //     state: '1',
            //     num: 6,
            //     jgTime: 15.98,
            //     dj: 24.11,
            //     fymxList: [
            //       {
            //         name: '材料费',
            //         dj: 0.72,
            //       },
            //       {
            //         name: '热处理费',
            //         dj: 0.0,
            //       },
            //       {
            //         name: '机加费',
            //         dj: 19.3,
            //       },
            //       {
            //         name: '表处费',
            //         dj: 0.5,
            //       },
            //       {
            //         name: '人工费',
            //         dj: 0.0,
            //       },
            //       {
            //         name: '其他费',
            //         dj: 2.67,
            //       },
            //       {
            //         name: '管理&利润费',
            //         dj: 0.93,
            //       },
            //     ],
            //     ljJcList: [
            //       {
            //         name: 'A面',
            //         jgTime: 11.98,
            //         money: 86.85,
            //       },
            //       {
            //         name: 'B面',
            //         jgTime: 4.0,
            //         money: 28.95,
            //       },
            //     ],
            //     state_dictText: 'AI报价完成',
            //   }
            //   this.$message.success(res.message)
            //   this.$refs.table.refresh(true)
          } else {
            this.quotationInfo = {}
          }
        })
        .finally(() => {
          this.loading = false
        })
    },
    init(num) {
      this.extraQueryParam.QueryParam = []
      this.extraQueryParam.QueryParam.push(
        // SuperQuery.queryItem('state', '2', SuperQuery.FieldType.String, SuperQuery.FieldRule.不等于)
        SuperQuery.queryItem('state', '2', SuperQuery.FieldType.String, SuperQuery.FieldRule.不等于)
      )
      this.extraQueryParam.QueryParam.MatchType = SuperQuery.QueryType.and
      // 刷新的时候 默认为1页面开始
      this.handleSuperQuery(null, null, num)
    },
    handleArchiving(type) {
      const ids = this.selectionRows.map((item) => item.id)
      console.log('ids', ids)
      const content = type === 1 ? '确认提交派单吗？' : '确认归档吗？'
      this.$confirm({
        content: content,
        onOk: () => {
          this.processIds(ids, type)
        },
      })
    },
    async processIds(ids, type) {
      const promises = ids.map((item) => {
        return getAction(`/ZtKhBj/ztKhBj/changeById?id=${item}&state=${type}`)
      })
      try {
        const result = await Promise.all(promises)
        console.log('Result:', result)
        if (result.every((item) => item.success)) {
          this.$message.success('操作成功')
          // this.$message.success(result[0].message)
          this.selectedRowKeys = []
          this.selectionRows = []
          // this.loadData(0)
          this.init(0)
        } else {
          this.$message.error('操作失败！')
        }
      } catch (error) {
        console.error('Error occurred:', error)
      }
    },
    calculatePercentage(totalPrice, itemPrice) {
      if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
        return 0
      }
      const percentage = (itemPrice / totalPrice) * 100
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    customRow(record) {
      return {
        on: {
          dblclick: (event) => {
            // console.log('record', record)
            // this.handleDetail(record)
            // console.log('双击行:', event)
          },
        },
      }
    },
    handleDetail(item) {
      window.localStorage.setItem('itemInfo', JSON.stringify(item))
      this.$router.push({ name: 'QuotationDetails', params: { id: item.id } })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'id', text: '单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'kh', text: '客户信息', dictCode: '' })
      // fieldList.push({ type: 'string', value: 'createTime', text: '创建时间', dictCode: '' })
      // fieldList.push({ type: 'datetime', value: 'createTime', text: '创建时间' })
      // fieldList.push({ type: 'date', value: 'createTime', text: '创建时间' })
      // fieldList.push({ type: 'state', value: 'state', text: '状态', dictCode: 'bjzbzt' })
      this.superFieldList = fieldList
    },
    // 导出数据
    exportData() {
      this.$message.info('导出功能开发中...')
      // 这里可以添加导出Excel或PDF的逻辑
    },
    // 打印数据
    printData() {
      this.$message.info('打印功能开发中...')
      // 这里可以添加打印功能的逻辑
    },
    // 编辑报价
    handleEdit(record) {
      this.$message.info('编辑功能开发中...')
      // 这里可以添加编辑功能的逻辑
    },
    // 重置查询
    searchReset() {
      this.queryParam = {
        szh: '',
        title: '',
      }
      this.quotationInfo = {}
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';

/* 紧凑布局样式 */
.compact-layout {
  border-top: 1px solid #e8e8e8;
  /* max-height: calc(100vh - 200px); */
  /* overflow-y: auto; */
}

.compact-card {
  margin-bottom: 8px;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.compact-card .ant-card-head {
  padding: 8px 16px;
  min-height: 40px;
  background: #f8f9fa;
  border-bottom: 1px solid #e8e8e8;
}

.compact-card .ant-card-head-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.compact-card .ant-card-body {
  padding: 12px 16px;
}

/* 信息项样式 */
.info-item {
  text-align: center;
  padding: 8px 4px;
}

.info-label {
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
  font-weight: 500;
}

.info-value {
  font-size: 14px;
  color: #333;
  font-weight: 600;
  word-break: break-all;
}

/* 紧凑表格样式 */
.compact-table {
  font-size: 12px;
}

.compact-table .ant-table-thead > tr > th {
  background: #f5f5f5;
  font-weight: 600;
  color: #333;
  padding: 8px 12px;
  font-size: 12px;
}

.compact-table .ant-table-tbody > tr > td {
  padding: 6px 12px;
  font-size: 12px;
}

.compact-table .ant-table-tbody > tr:hover > td {
  background: #e6f7ff;
}

/* 文本样式 */
.money-text {
  color: #1890ff;
  font-weight: 600;
}

.time-text {
  color: #52c41a;
  font-weight: 600;
}

.total-amount {
  color: #cf1322;
  font-weight: bold;
}

.total-time {
  color: #52c41a;
  font-weight: bold;
}

.total-fee {
  color: #1890ff;
  font-weight: bold;
}

/* 汇总信息样式 */
.total-summary {
  margin-top: 8px;
  text-align: right;
  font-size: 12px;
  color: #666;
  padding: 4px 0;
  border-top: 1px solid #f0f0f0;
}

/* 操作按钮样式 */
.compact-actions {
  text-align: center;
  padding: 12px 0;
  margin-top: 8px;
  background: #fafafa;
  border-radius: 6px;
}

.compact-actions .ant-btn {
  margin: 0 4px;
  height: 32px;
  font-size: 12px;
  border-radius: 4px;
}

.compact-actions .ant-btn-primary {
  background: #1890ff;
  border-color: #1890ff;
}

.compact-actions .ant-btn-primary:hover {
  background: #40a9ff;
  border-color: #40a9ff;
}

/* 状态标签样式 */
.status-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
  font-weight: 600;
}

/* 空状态样式 */
.empty-state {
  padding: 40px 0;
  text-align: center;
}

.empty-state .ant-empty-description {
  color: #999;
  font-size: 14px;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .info-item {
    padding: 6px 2px;
  }

  .info-label {
    font-size: 11px;
  }

  .info-value {
    font-size: 13px;
  }
}
</style>
