<template>
  <a-card :bordered="false" style="min-height: 100%">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24"> </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('机床成本表')">导出</a-button>
      <a-upload
        v-if="username === whiteName"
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
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div
        class="ant-alert ant-alert-info"
        style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
      >
        <div class="info-left" style="display: flex; flex: 1; align-items: center">
          <a-radio-group
            v-model="queryParam.yxcl"
            :default-value="queryParam.yxcl"
            button-style="solid"
            @change="handleTypeChange"
          >
            <a-radio-button value="">全部</a-radio-button>
            <a-radio-button v-for="item in materialTypeOptions" :key="item.value" :value="item.value">
              {{ item.text }}
            </a-radio-button>
          </a-radio-group>
          <span style="margin: 0 10px"> 按匹配数量排序 </span>
          <a-switch v-model="sortShow" @change="changeSort" />
          <!-- <j-input
            style="width: 20%; margin-left: 10vw; margin-right: 10px"
            placeholder="模糊查询"
            v-model="queryParam.czmc"
          ></j-input>
          <a-button type="primary" @click="loadData(1)">查询</a-button>
          <a-button style="margin-left: 8px" @click="searchReset">重置</a-button> -->
        </div>
        <div class="info-right">
          <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
          <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
          >项
          <a style="margin-left: 24px" @click="onClearSelected">清空</a>
        </div>
      </div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px" v-if="false">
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
        <template slot="xh" slot-scope="text, record">
          {{ text }}
          <template v-if="sortValue === 'num'">
            <template v-if="record.num > 0">
              <a-badge :count="record.num" :overflowCount="999" :number-style="{ backgroundColor: '#52c41a' }" />
            </template>
            <template v-else>
              <a-badge
                :count="String(record.num)"
                :showZero="true"
                :overflowCount="999"
                :number-style="{ backgroundColor: '#ccc' }"
              />
            </template>
          </template>
        </template>
        <template slot="price" slot-scope="text, record">
          <template v-if="record.jtList">
            <div
              v-for="(item, index) in record.jtList"
              :key="item.id"
              :style="{ borderBottom: '1px solid #e8e8e8' }"
              :class="{ border_bottom: index === record.jtList.length - 1 }"
            >
              <!-- :class="{ border_bottom: index === record.jtList.length - 1 }" -->
              {{ item.num }}
              /
              {{ item.jg }}
            </div>
          </template>
        </template>
        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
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

    <zt-jccb-modal ref="modalForm" @ok="modalFormOk"></zt-jccb-modal>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtJccbModal from './modules/ZtJccbModal'
import { filterMultiDictText, initDictOptions } from '@/components/dict/JDictSelectUtil'
import { getAction, putAction, httpAction, deleteAction } from '@api/manage'
import { whiteName } from '@/utils/util'
export default {
  name: 'ZtJccbList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtJccbModal,
  },
  data() {
    return {
      whiteName,
      description: '机床成本表管理页面',
      sortShow: false,
      sortValue: '',
      // 表头
      queryParam: {
        yxcl: '',
      },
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
          title: '机床类型',
          align: 'center',
          dataIndex: 'type',
        },
        {
          title: '机床型号',
          align: 'center',
          dataIndex: 'xh',
          scopedSlots: { customRender: 'xh' },
        },
        {
          title: '最大夹次',
          align: 'center',
          dataIndex: 'zdjc',
        },
        {
          title: '单次装夹费用',
          align: 'center',
          dataIndex: 'dczjfy',
        },
        {
          title: '最大行程(mm)',
          align: 'center',
          dataIndex: 'zdxc',
        },
        {
          title: '优先加工材科',
          align: 'center',
          dataIndex: 'yxcl_dictText',
        },
        {
          title: '工时单价(元/小时)',
          align: 'center',
          dataIndex: 'gsdj',
        },
        {
          title: '数量/价格(元)',
          align: 'center',
          dataIndex: 'price',
          scopedSlots: { customRender: 'price' },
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
        list: '/ZtJccb/ztJccb/list',
        delete: '/ZtJccb/ztJccb/delete',
        deleteBatch: '/ZtJccb/ztJccb/deleteBatch',
        exportXlsUrl: '/ZtJccb/ztJccb/exportXls',
        importExcelUrl: 'ZtJccb/ztJccb/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      materialTypeOptions: [],
    }
  },
  created() {
    this.getSuperFieldList()
    this.loadMaterialTypeOptions()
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
      // console.log('params', params)
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          if (params && params.column) {
            if (params.column === 'num') {
              this.sortValue = params.column
            } else {
              this.sortValue = 'createTime'
            }
          }
          //update-begin---author:zhangyafei    Date:20201118  for：适配不分页的数据列表------------
          this.dataSource = res.result.records || res.result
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
    changeSort(val) {
      this.$nextTick(() => {
        setTimeout(() => {
          if (val) {
            this.isorter.column = 'num'
            this.loadData(1)
          } else {
            this.isorter.column = 'createTime'
            this.loadData(1)
          }
        }, 500)
      })
    },
    // 处理材质类型切换
    handleTypeChange(value) {
      console.log('材质类型切换:', value)
      // if (value && value.target) {
      //   this.menuText = value.target.value
      // }
      // delete this.queryParam.tagId
      // 重新加载数据
      this.loadData(1)
    },
    // 加载材质类型选项
    loadMaterialTypeOptions() {
      initDictOptions('clType').then((res) => {
        if (res.success) {
          this.materialTypeOptions = res.result
        }
      })
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'type', text: '机床类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'xh', text: '机床型号', dictCode: '' })
      fieldList.push({ type: 'int', value: 'zdjc', text: '最大夹次', dictCode: '' })
      fieldList.push({ type: 'double', value: 'dczjfy', text: '单次装夹费用', dictCode: '' })
      fieldList.push({ type: 'string', value: 'zdxc', text: '最大行程(mm)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'yxcl', text: '优先加工材科', dictCode: 'clType' })
      fieldList.push({ type: 'double', value: 'gsdj', text: '工时单价(元/小时)', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
/deep/ .ant-table-row-level-0 > td:nth-child(10) {
  padding: 0 !important;
  /* background: #000 */
}
/* /deep/ .ant-table-row-level-0 > td:nth-child(8) {
  padding: 0 !important;
} */
.border_bottom {
  border-bottom: none !important;
}
</style>
