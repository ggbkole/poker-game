<template>
  <a-card :bordered="false" style="min-height: 100%">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :span="5">
            <!-- <a-form-item label="创建时间">
              <j-date
                :show-time="true"
                date-format="YYYY-MM-DD HH:mm:ss"
                placeholder="请选择创建时间"
                class="query-group-cust"
                v-model="queryParam.createTime_begin"
              ></j-date>
            </a-form-item> -->
            <a-form-item label="试制号">
              <a-input style="width: 200px" allow-clear v-model="queryParam.szh" placeholder="试制号" />
            </a-form-item>
          </a-col>
          <a-col :span="5">
            <a-form-item label="零件名称">
              <a-input
                style="width: 200px; margin: 0 10px"
                allow-clear
                v-model="queryParam.title"
                placeholder="零件名称"
              />
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left; overflow: hidden" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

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
        :rowSelection="rowSelection"
        class="j-table-force-nowrap"
        @change="handleTableChange"
        :customRow="rowClick"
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
                <span class="info-label">表面积(dm³)</span>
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
              <div class="info-item" style="display: flex;justify-content: center;margin-bottom: 10px">
             <div style="width:100px;margin-left:43px;sbJson">
               <a-tag :color="bjztColor[record.state]" style="padding: 0 4px">
                {{ record.state_dictText }}
              </a-tag>
             </div>
            </div>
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
          <a-button type="primary" size="small" @click="handleDetail(record)"> 详情 </a-button>
        </span>
      </a-table>
    </div>
    <!-- 详情 -->
    <ZtLjbjDetails ref="ZtLjbjDetailsRef" @preview="preview"> </ZtLjbjDetails>

    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="previewType" @close="closePreviewFile">
    </PreviewFileAndEdit>
  </a-card>
</template>

<script>
import '@/assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
// import ZtCcdModal from './modules/ZtCcdModal'
import PreviewFileAndEdit from '@views/QuotationDetails/PreviewFileAndEdit.vue'
import ZtLjbjDetails from '@views/QuotationDetails/module/ZtLjbjDetails.vue'

import { httpAction, getAction, downFile } from '@/api/manage'

import { whiteName } from '@/utils/util'
export default {
  name: 'ZtCcdList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    PreviewFileAndEdit,
    ZtLjbjDetails,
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
      visible: false,
      previewType: false,
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
      description: '粗糙度成本管理页面',
      bjztColor: {
        0: '', //未开始报价
        // '1': '#f50', //未解析
        1: '#87d068b0',
        // '2': '#87d068b0', //自动报价完成
        2: '#87d068', //人工审核完成
        // '2': '#87d068b0', //自动报价完成
      },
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
          title: '粗糙度类型',
          align: 'center',
          dataIndex: 'type',
        },
        {
          title: '粗糙度系数',
          align: 'center',
          dataIndex: 'xs',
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
        //   width: 100,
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
          // fixed: 'right',
          width: 100,
          scopedSlots: { customRender: 'action' },
        },
      ],
      url: {
        list: '/ZtKhBj/ztLjbj/list',
        delete: '/ZtCcd/ztCcd/delete',
        deleteBatch: '/ZtCcd/ztCcd/deleteBatch',
        exportXlsUrl: '/ZtCcd/ztCcd/exportXls',
        importExcelUrl: 'ZtCcd/ztCcd/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
    }
  },
  created() {
    this.getSuperFieldList()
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
    // columns() {
    //   if (this.Reuse) {
    //     return this.columnsDefault.filter((item) => item.dataIndex !== 'action')
    //   }
    //   return this.columnsDefault
    // },
  },
  methods: {
    handleDetail(item) {
      this.$refs.ZtLjbjDetailsRef.title = '报价详情'
      this.$refs.ZtLjbjDetailsRef.edit(item)
    },
    closePreviewFile(load) {
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        // this.initList(false)
      }
    },
    preview(item, previewShow, twoFile) {
      console.log('preview', item, previewShow, twoFile)
      this.handleEdit(item, previewShow, twoFile)
    },
    isThreeDModelFile(filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some((ext) => lowerName.endsWith(ext))
    },
    handleEdit(item, preview, twoFile) {
      // console.log('handleEdit----------', item, preview)
      item.threeDFile = item.files.split(',').filter((item) => item.includes('.stl'))[0]
      // console.log('handleEdit----------', item, preview)
      if (!item.threeDFile || !item.files) {
        this.$message.warning('文件不存在')
        // return
      }
      this.previewType = preview // 是否预览模式
      // console.log('preview', preview)
      // console.log('twoFile,', twoFile)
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
        // 没有3d图片正常显示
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
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      }
    },
    NumberToFixed(value) {
      if (isFinite(value)) {
        return value.toFixed(2)
      } else {
        return 0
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
    initDictConfig() {},
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'type', text: '粗糙度类型', dictCode: '' })
      fieldList.push({ type: 'double', value: 'xs', text: '粗糙度系数', dictCode: '' })
      this.superFieldList = fieldList
    },
  },
}
</script>
<style scoped>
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
