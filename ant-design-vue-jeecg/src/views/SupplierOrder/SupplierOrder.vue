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
      <!-- <a-button type="primary" icon="download" @click="handleExportXls('订单表')">导出</a-button> -->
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
      <!-- <a-button type="primary" :disabled="filterDisabled" @click="release(selectedRowKeys)" icon="cloud-upload"
        >发布</a-button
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
            状态筛选
            <a-radio-group v-model="urlType" @change="handleChange(urlType)" button-style="solid">
              <!-- {{}} -->
              <a-radio-button v-for="item in urlList" :key="item.value" :value="item.value">
                {{ item.label }}
              </a-radio-button>
            </a-radio-group>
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
      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        class="j-table-force-nowrap main-table"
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
        <div slot="expandedRowRender">
          <a-table
            :columns="innerTypeColumns"
            :data-source="items"
            class="cart-table enhanced-table"
            :pagination="false"
            :showHeader="true"
          >
            <!-- 零件信息列 -->
            <template slot="product" slot-scope="text, record">
              <div class="product-info">
                <div class="product-image-wrapper">
                  <div class="product-image">
                    <img
                      v-if="record.image"
                      @click.stop.prevent="preview(record.ljbj, true, true)"
                      :src="getImgView(record.image)"
                      :alt="record.name"
                      @error="handleImageError"
                      class="product-img"
                    />
                    <div v-else class="no-image">
                      <a-icon type="picture" />
                    </div>
                  </div>
                </div>
                <div class="product-details">
                  <div class="product-name" :title="record.ljbj.name">
                    <!-- <a-tooltip :title="record.ljbj.name">
                    {{ record.ljbj.name }}
                  </a-tooltip> -->
                    <a-tooltip :title="record.ljbj.title">
                      <span style="font-size: 14px; color: #262626ad; font-weight: 500">零件名称: </span
                      >{{ record.ljbj.title }}
                    </a-tooltip>
                  </div>
                  <div class="product-specs">
                    <div v-if="record.ljbj.bmcl_dictText" class="spec-item">
                      <a-tag color="green" class="spec-tag">
                        <span class="spec-label">表面处理</span>
                        <span class="spec-value">{{ record.ljbj.bmcl_dictText }}</span>
                      </a-tag>
                    </div>
                    <div v-if="record.ljbj.cl_dictText" class="spec-item">
                      <a-tag color="blue" class="spec-tag">
                        <span class="spec-label">材料</span>
                        <span class="spec-value">{{ record.ljbj.cl_dictText }}</span>
                      </a-tag>
                    </div>
                    <div v-if="record.ljbj.rcl_dictText" class="spec-item">
                      <a-tag color="orange" class="spec-tag">
                        <span class="spec-label">热处理</span>
                        <span class="spec-value">{{ record.ljbj.rcl_dictText }}</span>
                      </a-tag>
                    </div>
                    <div v-if="record.ljbj.jd_dictText" class="spec-item">
                      <a-tag color="purple" class="spec-tag">
                        <span class="spec-label">精度</span>
                        <span class="spec-value">{{ record.ljbj.jd_dictText }}</span>
                      </a-tag>
                    </div>
                    <div v-if="record.ljbj.bmccd_dictText" class="spec-item">
                      <a-tag color="purple" class="spec-tag">
                        <span class="spec-label">表面粗糙度</span>
                        <span class="spec-value">{{ record.ljbj.bmccd_dictText }}</span>
                      </a-tag>
                    </div>
                    <div v-if="record.ljbj.bz" class="spec-item">
                      <a-tag color="purple" class="spec-tag">
                        <span class="spec-label">备注</span>
                        <span class="spec-value">{{ record.ljbj.bz }}</span>
                      </a-tag>
                    </div>
                    <!-- <div v-if="record.ljbj.zzJg" class="spec-item price-spec">
                      <a-tag color="red" class="spec-tag price-tag">
                        <span class="spec-label">单价</span>
                        <span class="spec-value">¥{{ record.ljbj.zzJg }}</span>
                      </a-tag>
                    </div> -->
                  </div>
                </div>
              </div>
            </template>

            <!-- 单价列 -->
            <template slot="price" slot-scope="text, record">
              <div class="price-display">
                <span class="price-symbol">¥</span>
                <span class="price-amount">{{ record.dj }}</span>
              </div>
            </template>

            <!-- 数量列 -->
            <template slot="quantity" slot-scope="text, record">
              <div class="quantity-display">
                <a-badge :count="record.num" :numberStyle="{ backgroundColor: '#52c41a' }">
                  <div class="quantity-box">
                    <a-icon type="inbox" />
                  </div>
                </a-badge>
              </div>
            </template>

            <!-- 小计列 -->
            <template slot="subtotal" slot-scope="text, record">
              <div class="subtotal-display">
                <div class="subtotal-amount">
                  <span class="currency">¥</span>
                  <span class="amount">{{ (record.dj * record.num).toFixed(2) }}</span>
                </div>
                <div class="calculation-hint">{{ record.dj }} × {{ record.num }}</div>
              </div>
            </template>

            <!-- 交付记录 -->
            <template slot="ztGoodsJfList" slot-scope="text, record">
              <div class="delivery-records">
                <div v-if="!record.ztGoodsJfList || record.ztGoodsJfList.length === 0" class="no-records">
                  暂无交付记录
                </div>
                <div v-else>
                  <div v-for="(item, index) in record.ztGoodsJfList" :key="item.id" class="delivery-item">
                    <a-tooltip :title="item.bz || ''" placement="top">
                      <a-tag color="blue" class="delivery-tag">
                        <div class="delivery-info">
                          <div>交付时间: {{ item.jfTime }}</div>
                          <div>数量: {{ item.num }}</div>
                          <div v-if="item.bz" class="bz-text">备注: {{ item.bz }}</div>
                        </div>
                      </a-tag>
                    </a-tooltip>
                  </div>
                </div>
              </div>
            </template>

            <!-- 操作列 -->
            <template slot="action" slot-scope="text, record">
              <template v-if="urlType === urlList[3].value">
                <a-button
                  v-if="filterOrderNum(record.num, record.ztGoodsJfList)"
                  type="primary"
                  size="small"
                  @click="submit(record)"
                  >提交交付信息</a-button
                >
                <a-tag v-else>已完成交付</a-tag>
              </template>
              <template>
                <a-button type="primary" size="small" @click="handleQuote(record)" style="margin-right:10px;">报价</a-button>
                <a-button type="primary" size="small" @click="ztGysLjbjList(record.id)">查看报价</a-button>
                <!-- <a-divider type="vertical" /> -->
              </template>
            </template>
          </a-table>

          <!-- 统计信息 -->
          <div class="order-summary">
            <a-row :gutter="12" class="summary-row">
              <a-col :span="5">
                <div class="summary-card total-items">
                  <div class="summary-icon">
                    <a-icon type="inbox" />
                  </div>
                  <div class="summary-content">
                    <div class="summary-label">总件数</div>
                    <div class="summary-value">{{ totalQuantity }}</div>
                  </div>
                </div>
              </a-col>
              <a-col :span="5">
                <div class="summary-card delivered-items">
                  <div class="summary-icon">
                    <a-icon type="check-circle" />
                  </div>
                  <div class="summary-content">
                    <div class="summary-label">已交付数量</div>
                    <div class="summary-value">{{ totalDeliveredQuantity }}</div>
                  </div>
                </div>
              </a-col>
              <a-col :span="5">
                <div class="summary-card pending-items">
                  <div class="summary-icon">
                    <a-icon type="clock-circle" />
                  </div>
                  <div class="summary-content">
                    <div class="summary-label">未交付数量</div>
                    <div class="summary-value">{{ totalPendingQuantity }}</div>
                  </div>
                </div>
              </a-col>
              <a-col :span="5">
                <div class="summary-card total-price">
                  <div class="summary-icon">
                    <a-icon type="dollar" />
                  </div>
                  <div class="summary-content">
                    <div class="summary-label">总金额</div>
                    <div class="summary-value">¥{{ totalPrice }}</div>
                  </div>
                </div>
              </a-col>
              <a-col :span="4">
                <div class="summary-card avg-price">
                  <div class="summary-icon">
                    <a-icon type="calculator" />
                  </div>
                  <div class="summary-content">
                    <div class="summary-label">平均单价</div>
                    <div class="summary-value">¥{{ averagePrice }}</div>
                  </div>
                </div>
              </a-col>
            </a-row>
          </div>
        </div>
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

        <template slot="gysId_dictText" slot-scope="text, record">
          <div class="wrap-text">
            {{ text ? text : '暂无' }}
          </div>
        </template>

        <span slot="action" slot-scope="text, record">
          <!-- {{record.gysId}} -->
          <a
            @click.stop="AcceptOrder(record)"
            v-if="urlType === urlList[0].value && !(record.gysId ? record.gysId.includes(userSupplierId) : false)"
            >接单</a
          >
          <a-divider
            type="vertical"
            v-if="urlType === urlList[0].value && !(record.gysId ? record.gysId.includes(userSupplierId) : false)"
          />
          <!-- <a
            @click.stop="handleQuote(record)"
            v-if="urlType === urlList[0].value && !(record.gysId ? record.gysId.includes(userSupplierId) : false)"
            >报价</a
          >
          <a-divider
            type="vertical"
            v-if="urlType === urlList[0].value && !(record.gysId ? record.gysId.includes(userSupplierId) : false)"
          /> -->

          <!-- 已确认订单 -->
          <a @click.stop="downZip(record)">下载图纸</a>
          <a-divider type="vertical" v-if="urlType === urlList[3].value" />
          <a v-if="urlType === urlList[3].value" @click.stop="handlePreviewOrder(record)">查看采购单</a>

          <!-- <a @click="handleEdit(record)">编辑</a> -->
          <!-- <a @click.stop="handleEdit2(record)">编辑</a>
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
          </a-dropdown> -->
        </span>
      </a-table>
    </div>

    <zt-order-modal ref="modalForm" @ok="modalFormOk" />
    <order-cart-modal ref="cartModal" @ok="modalFormOk" />
    <!-- 交付信息弹框 -->
    <delivery-info-modal ref="deliveryModal" @ok="handleExpand(true, { id: expandedRowKeys[0] })" />
    <!-- 报价弹窗 -->
    <quote-modal ref="quoteModal" @ok="handleQuoteOk" />
    <!-- 查看报价弹窗 -->
    <view-quote-modal ref="viewQuoteModal" />
    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="previewType" @close="closePreviewFile">
    </PreviewFileAndEdit>
    <!-- 采购订单打印组件 -->
    <purchase-order-print :visible.sync="printModalVisible" :orderData="printOrderData" :downloadZip="true" />
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtOrderModal from './modules/ZtOrderModal'
import OrderCartModal from './modules/OrderCartModal'
import DeliveryInfoModal from './modules/DeliveryInfoModal.vue'
import '@/assets/less/TableExpand.less'
import { postAction, getAction } from '../../api/manage'
import PreviewFileAndEdit from '@views/QuotationDetails/PreviewFileAndEdit.vue'
import PurchaseOrderPrint from '@/views/OrderList/modules/PurchaseOrderPrint.vue'
import QuoteModal from './modules/QuoteModal.vue'
import ViewQuoteModal from './modules/ViewQuoteModal.vue'
import JSZip from 'jszip'

