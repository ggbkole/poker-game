<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    :bodyStyle="{
      height: 'calc(100vh - 100px)',
      overflowY: 'auto',
      padding: '0 24px',
    }"
    :dialog-style="{ top: '20px' }"
    @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="handleCancel"
    cancelText="关闭"
    :footer="null"
  >
    <div style="display: flex; justify-content: space-between">
      <div style="padding-top: 20px; width: 43%">
        <div style="display: flex; justify-content: space-between; gap: 12px">
          <j-dict-select-tag
            v-if="dictCodeName"
            style="flex: 1"
            type="list"
            v-model="queryParam[dictCodeValue]"
            :dictCode="dictCodeName"
            placeholder="请选择类型"
          />
          <a-input style="flex: 1" placeholder="输入关键词模糊查询" v-model="queryParam[keyWord]"></a-input>
          <a-button icon="search" @click="loadData(1)"> 搜索 </a-button>
        </div>

        <a-table
          style="margin-top: 18px"
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :columns="columns"
          :dataSource="paginatedDataSource"
          :pagination="frontendPagination"
          :loading="loading"
          :rowClassName="rowClassName"
          class="j-table-force-nowrap"
          @change="handleFrontendTableChange"
          :rowSelection="{ selectedRowKeys: selectedRowKeys, type: 'radio' }"
          :customRow="customRow"
        >
        </a-table>
      </div>
      <div class="right-panel">
        <!-- :key="activeTabKey" -->
        <div style="display: flex; justify-content: space-between; align-items: center; gap: 10%">
          <a-tabs style="flex: 1" :animated="false" :default-active-key="activeTabKey" @change="handleTabChange">
            <a-tab-pane key="1">
              <span slot="tab"> 未分类数据 </span>
            </a-tab-pane>
            <a-tab-pane key="0">
              <span slot="tab"> 不识别 </span>
            </a-tab-pane>
          </a-tabs>
          <a-button v-if="activeTabKey === '1'" @click="handleExportXls"> 导出 </a-button>
        </div>
        <div class="table-container">
          <a-table
            ref="table"
            size="middle"
            :scroll="{ x: true }"
            bordered
            rowKey="id"
            :columns="aliasColumns"
            :dataSource="wflData"
            :pagination="wflPagination"
            :loading="aliasLoading"
            class="j-table-force-nowrap"
            @change="handleTableChange2"
            :customRow="customRow2"
          >
            <div style="display: flex; justify-content: center" slot="tp" slot-scope="text, record">
              <div class="file_img">
                <span v-if="!record.tp" style="font-size: 12px; font-style: italic">无图片</span>
                <!-- @click="lookPdf(getImgView(record.twoDFile))" -->
                <img
                  v-else
                  class="img"
                  @click="
                    $viewerApi({
                      images: [getImgView(record.tp)],
                    })
                  "
                  :src="getImgView(record.tp)"
                  height="100%"
                  alt=""
                  style=""
                />
              </div>
            </div>
            <!-- <j-ellipsis :value="text" :length="textMaxLength"></j-ellipsis> -->
            <template slot="name" slot-scope="text, record">
              <j-ellipsis :value="text" :length="10"></j-ellipsis>
            </template>
            <span slot="hasSb" slot-scope="text, record">
              {{ text === '1' ? '是' : '否' }}
            </span>
            <span slot="action" slot-scope="text, record">
              <template v-if="activeTabKey === '1'">
                <a @click="addWflToSelectedBmcl(record)">添加到选中分类</a>
                <a-divider type="vertical" />
                <a-popconfirm title="是否添加到不识别?" ok-text="是" cancel-text="否" @confirm="confirm(record)">
                  <a>不识别</a>
                </a-popconfirm>
                <a-divider type="vertical" />
                <a-popconfirm title="是否删除该数据?" ok-text="是" cancel-text="否" @confirm="deleteItem(record)">
                  <a>删除</a>
                </a-popconfirm>
              </template>
              <template v-else-if="activeTabKey === '0'">
                <a-popconfirm title="是否删除该数据?" ok-text="是" cancel-text="否" @confirm="deleteItem(record)">
                  <a>删除</a>
                </a-popconfirm>
              </template>
            </span>
            <!-- <span slot="action" slot-scope="text, record" v-if="activeTabKey === '0'">
              <a-popconfirm title="是否删除该数据?" ok-text="是" cancel-text="否" @confirm="deleteItem(record)">
                <a>删除</a>
              </a-popconfirm>
            </span> -->
          </a-table>
        </div>
      </div>
    </div>
  </j-modal>
</template>

