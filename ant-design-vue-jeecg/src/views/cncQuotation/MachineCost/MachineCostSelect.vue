<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24"> </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="!Reuse">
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
        :dataSource="paginatedData"
        :pagination="ipagination"
        :rowSelection="rowSelection"
        class="j-table-force-nowrap"
        :customRow="rowClick"
        @change="handleTableChange"
      >
        <!-- :dataSource="dataSource" -->
        <!-- :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" -->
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
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
// import { mixinDevice } from '@/utils/mixin'
// import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { filterMultiDictText } from '@/components/dict/JDictSelectUtil'
import { whiteName } from '@/utils/util'
export default {
  name: 'ZtJccbListSelect',
  // mixins: [JeecgListMixin, mixinDevice],
  components: {},
  props: {
    Reuse: {
      type: Boolean,
      default: () => false,
    },
    selectList: {
      type: Array,
      default: () => [],
    },
  },
  data() {
    return {
      whiteName,
      description: '机床成本表管理页面',
      // disableMixinCreated: true,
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
          title: '机床类型',
          align: 'center',
          dataIndex: 'type',
        },
        {
          title: '机床型号',
          align: 'center',
          dataIndex: 'xh',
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
      ],
      dictOptions: {},
      superFieldList: [],
      selectedRowKeys: [],
      selectionRows: [],
      ipagination: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '20', '30', '50'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
    }
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    username() {
      return this.$store.state.user.info.username
    },
    rowSelection() {
      if (this.Reuse) {
        return {
          type: 'radio',
          selectedRowKeys: this.selectedRowKeys,
        }
      }
    },
    // 前端分页计算属性
    paginatedData() {
      const { current, pageSize } = this.ipagination
      const startIndex = (current - 1) * pageSize
      const endIndex = startIndex + pageSize
      return this.selectList.slice(startIndex, endIndex)
    },
  },
  watch: {
    // 监听 selectList 变化，更新分页总数
    selectList: {
      handler(newVal) {
        this.ipagination.total = newVal.length
        // 如果当前页超出范围，重置到第一页
        const maxPage = Math.ceil(newVal.length / this.ipagination.pageSize)
        if (this.ipagination.current > maxPage && maxPage > 0) {
          this.ipagination.current = 1
        }
      },
      immediate: true,
    },
  },
  methods: {
    onClearSelected() {
      this.selectedRowKeys = []
      this.selectionRows = []
    },
    rowClick(record, index) {
      let that = this
      return {
        on: {
          click: () => {
            if (this.Reuse) {
              this.selectedRowKeys = [record.id]
              this.selectionRows = [record]
              that.$emit('selectMaterial', record)
            }
          },
        },
      }
    },
    // 处理表格分页变化
    handleTableChange(pagination) {
      this.ipagination.current = pagination.current
      this.ipagination.pageSize = pagination.pageSize
      console.log('ipagination', this.ipagination)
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
</style>
