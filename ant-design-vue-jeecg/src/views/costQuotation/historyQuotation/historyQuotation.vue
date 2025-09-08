<template>
  <a-card :bordered="false" style="min-height: 100%">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :span="8">
            <a-form-item label="创建时间">
              <j-date
                :show-time="true"
                date-format="YYYY-MM-DD"
                placeholder="请选择创建时间"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
                @change="onChangeDate"
              ></j-date>
              <span class="query-group-split-cust"></span>
              <j-date
                :show-time="true"
                date-format="YYYY-MM-DD"
                placeholder="请选择结束时间"
                class="query-group-cust"
                v-model="queryParam.createTime_end"
                @change="onChangeDate2"
              ></j-date>
            </a-form-item>
          </a-col>
            <a-col :span="4">
            <a-form-item label="单号">
              <a-input style="width: 200px" allow-clear v-model="queryParam.id" placeholder="单号" />
            </a-form-item>
          </a-col>
           <a-col :span="5">
            <a-form-item label="强瑞编码">
              <a-input
                style="width: 200px; margin: 0 10px"
                allow-clear
                v-model="queryParam.qrbm"
                placeholder="强瑞编码"
              />
            </a-form-item>
          </a-col> 
          <!-- <a-col :span="4">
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
          </a-col> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button> -->
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('客户报价主表', 'get')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload> -->
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <!-- <a-button type="primary" icon="switcher" :disabled="!filterDisabled" @click="handleArchiving">归档</a-button> -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        class="j-table-force-nowrap"
        :customRow="customRow"
        @change="handleTableChange"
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
        <template slot="progress" slot-scope="text, record">
          <!-- 审核 {{ record.ybjNum }}
          <br />
          总 {{ record.totalNum }}
          <br />
          自动报价{{ record.zdbjNum }}
          <br />
          自动报价{{ record.zdbjNum * 0.5 }}
          <br />
          进度 {{ record.zdbjNum * 0.5 + record.ybjNum }} -->
          <a-progress
            style="width: 110px"
            :percent="calculatePercentage(record.totalNum, record.zdbjNum * 0.5 + record.ybjNum)"
            size="small"
          />
        </template>
        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">编辑</a> -->
          <a @click="handleDetail(record)">详情</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <!-- <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item> -->
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>
      </a-table>
    </div>

    <zt-kh-bj-modal ref="modalForm" @ok="modalFormOk"></zt-kh-bj-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtKhBjModal from './modules/ZtKhBjModal'
import { getAction, postAction, putAction } from '@/api/manage'

export default {
  name: 'historyQuotationBjList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtKhBjModal,
  },
  data() {
    return {
      description: '客户历史报价主表管理页面',
      disableMixinCreated: true,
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
          dataIndex: 'id',
        },
        {
          title: '强瑞编码',
          align: 'center',
          dataIndex: 'qrbm',
        },
        {
          title: '状态',
          align: 'center',
          dataIndex: 'state_dictText',
        },
        {
          title: '创建时间',
          align: 'center',
          dataIndex: 'createTime',
        },
        {
          title: '客户信息',
          align: 'center',
          dataIndex: 'kh_dictText',
        },
        // {
        //   title: '已审核报价数量',
        //   align: 'center',
        //   dataIndex: 'ybjNum',
        // },
        // {
        //   title: '零件数量',
        //   align: 'center',
        //   dataIndex: 'ljNum',
        // },
        // {
        //   title: '总费用',
        //   align: 'center',
        //   dataIndex: 'fyTotal',
        // },
        {
          title: '总数量',
          align: 'center',
          dataIndex: 'totalNum',
          width: 150,
        },
        {
          title: '进度',
          align: 'center',
          dataIndex: 'progress',
          width: 150,
          scopedSlots: { customRender: 'progress' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' },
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
  created() {
    this.queryParam.state = '2'
    this.loadData()
    this.getSuperFieldList()
  },
  activated() {
    console.log('activated')
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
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
  },
  methods: {
    onChangeDate(date) {
      // console.log('date', date)
      if (!this.queryParam.createTime_end) {
        this.queryParam.createTime_end = JSON.parse(JSON.stringify(date))
      }
      console.log(' this.queryParam.createTime_end', this.queryParam.createTime_end)
      // this.queryDate = dateString
    },
    onChangeDate2(date) {
      console.log('date', date)
      this.queryParam.createTime_end = date
      this.$forceUpdate()
    },
    handleArchiving() {
      const ids = this.selectionRows.map((item) => item.id)
      console.log('ids', ids)
      this.processIds(ids)
    },
    async processIds(ids) {
      const promises = ids.map((item) => {
        return getAction(`/ZtKhBj/ztKhBj/gdById?id=${item}`)
      })
      try {
        const result = await Promise.all(promises)
        console.log('Result:', result)
        if (result.every((item) => item.success)) {
          this.$message.success(result[0].message)
          this.loadData(0)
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
      // console.log('totalPrice', totalPrice)
      // console.log('itemPrice', itemPrice)
      // console.log('value', itemPrice / totalPrice)
      // console.log('percentage', percentage)
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    customRow(record) {
      return {
        on: {
          dblclick: (event) => {
            console.log('record', record)
            this.handleDetail(record)
            console.log('双击行:', event)
          },
        },
      }
    },
    handleDetail(item) {
      window.localStorage.setItem('historyItemInfo', JSON.stringify(item))
      this.$router.push({ name: 'historyDetails', params: { id: item.id } })
      // this.$router.push({ name: 'historyDetails', params: { id: item.id } })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'id', text: '单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'kh', text: '客户信息', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
