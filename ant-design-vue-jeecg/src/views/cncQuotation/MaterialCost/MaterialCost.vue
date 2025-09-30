<template>
  <a-card :bordered="false" style="min-height: 100%">
    <!-- 操作按钮区域 -->
    <div class="operator" v-if="!Reuse">
      <div class="table-operator" style="margin-bottom: 0px">
        <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
        <a-button type="primary" icon="download" @click="handleExportXls('材料成本')">导出</a-button>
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
      <div style="display: flex; align-items: center">
        <RightAction></RightAction>
      </div>
    </div>

    <!-- table区域-begin -->
    <div>
      <MenuTagTable
        ref="menuTag"
        :title="menuText"
        :template-code="menuText"
        @myChange="tagChange"
        v-if="queryParam.czlx"
      >
        <div
          class="ant-alert ant-alert-info"
          style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
        >
          <div class="info-left" style="display: flex; flex: 1; align-items: center">
            <a-radio-group
              v-model="queryParam.czlx"
              :default-value="queryParam.czlx"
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
            <j-input
              style="width: 20%; margin-left: 10vw; margin-right: 10px"
              placeholder="模糊查询"
              v-model="queryParam.czmc"
            ></j-input>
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
        <!-- <MaterialCostList :Reuse="false" :menu-id="tagId" @getKey="getKey"></MaterialCostList> -->
        <a-table
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :rowSelection="rowSelection"
          :rowClassName="rowClassName"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :loading="loading"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          :customRow="rowClick"
        >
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
          <template slot="czmc" slot-scope="text, record">
            <a-tooltip :destroyTooltipOnHide="true" :mouseEnterDelay="0.5">
              <template slot="title"
                ><span v-if="aliasDataText">
                  {{ aliasDataText }}
                </span>
              </template>
              <div @mouseenter="tooltipReview(record)">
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
              </div>
            </a-tooltip>
          </template>
          <template slot="price" slot-scope="text, record">
            <template v-if="record.clJgmxList">
              <div
                v-for="(item, index) in record.clJgmxList"
                :key="item.id"
                :style="{ borderBottom: '1px solid #e8e8e8' }"
                :class="{ border_bottom: index === record.clJgmxList.length - 1 }"
              >
                {{ item.hsdj }}
              </div>
            </template>
          </template>

          <template slot="clJgmxList" slot-scope="text, record">
            <template v-if="text">
              <div
                v-for="(item, index) in text"
                :key="item.id"
                :style="{ borderBottom: '1px solid #e8e8e8' }"
                :class="{ border_bottom: index === text.length - 1 }"
              >
                {{ item.zxHd + ' ~ ' + item.zdHd }}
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
      </MenuTagTable>
      <div v-else>
        <div
          class="ant-alert ant-alert-info"
          style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center"
        >
          <div class="info-left" style="display: flex; flex: 1; align-items: center">
            <a-radio-group
              v-model="queryParam.czlx"
              :default-value="queryParam.czlx"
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
            <j-input
              style="width: 20%; margin-left: 10vw; margin-right: 10px"
              placeholder="模糊查询"
              v-model="queryParam.czmc"
            ></j-input>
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
        <!-- <MaterialCostList :Reuse="false" :menu-id="tagId" @getKey="getKey"></MaterialCostList> -->
        <a-table
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          bordered
          rowKey="id"
          :rowSelection="rowSelection"
          :rowClassName="rowClassName"
          :columns="columns"
          :dataSource="dataSource"
          :pagination="ipagination"
          :loading="loading"
          class="j-table-force-nowrap"
          @change="handleTableChange"
          :customRow="rowClick"
        >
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
          <template slot="czmc" slot-scope="text, record">
            <a-tooltip :destroyTooltipOnHide="true" :mouseEnterDelay="0.5">
              <template slot="title"
                ><span v-if="aliasDataText">
                  {{ aliasDataText }}
                </span>
              </template>
              <div @mouseenter="tooltipReview(record)">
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
              </div>
            </a-tooltip>
          </template>
          <template slot="price" slot-scope="text, record">
            <template v-if="record.clJgmxList">
              <div
                v-for="(item, index) in record.clJgmxList"
                :key="item.id"
                :style="{ borderBottom: '1px solid #e8e8e8' }"
                :class="{ border_bottom: index === record.clJgmxList.length - 1 }"
              >
                {{ item.hsdj }}
              </div>
            </template>
          </template>

          <template slot="clJgmxList" slot-scope="text, record">
            <template v-if="text">
              <div
                v-for="(item, index) in text"
                :key="item.id"
                :style="{ borderBottom: '1px solid #e8e8e8' }"
                :class="{ border_bottom: index === text.length - 1 }"
              >
                {{ item.zxHd + ' ~ ' + item.zdHd }}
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
    </div>

    <zt-clcb-modal ref="modalForm" @ok="modalFormOk" :menuText="menuText"></zt-clcb-modal>
    <WflModal
      listUrl="/ZtClcb/ztClcb/xsdQuery"
      type="cl"
      keyWord="name"
      dictCodeValue="czlx"
      dictCodeName="clType"
      ref="wflModalRef"
    ></WflModal>

    <!-- 查看别名列表（抽屉） -->
    <div v-if="aliasVisible">
      <a-drawer
        title="别名列表"
        placement="right"
        :width="800"
        :closable="true"
        :visible="aliasVisible"
        @close="aliasVisible = false"
        destroyOnClose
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
import ZtClcbModal from './modules/ZtClcbModal'
import RightAction from './modules/RightAction'
import WflModal from '@views/cncQuotation/SurfaceTreatmentCost/modules/WflModal.vue'
import { getAction, putAction, httpAction, deleteAction } from '@api/manage'
import { whiteName } from '@/utils/util'
import { initDictOptions } from '@/components/dict/JDictSelectUtil'
import { debounce } from 'lodash-es'
import { axios } from '@/utils/request'
import MenuTagTable from '@comp/common/MenuTagTable'