<script>
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, putAction, httpAction, deleteAction, downFile } from '@api/manage'
export default {
  name: 'WflModal',
  mixins: [JeecgListMixin, mixinDevice],
  components: {},
  props: {
    type: {
      type: String,
      default: () => 'bmcl',
    },
    listUrl: {
      type: String,
      default: () => '',
    },
    keyWord: {
      type: String,
      default: () => 'name',
    },
    dictCodeName: {
      type: String,
      default: () => '',
    },
    dictCodeValue: {
      type: String,
      default: () => '',
    },
  },
  computed: {
    columns() {
      return this.columnsMap[this.type]
    },
    // 前端分页数据
    paginatedDataSource() {
      const { current, pageSize } = this.frontendPagination
      const start = (current - 1) * pageSize
      const end = start + pageSize
      return this.allDataSource.slice(start, end)
    },
    // 根据不同tab显示不同的右侧表格列配置
    aliasColumns() {
      if (this.activeTabKey === '0') {
        // 不识别tab - 使用aliasColumns2配置（无操作列）
        return [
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
          { title: '名称', width: 170, align: 'center', dataIndex: 'name', scopedSlots: { customRender: 'name' } },
          { title: '图纸', width: 80, align: 'center', dataIndex: 'tp', scopedSlots: { customRender: 'tp' } },
          { title: '是否识别', width: 50, align: 'center', dataIndex: 'hasSb', scopedSlots: { customRender: 'hasSb' } },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            // fixed: 'right',
            width: 140,
            scopedSlots: { customRender: 'action' },
          },
        ]
      } else {
        // 未分类数据tab - 使用原aliasColumns配置（有操作列）
        return [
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
          // { title: '类型', align: 'center', dataIndex: 'type_dictText' },
          { title: '名称', width: 200, align: 'center', dataIndex: 'name', scopedSlots: { customRender: 'name' } },
          { title: '图纸', width: 100, align: 'center', dataIndex: 'tp', scopedSlots: { customRender: 'tp' } },
          { title: '是否识别', width: 50, align: 'center', dataIndex: 'hasSb', scopedSlots: { customRender: 'hasSb' } },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            // fixed: 'right',
            width: 140,
            scopedSlots: { customRender: 'action' },
          },
        ]
      }
    },
  },
  data() {
    return {
      title: '未分类数据',
      width: 1300,
      visible: false,
      disableSubmit: false,
      disableMixinCreated: true,
      // 前端分页相关数据
      allDataSource: [], // 存储所有数据
      frontendPagination: {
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
      fileTypeMap: {
        cl: '材料成本-',
        bmcl: '表面处理成本-',
        rcl: '热处理成本-',
      },
      columnsMap: {
        cl: [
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
            title: '材质类型',
            align: 'center',
            dataIndex: 'czlx',
            customRender: (text) => {
              return <JEllipsis value={text} length={10} />
            },
          },
          {
            title: '材质名称',
            align: 'center',
            dataIndex: 'czmc',
            customRender: (text) => {
              return <JEllipsis value={text} length={10} />
            },
          },
          {
            title: '相似度',
            align: 'center',
            dataIndex: 'xsd',
            customRender: (text) => {
              return text > 0 ? (text * 100).toFixed(2) + '%' : '0%'
            },
          },

          // {
          //   title: '关键词',
          //   align: 'center',
          //   dataIndex: 'keyWord',
          //   customRender: text => {
          //     return <JEllipsis value={text} length={10} />
          //   }
          // }
        ],
        bmcl: [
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
            title: '表面处理类型',
            align: 'center',
            dataIndex: 'type',
            customRender: (text) => {
              return <JEllipsis value={text} length={10} />
            },
          },
          {
            title: '表面处理名称',
            align: 'center',
            dataIndex: 'name',
            customRender: (text) => {
              return <JEllipsis value={text} length={10} />
            },
          },
          {
            title: '相似度',
            align: 'center',
            dataIndex: 'xsd',
            customRender: (text) => {
              return text > 0 ? (text * 100).toFixed(2) + '%' : '0%'
            },
          },
          // {
          //   title: '关键词',
          //   align: 'center',
          //   dataIndex: 'keyWord'
          // }
        ],
        rcl: [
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
            title: '热处理类型',
            align: 'center',
            dataIndex: 'type',
            customRender: (text) => {
              return <JEllipsis value={text} length={10} />
            },
          },
          {
            title: '关键词',
            align: 'center',
            dataIndex: 'keyWord',
            customRender: (text) => {
              return <JEllipsis value={text} length={10} />
            },
          },
          {
            title: '相似度',
            align: 'center',
            dataIndex: 'xsd',
            customRender: (text) => {
              return text > 0 ? (text * 100).toFixed(2) + '%' : '0%'
            },
          },
          // {
          //   title: '关键词',
          //   align: 'center',
          //   dataIndex: 'keyWord'
          // }
        ],
      },
      // Tab相关状态
      activeTabKey: '1',
      form: {},
      url: {
        list: this.listUrl,
        // 不识别接口
        list2: '/ZtLxbm/ztLxbm/list',
      },
      // 别名相关状态（用于根据表格行拉取并驱动右侧穿梭框）
      aliasMainId: null,
      aliasLoading: false,
      aliasData: [],
      aliasPagination: { current: 1, pageSize: 10, total: 0 },
      disabled: false,
      wflData: [],
      wflPagination: {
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
    }
  },
  methods: {
    customRow(record) {
      return {
        on: {
          click: () => {
            // 行点击时，联动表格选中效果
            this.selectedRowKeys = [record.id]
            this.selectionRows = [record]
          },
        },
      }
    },
    customRow2(record) {
      return {
        on: {
          click: () => {
            console.log('record', record.name)
            this.queryParam[this.keyWord] = record.name
            this.loadData(1)
            // 行点击时，联动表格选中效果
            // this.selectedRowKeys = [record.id]
            // this.selectionRows = [record]
          },
        },
      }
    },
    // 前端分页处理方法
    handleFrontendTableChange(pagination, filters, sorter) {
      console.log('前端分页变化:', pagination)
      this.frontendPagination = {
        ...this.frontendPagination,
        current: pagination.current,
        pageSize: pagination.pageSize,
      }
    },
    // 重写loadData方法，改为前端分页
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      // 加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.frontendPagination.current = 1
      }

      // 获取查询参数，但不包含分页参数（前端分页不需要传递给后端）
      const params = { ...this.queryParam }
      if (this.dictCodeValue && this.queryParam[this.dictCodeValue]) {
        params[this.dictCodeValue] = this.queryParam[this.dictCodeValue]
      }
      if (this.keyWord && this.queryParam[this.keyWord]) {
        params[this.keyWord] = this.queryParam[this.keyWord]
      }

      this.loading = true
      getAction(this.url.list, params)
        .then((res) => {
          if (res.success) {
            // 将所有数据存储到allDataSource中
            this.allDataSource = res.result.records || res.result || []
            // 更新前端分页的总数
            this.frontendPagination.total = this.allDataSource.length
            console.log('前端分页 - 总数据:', this.allDataSource.length)
          } else {
            this.allDataSource = []
            this.frontendPagination.total = 0
            if (res.message) this.$message.warning(res.message)
          }
        })
        .catch((err) => {
          console.error('获取数据失败:', err)
          this.allDataSource = []
          this.frontendPagination.total = 0
          this.$message.error('获取数据失败')
        })
        .finally(() => {
          this.loading = false
        })
    },
    confirm(record) {
      console.log('record', record)
      const payload = { ...record, hasSb: '0' }
      httpAction('/ZtLxbm/ztLxbm/edit', payload, 'put')
        .then((res) => {
          if (res && res.success) {
            this.$message.success('添加成功')
            // 重新获取当前tab的数据
            this.getWflList(1)
          } else {
            this.$message.warning((res && res.message) || '添加失败')
          }
        })
        .catch(() => this.$message.error('请求失败'))
    },
    deleteItem(record) {
      deleteAction('ZtLxbm/ztLxbm/delete', { id: record.id }).then((res) => {
        if (res.success) {
          // 重新获取当前tab的数据
          this.$message.success('删除成功')
          this.handleTableChange2(this.wflPagination)
        } else {
          this.$message.warning((res && res.message) || '删除失败')
        }
      })
    },
    // Tab切换处理
    handleTabChange(activeKey) {
      this.activeTabKey = activeKey
      // 重置分页到第一页
      this.wflPagination.current = 1
      // 根据tab重新加载数据
      this.getWflList(1)
      // requestAnimationFrame(() => this.getWflList(1))
      // this.$nextTick(() => {
      //   this.getWflList(1)
      // })
    },

    handleTableChange2(pagination) {
      const cur = Number((pagination && pagination.current) || this.wflPagination.current || 1)
      const size = Number((pagination && pagination.pageSize) || this.wflPagination.pageSize || 10)
      this.wflPagination = { ...this.wflPagination, current: cur, pageSize: size }
      this.getWflList(cur)
    },
    addWflToSelectedBmcl(aliasRecord) {
      if (!aliasRecord || !aliasRecord.id) {
        this.$message.warning('无效的别名记录')
        return
      }
      // // 取主表当前选中项
      if (!this.selectionRows || this.selectionRows.length === 0) {
        this.$message.warning('请先在列表中选择一行作为目标')
        return
      }
      const target = this.selectionRows[0]
      if (!target.id) {
        this.$message.warning('目标记录缺少ID')
        return
      }
      // this.$message.success('成功')
      const payload = { ...aliasRecord, mainId: target.id }
      httpAction('/ZtLxbm/ztLxbm/edit', payload, 'put')
        .then((res) => {
          if (res && res.success) {
            this.$message.success('添加成功')
            // 重新获取当前tab的数据
            this.getWflList(1)
          } else {
            this.$message.warning((res && res.message) || '添加失败')
          }
        })
        .catch(() => this.$message.error('请求失败'))
    },
    rowClassName(record) {
      return this.selectedRowKeys.includes(record.key) ? 'my-selected-row' : ''
    },

    init() {
      this.queryParam = {}
      this.selectionRows = []
      this.selectedRowKeys = []
      this.activeTabKey = '1' // 重置到第一个tab
      // 重置前端分页
      this.frontendPagination.current = 1
      this.allDataSource = []
      this.loadData()
      this.getWflList(1)
      this.visible = true
    },
    getWflList(pageNo = 1) {
      this.wflData = []
      const params = {
        pageNo: Number(pageNo || this.wflPagination.current || 1),
        pageSize: Number(this.wflPagination.pageSize || 10),
        type: this.type,
      }

      // 根据当前选中的tab选择不同的接口
      let apiUrl = '/ZtLxbm/ztLxbm/wflList' // 默认接口（未分类数据）
      if (this.activeTabKey === '0') {
        // 不识别数据使用 list2 接口
        apiUrl = this.url.list2
        params.hasSb = '0'
      } else {
        // 未分类数据添加过滤条件
        params.hasSb = '1'
      }

      this.aliasLoading = true
      getAction(apiUrl + '?column=createTime&order=desc', params)
        .then((res) => {
          if (res && res.success) {
            const result = res.result || {}
            const list = result.records || result || []
            this.wflData = Array.isArray(list) ? list : []

            // 设置分页
            this.wflPagination = {
              ...this.wflPagination,
              current: result.current || pageNo,
              total: result.total || this.wflData.length || 0,
            }
            console.log('wflPagination', this.wflPagination)
            console.log('wflData', this.wflData)
            console.log('activeTabKey', this.activeTabKey)
          } else {
            this.wflData = []
            if (res && res.message) this.$message.warning(res.message)
          }
        })
        .catch((err) => {
          console.error('获取数据失败:', err)
          this.wflData = []
          this.$message.error('获取数据失败')
        })
        .finally(() => {
          this.aliasLoading = false
        })
    },
    add() {
      this.visible = true
      this.loadData()
    },
    edit(record) {
      this.visible = true
    },
    close() {
      this.$emit('close')
      this.visible = false
    },
    handleOk() {
      this.$refs.realForm.submitForm()
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
    },
    handleCancel() {
      this.close()
    },
    // 导出功能
    handleExportXls() {
      const fileName = this.activeTabKey === '0' ? '不识别数据' : '未分类数据'

      // 构建导出参数
      const params = {
        type: this.type,
        hasSb: this.activeTabKey,
        exportFields: 'type,name',
        column: 'createTime',
        order: 'desc',
      }

      console.log('导出参数', params)

      downFile('/ZtLxbm/ztLxbm/wflExportXls', params, 'get')
        .then((data) => {
          if (!data) {
            this.$message.warning('文件下载失败')
            return
          }

          if (typeof window.navigator.msSaveBlob !== 'undefined') {
            window.navigator.msSaveBlob(new Blob([data], { type: 'application/vnd.ms-excel' }), fileName + '.xls')
          } else {
            let url = window.URL.createObjectURL(new Blob([data], { type: 'application/vnd.ms-excel' }))
            let link = document.createElement('a')
            link.style.display = 'none'
            link.href = url
            link.setAttribute('download', this.fileTypeMap[this.type] + fileName + '.xls')
            document.body.appendChild(link)
            link.click()
            document.body.removeChild(link) // 下载完成移除元素
            window.URL.revokeObjectURL(url) // 释放掉blob对象
          }
        })
        .catch((error) => {
          console.error('导出失败:', error)
          this.$message.error('导出失败')
        })
    },
  },
}
</script>

<style scoped>
.my-selected-row {
  background-color: #e6f7ff !important;
}
.file_img {
  width: 2vw;
  height: 2vw;
}
.file_img > img {
  width: 100%;
  height: 100%;
  /* border-radius: 10px; */
}

/* Tab相关样式 */
.ant-tabs-tab {
  position: relative;
}

.ant-badge {
  margin-left: 8px;
}

/* 右侧表格区域样式 */
.right-panel {
  width: 55%;
  padding-left: 16px;
}

/* 表格容器样式 */
.table-container {
  /* margin-top: 8px;
  border: 1px solid #f0f0f0;
  border-radius: 6px; */
}

/* 加载状态样式 */
.loading-container {
  /* text-align: center;
  padding: 20px;
  color: #999; */
}
</style>
