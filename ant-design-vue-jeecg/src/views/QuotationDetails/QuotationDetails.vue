<template>
  <div>
    <a-card style="border: none;">
      <a-spin :spinning="spinning">
        <div class="QuotationDetails">
          <div class="quotation-info">
            <div class="quotation-left">
              <a-descriptions title="" style="margin-top: 10px;">
                <a-descriptions-item label="报价单号">
                  <!-- <span>{{ itemInfo.bjdh }} </span> -->
                  <j-ellipsis :value="itemInfo.dh" :length="20"></j-ellipsis>
                </a-descriptions-item>
                <a-descriptions-item label="零件数量">
                  <j-ellipsis :value="itemInfo.ljNum" :length="10" v-if="itemInfo.ljNum"></j-ellipsis>
                  <template v-else>
                    {{ itemInfo.ljNum }}
                  </template>
                </a-descriptions-item>
                <a-descriptions-item label="已报价数量">
                  <j-ellipsis :value="itemInfo.ybjNum" :length="10" v-if="itemInfo.ybjNum"></j-ellipsis>
                  <template v-else>
                    {{ itemInfo.ybjNum }}
                  </template>
                </a-descriptions-item>
                <a-descriptions-item label="客户信息">
                  <j-ellipsis :value="itemInfo.kh_dictText" :length="10"></j-ellipsis>
                </a-descriptions-item>
                <a-descriptions-item label="报价进度" class="test">
                  <div class="progress">
                    <div class="progtrss-text">{{ calculatePercentage(itemInfo.totalNum, itemInfo.ybjNum) }}%</div>
                    <div
                      class="progress-bar"
                      :style="{
                        width: `${calculatePercentage(itemInfo.totalNum, itemInfo.ybjNum)}%`
                      }"
                    ></div>
                  </div>
                </a-descriptions-item>
              </a-descriptions>
              <!-- <div class="item">
                <div>
                  <span>报价单号 </span> <span>{{ itemInfo.bjdh }} </span>
                </div>
                <div>
                  <span>客户信息 </span>
                  <span>
                    <j-ellipsis :value="itemInfo.khxx" :length="10"></j-ellipsis>
                  </span>
                </div>
              </div>
              <div class="item">
                <div>
                  <span>零件数量 </span>
                  <span>
                    <j-ellipsis :value="itemInfo.ljsl" :length="10"></j-ellipsis>
                  </span>
                </div>
                <div class="progress_box">
                  <div style="width: 100px;">报价进度</div>
                  <a-progress :percent="100" size="small" />
                </div>
              </div>

              <div class="item">
                <div>
                  <span>已报价数量 </span>
                  <span>
                    <j-ellipsis :value="itemInfo.ybjsl" :length="10"></j-ellipsis>
                  </span>
                </div>
              </div> -->
              <div
                class="item"
                style="text-align: center;min-width: 125px;
                      max-width: 100%; /* 允许元素宽度达到父容器宽度 */
                      width: auto; /* 保持元素宽度为自适应宽度 */"
              >
                <div class="" style="color: rgba(0, 0, 0, 0.85);">总费用(元)</div>
                <div class="total">
                  <template v-if="itemInfo.fyTotal">
                    {{ Number(itemInfo.fyTotal).toFixed(2) }}
                  </template>
                  <template v-else>
                    0
                  </template>
                </div>
              </div>
            </div>
            <div class="quotation-left" v-if="false">
              <div class="item">
                <div>
                  <span>报价单号 </span> <span>{{ itemInfo.bjdh }} </span>
                </div>
                <div>
                  <span>客户信息 </span>
                  <span>
                    <j-ellipsis :value="itemInfo.khxx" :length="10"></j-ellipsis>
                  </span>
                </div>
              </div>
              <div class="item">
                <div>
                  <span>零件数量 </span>
                  <span>
                    <j-ellipsis :value="itemInfo.ljsl" :length="10"></j-ellipsis>
                  </span>
                </div>
                <div class="progress_box">
                  <div style="width: 100px;">报价进度</div>
                  <a-progress :percent="100" size="small" />
                </div>
              </div>

              <div class="item">
                <div>
                  <span>已报价数量 </span>
                  <span>
                    <j-ellipsis :value="itemInfo.ybjsl" :length="10"></j-ellipsis>
                  </span>
                </div>
              </div>
              <div class="item" style="text-align: center;">
                <div class="">总费用(元)</div>
                <div class="total">
                  {{ itemInfo.zfy }}
                </div>
              </div>
            </div>
            <div class="quotation-right">
              <div class="upload upload_box">
                <a-upload-dragger
                  style="height: 100px;"
                  name="file"
                  :multiple="true"
                  accept=".zip"
                  :showUploadList="false"
                  :data="uploadData"
                  :headers="tokenHeader"
                  :action="uploadAction"
                  @change="handleChange"
                >
                  <a-icon style="font-size: 24px;color: #1890FF;" type="cloud-upload" />
                  <p style="font-size: 14px;">将文件拖到此处，或点击上传</p>
                  <p>
                    <!-- 支持3D格式：<span style="">.stp, .step, .sldprt, .prt, .ipt, .par, .catpart, .igs，.x_t </span>
                    支持2D格式：<span class="upload_label">.pdf, .dwg, .dxf, .slddrw, .png, </span> -->
                    支持压缩包格式：<span class="upload_label">.zip</span>
                  </p>
                </a-upload-dragger>
              </div>
              <div class="upload" v-if="false">
                <a-upload-dragger
                  style="height: 100px;"
                  name="file"
                  accept=".pdf,.jpg,.png,.stp,.step,.sldprt,.prt,.ipt,.par,.catpart,.igs,.x_t"
                  :multiple="true"
                  :showUploadList="false"
                  :headers="tokenHeader"
                  :action="uploadAction"
                  @change="handleChange"
                >
                  <a-icon :type="'plus'" />
                  <div class="">
                    添加图纸
                  </div>
                </a-upload-dragger>
              </div>
              <div class="btn" @click="handleClickExportXls">
                <div><a-icon type="export" /></div>
                导出全部报价单
              </div>
            </div>
          </div>
        </div>
        <ZttlLjlbList
          v-if="false"
          ref="ZttlLjlbListRef"
          @dataSource="getCompData"
          @handleModelEdit="handleEdit"
          @itemInfo="getDetails"
          @preview="handleEdit"
        ></ZttlLjlbList>
        <ZtLjbjList
          ref="ZtLjbjListRef"
          @dataSource="getCompData"
          @handleModelEdit="handleEdit"
          @itemInfo="getDetails"
          @preview="handleEdit"
        ></ZtLjbjList>
        <div v-if="false">
          <div class="title">上传图纸</div>
          <div class="">
            <div class="upload upload_box">
              <a-upload-dragger
                style="height: 100px;"
                name="file"
                :multiple="true"
                accept=".pdf,.jpg,.png,.stp,.step,.sldprt,.prt,.ipt,.par,.catpart,.igs,.x_t"
                :showUploadList="false"
                :headers="tokenHeader"
                :action="uploadAction"
                @change="handleChange"
              >
                <a-icon style="font-size: 100px;color: #1890FF;" type="cloud-upload" />
                <p style="font-size: 22px;">将文件拖到此处，或点击上传</p>
                <p>
                  支持3D格式：<span style="">.stp, .step, .sldprt, .prt, .ipt, .par, .catpart, .igs，.x_t </span>
                  支持2D格式：<span class="upload_label">.pdf, .dwg, .dxf, .slddrw, .png, </span> 支持压缩包格式：<span
                    class="upload_label"
                    >.zip，.rar</span
                  >
                </p>
                <p>
                  支持上传<em class="file_name" @click="listFile">物料管理清单</em>（.xlsx）导入零件信息。 具体操作见<em
                    class="file_name"
                    @click="listFile"
                    >《操作手册》</em
                  >
                </p>
              </a-upload-dragger>
              <!-- <div style="margin-top: 10px;">
                <a-alert banner message="严禁生产违禁产品，如管制刀具、枪支弹药等。" type="warning" />
              </div> -->
            </div>
          </div>
        </div>
      </a-spin>
    </a-card>
    <!-- <AllPreview
      :visible="visible"
      :urlArr="['https://minio.mymooo.com/fbprod/250507/250507095223852_d5dabcf6-fce5-4fc3-a77d-3010148891e6.stl']"
    ></AllPreview> -->

    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="previewType" @close="closePreviewFile">
      <OperatingArea ref="operatingAreaRef" @close="closePreviewFile"> </OperatingArea>
    </PreviewFileAndEdit>

    <!-- pdf预览 编辑操作区-->
    <AllPreview width="80vw" :urlArr="urlArr" :visible="pdfVisible">
      <div style="height: 80vh;width: 30vw;margin-left: 10px;">
        <OperatingArea ref="operatingAreaRef2" @close="pdfVisible = false"> </OperatingArea>
      </div>
    </AllPreview>
    <!-- 费用信息 -->
    <Expense ref="expense"></Expense>
  </div>
