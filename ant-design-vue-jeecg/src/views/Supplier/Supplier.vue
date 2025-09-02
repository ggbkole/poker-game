<template>
  <div style="width: 99%; min-height: 100%; background-color: #fff">
    <a-row :gutter="10">
      <a-col :md="leftColMd" :sm="24" style="margin-bottom: 20px">
        <a-card :bordered="false">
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
            <a-button type="primary" icon="download" @click="handleExportXls('供应商表')">导出</a-button>
            <!-- <a-upload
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
              :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type: 'radio' }"
              class="j-table-force-nowrap"
              @change="handleTableChange"
              :customRow="customRow"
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
                <a @click="handleEdit(record)">编辑</a>
                <a-divider type="vertical" />
                <a @click="handleOpen(record)">用户</a>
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

          <zt-supplier-modal ref="modalForm" @ok="modalFormOk"></zt-supplier-modal>
        </a-card>
      </a-col>
      <a-col :md="rightColMd" :sm="24" v-if="this.rightcolval == 1">
        <a-card :bordered="false">
          <div style="text-align: right">
            <a-icon type="close-circle" @click="hideUserList" />
          </div>
          <!-- 查询区域 -->
          <!-- <div class="table-page-search-wrapper">
          <a-form layout="inline">
            <a-row :gutter="24">
              <a-col :md="12" :sm="12">
                <a-form-item label="用户账号">
                  <a-input placeholder="" v-model="queryParam2.username"></a-input>
                </a-form-item>
              </a-col>
              <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
                <a-col :md="9" :sm="24">
                  <a-button type="primary" @click="searchQuery2" icon="search" style="margin-left: 21px">查询</a-button>
                  <a-button type="primary" @click="searchReset2" icon="reload" style="margin-left: 8px">重置</a-button>
                </a-col>
              </span>
            </a-row>
          </a-form>
        </div> -->
          <!-- 操作按钮区域 -->
          <div class="table-operator" :md="24" :sm="24">
            <!-- <a-button @click="handleAdd2" type="primary" icon="plus" style="margin-top: 16px">新增用户</a-button> -->
            <a-button @click="handleAddUserRole" type="primary" icon="plus" style="margin-top: 16px">已有用户</a-button>

            <a-dropdown v-if="selectedRowKeys2.length > 0">
              <a-menu slot="overlay">
                <a-menu-item key="1" @click="handleDelete2(selectedRowKeys2)">
                  <a-icon type="delete" />
                  删除
                </a-menu-item>
              </a-menu>
              <a-button style="margin-left: 8px">
                批量操作
                <a-icon type="down" />
              </a-button>
            </a-dropdown>
          </div>
          <!-- table区域-begin -->
          <div>
            <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
              <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
              <a style="font-weight: 600">{{ selectedRowKeys2.length }}</a
              >项
              <a style="margin-left: 24px" @click="onClearSelected2">清空</a>
            </div>
            <a-table
              style="height: 500px"
              ref="table2"
              bordered
              size="middle"
              rowKey="id"
              :columns="columns2"
              :dataSource="dataSource2"
              :pagination="ipagination2"
              :loading="loading2"
              :rowSelection="{ selectedRowKeys: selectedRowKeys2, onChange: onSelectChange2 }"
              @change="handleTableChange2"
            >
              <span slot="action" slot-scope="text, record">
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete2([record.id])">
                  <a>删除</a>
                </a-popconfirm>
                <!-- <a @click="handleEdit2(record)">编辑</a>
              <a-divider type="vertical" />
              <a-dropdown>
                <a class="ant-dropdown-link"> 更多 <a-icon type="down" /> </a>
                <a-menu slot="overlay">
                  <a-menu-item>
                    <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete2(record.id)">
                      <a>删除</a>
                    </a-popconfirm>
                  </a-menu-item>
                </a-menu>
              </a-dropdown> -->
              </span>
            </a-table>
          </div>
          <!-- 表单区域 -->
          <!-- <role-modal ref="modalForm" @ok="modalFormOk"></role-modal>
        <user-modal ref="modalForm2" @ok="modalFormOk2"></user-modal> -->
          <Select-User-Modal ref="selectUserModal" @selectFinished="selectOK"></Select-User-Modal>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { deleteAction, postAction, getAction } from '@/api/manage'
import ZtSupplierModal from './modules/ZtSupplierModal'
import SelectUserModal from '@views/system/modules/SelectUserModal'

