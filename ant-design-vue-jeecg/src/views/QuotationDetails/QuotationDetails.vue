<template>
  <div>
    <a-card style="border: none;">
      <a-card
        style="position: fixed;top: 0;left: 0;width: 30vw;height: auto;background-color: #fff;z-index: 1000;"
        class="box"
      >
        <a-button type="primary" @click="zipFileList = []">重置</a-button>
        <div style="width: 50%;margin: 10px auto;">
          <a-progress v-if="!!zipFileList.length" :percent="progressValue" size="small" />
        </div>
        <a-table ref="table" size="middle" :scroll="{ x: true }" rowKey="id" :columns="columns" :dataSource="dataList2">
          <!-- <template slot="msgId" slot-scope="text,record"></template> -->
          <!-- <template slot="name" slot-scope="text,record"></template> -->
          <template slot="status" slot-scope="text, record">
            <span>{{ record.statusText }}</span>
            <!-- <span v-if="text === '0'">上传中</span>
            <span v-if="text === '1'">识别中</span> -->
          </template>
          <template slot="percent" slot-scope="text, record">
            <a-progress v-if="record.status === 3" :percent="text" size="small" />
            <!--  -->
            <template v-if="record.status === 2">
              <a-icon type="pause-circle" />
            </template>
            <template v-if="record.status === 1">
              <a-icon type="sync" spin />
            </template>
            <template v-if="record.status === 4">
              <!-- <a-icon type="pause-circle" /> -->
              <a-icon type="pause-circle" />
            </template>
            <template v-if="record.status === 5">
              <a-icon type="check-circle" theme="twoTone" two-tone-color="#52c41a" />
            </template>
          </template>
        </a-table>
      </a-card>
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
                <!-- 批量-- -->
                <a-upload-dragger
                  style="height: 100px;"
                  name="file"
                  accept=".zip"
                  :file-list="zipFileList"
                  :multiple="true"
                  :showUploadList="false"
                  :headers="tokenHeader"
                  :action="uploadAction"
                  :customRequest="customRequest"
                  :beforeUpload="beforeUpload"
                  @change="handleChange2"
                >
                  <!-- <a-upload-dragger
                  style="height: 100px;"
                  name="file"
                  accept=".zip"
                  :multiple="true"
                  :showUploadList="false"
                  :data="uploadData"
                  :headers="tokenHeader"
                  :action="uploadAction"
                  :beforeUpload="beforeUpload"
                  @change="handleChange"
                > -->
                  <!-- :directory="true" -->

                  <!-- 原来 -->
                  <!-- <a-upload-dragger
                  style="height: 100px;"
                  name="file"
                  accept=".zip"
                  :multiple="true"
                  :showUploadList="false"
                  :data="uploadData"
                  :headers="tokenHeader"
                  :action="uploadAction"
                  :beforeUpload="beforeUpload"
                  @change="handleChange"
                > -->
                  <a-icon style="font-size: 24px;color: #1890FF;" type="cloud-upload" />
                  <p style="font-size: 14px;">将文件拖到此处，或点击上传</p>
                  <p>
                    <!--    支持3D格式：<span style="">.stp, .step, .sldprt, .prt, .ipt, .par, .catpart, .igs，.x_t </span>
                    支持2D格式：<span class="upload_label">.pdf, .dwg, .dxf, .slddrw, .png, </span>  -->
                    支持压缩包格式：<span class="upload_label">.zip</span>
                  </p>
                </a-upload-dragger>
              </div>
              <div class="upload" v-if="false">
                <!-- <a-upload-dragger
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
                </a-upload-dragger> -->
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
      </a-spin>
    </a-card>
    <!-- <AllPreview
      :visible="visible"
      :urlArr="['https://minio.mymooo.com/fbprod/250507/250507095223852_d5dabcf6-fce5-4fc3-a77d-3010148891e6.stl']"
    ></AllPreview> -->

    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="previewType" @close="closePreviewFile">
      <OperatingArea ref="operatingAreaRef" @close="closePreviewFile" @changeTu="changeTu"> </OperatingArea>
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
import { getAction, uploadZipAction, getLongAction, postAction, putAction, deleteAction } from '@api/manage'
import store from '@/store/'
import { ACCESS_TOKEN } from '@/store/mutation-types'

import { v4 as uuidv4 } from 'uuid'
import Vue from 'vue'

