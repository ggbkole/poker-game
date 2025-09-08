<template>
  <a-card :bordered="false" style="min-height: 100%">
    <!-- 操作按钮区域 -->
    <div class="operator" v-if="!Reuse">
      <div class="table-operator">
        <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
        <a-button type="primary" icon="download" @click="handleExportXls('表面处理成本')">导出</a-button>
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
        <a-button type="primary" @click="handleUnClassified">未分类别名数据</a-button>
        <a-dropdown v-if="selectedRowKeys.length > 0">
          <a-menu slot="overlay">
            <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item>
          </a-menu>
          <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
        </a-dropdown>
      </div>
      <div class="right">
        <a-button type="primary" @click="handleSetting">配置</a-button>
      </div>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-warning" style="margin-bottom: 16px">
        <div class="Cost_tips">
          <p>规则：</p>
          <p style="padding-left: 10px">
            <span class="Cost_label">优先：</span>
            <span class="Cost_bold"> 按面积核算的成本单价(元/dm²)</span> 有值按照这个算
          </p>
          <p style="padding-left: 10px">
            <span class="Cost_label">其次：</span>
            毛重 > 配置的重量按 <span class="Cost_bold">按重量核算的成本单价(元/kg)</span>
          </p>
          <p style="padding-left: 10px">
            <span class="Cost_label">否则：</span>
            按照
            <span class="Cost_bold">按数量核算的成本单价（元/件）</span>算
          </p>
        </div>
        <!-- <i class="anticon anticon-warning-circle ant-alert-icon"></i> 已选择
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a> -->
      </div>

      <div
        class="ant-alert ant-alert-info"
        style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
      >
        <div class="info-left" style="display: flex; flex: 1">
          <j-input style="width: 20%; margin-right: 10px" placeholder="模糊查询" v-model="queryParam.name"></j-input>
          <a-button type="primary" @click="loadData(1)">查询</a-button>
          <a-button style="margin-left: 8px" @click="searchReset">重置</a-button>
        </div>
        <div class="info-right">
          <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
          <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
          >项
          <a style="margin-left: 24px" @click="onClearSelected">清空</a>
        </div>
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
        :rowSelection="rowSelection"
        class="j-table-force-nowrap"
        @change="handleTableChange"
        :customRow="rowClick"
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
        <template slot="name" slot-scope="text, record">
          <a-tooltip :destroyTooltipOnHide="true" :mouseEnterDelay="0.5">
            <template slot="title"
              ><span v-if="aliasDataText">
                {{ aliasDataText }}
              </span>
            </template>
            <div @mouseenter="tooltipReview(record)">{{ text }}</div>
          </a-tooltip>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="review(record)">查看别名</a>
              </a-menu-item>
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

    <zt-bmcl-modal ref="modalForm" @ok="modalFormOk"></zt-bmcl-modal>
    <WflModal listUrl="/ZtBmcl/ztBmcl/xsdQuery" type="bmcl" keyWord="name" ref="wflModalRef"></WflModal>
    <!-- 配置页面 -->
    <a-modal v-model="visible" title="编辑" @ok="submit">
      <div class="input-group">
        重量
        <a-input-number size="large" :step="1" style="width: 100px" id="inputNumber" v-model="formData.zl" :min="0" />
        (kg)， 按照重量计算
      </div>
    </a-modal>

    <!-- 查看别名列表（抽屉） -->
    <div v-if="aliasVisible">
      <a-drawer
        title="别名列表"
        placement="right"
        :width="800"
        :closable="true"
        :visible="aliasVisible"
        @close="aliasVisible = false"
        :destroyOnClose="true"
      >
        <a-button type="primary" @click="handleAddAlias" style="margin-bottom: 10px">新增</a-button>
        <a-table
          :columns="aliasColumns"
          :dataSource="aliasData"
          :loading="aliasLoading"
          rowKey="id"
          size="small"
          :pagination="aliasPagination"
          bordered
          @change="handleAliasTableChange"
        >
          <template slot="name" slot-scope="text, record">
            <div v-if="editingRecord && editingRecord.id === record.id">
              <a-input
                v-model="editingName"
                @blur="saveNameEdit(record)"
                @pressEnter="saveNameEdit(record)"
                ref="nameInput"
                size="small"
              />
            </div>
            <div v-else @click="startNameEdit(record)" style="cursor: pointer; padding: 4px">
              {{ record.name }}
            </div>
          </template>
          <template slot="aliasAction" slot-scope="text, record">
            <a @click="removeAlias(record)">删除</a>
          </template>
        </a-table>
      </a-drawer>
    </div>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtBmclModal from './modules/ZtBmclModal'
