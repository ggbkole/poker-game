<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit } }"
    @cancel="handleCancel"
    cancelText="关闭"
  >
    <div style="display: flex;justify-content: space-between;">
      <!-- :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }" -->
      <a-table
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
      <div style="width: 50%;">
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
          <span slot="action" slot-scope="text, record">
            <a @click="addWflToSelectedBmcl(record)">添加到选中分类</a>
          </span>
        </a-table>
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
      aliasColumns: [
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
        { title: '名称', align: 'center', dataIndex: 'name' },
        { title: '图片地址', align: 'center', dataIndex: 'tp', scopedSlots: { customRender: 'tp' } },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          //   fixed: 'right',
          //   width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: this.listUrl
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
      console.log(1111111111111111111)
      console.log('targetKeys: ', nextTargetKeys)
      console.log('direction: ', direction)
      console.log('moveKeys: ', moveKeys)
    },
    handleSelectChange(sourceSelectedKeys, targetSelectedKeys) {
      this.selectedKeys = [...sourceSelectedKeys, ...targetSelectedKeys]
      console.log('sourceSelectedKeys: ', sourceSelectedKeys)
      console.log('targetSelectedKeys: ', targetSelectedKeys)
    },
    handleScroll(direction, e) {
      console.log('direction:', direction)
      console.log('target:', e.target)
    },
    handleDisable(disabled) {
      this.disabled = disabled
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
      this.loadData()
      //   this.fetchAliasList(1)
      this.getWflList(1)
      this.visible = true
    },
    getWflList(pageNo = 1) {
      const params = {
        pageNo: Number(pageNo || this.wflPagination.current || 1),
        pageSize: Number(this.wflPagination.pageSize || 10),
        type: this.type
        // type: 'rcl'
        // type: 'cl'
      }
      getAction('/ZtLxbm/ztLxbm/wflList', params)
        .then(res => {
          if (res && res.success) {
            const result = res.result || {}
            const list = result.records || result || []
            this.wflData = Array.isArray(list) ? list : []
            // 设置分页
            this.wflPagination = {
              ...this.wflPagination,
              current: result.current,
              total: result.total || this.wflData.length || 0
            }
            console.log('wflPagination', this.wflPagination)
            console.log('wflData', this.wflData)
          } else {
            this.wflData = []
            if (res && res.message) this.$message.warning(res.message)
          }
        })
        .finally(() => {})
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
  width: 8vw;
  height: 8vw;
}
.file_img > img {
  width: 100%;
  height: 100%;
  border-radius: 10px;
}
</style>