export default {
  name: 'ZtOrderList',
  mixins: [JeecgListMixin],
  components: {
    ZtOrderModal,
    OrderCartModal,
    DeliveryInfoModal,
    QuoteModal,
    ViewQuoteModal,
    PreviewFileAndEdit,
    PurchaseOrderPrint,
  },
  data() {
    return {
      printModalVisible: false,
      printOrderData: {},
      disableMixinCreated: true,
      description: '订单表管理页面',
      userSupplierId: '',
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
          title: '零件信息',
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
        {
          title: '交付记录',
          dataIndex: 'ztGoodsJfList',
          key: 'ztGoodsJfList',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'ztGoodsJfList' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          key: 'action',
          width: 100,
          align: 'center',
          scopedSlots: { customRender: 'action' },
        },
      ],
      innerTypeColumns: [],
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
        // {
        //   title: '状态',
        //   align: 'center',
        //   dataIndex: 'state_dictText',
        //   // dataIndex: 'state',
        // },
        // {
        //   title: '接单供应商',
        //   align: 'center',
        //   dataIndex: 'gysId_dictText',
        //   width: 500,
        //   scopedSlots: { customRender: 'gysId_dictText' },
        // },
        // {
        //   title: '确认供应商',
        //   align: 'center',
        //   dataIndex: 'zdGys_dictText',
        //   customRender: function (text) {
        //     return text ? text : '暂无'
        //   },
        // },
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
        list: '/supplier/order/getYfbOrderList',
        // delete: '/order/ztOrder/delete',
        // deleteBatch: '/order/ztOrder/deleteBatch',
        // exportXlsUrl: '/order/ztOrder/exportXls',
        // importExcelUrl: 'order/ztOrder/importExcel',
      },
      urlType: '/supplier/order/getYfbOrderList',

      urlList: [
        { label: '待接单', value: '/supplier/order/getYfbOrderList' },
        { label: '未确认订单', value: '/supplier/order/supplierOrderList' },
        { label: '已失效订单', value: '/supplier/order/supplierExpireOrderList' },
        { label: '已确认订单', value: '/supplier/order/supplierConfirmOrderList' },
      ],
      dictOptions: {},
      superFieldList: [],
      model: {},
      items: [],
      expandedRowKeys: [],
      visible: false,
      previewType: false,
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
    }
  },
  activated() {
    // this.loadData(1, this.urlType)
    this.handleChange(this.urlType)
  },
  created() {
    this.getUserSupplier()
    // this.queryParam.state = '0'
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
    // 总件数
    totalQuantity() {
      if (!this.items || this.items.length === 0) return 0
      return this.items.reduce((total, item) => {
        return total + (parseInt(item.num) || 0)
      }, 0)
    },
    // 总金额
    totalPrice() {
      if (!this.items || this.items.length === 0) return '0.00'
      const total = this.items.reduce((sum, item) => {
        const price = parseFloat(item.dj) || 0
        const quantity = parseInt(item.num) || 0
        return sum + price * quantity
      }, 0)
      return total.toFixed(2)
    },
    // 平均单价
    averagePrice() {
      if (!this.items || this.items.length === 0) return '0.00'
      const totalAmount = parseFloat(this.totalPrice)
      const totalQty = this.totalQuantity
      if (totalQty === 0) return '0.00'
      return (totalAmount / totalQty).toFixed(2)
    },
    // 已交付总数量
    totalDeliveredQuantity() {
      if (!this.items || this.items.length === 0) return 0
      return this.items.reduce((total, item) => {
        if (!item.ztGoodsJfList || item.ztGoodsJfList.length === 0) return total
        const deliveredQty = item.ztGoodsJfList.reduce((sum, jfItem) => {
          return sum + (parseInt(jfItem.num) || 0)
        }, 0)
        return total + deliveredQty
      }, 0)
    },
    // 未交付总数量
    totalPendingQuantity() {
      return this.totalQuantity - this.totalDeliveredQuantity
    },
  },
  methods: {
    handlePreviewOrder(record) {
      this.getErpOrderInfo(record.orderNum, record.id)
    },
    getErpOrderInfo(orderNum, id) {
      getAction('/order/ztOrder/getErpOrderInfo', { orderNum }).then((res) => {
        if (res.success) {
          // this.erpOrderInfo = res.result
          this.printOrderData = res.result
          this.printOrderData.mainId = id
          console.log('printOrderData', this.printOrderData)
          this.printModalVisible = true
        } else {
          this.$message.error(res.message)
        }
      })
    },
    filterOrderNum(num, list) {
      if (list && list.length > 0) {
        return !(num === list.reduce((all, item) => all + item.num, 0))
      } else {
        return true
      }
    },
    AcceptOrder(record) {
      this.$confirm({
        content: `是否接单`,
        onOk: () => {
          getAction('/supplier/order/acceptOrder', { id: record.id }).then((res) => {
            if (res.success) {
              this.$message.success(res.message)
              this.loadData(1, this.urlType)
            } else {
              this.$message.warning(res.message)
            }
          })
        },
      })
    },
    // 处理报价
    handleQuote(record) {
      console.log('报价订单:', record)
      this.$refs.quoteModal.show(record)
    },
    // 报价成功回调
    handleQuoteOk() {
      this.loadData(1, this.urlType)
    },
    submit(record) {
      console.log(record)
      this.$refs.deliveryModal.show(record)
    },
    async downZip(record) {
      console.log('downZip', record)
      try {
        this.$message.loading('正在准备下载文件...', 0)

        const res = await getAction('/order/ztOrder/getInfoById', { id: record.id })
        if (res.success && res.result) {
          console.log('res.result', res.result)
          const list = res.result.ztOrderGoodsList
          if (list && list.length > 0) {
            const files = []

            // 收集所有需要下载的文件
            for (let i = 0; i < list.length; i++) {
              const item = list[i]
              const ljbj = item.ljbj
              const folderName = item.ljbj.title || `零件${i + 1}` // 使用零件名字段作为文件夹名

              // 处理图纸文件
              if (ljbj.tuzFile) {
                const tuzFiles = [ljbj.tuzFile.split(',')[0]]
                tuzFiles.forEach((file, index) => {
                  if (file.trim()) {
                    files.push({
                      url: this.getImgView(file.trim()),
                      name: `${folderName}/图纸${index + 1}_${this.getFileName(file.trim())}`,
                      type: 'image',
                    })
                  }
                })
              }

              // 处理3D文件
              if (ljbj.files) {
                const threeDFiles = [ljbj.files.split(',')[0]]
                threeDFiles.forEach((file, index) => {
                  if (file.trim()) {
                    files.push({
                      url: this.getImgView(file.trim()),
                      name: `${folderName}/3D文件${index + 1}_${this.getFileName(file.trim())}`,
                      type: '3d',
                    })
                  }
                })
              }
            }

            console.log('准备下载的文件:', files)

            if (files.length > 0) {
              await this.createAndDownloadZip(files, `${record.orderNum || '零件图纸'}.zip`)
            } else {
              this.$message.warning('没有找到可下载的文件')
            }
          } else {
            this.$message.warning('订单中没有零件信息')
          }
        } else {
          this.$message.error('获取订单信息失败')
        }
      } catch (error) {
        console.error('下载失败:', error)
        this.$message.error('下载失败，请重试')
      } finally {
        this.$message.destroy()
      }
    },
    // 创建并下载zip文件
    async createAndDownloadZip(files, zipFileName) {
      const zip = new JSZip()
      let successCount = 0
      let failCount = 0

      // 添加文件到zip
      for (const file of files) {
        try {
          const fileData = await this.downloadFileAsBlob(file.url)
          zip.file(file.name, fileData)
          successCount++
        } catch (error) {
          console.error(`下载文件失败: ${file.name}`, error)
          failCount++
        }
      }

      if (successCount === 0) {
        this.$message.error('所有文件下载失败')
        return
      }

      if (failCount > 0) {
        this.$message.warning(`${failCount} 个文件下载失败，将下载其余 ${successCount} 个文件`)
      }

      // 生成zip文件
      const zipBlob = await zip.generateAsync({
        type: 'blob',
        compression: 'DEFLATE',
        compressionOptions: {
          level: 6,
        },
      })

      // 下载zip文件
      this.downloadBlob(zipBlob, zipFileName)
      this.$message.success(`成功下载 ${successCount} 个文件`)
    },

    // 从URL下载文件为Blob
    async downloadFileAsBlob(url) {
      const response = await fetch(url, {
        method: 'GET',
        // headers: {
        //   'Authorization': this.$store.getters.token ? `Bearer ${this.$store.getters.token}` : ''
        // }
      })
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }
      return await response.blob()
    },

    // 下载Blob文件
    downloadBlob(blob, fileName) {
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.style.display = 'none'
      link.href = url
      link.setAttribute('download', fileName)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
    },

    // 从文件路径获取文件名
    getFileName(filePath) {
      if (!filePath) return 'unknown'
      const parts = filePath.split('/')
      return parts[parts.length - 1] || 'unknown'
    },

    // 判断是否为3D模型文件
    isThreeDModelFile(fileName) {
      if (!fileName) return false
      const extension = fileName.toLowerCase().substring(fileName.lastIndexOf('.'))
      return this.threeFileType.includes(extension)
    },
    handleChange(url) {
      console.log('url---------------', url)
      this.url.list = url
      this.loadData(1, url)
      // 确认的订单才有操作
      if (url === '/supplier/order/supplierConfirmOrderList') {
        console.log(1)
        this.innerTypeColumns = this.innerColumns
        console.log('innerTypeColumns--------------', this.innerTypeColumns)
      } else if (url === this.urlList[0].value) {
        console.log(2)
        this.innerTypeColumns = this.innerColumns.filter((item) => !(item.title === '交付记录'))
      } else {
        console.log(3)
        this.innerTypeColumns = this.innerColumns.filter(
          (item) => !(item.title === '操作' || item.title === '交付记录')
        )
      }
      this.expandedRowKeys = [] // 收起时清空
      // console.log('innerTypeColumns', this.innerTypeColumns)
    },
    preview(item, preview, twoFile) {
      console.log('preview', item, preview, twoFile)
      item.threeDFile = item.files.split(',').filter((item) => item.includes('.stl'))[0]
      console.log('handleEdit----------', item, preview)
      if (!item.threeDFile || !item.files) {
        this.$message.warning('文件不存在')
        return
      }
      this.previewType = preview // 是否预览模式
      console.log('preview', preview)
      console.log('twoFile,', twoFile)
      if (twoFile) {
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.handleChange() // 切换图纸
          this.$refs.previewFileAndEditRef.init(item)
        })
        return
      }
      const result = this.isThreeDModelFile(item.threeDFile)
      if (result) {
        // 查看模型
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      } else {
        // 查看图纸
        // this.visible = true
        // this.$nextTick(() => {
        //   this.EditInfo = item
        //   if (!this.previewType) {
        //     this.$refs.operatingAreaRef.init(item)
        //   }
        //   this.$refs.previewFileAndEditRef.handleChange() // 切换图纸
        //   this.$refs.previewFileAndEditRef.init(item)
        // })
        // this.pdfVisible = true
        // const url = this.getImgView(item.threeDFile)
        // this.urlArr = [url]
        // this.$nextTick(() => {
        //   this.$refs.operatingAreaRef2.init(item)
        // })
      }
    },
    handleExpand(expanded, record) {
      console.log('expanded', expanded)
      console.log('record', record)
      if (expanded) {
        this.expandedRowKeys = [record.id] // 只展开当前行
        console.log('expandedRowKeys', this.expandedRowKeys)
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
    handleImageError(event) {
      event.target.style.display = 'none'
      event.target.parentNode.innerHTML = '<div class="no-image"><i class="anticon anticon-picture"></i></div>'
    },
    init(id) {
      this.items = []
      getAction('/order/ztOrder/getInfoById', { id }).then((res) => {
        if (res.success) {
          console.log('res', res)
          if (res.result) {
            this.model = res.result
            console.log('res.result.ztOrderGoodsList', res.result.ztOrderGoodsList)
            const list = res.result.ztOrderGoodsList
            if (list && list.length > 0) {
              this.items = list.map((item) => {
                const image = item.ljbj.tuzFile
                  .split(',')
                  .filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
                item.ljbj.threeDFile = item.ljbj.files
                item.ljbj.mc = image
                // this.ztGysLjbjList(item.id)
                return {
                  ...item,
                  image,
                  threeDFile: item.ljbj.files,
                }
              })

              console.log('items', this.items)
            } else {
              this.items = []
            }
          }
        }
      })
      // getAction(`/order/ztOrderGysMsg/list?orderId=${id}`).then(res=>{
      //   console.log('res',res)
      // })
    },
    ztGysLjbjList(id) {
      getAction(`/order/ztGysLjbj/list?mainId=${id}`)
        .then((res) => {
          if (res.success) {
            // 使用实际返回的数据，如果没有数据则使用模拟数据
            const quoteList = res.result && res.result.length > 0 ? res.result : [
              {
                id: '1961059203018817537',
                createBy: 'kfadmin',
                createTime: '2025-08-28 21:32:03',
                mainId: '1959140653781893122',
                supplierId: '1959790502307090433',
                bj: 30.0,
                bz: '30可以做',
                supplierId_dictText: 'kfadmin',
              },
              {
                id: '1961059865693683714',
                createBy: 'kfadmin',
                createTime: '2025-08-28 21:34:41',
                mainId: '1959140653781893122',
                supplierId: '1959790502307090433',
                bj: 200.0,
                bz: '200可以做',
                supplierId_dictText: 'kfadmin',
              },
            ]

            // 显示报价查看弹窗
            this.$refs.viewQuoteModal.show(quoteList, id)
          } else {
            this.$message.error(res.message || '获取报价信息失败')
          }
        })
        .catch((error) => {
          console.error('获取报价信息失败:', error)
          this.$message.error('获取报价信息失败，请重试')
        })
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
    getUserSupplier() {
      getAction('/supplier/order/getUserSupplier').then((res) => {
        console.log('res')
        if (res.success && res.result) {
          console.log('res', res.result)
          this.userSupplierId = res.result.id
        } else {
          this.userSupplierId = ''
        }
      })
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'orderNum', text: '订单号', dictCode: '' })
      fieldList.push({ type: 'string', value: 'state', text: '状态', dictCode: 'order_state' })
      fieldList.push({ type: 'string', value: 'gysId', text: '供应商', dictCode: '' })
      fieldList.push({ type: 'date', value: 'jfTime', text: '交付时间' })
      fieldList.push({ type: 'string', value: 'bz', text: '备注', dictCode: '' })
      this.superFieldList = fieldList
    },

    closePreviewFile(load) {
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        // this.initList(false)
      }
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
<style scoped lang="less">
@import '~@assets/less/common.less';

.main-table {
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #d9d9d9;

  /deep/ .ant-table-thead > tr > th {
    // background: #2c3e50;
    // background: #fff;
    // color: #ffffff;
    // font-weight: 600;
    // border: none;
    // text-align: center;
    // font-size: 14px;
    // padding: 16px 12px;
  }

  /deep/ .ant-table-tbody > tr {
    transition: all 0.2s ease;

    &:hover {
      background: #f8f9fa;
    }

    &:nth-child(even) {
      background: #fafafa;
    }

    > td {
      border-bottom: 1px solid #e8e8e8;
      padding: 14px 12px;
      vertical-align: middle;
    }
  }

  /deep/ .ant-table-expand-icon-th,
  /deep/ .ant-table-expand-icon-td {
    // background: #2c3e50;
    // border: none;
  }

  /deep/ .ant-table-expand-icon {
    background: #ffffff;
    border: 2px solid #1890ff;
    color: #34495e;
    border-radius: 3px;
    width: 18px;
    height: 18px;
    transition: all 0.2s ease;

    &:hover {
      background: #1890ff;
      color: #ffffff;
    }
  }
}

.enhanced-table {
  margin-bottom: 20px;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  border: 1px solid #e0e0e0;

  /deep/ .ant-table-thead > tr > th {
    background: #1890ffa6;
    color: #ffffff;
    font-weight: 600;
    border: none;
    text-align: center;
    padding: 12px 8px;
  }

  /deep/ .ant-table-tbody > tr {
    transition: all 0.2s ease;

    &:hover {
      background: #f5f6fa;
    }

    > td {
      border-bottom: 1px solid #e8e8e8;
      padding: 12px 8px;
    }
  }
}

.cart-table {
  margin-bottom: 20px;

  .product-info {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 8px 0;

    .product-image-wrapper {
      position: relative;
      flex-shrink: 0;

      .product-image {
        // width: 80px;/
        // height: 80px;
        // width: 7vw;
        height: 5vw;
        border-radius: 4px;
        border: 1px solid #d9d9d9;
        overflow: hidden;
        position: relative;
        transition: all 0.2s ease;

        &:hover {
          border-color: #595959;
          box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
        }

        .product-img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          cursor: pointer;
        }

        .no-image {
          width: 100%;
          height: 100%;
          background: #f5f5f5;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #bfbfbf;
          font-size: 24px;
        }
      }
    }

    .product-details {
      flex: 1;
      min-width: 0;

      .product-name {
        font-weight: 600;
        font-size: 16px;
        margin-bottom: 12px;
        color: #262626;
        line-height: 1.4;
      }

      .product-specs {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;

        .spec-item {
          margin-bottom: 4px;

          .spec-tag {
            border-radius: 4px;
            padding: 4px 8px;
            font-size: 12px;
            border: 1px solid #d9d9d9;
            background: #ffffff;
            color: #595959;
            display: inline-flex;
            align-items: center;
            gap: 4px;

            .spec-label {
              font-weight: 500;
            }

            .spec-value {
              font-weight: 600;
              color: #262626b3;
            }
          }

          &.price-spec .price-tag {
            // background: #e74c3c;
            // color: white;
            // border-color: #e74c3c;
            // font-weight: 600;
          }
        }
      }
    }
  }

  .price-display {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #1890ffa6;
    color: white;
    padding: 6px 12px;
    border-radius: 4px;
    font-weight: 600;
    // border: 1px solid #1890ffa6;

    .price-symbol {
      font-size: 14px;
      margin-right: 2px;
    }

    .price-amount {
      font-size: 16px;
    }
  }

  .quantity-display {
    display: flex;
    justify-content: center;
    align-items: center;

    .quantity-box {
      width: 36px;
      height: 36px;
      background: #ecf0f1;
      border: 1px solid #bdc3c7;
      border-radius: 4px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #7f8c8d;
      font-size: 16px;
    }
  }

  .subtotal-display {
    text-align: center;

    .subtotal-amount {
      background: #1890ffa6;
      color: white;
      padding: 6px 12px;
      border-radius: 4px;
      font-weight: 600;
      margin-bottom: 4px;
      // border: 1px solid #1890ffa6;

      .currency {
        font-size: 14px;
        margin-right: 2px;
      }

      .amount {
        font-size: 16px;
      }
    }

    .calculation-hint {
      font-size: 12px;
      color: #7f8c8d;
      font-style: italic;
    }
  }
}
.delivery-records {
  max-width: 200px;
}