export default {
  name: 'ZtClcbList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtClcbModal,
    WflModal,
    RightAction,
    MenuTagTable,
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
      description: '材料成本管理页面',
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
          title: '材质类型',
          align: 'center',
          dataIndex: 'czlx',
        },
        {
          title: '分类标签',
          align: 'center',
          dataIndex: 'tagId_dictText',
        },
        // {
        //   title: '匹配数量',
        //   align: 'center',
        //   dataIndex: 'num',
        //   scopedSlots: { customRender: 'num' },
        // },
        {
          title: '材质名称',
          align: 'center',
          dataIndex: 'czmc',
          scopedSlots: { customRender: 'czmc' },
        },
        {
          title: '精准关键词',
          align: 'center',
          dataIndex: 'preciseKeyWord',
        },
        {
          title: '模糊关键词',
          align: 'center',
          dataIndex: 'keyWord',
        },
        {
          title: '密度(g/ cm³)',
          align: 'center',
          dataIndex: 'md',
        },
        {
          title: '厚度(mm)',
          align: 'center',
          dataIndex: 'clJgmxList',
          scopedSlots: { customRender: 'clJgmxList' },
        },
        {
          title: '价格(元)',
          align: 'center',
          dataIndex: 'price',
          scopedSlots: { customRender: 'price' },
        },
        // {
        //   title: '加工难度系数',
        //   align: 'center',
        //   dataIndex: 'jgxs',
        // },
        // {
        //   title: '含税单价 (元/kg)',
        //   align: 'center',
        //   dataIndex: 'hsdj',
        // },
        // {
        //   title: '废料回收单价(元/kg)',
        //   align: 'center',
        //   dataIndex: 'flhsDj',
        // },
        {
          title: '真实加工时长系数',
          align: 'center',
          dataIndex: 'zsjgccXs',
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
        list: '/ZtClcb/ztClcb/list',
        delete: '/ZtClcb/ztClcb/delete',
        deleteBatch: '/ZtClcb/ztClcb/deleteBatch',
        exportXlsUrl: '/ZtClcb/ztClcb/exportXls',
        importExcelUrl: 'ZtClcb/ztClcb/importExcel',
      },
      ipagination: {
        current: 1,
        pageSize: 50,
        pageSizeOptions: ['10', '20', '30', '50'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0,
      },
      sortShow: false,
      sortValue: '',
      dictOptions: {},
      superFieldList: [],
      // 材质类型选项
      materialTypeOptions: [],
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
      tagId: '',
      userId: '',
      menuText: '',
      tempId: '',
    }
  },
  created() {
    this.queryParam.czlx = ''
    this.getSuperFieldList()
    this.loadMaterialTypeOptions()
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
        console.log('params', params.column)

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
    rowClassName(record, index) {
      // console.log('rowClassName', record)
      // console.log('index', index)
      let className = ''
      if (this.tempId === record.id) {
        className = 'selected-row'
      }
      return className
    },
    tagChange(data) {
      console.log('tagChange', data)
      this.tagId = data
      this.queryParam.tagId = data
      console.log('queryParam', this.queryParam)
      this.tempId = ''
      this.loadData(1)
    },
    getKey(userItem) {
      console.log('userItem', userItem)
      let userId = userItem.id
      this.$refs.menuTag.setKeyId(userItem.menuId)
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
            } else {
              this.tempId = record.id
              // if (this.tempId === record.id) {
              //   this.tempId = ''
              // } else {
              //   this.tempId = record.id
              // }
            }
          },
        },
      }
    },
    handleExportXls(fileName) {
      if (!fileName || typeof fileName != 'string') {
        fileName = '导出文件'
      }
      let param = this.getQueryParams()
      if (this.selectedRowKeys && this.selectedRowKeys.length > 0) {
        param['selections'] = this.selectedRowKeys.join(',')
      }
      console.log('导出参数', param)
      this.downFile(this.url.exportXlsUrl, param, 'get').then((data) => {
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
          link.setAttribute('download', fileName + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) //下载完成移除元素
          window.URL.revokeObjectURL(url) //释放掉blob对象
        }
      })
    },
    downFile(url, parameter = {}, method) {
      console.log('parameter', parameter)
      console.log('method', method)
      if (method == 'get') {
        return axios({
          url: url,
          params: parameter,
          method: method,
          responseType: 'blob',
        })
      } else {
        return axios({
          url: url,
          method: method,
          data: parameter,
          responseType: 'blob',
        })
      }
    },
    // 加载材质类型选项
    loadMaterialTypeOptions() {
      initDictOptions('clType').then((res) => {
        if (res.success) {
          this.materialTypeOptions = res.result
        }
      })
    },
    // 处理材质类型切换
    handleTypeChange(value) {
      console.log('材质类型切换:', value)
      if (value && value.target) {
        this.menuText = value.target.value
      }
      delete this.queryParam.tagId
      // 重新加载数据
      this.loadData(1)
    },
    handleAddAlias() {
      httpAction(
        '/ZtLxbm/ztLxbm/add',
        {
          type: 'cl',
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
              let newRecord = null
              // 如果没找到，则取第一条（通常新增的记录会排在前面）
              if (!newRecord) {
                newRecord = this.aliasData[0]
              }

              if (this.aliasData && this.aliasData.length > 0) {
                this.$nextTick(() => {
                  this.startNameEdit(newRecord)
                })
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
    searchReset() {
      this.queryParam.czmc = ''
      this.loadData(1)
    },
    tooltipReview(record) {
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
    fetchAliasList(pageNo, pageSize = 10) {
      if (!this.aliasMainId) {
        this.aliasData = []
        this.aliasPagination = { ...this.aliasPagination, total: 0 }
        this.aliasLoading = false
        return Promise.resolve()
      }
      this.aliasLoading = true
      const params = {
        pageNo: Number(pageNo || this.aliasPagination.current || 1),
        pageSize: Number(pageSize ? pageSize : this.aliasPagination.pageSize || 10),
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
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'czlx', text: '材质类型', dictCode: 'clType' })
      fieldList.push({ type: 'string', value: 'czmc', text: '材质名称', dictCode: '' })
      fieldList.push({ type: 'double', value: 'md', text: '密度(g/ cm³)', dictCode: '' })
      fieldList.push({ type: 'double', value: 'jgxs', text: '加工难度系数', dictCode: '' })
      fieldList.push({ type: 'double', value: 'hsdj', text: '含税单价 (元/kg)', dictCode: '' })
      fieldList.push({ type: 'double', value: 'flhsDj', text: '废料回收单价(元/kg)', dictCode: '' })
      fieldList.push({ type: 'double', value: 'zsjgccXs', text: '真实加工时长系数', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';

/* 自定义选中行背景色 */
.j-table-force-nowrap /deep/ .selected-row {
  background-color: #bae7ff !important; // 浅蓝背景，或自定义色
  // // 可添加 hover 效果
  // &:hover {
  //   background-color: #bae7ff !important;
  // }
}

.operator {
  display: flex !important;
  justify-content: space-between !important;
  align-items: center;
  margin-bottom: 10px;
}
/deep/ .ant-table-row-level-0 > td:nth-child(9) {
  padding: 0 !important;
}
/deep/ .ant-table-row-level-0 > td:nth-child(10) {
  padding: 0 !important;
}
.border_bottom {
  border-bottom: none !important;
}
</style>
