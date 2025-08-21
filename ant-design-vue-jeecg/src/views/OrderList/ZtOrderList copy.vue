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
            状态筛选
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
        <!-- 点击行展开 这样点击 编辑会冲突 -->
        <!-- :expandRowByClick="true" -->
        <!-- <p slot="expandedRowRender" slot-scope="record" style="margin: 0">1111</p> -->
        <a-table
          slot="expandedRowRender"
          slot-scope="text"
          :columns="innerColumns"
          :data-source="items"
          class="cart-table enhanced-table"
          :pagination="false"
          :showHeader="true"
        >
          <!-- 商品信息列 -->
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
                <div class="image-overlay" v-if="record.image">
                  <a-icon type="eye" class="preview-icon" />
                </div>
              </div>
              <div class="product-details">
                <div class="product-name" :title="record.ljbj.name">
                  <a-tooltip :title="record.ljbj.name">
                    {{ record.ljbj.name }}
                  </a-tooltip>
                </div>
                <div class="product-specs">
                  <div v-if="record.specifications.mat" class="spec-item">
                    <a-tag color="blue" class="spec-tag">
                      <span class="spec-label">材料</span>
                      <span class="spec-value">{{ record.specifications.mat }}</span>
                    </a-tag>
                  </div>
                  <div v-if="record.specifications.bmccd" class="spec-item">
                    <a-tag color="green" class="spec-tag">
                      <span class="spec-label">表面处理</span>
                      <span class="spec-value">{{ record.specifications.bmccd }}</span>
                    </a-tag>
                  </div>
                  <div v-if="record.specifications.rcl" class="spec-item">
                    <a-tag color="orange" class="spec-tag">
                      <span class="spec-label">热处理</span>
                      <span class="spec-value">{{ record.specifications.rcl }}</span>
                    </a-tag>
                  </div>
                  <div v-if="record.specifications.jd" class="spec-item">
                    <a-tag color="purple" class="spec-tag">
                      <span class="spec-label">精度</span>
                      <span class="spec-value">{{ record.specifications.jd }}</span>
                    </a-tag>
                  </div>
                  <div v-if="record.ljbj.zzJg" class="spec-item price-spec">
                    <a-tag color="red" class="spec-tag price-tag">
                      <span class="spec-label">单价</span>
                      <span class="spec-value">¥{{ record.ljbj.zzJg }}</span>
                    </a-tag>
                  </div>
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
              <div class="calculation-hint">
                {{ record.dj }} × {{ record.num }}
              </div>
            </div>
          </template>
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
    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="previewType" @close="closePreviewFile">
    </PreviewFileAndEdit>
  </a-card>
</template>

<script>
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtOrderModal from './modules/ZtOrderModal'
import OrderCartModal from './modules/OrderCartModal'
import '@/assets/less/TableExpand.less'
import { postAction, getAction } from '../../api/manage'
import PreviewFileAndEdit from '@views/QuotationDetails/PreviewFileAndEdit.vue'

export default {
  name: 'ZtOrderList',
  mixins: [JeecgListMixin],
  components: {
    ZtOrderModal,
    OrderCartModal,
    PreviewFileAndEdit,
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
      visible: false,
      previewType: false,
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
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
                const image = item.ljbj.tuzFile
                  .split(',')
                  .filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
                item.ljbj.threeDFile = item.ljbj.files
                item.ljbj.mc = image
                // const obj = {
                //   threeDFile: item.ljbj.files,
                // }
                return {
                  ...item,
                  image,
                  threeDFile: item.ljbj.files,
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

    closePreviewFile(load) {
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        // this.initList(false)
      }
    },
  },
}
</script>
<style scoped lang="less">
@import '~@assets/less/common.less';

.enhanced-table {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  /deep/ .ant-table-thead > tr > th {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    font-weight: 600;
    border: none;
    text-align: center;
  }

  /deep/ .ant-table-tbody > tr {
    transition: all 0.3s ease;

    &:hover {
      background: linear-gradient(135deg, #f8f9ff 0%, #f0f2ff 100%);
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    > td {
      border-bottom: 1px solid #f0f0f0;
      padding: 16px 12px;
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
        width: 80px;
        height: 80px;
        border-radius: 8px;
        border: 2px solid #e8e8e8;
        overflow: hidden;
        position: relative;
        transition: all 0.3s ease;

        &:hover {
          border-color: #1890ff;
          transform: scale(1.05);
          box-shadow: 0 4px 12px rgba(24, 144, 255, 0.2);
        }

        .product-img {
          width: 100%;
          height: 100%;
          object-fit: cover;
          cursor: pointer;
          transition: transform 0.3s ease;

          &:hover {
            transform: scale(1.1);
          }
        }

        .no-image {
          width: 100%;
          height: 100%;
          background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
          display: flex;
          align-items: center;
          justify-content: center;
          color: #bfbfbf;
          font-size: 28px;
        }
      }

      .image-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s ease;
        border-radius: 8px;

        .preview-icon {
          color: white;
          font-size: 20px;
        }

        &:hover {
          opacity: 1;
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
            border-radius: 16px;
            padding: 4px 12px;
            font-size: 12px;
            border: none;
            display: inline-flex;
            align-items: center;
            gap: 4px;

            .spec-label {
              font-weight: 500;
            }

            .spec-value {
              font-weight: 600;
            }
          }

          &.price-spec .price-tag {
            background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
            color: white;
            font-weight: 600;
          }
        }
      }
    }
  }

  .price-display {
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
    color: white;
    padding: 8px 16px;
    border-radius: 20px;
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(24, 144, 255, 0.3);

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
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, #f0f0f0 0%, #d9d9d9 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #666;
      font-size: 18px;
    }
  }

  .subtotal-display {
    text-align: center;

    .subtotal-amount {
      background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%);
      color: white;
      padding: 8px 16px;
      border-radius: 20px;
      font-weight: 600;
      margin-bottom: 4px;
      box-shadow: 0 2px 8px rgba(82, 196, 26, 0.3);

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
      color: #8c8c8c;
      font-style: italic;
    }
  }
}


</style>