.delivery-item {
  margin-bottom: 4px;
}

.delivery-tag {
  width: 100%;
  margin-bottom: 2px;
}

.delivery-info {
  font-size: 12px;
  line-height: 1.2;
}

.no-records {
  color: #999;
  font-style: italic;
  font-size: 12px;
}
.wrap-text {
  white-space: normal; /* 默认即可，允许换行 */
  word-wrap: break-word; /* 长单词/长链接自动换行 */
  word-break: break-all; /* 中文/英文都可以强制断开 */
}

/* 订单统计样式 */
.order-summary {
  margin-top: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e9ecef;

  .summary-row {
    margin: 0;
  }

  .summary-card {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    background: white;
    border-radius: 6px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    transition: all 0.2s ease;
    border-left: 4px solid transparent;

    &:hover {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
      transform: translateY(-1px);
    }

    &.total-items {
      border-left-color: #52c41a;

      .summary-icon {
        background: #f6ffed;
        color: #52c41a;
      }
    }

    &.delivered-items {
      border-left-color: #13c2c2;

      .summary-icon {
        background: #e6fffb;
        color: #13c2c2;
      }
    }

    &.pending-items {
      border-left-color: #faad14;

      .summary-icon {
        background: #fffbe6;
        color: #faad14;
      }
    }

    &.total-price {
      border-left-color: #1890ff;

      .summary-icon {
        background: #e6f7ff;
        color: #1890ff;
      }
    }

    &.avg-price {
      border-left-color: #fa8c16;

      .summary-icon {
        background: #fff7e6;
        color: #fa8c16;
      }
    }

    .summary-icon {
      width: 40px;
      height: 40px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      font-size: 18px;
    }

    .summary-content {
      flex: 1;

      .summary-label {
        font-size: 12px;
        color: #8c8c8c;
        margin-bottom: 4px;
        font-weight: 500;
      }

      .summary-value {
        font-size: 18px;
        font-weight: 600;
        color: #262626;
        line-height: 1;
      }
    }
  }
}
</style>