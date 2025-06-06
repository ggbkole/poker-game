<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="报价单号">
              <a-input placeholder="请输入报价单号" v-model="queryParam.bjdh"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="客户信息">
              <a-input placeholder="请输入客户信息" v-model="queryParam.khxx"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="报价状态">
                <j-dict-select-tag v-model="queryParam.bjzt" placeholder="请选择" dictCode="bjzt" />
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('报价单')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel"
      >
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-button type="primary" icon="switcher" :disabled="filterDisabled" @click="handleArchiving">归档</a-button>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down"/></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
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
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img
            v-else
            :src="getImgView(text)"
            :preview="record.id"
            height="25px"
            alt=""
            style="max-width:80px;font-size: 12px;font-style: italic;"
          />
        </template>
        <template slot="bjjd" slot-scope="text, record">
          <div>
            <a-progress :percent="Number(text)" />
          </div>
        </template>
        <template slot="bjzt" slot-scope="text, record">
          <div>
            <a-tag :color="bjztColor[record.bjzt]">
              {{ statusText(record.bjzt) }}
            </a-tag>
          </div>
        </template>
        <template slot="zfy" slot-scope="text, record">
          <div>
            {{ Number(record.zfy).toFixed(2) }}
          </div>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>
          <a-divider type="vertical" />
          <a-dropdown @click="e => e.preventDefault()">
            <a class="ant-dropdown-link">更多 <a-icon type="down"/></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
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

    <zttl-bjd-modal ref="modalForm" @ok="modalFormOk"></zttl-bjd-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZttlBjdModal from './ZttlBjdModal'
import { registerConnector } from '@antv/data-set'
import { ajaxGetDictItems } from '@api/api'

export default {
  name: 'ZttlBjdList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZttlBjdModal
  },
  data() {
    return {
      description: '报价单管理页面',
      disableMixinCreated: true,
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function(t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: '报价单号',
          align: 'center',
          dataIndex: 'bjdh'
        },
        {
          title: '客户信息',
          align: 'center',
          dataIndex: 'khxx'
        },
        {
          title: '零件数量',
          align: 'center',
          dataIndex: 'ljsl'
        },
        {
          title: '已报价数量',
          align: 'center',
          dataIndex: 'ybjsl'
        },
        {
          title: '报价进度',
          align: 'center',
          dataIndex: 'bjjd',
          scopedSlots: { customRender: 'bjjd' }
        },
        {
          title: '报价状态',
          align: 'center',
          dataIndex: 'bjzt',
          scopedSlots: { customRender: 'bjzt' }
        },
        {
          title: '总费用（元）',
          align: 'center',
          dataIndex: 'zfy',
          scopedSlots: { customRender: 'zfy' }
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],

      url: {
        // list: '/ztbj/zttlBjd/list',
        // delete: '/ztbj/zttlBjd/delete',
        // deleteBatch: '/ztbj/zttlBjd/deleteBatch',
        // exportXlsUrl: '/ztbj/zttlBjd/exportXls',
        // importExcelUrl: 'ztbj/zttlBjd/importExcel'
        list: '/ZtKhBj/ztKhBj/list',
        delete: '/ZtKhBj/ztKhBj/delete',
        deleteBatch: '/ZtKhBj/ztKhBj/deleteBatch',
        exportXlsUrl: '/ZtKhBj/ztKhBj/exportXls',
        importExcelUrl: 'ZtKhBj/ztKhBj/importExcel'
      },
      dictOptions: {},
      superFieldList: [],
      statusList: [],
      bjztColor: {
        '0': '', //未开始报价
        '1': '#f50', //未解析
        '2': '#87d068b0', //自动报价完成
        '3': '#87d068' //人工审核完成
      }
    }
  },
  created() {
    this.queryParam.gdzt = '0'
    this.loadData(0)
    this.getSuperFieldList()
    this.getDictList()
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    // 人工审核完成状态才能归档
    filterDisabled: function() {
      if (!this.selectionRows.length) return true
      return this.selectionRows.some(item => item.bjzt !== '1')
      // return this.selectionRows.some(item => item.bjzt !== '3')
    }
  },
  methods: {
    getDictList() {
      ajaxGetDictItems('bjzt').then(res => {
        if (res.success) {
          this.statusList = res.result
          console.log(res.result)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    statusText(value) {
      const status = this.statusList.find(item => item.value === value)
      return status ? status.text : ''
    },
    handleArchiving() {
      console.log('归档')
      const list = this.selectionRows.filter(item => item.bjzt !== '1')
      console.log(list)
      // gdzt:1 归档
      // 调用编辑接口
    },
    customRow(record) {
      return {
        on: {
          dblclick: event => {
            console.log('record', record)
            this.handleDetail(record)
            console.log('双击行:', event)
          }
        }
      }
    },
    handleDetail(item) {
      window.localStorage.setItem('itemInfo', JSON.stringify(item))
      this.$router.push({ name: 'QuotationDetails', params: { id: item.id } })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'bjdh', text: '报价单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'khxx', text: '客户信息', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ljsl', text: '零件数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'ybjsl', text: '已报价数量', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bjjd', text: '报价进度', dictCode: '' })
      fieldList.push({ type: 'string', value: 'bjzt', text: '报价状态', dictCode: '' })
      fieldList.push({ type: 'string', value: 'zfy', text: '总费用（元）', dictCode: '' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>
