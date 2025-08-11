<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    :bodyStyle="{
      height: 'calc(100vh - 100px)',
      overflowY: 'auto',
      padding: '0 24px'
    }"
    :dialog-style="{ top: '20px' }"
    @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="handleCancel"
    cancelText="关闭"
    :footer="null"
  >
    <div style="display: flex;justify-content: space-between;">
      <!-- :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" -->
      <a-table
        style="margin-top: 72px;"
        ref="table"
        size="middle"
        :scroll="{ x: true }"
        bordered
        rowKey="id"
        :columns="columns"
        :row-selection="rowSelection"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowClassName="rowClassName"
        class="j-table-force-nowrap"
        @change="handleTableChange"
        :customRow="customRowHandler"
      >
      </a-table>
      <div class="right-panel">
        <a-tabs :default-active-key="activeTabKey" @change="handleTabChange">
          <a-tab-pane key="1">
            <span slot="tab">
              未分类数据
              <!-- <a-badge :count="unclassifiedCount" :offset="[8, -2]" /> -->
            </span>
          </a-tab-pane>
          <a-tab-pane key="0">
            <span slot="tab">
              不识别
              <!-- <a-badge :count="unrecognizedCount" :offset="[8, -2]" /> -->
            </span>
          </a-tab-pane>
        </a-tabs>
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
          >
            <div style="display: flex;justify-content: center;" slot="tp" slot-scope="text, record">
              <div class="file_img">
                <span v-if="!record && !record" style="font-size: 12px;font-style: italic;">无图片</span>
                <!-- @click="lookPdf(getImgView(record.twoDFile))" -->
                <img
                  class="img"
                  @click="
                    $viewerApi({
                      images: [getImgView(record.tp)]
                    })
                  "
                  v-else
                  :src="getImgView(record.tp)"
                  height="100%"
                  alt=""
                  style=""
                />
              </div>
            </div>
            <span slot="hasSb" slot-scope="text, record">
              {{ text === '1' ? '是' : '否' }}
            </span>
            <span slot="action" slot-scope="text, record">
              <a @click="addWflToSelectedBmcl(record)">添加到选中分类</a>
              <a-divider type="vertical" />
              <a-popconfirm title="是否添加到不识别?" ok-text="Yes" cancel-text="No" @confirm="confirm(record)">
                <a>不识别</a>
              </a-popconfirm>
            </span>
          </a-table>
        </div>
      </div>
    </div>
  </j-modal>
</template>

<script>
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { getAction, putAction, httpAction } from '@api/manage'

