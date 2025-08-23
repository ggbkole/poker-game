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
        <a-menu-item v-for="item in dataSource" :key="item.id">
          <!-- {{ item.dh }} - -->
          {{ item.kh_dictText }}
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
import { getAction, postAction, putAction } from '@/api/manage'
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
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
  background: #fff;
  /* padding: 8px 0; */
  font-size: 14px;
}

/* 普通菜单项 */
.custom-menu .ant-menu-item {
  /* padding: 10px 16px !important; */
  /* margin: 4px 8px; */
  border-radius: 6px;
  transition: all 0.3s;
}

/* 悬停效果 */
/* .custom-menu .ant-menu-item:hover {
  background: #f0fdf4 !important;
  color: #16a34a !important;
} */

/* 选中效果 */
/* .custom-menu .ant-menu-item-selected {
  background: #dcfce7 !important; 
  color: #15803d !important;
  font-weight: 600;
} */
</style>