import WflModal from './modules/WflModal'
import { getAction, putAction, httpAction, deleteAction } from '@api/manage'
import { whiteName } from '@/utils/util'
import { debounce } from 'lodash-es'
export default {
  name: 'ZtBmclList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtBmclModal,
    WflModal,
  },
  props: {
    Reuse: {
      type: Boolean,
      default: () => false,
    },
  },
  data() {
    return {
      whiteName,
      description: '表面处理成本管理页面',
      // 表头
      columnsDefault: [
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
        },
        {
          title: '表面处理名称',
          align: 'center',
          dataIndex: 'name',
          scopedSlots: { customRender: 'name' },
        },
        {
          title: '关键词',
          align: 'center',
          dataIndex: 'keyWord',
        },
        {
          title: '按面积核算的成本单价(元/dm²)',
          align: 'center',
          dataIndex: 'mjdj',
        },
        {
          title: '按重量核算的成本单价(元/kg)',
          align: 'center',
          dataIndex: 'zldj',
        },
        {
          title: '按数量核算的成本单价(元/件）',
          align: 'center',
          dataIndex: 'sldj',
        },
        {
          title: '最低消费',
          align: 'center',
          dataIndex: 'zdxf',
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
        list: '/ZtBmcl/ztBmcl/list',
        delete: '/ZtBmcl/ztBmcl/delete',
        deleteBatch: '/ZtBmcl/ztBmcl/deleteBatch',
        exportXlsUrl: '/ZtBmcl/ztBmcl/exportXls',
        importExcelUrl: 'ZtBmcl/ztBmcl/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      visible: false,
      defaultForm: {},
      formData: {
        zl: '',
      },
      aliasVisible: false,
      aliasLoading: false,
      aliasData: [],
      aliasDataText: '',
      aliasMainId: '',
      // 编辑名称相关状态
      editingRecord: null,
      editingName: '',
      aliasPagination: {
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
      aliasColumns: [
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
        { title: '名称', align: 'center', dataIndex: 'name', scopedSlots: { customRender: 'name' } },

        { title: '操作', align: 'center', dataIndex: 'aliasAction', scopedSlots: { customRender: 'aliasAction' } },
      ],
    }
  },
  created() {
    this.loadCodeData()
    this.searchCode()
    this.getSuperFieldList()
    // 创建防抖版本的tooltipReview方法
    this.debouncedTooltipReview = debounce(this.tooltipReviewHandler, 300)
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
      return {
        selectedRowKeys: this.selectedRowKeys,
        onChange: this.onSelectChange,
      }
    },
    columns() {
      if (this.Reuse) {
        return this.columnsDefault.filter((item) => item.dataIndex !== 'action')
      }
      return this.columnsDefault
    },
  },
  methods: {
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
    handleAddAlias() {
      httpAction(
        '/ZtLxbm/ztLxbm/add',
        {
          type: 'bmcl',
          mainId: this.aliasMainId,
        },
        'post'
      )
        .then((res) => {
          if (res.success) {
            this.$message.success(res.message)
            // 重新加载列表
            this.fetchAliasList(1).then(() => {
              // 新增成功后，找到新记录并自动进入编辑模式
              if (this.aliasData && this.aliasData.length > 0) {
                let newRecord = null
                // 如果没找到，则取第一条（通常新增的记录会排在前面）
                if (!newRecord) {
                  newRecord = this.aliasData[0]
                }

                if (newRecord) {
                  this.$nextTick(() => {
                    this.startNameEdit(newRecord)
                  })
                }
              }
            })
          } else {
            this.$message.warning(res.message)
          }
        })
        .finally(() => {})
    },
    removeAlias(row) {
      const that = this
      this.$confirm({
        title: '确认删除',
        content: '是否删除选中数据?',
        onOk: function () {
          deleteAction('/ZtLxbm/ztLxbm/deleteBatch', { ids: row.id })
            .then((res) => {
              if (res.success) {
                //重新计算分页问题
                that.fetchAliasList(1)
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {})
        },
      })
    },
    // 打开未分类弹窗并加载数据
    handleUnClassified() {
      this.$refs.wflModalRef.init()
    },
    tooltipReview(record, visible) {
      console.log('visible', visible)
      // 调用防抖版本的方法
      this.debouncedTooltipReview(record)
    },
    tooltipReviewHandler(record) {
      this.aliasMainId = record && record.id
      this.aliasPagination.current = 1
      this.fetchAliasList(1, 100)
    },
    review(record) {
      this.aliasVisible = true
      this.aliasLoading = true
      this.aliasMainId = record && record.id
      this.aliasPagination.current = 1
      this.fetchAliasList(1)
    },
    fetchAliasList(pageNo, pageSize) {
      if (!this.aliasMainId) {
        this.aliasData = []
        this.aliasPagination = { ...this.aliasPagination, total: 0 }
        this.aliasLoading = false
        return Promise.resolve()
      }
      this.aliasLoading = true
      const params = {
        pageNo: Number(pageNo || this.aliasPagination.current || 1),
        pageSize: Number(pageSize || this.aliasPagination.pageSize || 10),
        mainId: this.aliasMainId,
      }
      return getAction('/ZtLxbm/ztLxbm/list?column=createTime&order=desc', params)
        .then((res) => {
          if (res && res.success) {
            const result = res.result || {}
            const list = result.records || result || []
            this.aliasData = Array.isArray(list) ? list : []
            this.aliasDataText = this.aliasData.map((item) => item.name).join(',')
            this.aliasPagination = {
              ...this.aliasPagination,
              current: result.current,
              total: result.total || this.aliasData.length || 0,
            }
          } else {
            this.aliasData = []
            if (res && res.message) this.$message.warning(res.message)
          }
        })
        .finally(() => {
          this.aliasLoading = false
        })
    },

    // 别名表格分页、排序切换
    handleAliasTableChange(pagination) {
      const cur = Number((pagination && pagination.current) || this.aliasPagination.current || 1)
      const size = Number((pagination && pagination.pageSize) || this.aliasPagination.pageSize || 10)
      this.aliasPagination = { ...this.aliasPagination, current: cur, pageSize: size }
      this.fetchAliasList(cur)
    },

    // 开始编辑名称
    startNameEdit(record) {
      this.editingRecord = record
      this.editingName = record.name
      this.$nextTick(() => {
        if (this.$refs.nameInput) {
          this.$refs.nameInput.focus()
        }
      })
    },

    // 保存名称编辑
    saveNameEdit(record) {
      if (this.editingName && this.editingName.trim() === '') {
        this.$message.warning('名称不能为空')
        this.editingName = record.name
        this.editingRecord = null
        return
      }

      if (this.editingName === record.name) {
        this.editingRecord = null
        return
      }

      const payload = {
        id: record.id,
        name: this.editingName.trim(),
      }

      putAction('/ZtLxbm/ztLxbm/edit', payload)
        .then((res) => {
          if (res && res.success) {
            this.$message.success('名称修改成功')
            // 更新本地数据
            record.name = this.editingName.trim()
            this.editingRecord = null
          } else {
            this.$message.warning((res && res.message) || '修改失败')
            this.editingName = record.name
            this.editingRecord = null
          }
        })
        .catch(() => {
          this.$message.error('请求失败')
          this.editingName = record.name
          this.editingRecord = null
        })
    },

    loadCodeData() {
      let getUrl = '/variableRescord/sysVariableRecord/queryByCode?code=bmcl'
      getAction(getUrl).then((res) => {
        if (res.success && res.result) {
          console.log('res-----------------', res)
          let data = res.result
          let obj = JSON.parse(data.json)
          this.formData = obj
          console.log('this.formData', this.formData)
        }
      })
    },
    searchCode() {
      // 携带参数查询
      let getUrl =
        '/variableRescord/sysVariableRecord/list?_t=1749786690&superQueryParams=%255B%257B%2522rule%2522:%2522eq%2522,%2522type%2522:%2522string%2522,%2522dictCode%2522:%2522%2522,%2522extendOption%2522:%255B%2522Y%2522,%2522N%2522%255D,%2522val%2522:%2522bmcl%2522,%2522field%2522:%2522code%2522%257D%255D&superQueryMatchType=and&column=createTime&order=desc&field=id,,,model,type_dictText,code,json,remarks,action&pageNo=1&pageSize=10'
      getAction(getUrl).then((res) => {
        if (res.success && res.result) {
          if (res.result.records.length) {
            this.defaultForm = res.result.records[0]
          }
        }
      })
    },
    handleChange(value) {
      this.formData.zlxy = value
    },
    submit() {
      console.log('formData', this.formData)
      const data = {
        ...this.defaultForm,
        json: JSON.stringify(this.formData),
      }
      console.log('data------', data)
      putAction('/variableRescord/sysVariableRecord/edit', data).then((res) => {
        if (res.success) {
          this.visible = false
          this.$message.success('保存成功')
          this.loadData()
        } else {
          this.$message.error('保存失败')
        }
      })
    },

    handleSetting() {
      this.visible = true
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'type', text: '表面处理类型', dictCode: '' })
      fieldList.push({ type: 'string', value: 'name', text: '表面处理名称', dictCode: '' })
      fieldList.push({ type: 'double', value: 'mjdj', text: '按面积核算的成本单价(元/dm²)', dictCode: '' })
      fieldList.push({ type: 'double', value: 'zldj', text: '按重量核算的成本单价(元/kg)', dictCode: '' })
      fieldList.push({ type: 'double', value: 'sldj', text: '按数量核算的成本单价(元/件）', dictCode: '' })
      fieldList.push({ type: 'double', value: 'zdxf', text: '最低消费', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
.operator {
  display: flex;
  justify-content: space-between;
}
.table-operator {
  flex: 1;
}
.right {
  flex: 1;
  display: flex;
  /* justify-content: space-between; */
  justify-content: flex-end;
}
.Cost_label {
  color: #e96900;
}
.Cost_bold {
  font-weight: 700;
}
.input-group {
  text-align: center;
}
.input-group:nth-child(2) {
  text-align: center;
  margin: 25px 0;
}
</style>
