<template>
  <!-- <a-card :bordered="false" style="padding:"> -->
  <div class="orderDetails" ref="orderDetailsRef">
    <div style="height: 100%">
      <a-table
        ref="table"
        size="middle"
        :scroll="{ x: true, y: tableHeight }"
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        class="j-table-force-nowrap"
        @change="handleTableChange"
      >
        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="state" slot-scope="text, record">
          <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
            {{ record.state_dictText }}
          </a-tag>
        </template>
        <template slot="file" slot-scope="text, record">
          <div style="display: flex">
            <div class="info" style="">
              <div class="info-item">
                <j-ellipsis :value="record.name" :length="7"></j-ellipsis>
              </div>
              <div class="info-item" v-if="false">
                <span class="info-label">编号</span>
                <j-ellipsis :value="record.bh" :length="10"></j-ellipsis>
              </div>
              <div class="info-item" v-if="false">
                <span class="info-label"> 3D文件 </span>
                <j-ellipsis :value="record.threeDFile" :length="10"></j-ellipsis>
              </div>
              <div class="info-item" v-if="false">
                <span class="info-label">采购方</span>
                <j-ellipsis :value="record.cgf" :length="10"></j-ellipsis>
              </div>
            </div>
          </div>
        </template>
        <template slot="imgSlot" slot-scope="text, record">
          <!-- 数据处理 更改字段 符合之前的列表显示 -->
          <div style="display: flex; justify-content: space-between; width: 26vw">
            <div style="display: flex; align-items: center">
              <div class="file_img">
                <span v-if="!record && !record" style="font-size: 12px; font-style: italic">无图片</span>
                <img
                  @click="preview(record, true, true)"
                  class="img"
                  v-else
                  :src="getImgView(record.mc)"
                  height="100%"
                  alt=""
                  style=""
                />
              </div>

              <div style="margin-left: 12px" class="file_img">
                <span v-if="!record && !record.threeDFileLst" style="font-size: 12px; font-style: italic">无图片</span>
                <img
                  class="img"
                  v-else
                  @click="preview(record, true, false)"
                  :src="getImgView(record.threeDFileLst)"
                  alt=""
                />
              </div>
            </div>
            <div class="info info_file" style="width: 140px">
              <div class="info-item">
                <span class="info-label">表面积(dm²)</span>
                <j-ellipsis :value="record.bmj" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">毛坯尺寸(mm) </span>
                <j-ellipsis :value="record.mpcc" :length="14"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">毛重(kg)</span>
                <j-ellipsis :value="record.mz" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">净重(kg)</span>
                <j-ellipsis :value="record.jz" :length="10"></j-ellipsis>
              </div>
              <div class="info-item">
                <span class="info-label">加工时长（分钟）</span>
                <j-ellipsis :value="(record.jgTime / 60).toFixed(2)" :length="10"></j-ellipsis>
              </div>
            </div>
          </div>
        </template>
        <template slot="jgyq" slot-scope="text, record">
          <div class="info" style="width: 9vw">
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 表面处理</span>
              <j-ellipsis style="color: #52c41a" :value="record.bmcl_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 材料</span>
              <j-ellipsis style="color: #52c41a" :value="record.cl_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 热处理</span>
              <j-ellipsis style="color: #52c41a" :value="record.rcl_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon">
                <a-icon type="trophy" theme="twoTone" />
              </div>
              <span class="info-label"> 机床</span>
              <j-ellipsis :value="record.jc_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 精度</span>
              <j-ellipsis :value="record.jd_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 表面粗糙度</span>
              <j-ellipsis :value="record.bmccd_dictText" :length="10"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 备注要求</span>
              <j-ellipsis :value="record.bz" :length="10"></j-ellipsis>
            </div>
          </div>
        </template>

        <template slot="bjxx" slot-scope="text, record">
          <div class="info" style="width: 11vw">
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 零件名称</span>
              <j-ellipsis :value="record.title" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 试制号</span>
              <j-ellipsis :value="record.idCode" style="color: #673ab7; font-weight: 500" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 文件名</span>
              <j-ellipsis :value="record.name" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 数量(件)</span>
              <j-ellipsis :value="record.num" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 单价(元)</span>
              <j-ellipsis class="price_font" :value="NumberToFixed(record.zfy / record.num)" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 总价(元)</span>
              <j-ellipsis class="price_font" :value="record.zfy" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 最终成交单价(元)</span>
              <j-ellipsis class="price_font" :value="record.zzJg" :length="20"></j-ellipsis>
            </div>
            <div class="info-item">
              <div class="info-icon"></div>
              <span class="info-label"> 时间 </span>
              <j-ellipsis :value="record.createTime" :length="20"></j-ellipsis>
            </div>
            <div class="info-item"></div>
            <div class="info-item"></div>
          </div>
        </template>
        <template slot="fy" slot-scope="text, record">
          <div class="info" style="width: 8vw">
            <div class="info-item" v-for="item in record.fymxList" :key="item.id">
              <div class="info-icon"></div>
              <span class="info-label">{{ item.name }}(元)</span>
              <j-ellipsis :value="String(item.fy)" :length="10"></j-ellipsis>
            </div>
          </div>
        </template>
        <!-- 占比 -->
        <template slot="zb" slot-scope="text, record">
          <div>
            <div class="info-item" v-for="item in record.fymxList" :key="item.id">
              <div class="info-icon"></div>
              <span style="height: 22px"> {{ calculatePercentage(record.zfy, item.fy) || 0 }}% </span>
            </div>
          </div>
        </template>

        <span slot="action" slot-scope="text, record" style="display: flex; flex-direction: column; gap: 12px">
          <a-button
            :disabled="record.hasOrder === '1' || getAllKeys.includes(record.id)"
            type="primary"
            size="small"
            @click="addToCart(record)"
          >
            加入购物车
          </a-button>
          <!-- <a @click="addToCart(record)">加入购物车</a> -->
          <!-- <a @click="handleModelEdit(record)">完善报价</a> -->
          <!-- <a-popover title="AI识别数据" placement="left" v-if="record.sbJson" @mouseenter="showTooltip($event, record)">
            <template slot="content">
              <div class="ai-descriptions">
                <div class="ai-item">
                  <span class="ai-label">表面粗糙度:</span>
                  <j-ellipsis class="ai-value" :value="currentAiData.bmccd" :length="10"></j-ellipsis>
                </div>
                <div class="ai-item">
                  <span class="ai-label">精度:</span>
                  <j-ellipsis class="ai-value" :value="currentAiData.jd" :length="10"></j-ellipsis>
                </div>
                <div class="ai-item">
                  <span class="ai-label">表面处理:</span>
                  <div>
                    <div v-for="(item, index) in currentAiData.finish" :key="index" style="text-align: right">
                      <j-ellipsis class="ai-value" :value="item" :length="10"></j-ellipsis>
                    </div>
                  </div>
                </div>
                <div class="ai-item">
                  <span class="ai-label">材料:</span>
                  <div>
                    <div v-for="(item, index) in currentAiData.mat" :key="index" style="text-align: right">
                      <j-ellipsis class="ai-value" :value="item" :length="10"></j-ellipsis>
                    </div>
                  </div>
                </div>
                <div class="ai-item">
                  <span class="ai-label">数量:</span>
                  <j-ellipsis class="ai-value" :value="currentAiData.pcs" :length="10"></j-ellipsis>
                </div>
                <div class="ai-item">
                  <span class="ai-label">热处理:</span>
                  <j-ellipsis class="ai-value" :value="currentAiData.rcl" :length="10"></j-ellipsis>
                </div>
              </div>
            </template>
            <a> Ai识别 </a>
          </a-popover> -->

          <!-- <a-divider type="vertical" /> -->
          <!-- <a-dropdown>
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

    <zt-ljbj-modal ref="modalForm" @ok="modalFormOk"></zt-ljbj-modal>
    <ZtLjbjDetails ref="ZtLjbjDetailsRef" @preview="preview"> </ZtLjbjDetails>

    <!-- 购物车组件 -->
    <FloatingCart @show-cart-modal="showCartModal" @updateList="loadData" />
    <CartModal :visible.sync="cartModalVisible" @order-submitted="handleOrderSubmitted" />
  </div>
  <!-- </a-card> -->
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import ZtLjbjModal from '@views/QuotationDetails/module/ZtLjbjModal.vue'
import ZtLjbjDetails from '@views/QuotationDetails/module/ZtLjbjDetails.vue'
import FloatingCart from '@/components/ShoppingCart/FloatingCart.vue'
import CartModal from '@/components/ShoppingCart/CartModal.vue'
import { ajaxGetDictItems } from '@api/api'
import { httpAction, getAction, downFile } from '@/api/manage'
import { whiteName } from '@/utils/util'
import { mapState, mapGetters, mapActions } from 'vuex'