export default {
  name: 'WflModal',
  mixins: [JeecgListMixin, mixinDevice],
  components: {},
  props: {
    type: {
      type: String,
      default: () => 'bmcl'
    },
    listUrl: {
      type: String,
      default: () => ''
    }
  },
  computed: {
    rowSelection() {
      return {
        type: 'radio',
        selectedRowKeys: this.selectedRowKeys,
        onChange: keys => {
          this.selectedRowKeys = keys
        }
      }
    },
    columns() {
      if (this.type === 'cl') {
        return [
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
            title: '材质类型',
            align: 'center',
            dataIndex: 'czlx'
          },
          {
            title: '材质名称',
            align: 'center',
            dataIndex: 'czmc'
          },
          {
            title: '关键词',
            align: 'center',
            dataIndex: 'keyWord'
          }
        ]
      } else {
        return [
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
            title: '表面处理类型',
            align: 'center',
            dataIndex: 'type'
          },
          {
            title: '表面处理名称',
            align: 'center',
            dataIndex: 'name'
          },
          {
            title: '关键词',
            align: 'center',
            dataIndex: 'keyWord'
          }
        ]
      }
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
            customRender: function(t, r, index) {
              return parseInt(index) + 1
            }
          },
          { title: '名称', width: 200, align: 'center', dataIndex: 'name' },
          { title: '图片地址', width: 100, align: 'center', dataIndex: 'tp', scopedSlots: { customRender: 'tp' } },
          { title: '是否识别', width: 50, align: 'center', dataIndex: 'hasSb', scopedSlots: { customRender: 'hasSb' } }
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
            customRender: function(t, r, index) {
              return parseInt(index) + 1
            }
          },
          // { title: '类型', align: 'center', dataIndex: 'type_dictText' },
          { title: '名称', width: 200, align: 'center', dataIndex: 'name' },
          { title: '图片地址', width: 100, align: 'center', dataIndex: 'tp', scopedSlots: { customRender: 'tp' } },
          { title: '是否识别', width: 50, align: 'center', dataIndex: 'hasSb', scopedSlots: { customRender: 'hasSb' } },
          {
            title: '操作',
            dataIndex: 'action',
            align: 'center',
            // fixed: 'right',
            width: 140,
            scopedSlots: { customRender: 'action' }
          }
        ]
      }
    }
  },
  data() {
    const mockData = []
    for (let i = 0; i < 20; i++) {
      mockData.push({
        key: i.toString(),
        title: `content${i + 1}`,
        description: `description of content${i + 1}`,
        disabled: false
      })
    }
    const oriTargetKeys = mockData.filter(item => +item.key % 3 > 1).map(item => item.key)
    return {
      title: '未分类数据',
      width: 1200,
      visible: false,
      disableSubmit: false,
      disableMixinCreated: true,
      // Tab相关状态
      activeTabKey: '1',
      // unclassifiedCount: 0,
      // unrecognizedCount: 0,
      // columns: [
      //   {
      //     title: '#',
      //     dataIndex: '',
      //     key: 'rowIndex',
      //     width: 60,
      //     align: 'center',
      //     customRender: function(t, r, index) {
      //       return parseInt(index) + 1
      //     }
      //   },
      //   {
      //     title: '表面处理类型',
      //     align: 'center',
      //     dataIndex: 'type'
      //   },
      //   {
      //     title: '表面处理名称',
      //     align: 'center',
      //     dataIndex: 'name'
      //   },
      //   {
      //     title: '关键词',
      //     align: 'center',
      //     dataIndex: 'keyWord'
      //   }
      // ],
      url: {
        list: this.listUrl,
        // 不识别接口
        list2: '/ZtLxbm/ztLxbm/list'
      },
      // 别名相关状态（用于根据表格行拉取并驱动右侧穿梭框）
      aliasMainId: null,
      aliasLoading: false,
      aliasData: [],
      aliasPagination: { current: 1, pageSize: 10, total: 0 },

      // 穿梭框数据
      mockData,
      targetKeys: [],
      selectedKeys: [],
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
        total: 0
      }
    }
  },
  methods: {
    confirm(record) {
      console.log('record', record)
      const payload = { ...record, hasSb: '0' }
      httpAction('/ZtLxbm/ztLxbm/edit', payload, 'put')
        .then(res => {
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
    // Tab切换处理
    handleTabChange(activeKey) {
      this.activeTabKey = activeKey
      // 重置分页到第一页
      this.wflPagination.current = 1
      // 根据tab重新加载数据
      this.getWflList(1)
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
      const payload = { ...aliasRecord, mainId: target.id }
      httpAction('/ZtLxbm/ztLxbm/edit', payload, 'put')
        .then(res => {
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
    handleChange(nextTargetKeys, direction, moveKeys) {
      this.targetKeys = nextTargetKeys
    },
    handleSelectChange(sourceSelectedKeys, targetSelectedKeys) {
      this.selectedKeys = [...sourceSelectedKeys, ...targetSelectedKeys]
    },
    // 表格行事件：点击行 -> 触发 review
    customRowHandler(record) {
      return {
        on: {
          click: () => {
            // 行点击时，联动表格选中效果
            this.selectedRowKeys = [record.id]
            this.selectionRows = [record]
            // this.onRowClick(record)
          }
        }
      }
    },

    init() {
      this.selectionRows = []
      this.selectedRowKeys = []
      this.activeTabKey = '1' // 重置到第一个tab
      this.loadData()
      this.getWflList(1)
      this.visible = true
    },
    getWflList(pageNo = 1) {
      const params = {
        pageNo: Number(pageNo || this.wflPagination.current || 1),
        pageSize: Number(this.wflPagination.pageSize || 10),
        type: this.type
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
      getAction(apiUrl, params)
        .then(res => {
          if (res && res.success) {
            const result = res.result || {}
            const list = result.records || result || []
            this.wflData = Array.isArray(list) ? list : []

            // 设置分页
            this.wflPagination = {
              ...this.wflPagination,
              current: result.current || pageNo,
              total: result.total || this.wflData.length || 0
            }
            console.log('wflPagination', this.wflPagination)
            console.log('wflData', this.wflData)
            console.log('activeTabKey', this.activeTabKey)
          } else {
            this.wflData = []
            if (res && res.message) this.$message.warning(res.message)
          }
        })
        .catch(err => {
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
    }
  }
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
  width: 60%;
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