</template>

<script>
import { ModelStl } from 'vue-3d-model'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
// import AllPreview from './AllPreview.vue'
import PreviewFileAndEdit from './PreviewFileAndEdit.vue'
import AllPreview from '@/components/common/AllPreview.vue'
import OperatingArea from './OperatingArea.vue'
import Expense from './Expense.vue'
import JEllipsis from '@/components/jeecg/JEllipsis'
import ZttlLjlbList from './modules/ZttlLjlbList.vue'
import ZtLjbjList from './ZtLjbjList.vue'
import { columns, dataSource, statusList } from './setting'
import { getAction, getLongAction, postAction, putAction, deleteAction } from '@api/manage'

export default {
  name: 'QuotationDetails',
  mixins: [JeecgListMixin, JEllipsis, mixinDevice],
  components: { ModelStl, AllPreview, PreviewFileAndEdit, OperatingArea, Expense, ZttlLjlbList, ZtLjbjList },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  data() {
    return {
      description: '报价详情',
      columns,
      dataSource,
      statusList,
      // uploadAction: window._CONFIG['domianURL'] + '/sys/common/upload',
      uploadAction: window._CONFIG['domianURL'] + '/ZtKhBj/ztLjbj/aiZipUpload',
      zttlBjdId: '',
      uploadData: {
        id: ''
      },
      previewType: false,
      spinning: true,
      uploadShow: false,
      itemInfo: {
        dh: '',
        ljNum: 0,
        ybjNum: 0,
        kh: '',
        bjjd: ''
      },
      url: {
        // list: '/ztbj/zttlBmclcb/test',
        // delete: '/ztbj/zttlBmclcb/delete',
        // deleteBatch: '/ztbj/zttlBmclcb/deleteBatch',
        // exportXlsUrl: '/ztbj/zttlBmclcb/exportXls',
        importExcelUrl: 'ztbj/zttlLjlb/importExcel'
      },
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
      urlArr: [],
      disableMixinCreated: true,
      visible: false,
      previewType: false,
      pdfVisible: false,
      isShow: false,
      spinning: false,
      dataList: [],
      aiIdentifyTP: {},
      EditInfo: {}
    }
  },
  created() {},
  activated() {
    this.getZttlBjdId()
    this.getDetails()
    this.initList()
    console.log('activated')
  },
  deactivated() {
    console.log('deactivated')
    this.$refs.ZttlLjlbListRef.onClearSelected() //清空选中状态
    // this.$refs.ZttlLjlbListRef.dataSource = []
  },
  mounted() {
    // setTimeout(() => {
    //   this.visible = true
    // }, 3000)
  },

  methods: {
    // uploadData(val) {
    //   console.log('value', val)
    // },
    calculatePercentage(totalPrice, itemPrice) {
      if (typeof totalPrice !== 'number' || typeof itemPrice !== 'number' || totalPrice === 0) {
        return 0
      }
      const percentage = (itemPrice / totalPrice) * 100
      console.log('totalPrice', totalPrice)
      console.log('itemPrice', itemPrice)
      console.log('value', itemPrice / totalPrice)
      console.log('percentage', percentage)
      if (!isFinite(percentage)) {
        return 0
      }
      return Math.round(percentage * 100) / 100
    },
    getDetails() {
      const params = { id: this.itemInfo.id, pageNo: 1, pageSize: 10 }
      getAction('/ZtKhBj/ztKhBj/list', params).then(res => {
        // console.log('res----', res)
        if (res.code === 200) {
          const { records } = res.result
          if (records.length) {
            this.itemInfo = records[0]
          }
        }
        // this.itemInfo =  {}
      })
    },
    initList(clear = true) {
      if (clear) {
        this.$refs.ZtLjbjListRef.dataSource = []
      }
      this.$refs.ZtLjbjListRef.init()
    },
    closePreviewFile(load) {
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        this.getDetails()
        this.initList(false)
      }
    },
    getZttlBjdId() {
      if (this.$route.params && this.$route.params.id) {
        this.zttlBjdId = this.$route.params.id
        this.uploadData.id = this.zttlBjdId
        window.localStorage.setItem('zttlBjdId', this.zttlBjdId)
      } else {
        const ztbjId = window.localStorage.getItem('zttlBjdId')
        if (ztbjId) {
          this.zttlBjdId = ztbjId
          this.uploadData.id = this.zttlBjdId
        }
      }
      const itemStr = window.localStorage.getItem('itemInfo')
      if (itemStr) {
        // 有值，解析 JSON
        const item = JSON.parse(itemStr)
        this.itemInfo = item
      }
    },
    downAllFile() {},
    handleClickExportXls() {
      this.$refs.ZtLjbjListRef.handleExportXls('零件列表')
    },
    getCompData(value) {
      // console.log('getCompData', value)
      this.dataList = value
      this.getDetails()
    },
    handleChange({ file, fileList, event }) {
      this.spinning = true
      console.log('file', file)
      if (file.status === 'done') {
        console.log('file', file)
        this.spinning = false
        this.$message.success('上传成功')
        this.initList()
        // if (file.response.code === 0) {
        //   this.isThreeDModelFile(file.response.message)
        //     ? this.getThereDIdentify(file.response.message)
        //     : this.getAiIdentifyTP(file.response.message)
        // }
      } else if (file.status === 'error') {
        this.$message.error('上传失败')
        this.spinning = false
      }
      this.isShow = true
    },
    getAiIdentifyTP(fileName, id = '') {
      const data = {
        id: this.zttlBjdId,
        file: fileName
      }
      this.spinning = true
      getLongAction('/ZtKhBj/ztLjbj/aiZipUpload', data)
        .then(res => {
          if (res.success) {
            this.aiIdentifyTP = res.result
            this.$message.success('识别成功')
            this.initList()
            // this.getDetails()
          } else {
            this.$message.error('识别失败')
          }
        })
        .finally(() => {
          this.spinning = false
        })
    },
    getThereDIdentify(fileName, id = '') {
      const data = {
        pid: this.zttlBjdId,
        id: '',
        imgUrl: fileName
      }
      this.spinning = true
      getLongAction('/ztbj/zttlLjlb/thereDIdentify', data)
        .then(res => {
          if (res.success) {
            this.aiIdentifyTP = res.result
            this.$message.success('识别成功')
            //
            this.initList()
            // this.getDetails()
          } else {
            this.$message.error('识别失败')
          }
        })
        .finally(() => {
          this.spinning = false
        })
    },
    isThreeDModelFile(filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some(ext => lowerName.endsWith(ext))
    },
    openExpense() {
      this.$refs.expense.init()
    },
    handleEdit(item, preview) {
      // console.log('handleEdit----------', item, preview)
      item.threeDFile = item.files.split(',').filter(item => item.includes('.stl'))[0]
      console.log('handleEdit----------', item, preview)
      if (!item.threeDFile || !item.files) {
        this.$message.warning('文件不存在')
        return
      }
      const result = this.isThreeDModelFile(item.threeDFile)
      this.previewType = preview
      if (result) {
        this.visible = true
        this.$nextTick(() => {
          this.EditInfo = item
          if (!this.previewType) {
            this.$refs.operatingAreaRef.init(item)
          }
          this.$refs.previewFileAndEditRef.init(item)
        })
      } else {
        this.pdfVisible = true
        const url = this.getImgView(item.threeDFile)
        this.urlArr = [url]
        this.$nextTick(() => {
          this.$refs.operatingAreaRef2.init(item)
        })
      }
    },
    listFile(e) {
      // 阻止冒泡事件
      e.stopPropagation()
      // console.log(111212121212)
    },
    onSelectChange() {
      // console.log('onSelectChange')
      // console.log(this.selectedRowKeys)
    },
    handleTableChange() {
      // console.log('handleTableChange')
    }
  }
}
</script>