export default {
  name: 'OrderDetails',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    ZtLjbjModal,
    ZtLjbjDetails,
    FloatingCart,
    CartModal,
  },
  props: {
    orderId: {
      type: String,
      default: () => '',
    },
  },
  data() {
    return {
      whiteName,
      description: '零件报价附表管理页面',
      disableMixinCreated: true,
      cartModalVisible: false,
      mainId: '',
      tableHeight: 500,
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 50,
          align: 'center',
          customRender: function (t, r, index) {
            return parseInt(index) + 1
          },
        },
        // {
        //   title: '状态',
        //   align: 'center',
        //   dataIndex: 'state_dictText',
        //   scopedSlots: { customRender: 'state' },
        // },
        {
          // width: 210,
          width: this.vwToPx(11), // vw
          title: '报价信息',
          align: 'center',
          dataIndex: 'bjxx',

          scopedSlots: { customRender: 'bjxx' },
        },
        // {
        //   title: '文件名',
        //   align: 'center',
        //   dataIndex: 'file',
        //   width: 80,
        //   scopedSlots: { customRender: 'file' }
        // },
        // {
        //   title: '文件列表',
        //   align: 'center',
        //   dataIndex: 'files',
        //   scopedSlots: { customRender: 'fileSlot' }
        // },
        {
          // width: 532,
          width: this.vwToPx(24), // vw
          title: '模型/图纸',
          align: 'center',
          dataIndex: 'bmclmc',
          scopedSlots: { customRender: 'imgSlot' },
        },
        {
          width: 200,
          width: this.vwToPx(8), // vw
          title: '加工要求',
          align: 'center',
          dataIndex: 'jgyq',
          scopedSlots: { customRender: 'jgyq' },
        },
        {
          // width: 172,
          width: this.vwToPx(5), // vw
          title: '费用（元）',
          align: 'center',
          dataIndex: 'fy',
          scopedSlots: { customRender: 'fy' },
        },
        {
          width: 76,
          title: '占比（%）',
          dataIndex: 'zb',
          align: 'center',
          scopedSlots: { customRender: 'zb' },
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 100,
          scopedSlots: { customRender: 'action' },
        },
      ],
      bjztColor: {
        0: '', //未开始报价
        // '1': '#f50', //未解析
        1: '#87d068b0',
        // '2': '#87d068b0', //自动报价完成
        2: '#87d068', //人工审核完成
        // '2': '#87d068b0', //自动报价完成
      },
      url: {
        list: '/ZtKhBj/ztLjbj/queryHasOrderList',
        // list: '/ZtKhBj/ztLjbj/list',
        // delete: '/ZtKhBj/ztLjbj/delete',
        // deleteBatch: '/ZtKhBj/ztLjbj/deleteBatch',
        // exportXlsUrl: '/ZtKhBj/ztLjbj/exportXls',
        // importExcelUrl: 'ZtKhBj/ztLjbj/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      statusList: [],
      currantType: '',
      currentAiData: {},
    }
  },
  created() {
    this.getSuperFieldList()
  },
  mounted() {
    this.$nextTick(() => {
      this.tableHeight = this.$refs.orderDetailsRef.offsetHeight - 65 - 46
      // this.tableHeight = this.$refs.orderDetailsRef.offsetHeight - 106.5 - 65
      console.log('height----------', this.tableHeight)
    })
  },
  computed: {
    ...mapGetters('cart', ['getAllKeys']),
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
  },
  watch: {
    // orderId: {
    //   handler(val) {
    //     console.log('watch', val)
    //     this.queryParam.mainId = val
    //     this.loadData(0)
    //   },
    // },
    // dataSource: {
    //   handler(val) {
    //     this.$emit('dataSource', val)
    //   },
    //   deep: true,
    // },
  },
  methods: {
    NumberToFixed(value) {
      if (isFinite(value)) {
        return value.toFixed(2)
      } else {
        return 0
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
      downFile(this.url.exportXlsUrl, param, 'get').then((data) => {
        if (!data) {
          this.$message.warning('文件下载失败')
          return
        }
        if (typeof window.navigator.msSaveBlob !== 'undefined') {
          window.navigator.msSaveBlob(
            new Blob([data], {
              type: 'application/vnd.ms-excel',
            }),
            fileName + '.xls'
          )
        } else {
          let url = window.URL.createObjectURL(
            new Blob([data], {
              type: 'application/vnd.ms-excel',
            })
          )
          let link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', fileName + '.xls')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) //下载完成移除元素
          window.URL.revokeObjectURL(url) //释放掉blob对象
          delete this.queryParam['sszrq']
        }
      })
    },
    handleDetail(item) {
      this.$refs.ZtLjbjDetailsRef.title = '报价详情'
      this.$refs.ZtLjbjDetailsRef.edit(item)
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      if(!this.mainId){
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
          this.dataSource = this.dataSource.map((item) => {
            this.filterData(item)
            return item
          })
          // .map(item => this.filterData(item))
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
    // 点击图片预览
    preview(item, previewShow, twoFile) {
      console.log('preview', item, previewShow, twoFile)
      this.$emit('preview', item, previewShow, twoFile) // 预览
    },
    // 数据处理
    filterData(item) {
      if (item.tuzFile) {
        item.mc = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
        item.twoDFile = item.tuzFile.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
      }
      if (item.files) {
        item.threeDFileLst = item.files.split(',').filter((item) => item.includes('.png') || item.includes('.jpg'))[0]
      }
      // console.log('item.sbJson', item.sbJson)
      if (item.sbJson) {
        const tuzhi = this.showTooltip(null, item)
        if (tuzhi && tuzhi.idCode) {
          item.idCode = tuzhi.idCode
        } else {
          item.idCode = ''
        }
      }
    },

    calculatePercentage(totalPrice, itemPrice) {
      if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
        return 0
      }
      const percentage = (itemPrice / totalPrice) * 100
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    arrayifiedData(value) {
      if (!value) return ['']
      const data = JSON.parse(value)
      return Object.entries(data).map(([key, value]) => {
        return key + ':' + value
      })
    },
    beizhuFilter(value) {
      if (!value) return ['']
      return JSON.parse(value)
    },
    handleChange() {
      this.queryParam.state = this.currantType
      this.selectedRowKeys = []
      this.selectionRows = []
      this.ipagination.current = 1
      this.loadData()
    },
    getAiData(sbJson, field) {
      try {
        const obj = JSON.parse(sbJson)
        const tuZhi = obj.tuZhi || {}
        return tuZhi[field] || ''
      } catch (error) {
        console.error('解析AI数据失败:', error)
        return ''
      }
    },
    showTooltip(event, record) {
      try {
        const obj = JSON.parse(record.sbJson)
        this.currentAiData = obj.tuZhi || {
          bmccd: '',
          finish: '',
          jd: 0.0,
          mat: '',
          pcs: 0,
          rcl: '',
        }
        if (this.currentAiData.finish) {
          this.currentAiData.finish = this.currentAiData.finish.split(',')
          console.log('currentAiData.finish', this.currentAiData.finish)
        }
        if (this.currentAiData.mat) {
          this.currentAiData.mat = this.currentAiData.mat.split(',')
          console.log('currentAiData.finish', this.currentAiData.mat)
        }
        return obj.tuZhi
      } catch (error) {
        console.error('解析AI数据失败:', error)
      }
    },
    handleModelEdit(item) {
      this.$emit('handleModelEdit', item)
    },

    // 购物车相关方法
    addToCart(record) {
      // 添加商品到购物车
      this.$store.dispatch('cart/addItem', record)
      // record.hasOrder = '1'
      // this.$message.success(`"${record.name}" 已加入购物车`)
    },

    showCartModal() {
      this.cartModalVisible = true
      this.loadData()
    },

    handleOrderSubmitted(orderData) {
      console.log('订单已提交:', orderData)
      // 这里可以处理订单提交后的逻辑
      // this.$message.success('订单提交成功！')
      this.loadData()
      console.log('查询')
    },

    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'state', text: '状态', dictCode: 'bjzt' })
      fieldList.push({ type: 'Text', value: 'files', text: '文件列表', dictCode: '' })
      fieldList.push({ type: 'string', value: 'cl', text: '材料', dictCode: 'zt_clcb,czmc,czmc' })
      fieldList.push({ type: 'string', value: 'bmcl', text: '表面处理', dictCode: 'zt_bmcl,name,name' })
      fieldList.push({ type: 'string', value: 'rcl', text: '热处理', dictCode: 'zt_rcl,type,type' })
      fieldList.push({ type: 'string', value: 'jc', text: '机床', dictCode: 'zt_jccb,xh,xh' })
      fieldList.push({ type: 'string', value: 'jd', text: '精度', dictCode: 'zt_jdcb,type,type' })
      fieldList.push({ type: 'string', value: 'bmccd', text: '表面粗糙度', dictCode: 'zt_ccd,type,type' })
      fieldList.push({ type: 'int', value: 'num', text: '数量', dictCode: '' })
      fieldList.push({ type: 'double', value: 'sjtj', text: '实际体积（cm3）', dictCode: '' })
      fieldList.push({ type: 'double', value: 'bmj', text: '表面积(dm²)', dictCode: '' })
      fieldList.push({ type: 'string', value: 'mpcc', text: '毛坯尺寸(mm)', dictCode: '' })
      fieldList.push({ type: 'int', value: 'jgTime', text: '毛坯尺寸(mm)', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped lange="less">
@import '~@assets/less/common.less';
.orderDetails {
  height: 100%;
}
.flex {
  display: flex;
  align-items: center;
}
.title {
  padding-left: 10px;
  margin-bottom: 10px;
  margin-right: 10px;
  font-weight: 700;
  font-size: 16px;
  border-left: 4px solid #1890ff;
}
.select {
  margin-right: 10px;
  margin-bottom: 10px;
  display: flex;
  gap: 10px;
}
.status-text {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: red;
  margin: 0 5px;
}
.img {
}
.info {
  /* flex: 1; */
  padding-left: 5px;
}
.info-item {
  display: flex;
  align-items: center;
  height: 21px;
}
.info-icon {
  width: 14px;
  margin-right: 5px;
}

/* .info-item > span:nth-child(1) {
  color: rgb(124, 124, 124);
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
} */
.info-item > span {
  flex: 1;
  display: inline-block;
  color: #000;
  font-size: 13px;
  font-weight: 200;
  /* overflow: hidden; */
  /* text-overflow: ellipsis; */
  /* white-space: nowrap; */
  /* max-width: 200px; */
  text-align: left;
}
.info-item > .info-label {
  color: rgb(124, 124, 124) !important;
  border-bottom: 1px solid transparent;
  padding-right: 6px;
  font-weight: 400;
  font-size: 12px;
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
.info_file {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.price_font {
  font-weight: 700 !important;
  font-size: 18px !important;
  color: #1890ff !important;
}

/* Vue 2 兼容语法 */
::v-deep .my-tooltip .ant-tooltip-inner {
  background-color: #fff !important;
  color: #fff !important;
}

::v-deep .ant-tooltip-inner {
  background-color: #fff !important;
  color: #000 !important;
}

.ai-descriptions {
  display: flex;
  width: 226px;
  flex-direction: column;
  gap: 8px;
}

.ai-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px solid #f5f5f5;
}

.ai-item:last-child {
  border-bottom: none;
}

.ai-label {
  font-weight: 500;
  color: #595959;
  font-size: 13px;
  min-width: 80px;
}

.ai-value {
  color: #262626;
  font-size: 13px;
  text-align: right;
  flex: 1;
  margin-left: 12px;
}
</style>