import { filterObj } from '@/utils/util'
import moment from 'moment'

export default {
  name: 'ZtSupplierList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtSupplierModal,
    SelectUserModal,
  },
  data() {
    return {
      disableMixinCreated: true,
      description: '供应商表管理页面',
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
          title: '供应商名称',
          align: 'center',
          dataIndex: 'name',
        },
        {
          title: '机台数量',
          align: 'center',
          dataIndex: 'jtNum',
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
        list: '/supplier/ztSupplier/list',
        list2: '/supplier/ztSupplier/getUserListBySupplierId',
        addUserRole: '/supplier/ztSupplier/linkSave',
        delete: '/supplier/ztSupplier/delete',
        delete2: '/supplier/ztSupplier/linkDelete',
        deleteBatch: '/supplier/ztSupplier/deleteBatch',
        exportXlsUrl: '/supplier/ztSupplier/exportXls',
        importExcelUrl: 'supplier/ztSupplier/importExcel',
      },
      rightcolval: 0,
      selectedRowKeys1: [],
      model1: {},
      model2: {},
      queryParam2: {},
      dataSource2: [],
      ipagination2: {
        current: 1,
        pageSize: 10,
        pageSizeOptions: ['10', '20', '30'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      isorter2: {
        column: 'createTime',
        order: 'desc',
      },
      filters2: {},
      loading2: false,
      selectedRowKeys2: [],
      selectionRows2: [],
      columns2: [
        {
          title: '用户账号',
          align: 'center',
          dataIndex: 'username',
          width: 120,
        },
        {
          title: '用户名称',
          align: 'center',
          width: 100,
          dataIndex: 'realname',
        },
        {
          title: '状态',
          align: 'center',
          width: 80,
          dataIndex: 'status_dictText',
        },

        {
          title: '操作',
          dataIndex: 'action',
          scopedSlots: { customRender: 'action' },
          align: 'center',
          width: 120,
        },
      ],
      superQueryParams2: '',
      // 高级查询拼接条件
      superQueryMatchType2: 'and',
      currentRoleId: '',
      dictOptions: {},
      superFieldList: [],
    }
  },
  activated() {
    this.loadData()
  },
  created() {
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    leftColMd() {
      return this.selectedRowKeys1.length === 0 ? 24 : 12
    },
    rightColMd() {
      return this.selectedRowKeys1.length === 0 ? 0 : 12
    },
  },
  methods: {
    customRow(record) {
      return {
        on: {
          click: () => {
            // 行点击时，联动表格选中效果
            this.selectedRowKeys = [record.id]
            this.selectionRows = [record]
            this.handleOpen(record)
          },
        },
      }
    },
    selectOK(data) {
      let params = {}
      params.supplierId = this.currentRoleId
      console.log('data', data)
      if (data.length > 0) {
        params.userIds = data.join(',')
      } else {
        return
      }
      // params.userIdList = []
      // for (var a = 0; a < data.length; a++) {
      //   params.userIdList.push(data[a])
      // }
      console.log(params)
      postAction(`${this.url.addUserRole}?supplierId=${params.supplierId}&userIds=${params.userIds}`).then((res) => {
        if (res.success) {
          this.loadData2()
          this.$message.success('操作成功')
        } else {
          this.$message.warning('操作失败')
          // this.$message.warning(res.message)
        }
      })
    },

    onSelectChange2(selectedRowKeys, selectionRows) {
      this.selectedRowKeys2 = selectedRowKeys
      this.selectionRows2 = selectionRows
      this.emitKey(selectedRowKeys)
    },
    onClearSelected2() {
      this.selectedRowKeys2 = []
      this.selectionRows2 = []
    },
    // 返回选中的主键
    emitKey(selectedRowKeys, selectionRows) {
      if (selectedRowKeys.length == 1) {
        let roleItem = selectionRows[0]
        this.$emit('getKey', roleItem)
      } else {
        this.$emit('getKey', '')
      }
    },

    getQueryParams2() {
      //获取查询条件
      let sqp = {}
      if (this.superQueryParams2) {
        sqp['superQueryParams'] = encodeURI(this.superQueryParams2)
        sqp['superQueryMatchType'] = this.superQueryMatchType2
      }
      var param = Object.assign(sqp, this.queryParam2, this.isorter2, this.filters2)
      param.field = this.getQueryField2()
      param.pageNo = this.ipagination2.current
      param.pageSize = this.ipagination2.pageSize
      return filterObj(param)
    },
    getQueryField2() {
      //TODO 字段权限控制
      var str = 'id,'
      this.columns2.forEach(function (value) {
        str += ',' + value.dataIndex
      })
      return str
    },
    handleEdit2: function (record) {
      this.$refs.modalForm2.title = '编辑'
      this.$refs.modalForm2.roleDisabled = true
      this.$refs.modalForm2.edit(record)
    },
    modalFormOk2() {
      // 新增/修改 成功时，重载列表
      this.loadData2()
    },
    loadData2(arg) {
      if (!this.url.list2) {
        this.$message.error('请设置url.list2属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination2.current = 1
      }
      if (this.currentRoleId === '') return
      let params = this.getQueryParams2() //查询条件
      // params.roleId = this.currentRoleId
      params.id = this.currentRoleId
      console.log('params', params)
      this.loading2 = true
      getAction(this.url.list2, params).then((res) => {
        if (res.success) {
          console.log('res', res)
          this.dataSource2 = res.result
          // this.ipagination2.total = res.result.total
        }
        this.loading2 = false
      })
    },
    handleDelete2: function (data) {
      if (!this.url.delete2) {
        this.$message.error('请设置url.delete2属性!')
        return
      }
      var that = this
      let params = {}
      params.supplierId = this.currentRoleId
      if (data.length > 0) {
        params.userIds = data.join(',')
      } else {
        return
      }
      postAction(`${this.url.delete2}?supplierId=${params.supplierId}&userIds=${params.userIds}`).then((res) => {
        // postAction(that.url.delete2, { supplierId: this.currentRoleId, userId: id }).then((res) => {
        if (res.success) {
          that.$message.success('操作成功')
          that.loadData2()
        } else {
          that.$message.warning('操作失败')
        }
      })
      // deleteAction(that.url.delete2, { roleId: this.currentRoleId, userId: id }).then((res) => {
      //   if (res.success) {
      //     that.$message.success(res.message)
      //     that.loadData2()
      //   } else {
      //     that.$message.warning(res.message)
      //   }
      // })
    },
    batchDel2: function () {
      if (!this.url.deleteBatch2) {
        this.$message.error('请设置url.deleteBatch2属性!')
        return
      }
      if (this.selectedRowKeys2.length <= 0) {
        this.$message.warning('请选择一条记录！')
        return
      } else {
        var ids = ''
        for (var a = 0; a < this.selectedRowKeys2.length; a++) {
          ids += this.selectedRowKeys2[a] + ','
        }
        var that = this
        console.log(this.currentDeptId)
        this.$confirm({
          title: '确认删除',
          content: '是否删除选中数据?',
          onOk: function () {
            deleteAction(that.url.deleteBatch2, { roleId: that.currentRoleId, userIds: ids }).then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                that.loadData2()
                that.onClearSelected()
              } else {
                that.$message.warning(res.message)
              }
            })
          },
        })
      }
    },
    searchQuery2() {
      this.loadData2(1)
    },
    searchReset2() {
      this.queryParam2 = {}
      this.loadData2(1)
    },
    handleTableChange2(pagination, filters, sorter) {
      //分页、排序、筛选变化时触发
      //TODO 筛选
      if (Object.keys(sorter).length > 0) {
        this.isorter2.column = sorter.field
        this.isorter2.order = 'ascend' == sorter.order ? 'asc' : 'desc'
      }
      this.ipagination2 = pagination
      this.loadData2()
    },
    hideUserList() {
      //this.rightcolval = 0
      this.selectedRowKeys1 = []
    },
    handleAddUserRole() {
      if (this.currentRoleId == '') {
        this.$message.error('请选择一个角色!')
      } else {
        this.$refs.selectUserModal.selectedRowKeys = []
        this.$refs.selectUserModal.selectedRows = []
        this.$refs.selectUserModal.visible = true
      }
    },
    handleOpen(record) {
      this.rightcolval = 1
      this.selectedRowKeys1 = [record.id]
      this.model1 = Object.assign({}, record)
      this.currentRoleId = record.id

      this.onClearSelected2()
      this.loadData2()
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'name', text: '供应商名称', dictCode: '' })
      fieldList.push({ type: 'int', value: 'jtNum', text: '机台数量', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>