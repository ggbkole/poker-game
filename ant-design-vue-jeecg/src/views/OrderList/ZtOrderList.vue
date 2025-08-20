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
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('订单表')">导出</a-button>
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
      <a-button type="primary" :disabled="filterDisabled" @click="release(selectedRowKeys)" icon="cloud-upload"
        >发布</a-button
      >
      <!-- <a-menu-item key="1" :disabled="filterDisabled" @click="release(selectedRowKeys)"
        ><a-icon type="cloud-upload" />发布</a-menu-item
      > -->
      <!-- 高级查询区域 -->
      <j-super-query
        :fieldList="superFieldList"
        ref="superQueryModal"
        @handleSuperQuery="handleSuperQuery"
      ></j-super-query>
      <a-dropdown v-if="selectedRowKeys.length > 0 && false">
        <a-menu slot="overlay">
          <!-- <a-menu-item key="1" @click="batchDel"><a-icon type="delete" />删除</a-menu-item> -->
          <a-menu-item key="1" :disabled="filterDisabled" @click="release(selectedRowKeys)"
            ><a-icon type="cloud-upload" />发布</a-menu-item
          >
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
        <div class="info-left" style="display: flex; flex: 1">
          <div style="display: flex; align-items: center; gap: 10px">
            状态
            <!-- 排列筛选 -->
            <j-dict-select-tag
              v-model="queryParam.state"
              @change="loadData"
              style="min-width: 120px"
              type="radioButton"
              placeholder="请选择状态"
              dict-code="order_state"
            ></j-dict-select-tag>
          </div>

          <!-- <a-button type="primary" @click="loadData(1)">查询</a-button> -->
          <!-- <a-button style="margin-left: 8px" @click="searchReset">重置</a-button> -->
        </div>
        <div class="info-right">
          <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
          <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
          >项
          <a style="margin-left: 24px" @click="onClearSelected">清空</a>
        </div>
      </div>

      <!-- <div class="ant-alert ant-alert-info" style="margin-bottom: 16px">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择
        <a style="font-weight: 600">{{ selectedRowKeys.length }}</a
        >项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div> -->

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap"
        @expand="handleExpand"
        :scroll="{ x: true }"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :expandedRowKeys="expandedRowKeys"
        :expandRowByClick="true"
        :rowSelection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        @change="handleTableChange"
      >
        <!-- 点击行展开 这样点击 编辑会冲突 -->
        <!-- :expandRowByClick="true" -->
        <!-- <p slot="expandedRowRender" slot-scope="record" style="margin: 0">1111</p> -->
        <a-table
          slot="expandedRowRender"
          slot-scope="text"
          :columns="innerColumns"
          :data-source="items"
          :pagination="false"
        >
          <!-- 商品信息列 -->
          <template slot="product" slot-scope="text, record">
            <div class="product-info">
              <!-- <div class="product-image">
                <img v-if="record.image" :src="getImgView(record.image)" :alt="record.name" @error="handleImageError" />
                <div v-else class="no-image">
                  <a-icon type="picture" />
                </div>
              </div> -->
              <div class="product-details">
                <div class="product-name" :title="record.ljbj.name">
                  {{ record.ljbj.name }}
                </div>
                <div class="product-specs">
                  <div v-if="record.specifications.mat" class="spec-item">
                    <span class="spec-label">材料:</span>
                    <span class="spec-value">{{ record.specifications.mat }}</span>
                  </div>
                  <div v-if="record.specifications.bmccd" class="spec-item">
                    <span class="spec-label">表面处理:</span>
                    <span class="spec-value">{{ record.specifications.bmccd }}</span>
                  </div>
                  <div v-if="record.specifications.rcl" class="spec-item">
                    <span class="spec-label">热处理:</span>
                    <span class="spec-value">{{ record.specifications.rcl }}</span>
                  </div>
                  <div v-if="record.specifications.jd" class="spec-item">
                    <span class="spec-label">精度:</span>
                    <span class="spec-value">{{ record.specifications.jd }}</span>
                  </div>
                  <div v-if="record.ljbj.zzJg" class="spec-item">
                    <span class="spec-label">单价（￥）:</span>
                    <span class="spec-value">{{ record.ljbj.zzJg }}</span>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <!-- 单价列 -->
          <template slot="price" slot-scope="text, record">
            {{ record.dj }}
            <!-- @blur="(e) => handlePriceBlur(record.id, e.target.value)" -->
          </template>

          <!-- 数量列 -->
          <template slot="quantity" slot-scope="text, record">
            <div class="quantity-control">
              {{ record.num }}
            </div>
          </template>

          <!-- 小计列 -->
          <template slot="subtotal" slot-scope="text, record">
            <span class="subtotal-text">¥{{ (record.dj * record.num).toFixed(2) }}</span>
          </template>
          <!-- <span slot="status" slot-scope="text"> <a-badge status="success" />Finished </span>
          <span slot="operation" slot-scope="text" class="table-operation">
            <a>Pause</a>
            <a>Stop</a>
            <a-dropdown>
              <a-menu slot="overlay">
                <a-menu-item> Action 1 </a-menu-item>
                <a-menu-item> Action 2 </a-menu-item>
              </a-menu>
              <a> More <a-icon type="down" /> </a>
            </a-dropdown>
          </span> -->
        </a-table>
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
          <!-- <a @click="handleEdit(record)">编辑</a> -->
          <a @click.stop="handleEdit2(record)">编辑</a>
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

    <zt-order-modal ref="modalForm" @ok="modalFormOk" />
    <order-cart-modal ref="cartModal" @ok="modalFormOk" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtOrderModal from './modules/ZtOrderModal'