<style scoped>
.QuotationDetails {
  height: 100%;
  width: 100%;
  display: flex;
}
.quotation-info {
  width: 100%;
  padding: 6px 10px;
  background-color: #f9f9f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-sizing: border-box;
  border-radius: 5px;
}
.item {
  flex: 1;
}
.item:nth-child(1) {
  flex: none;
  width: 215px;
}
.item > div {
  margin-bottom: 10px;
}
.quotation-left {
  flex: 1;
  /* width: 54%; */
  display: flex;
  align-items: center;
}

.progress_box {
  display: flex;
  align-items: center;
}
.progress {
  position: relative;
  margin-bottom: -3px;
  flex: 1;
  border-radius: 10px;
  height: 15px;
  width: 152px;
  background: #ebeef5;
}
.progtrss-text {
  position: absolute;
  height: 100%;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.progress-bar {
  width: 80%;
  height: 15px;
  line-height: 15px;
  border-radius: 10px;
  background: #1890ff;
  /* padding-left: 7px; */
}
/deep/ .ant-descriptions-item {
  /* display: flex;
  align-items: center; */
}
.total {
  font-size: 30px;
  font-weight: 700;
  color: #1890ff;
  transform: scale(1.5);
}
.quotation-right {
  flex: 1;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  height: 100%;
}
.upload {
  width: 300px;
}
.upload_box {
  height: 100px;
  /* width: 100%; */
  width: 300px;
  background-color: #1890ff0f;
  /* margin-bottom: 50px; */
}
.upload_label {
  color: rgb(0, 0, 0);
}
.file_name {
  color: rgb(64, 158, 255);
  font-style: normal;
}
.icon-size {
  font-size: 26px;
}
.btn {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #1890ff;
  padding: 10px;
  border-radius: 10px;
}
.title {
  padding-left: 10px;
  margin-bottom: 10px;
  font-weight: 700;
  font-size: 16px;
  border-left: 4px solid #1890ff;
}
.select {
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
  flex: 1;
  padding-left: 5px;
}
.info-item {
  display: flex;
  align-items: center;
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
}
</style>