export default {
  name: 'QuotationDetails',
  mixins: [JeecgListMixin, JEllipsis, mixinDevice],
  components: { ModelStl, AllPreview, PreviewFileAndEdit, OperatingArea, Expense, ZttlLjlbList, ZtLjbjList },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
    // remainingPercentage() {
    //   const totalFiles = this.zipFileList.length
    //   if (totalFiles) {
    //     return 0
    //   }
    //   console.log('this.zipFileList', this.zipFileList)
    //   const recognizedFiles = this.zipFileList.filter(file => file.status === 5 && file.success).length
    //   console.log('recognizedFiles', recognizedFiles)
    //   const remainingFiles = totalFiles - recognizedFiles
    //   console.log('remainingFiles', remainingFiles)

    //   if (this.zipFileList.every(file => file.status === 5 && file.success)) {
    //     this.zipFileList = []
    //     this.fileIds = []
    //     if (remainingFiles / totalFiles === 1) {
    //       this.initList()
    //       this.getDetails()
    //     }
    //   }
    //   return isFinite(remainingFiles / totalFiles) ? (remainingFiles / totalFiles) * 100 : 0
    // }
  },
  watch: {
    zipFileList: {
      handler(val) {
        const totalFiles = val.length
        const recognizedFiles = val.filter(file => file.status === 5 && file.success).length
        console.log('计算', recognizedFiles, totalFiles)
        if (recognizedFiles / totalFiles === 1) {
          this.initList()
          this.getDetails()
        }
        this.dataList2 = this.zipFileList.filter(item => item.status).sort((a, b) => a.status - b.status)
        // this.dataList2 = this.zipFileList.sort((a, b) => a.status - b.status)
        const value = isFinite(recognizedFiles / totalFiles) ? (recognizedFiles / totalFiles) * 100 : 0
        console.log('value', value)
        this.progressValue = Number(value.toFixed(2))
      },
      deep: true
    }
  },
  data() {
    return {
      description: '报价详情',
      dataList2: [],
      columns,
      dataSource,
      statusList,
      // uploadAction: window._CONFIG['domianURL'] + '/sys/common/upload',
      uploadAction: window._CONFIG['domianURL'] + '/ZtKhBj/ztLjbj/aiZipUpload',
      zttlBjdId: '',
      uploadData: {
        id: ''
      },
      columns: [
        {
          title: '消息id',
          align: 'center',
          dataIndex: 'msgId',
          scopedSlots: { customRender: 'msgId' }
        },
        {
          title: '文件名',
          align: 'center',
          dataIndex: 'name',
          scopedSlots: { customRender: 'name' }
        },
        {
          title: '状态',
          align: 'center',
          dataIndex: 'status',
          scopedSlots: { customRender: 'status' }
        },
        {
          title: '进度',
          align: 'center',
          dataIndex: 'percent',
          scopedSlots: { customRender: 'percent' }
        }
      ],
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
      zipFileList: [],
      debounceTimer: null, // 用于防抖的定时器
      debounceDuration: 300, // 防抖时间间隔（毫秒）
      fileIds: [],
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
      EditInfo: {},
      progressValue: 0,
      // socket相关
      websock: null,
      lockReconnect: false,
      //websocket错误连接次数
      wsConnectErrorTime: 1,
      heartCheck: null,
      timeoutObj: null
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
    this.$refs.ZtLjbjListRef.onClearSelected() //清空选中状态
    // this.$refs.ZttlLjlbListRef.dataSource = []
  },
  mounted() {
    this.initWebSocket()
    this.heartCheckFun()
    // setTimeout(() => {
    //   this.visible = true
    // }, 3000)
  },
  destroyed: function() {
    // 在组件卸载前清除定时器
    if (this.debounceTimer) {
      clearTimeout(this.debounceTimer)
    }
    // 离开页面生命周期函数
    this.websocketOnclose()
  },
  methods: {
    beforeUpload(file, fileList) {
      console.log('file', file)
      console.log('beforeUpload', fileList)
      fileList.forEach(item => {
        if (!item.msgId) {
          const msgId = this.getUuid()
          item.msgId = msgId
          this.fileIds = [...this.fileIds, 'aiZipUpload-' + msgId]
        }
      })
      // this.uploadData.msgId = this.getUuid()
      // this.fileIds = [...this.fileIds, 'aiZipUpload-' + this.uploadData.msgId]
      return false
    },

    customRequest({ file, onProgress, onSuccess, onError }) {
      console.log('file', file)
      const formData = new FormData()
      formData.append('file', file)
      formData.append('id', this.zttlBjdId)
      // const msgId = this.getUuid()
      formData.append('msgId', file.msgId)
      // this.fileIds = [...this.fileIds, 'aiZipUpload-' + msgId]
      return uploadZipAction(this.uploadAction, formData, onProgress, file)
    },
    handleChange2({ file, fileList, event }) {
      // 清除之前的定时器
      if (this.debounceTimer) {
        clearTimeout(this.debounceTimer)
      }
      // 设置新的定时器，延迟执行处理逻辑
      this.debounceTimer = setTimeout(() => {
        console.log('handleChange2--------------------')
        console.log('file', file)
        console.log('fileList', fileList)
        console.log('event', event)
        // 更新 fileList

        this.zipFileList = fileList.map(item => {
          return {
            ...item,
            statusText: '等待上传',
            status: '3'
          }
        })
        // 判断是否为最后一次触发
        console.log('this.zipFileList', this.zipFileList.length === fileList.length)
        this.uploadZips(this.zipFileList)
      }, this.debounceDuration)
    },
    // 逐个上传压缩包
    async uploadZips(list) {
      console.log('list', list)
      const requestList = list.map(file => {
        const obj = {
          url: this.uploadAction,
          formData: null,
          msgId: file.msgId,
          name: file.name
        }
        const formData = new FormData()
        formData.append('file', file.originFileObj)
        formData.append('id', this.zttlBjdId)
        formData.append('msgId', file.msgId)
        obj.formData = formData
        // uploadZipAction(
        //   this.uploadAction,
        //   formData,
        //   val => {
        //     console.log('val', val)
        //   },
        //   file.msgId
        // )
        return obj
      })
      console.log('requestList', requestList)
      // 按顺序执行多个请求（串行）
      for (const item of requestList) {
        try {
          const res = await uploadZipAction(
            this.uploadAction,
            item.formData,
            ({ percent, msgId }) => {
              // console.log('percent', percent)
              // console.log('msgId', msgId)
              this.zipFileList.find(i => i.msgId === msgId).percent = percent // 更新进度
              this.zipFileList.find(i => i.msgId === msgId).status = 3 //
              this.zipFileList.find(i => i.msgId === msgId).statusText = '上传中' //
              console.log('msgId-----进度', msgId)
            },
            item.msgId
          )
          if (res.code === 200) {
            console.log('code2000', res)
            // if (JSON.parse(res.result)) {
            //   const info = JSON.parse(res.result)
            //   console.log('http-----------------', info)
            //   this.zipFileList.find(i => i.msgId === info.msgId).status = info.state
            //   this.zipFileList.find(i => i.msgId === info.msgId).statusText = info.msg
            // }
          } else {
            const info = JSON.parse(res.result)
            console.log('http-----------------', info)
            this.zipFileList.find(i => i.msgId === info.msgId).status = info.state
            this.zipFileList.find(i => i.msgId === info.msgId).statusText = info.msg
          }
          // const msgId = item.msgId
          // if (res.code === 200 && res.success) {
          //   this.zipFileList.find(i => i.msgId === msgId).percent = 50 // 更新进度
          //   this.zipFileList.find(i => i.msgId === msgId).status = '1' //
          //   this.zipFileList.find(i => i.msgId === msgId).statusText = '识别中' //
          // } else {
          //   this.zipFileList.find(i => i.msgId === msgId).status = '5' //
          //   this.zipFileList.find(i => i.msgId === msgId).statusText = '上传失败' //
          //   this.zipFileList.find(i => i.msgId === msgId).percent = 0 //
          // }
        } catch (e) {
          console.log(e)
          this.$message.error(`${item.name}上传失败,${e}`)
        }
      }
    },
    initWebSocket: function() {
      // WebSocket与普通的请求所用协议有所不同，ws等同于http，wss等同于https
      var userId = store.getters.userInfo.id
      var url =
        window._CONFIG['domianURL'].replace('https://', 'wss://').replace('http://', 'ws://') +
        '/websocket/ht/' +
        userId
      //console.log(url);
      //update-begin-author:taoyan date:2022-4-22 for:  v2.4.6 的 websocket 服务端，存在性能和安全问题。 #3278
      let token = Vue.ls.get(ACCESS_TOKEN)
      console.log('url', url)
      console.log('token', token)
      this.websock = new WebSocket(url, [token])
      //update-end-author:taoyan date:2022-4-22 for:  v2.4.6 的 websocket 服务端，存在性能和安全问题。 #3278
      this.websock.onopen = this.websocketOnopen
      this.websock.onerror = this.websocketOnerror
      this.websock.onmessage = this.websocketOnmessage
      this.websock.onclose = this.websocketOnclose
    },
    websocketOnopen: function() {
      console.log('WebSocket连接成功')
      //心跳检测重置
      this.heartCheck.reset().start()
    },
    websocketOnerror: function(e) {
      console.log('WebSocket连接发生错误，第%s次', this.wsConnectErrorTime)

      this.wsConnectErrorTime = this.wsConnectErrorTime + 1
      if (this.wsConnectErrorTime > 5) {
        console.log('WebSocket连接错误超过5次，就不再重新连了！')
        this.lockReconnect = true
        return
      }
      this.spinning = false
      this.reconnect()
    },
    websocketOnmessage: function(e) {
      console.log('-----接收消息-------', e.data)
      let data = eval('(' + e.data + ')') //解析对象
      console.log('websocketOnmessage', data)
      // if (JSON.parse(data.msgTxt)) {
      //   const info = JSON.parse(data.msgTxt)
      //   this.zipFileList.find(i => 'aiZipUpload-' + i.msgId === data.cmd).status = info.state
      //   // if(!info.success && info.state === 5){
      //   // }
      //   this.zipFileList.find(i => 'aiZipUpload-' + i.msgId === data.cmd).statusText = info.msg
      //   this.zipFileList.find(i => 'aiZipUpload-' + i.msgId === data.cmd).percent = 100
      // }
      if (data.cmd === 'heartcheck') {
      } else {
        if (JSON.parse(data.msgTxt)) {
          setTimeout(() => {
            const info = JSON.parse(data.msgTxt)
            console.log('websoket------------------', info)
            this.zipFileList.find(i => i.msgId === info.msgId).status = info.state
            this.zipFileList.find(i => i.msgId === info.msgId).statusText = info.msg
            this.zipFileList.find(i => i.msgId === info.msgId).success = info.success
            if (info.state === 5 && info.success) {
              // this.getDetails()
              // this.initList()
            }
          }, 20)
        }
      }
      //心跳检测重置
      this.heartCheck.reset().start()
    },
    websocketOnclose: function(e) {
      console.log('connection closed (' + e + ')')
      if (e) {
        console.log('connection closed (' + e.code + ')')
      }
      // this.reconnect()
    },

    websocketSend(text) {
      // 数据发送
      try {
        this.websock.send(text)
      } catch (err) {
        console.log('send failed (' + err.code + ')')
      }
    },
    reconnect() {
      var that = this
      if (that.lockReconnect) return
      that.lockReconnect = true
      //没连接上会一直重连，设置延迟避免请求过多
      setTimeout(function() {
        console.info('尝试重连...')
        that.initWebSocket()
        that.lockReconnect = false
      }, 5 * 1000)
    },
    heartCheckFun() {
      var that = this
      //心跳检测,每20s心跳一次
      that.heartCheck = {
        timeout: 20000,
        timeoutObj: null,
        serverTimeoutObj: null,
        reset: function() {
          clearTimeout(this.timeoutObj)
          //clearTimeout(this.serverTimeoutObj);
          return this
        },
        start: function() {
          var self = this
          this.timeoutObj = setTimeout(function() {
            //这里发送一个心跳，后端收到后，返回一个心跳消息，
            //onmessage拿到返回的心跳就说明连接正常
            that.websocketSend('HeartBeat')
            console.info('客户端发送心跳')
            //self.serverTimeoutObj = setTimeout(function(){//如果超过一定时间还没重置，说明后端主动断开了
            //  that.websock.close();//如果onclose会执行reconnect，我们执行ws.close()就行了.如果直接执行reconnect 会触发onclose导致重连两次
            //}, self.timeout)
          }, this.timeout)
        }
      }
    },
    // uploadData(val) {
    //   console.log('value', val)
    // },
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
      this.$refs.ZtLjbjListRef.currantType = ''
    },
    changeTu() {
      this.$refs.previewFileAndEditRef.handleChange()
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
    getUuid() {
      // return (
      //   Date.now().toString(36) +
      //   Math.random()
      //     .toString(36)
      //     .substring(2, 5)
      // )
      return uuidv4()
        .replace(/-/g, '')
        .substring(0, 8) // 取前8位
    },
    downAllFile() {},
    handleClickExportXls() {
      const { dh, kh_dictText } = this.itemInfo
      this.$refs.ZtLjbjListRef.handleExportXls(`${dh}-${kh_dictText}零件列表`)
    },
    getCompData(value) {
      // console.log('getCompData', value)
      this.dataList = value
      this.getDetails()
    },

    handleChange({ file, fileList, event }) {
      // console.log('file', file)
      // console.log('fileList', fileList)
      // console.log('event', event)
      console.log('file', file)
      console.log('file.response', file.response)
      // 接口响应
      if (file.response && file.response.code === 500) {
        this.$message.error(file.response.message)
        this.spinning = false
        return
      }
      // 进度
      console.log('percent', file.percent)
      if (file.status === 'done') {
        this.spinning = true
        // console.log('file', file)
        // this.spinning = false
        // this.$message.success('上传成功')
        // this.initList()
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

    openExpense() {
      this.$refs.expense.init()
    },
    handleEdit(item, preview, twoFile) {
      // console.log('handleEdit----------', item, preview)
      item.threeDFile = item.files.split(',').filter(item => item.includes('.stl'))[0]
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
    isThreeDModelFile(filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some(ext => lowerName.endsWith(ext))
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