import OrderCartModal from './modules/OrderCartModal'
import '@/assets/less/TableExpand.less'
import { postAction, getAction } from '../../api/manage'

export default {
  name: 'ZtOrderList',
  mixins: [JeecgListMixin],
  components: {
    ZtOrderModal,
    OrderCartModal,
  },
  data() {
    return {
      disableMixinCreated: true,
      description: '订单表管理页面',
      innerData: [],
      innerColumns: [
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
          title: '商品信息',
          dataIndex: 'product',
          key: 'product',
          width: 270,
          scopedSlots: { customRender: 'product' },
        },
        {
          title: '单价',
          dataIndex: 'price',
          key: 'price',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'price' },
        },
        {
          title: '数量',
          dataIndex: 'quantity',
          key: 'quantity',
          width: 150,
          align: 'center',
          scopedSlots: { customRender: 'quantity' },
        },
        {
          title: '小计',
          dataIndex: 'subtotal',
          key: 'subtotal',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'subtotal' },
        },
        {
          title: '备注',
          dataIndex: 'bz',
          key: 'bz',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'bz' },
        },
      ],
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
          title: '订单号',
          align: 'center',
          dataIndex: 'orderNum',
        },
        {
          title: '状态',
          align: 'center',
          dataIndex: 'state_dictText',
          // dataIndex: 'state',
        },
        {
          title: '供应商',
          align: 'center',
          dataIndex: 'gysId',
        },
        {
          title: '交付时间',
          align: 'center',
          dataIndex: 'jfTime',
          customRender: function (text) {
            return !text ? '' : text.length > 10 ? text.substr(0, 10) : text
          },
        },
        {
          title: '备注',
          align: 'center',
          dataIndex: 'bz',
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          // fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/order/ztOrder/list',
        delete: '/order/ztOrder/delete',
        deleteBatch: '/order/ztOrder/deleteBatch',
        exportXlsUrl: '/order/ztOrder/exportXls',
        importExcelUrl: 'order/ztOrder/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      model: {},
      items: [],
      expandedRowKeys: [],
    }
  },
  activated() {
    this.loadData()
  },
  created() {
    this.queryParam.state = '0'
    this.getSuperFieldList()
  },
  computed: {
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    filterDisabled: function () {
      if (!this.selectionRows.length) return true
      return !this.selectionRows.every((item) => {
        return item.state === '0'
      })
    },
  },
  methods: {
    handleExpand(expanded, record) {
      console.log('expanded', expanded)
      console.log('record', record)
      if (expanded) {
        this.expandedRowKeys = [record.id] // 只展开当前行
        this.init(record.id)
      } else {
        this.expandedRowKeys = [] // 收起时清空
      }
    },
    release(selectedRowKeys) {
      const ids = selectedRowKeys.join(',')
      postAction(`/order/ztOrder/submitFb?ids=${ids}`).then((res) => {
        console.log('res', res)
        if (res.success) {
          this.$message.success(res.message)
          this.selectedRowKeys = []
          this.selectionRows = []
          this.loadData()
        } else {
          this.$message.error(res.message)
        }
      })
    },
    init(id) {
      getAction('/order/ztOrder/getInfoById', { id }).then((res) => {
        if (res.success) {
          console.log('res', res)
          if (res.result) {
            this.model = res.result
            console.log('res.result.ztOrderGoodsList', res.result.ztOrderGoodsList)
            const list = res.result.ztOrderGoodsList
            if (list && list.length > 0) {
              this.items = list.map((item) => {
                console.log('item', item)
                const specifications = this.chulist(item.ljbj)
                console.log('specifications', specifications)
                return {
                  ...item,
                  specifications,
                }
              })
              console.log('items', this.items)
            } else {
              this.items = []
            }
          }
          // this.items = res.result.ztOrderGoodsList
        }
      })
      this.visible = true
    },
    chulist(record) {
      console.log('record', record)
      try {
        const obj = JSON.parse(record.sbJson)
        return (
          obj.tuZhi || {
            bmccd: '',
            finish: '',
            jd: 0.0,
            mat: '',
            pcs: 0,
            rcl: '',
          }
        )
      } catch (error) {
        console.error('解析AI数据失败:', error)
      }
    },
    handleEdit2(record) {
      this.expandedRowKeys = []
      this.$refs.cartModal.init(record.id)
    },
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'orderNum', text: '订单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'state', text: '状态', dictCode: 'order_state' })
      fieldList.push({ type: 'string', value: 'gysId', text: '供应商', dictCode: '' })
      fieldList.push({ type: 'date', value: 'jfTime', text: '交付时间' })
      fieldList.push({ type: 'string', value: 'bz', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>