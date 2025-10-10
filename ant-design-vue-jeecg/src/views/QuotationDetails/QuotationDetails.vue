<template>
  <div class="big_box">
    <a-card style="border: none" class="home_box" :bodyStyle="{ height: '100%' }">
      <a-spin :spinning="spinning" class="spnning-H">
        <div class="QuotationDetails">
          <div class="quotation-info">
            <div class="quotation-left">
              <a-descriptions title="" style="margin-top: 10px">
                <a-descriptions-item label="报价单号">
                  <!-- <span>{{ itemInfo.bjdh }} </span> -->
                  <j-ellipsis :value="itemInfo.id" :length="20"></j-ellipsis>
                </a-descriptions-item>
                <a-descriptions-item label="零件数量">
                  <j-ellipsis :value="itemInfo.ljNum" :length="10" v-if="itemInfo.ljNum"></j-ellipsis>
                  <template v-else>
                    {{ itemInfo.ljNum }}
                  </template>
                </a-descriptions-item>
                <a-descriptions-item label="已审核报价数量">
                  <j-ellipsis :value="itemInfo.ybjNum" :length="10" v-if="itemInfo.ybjNum"></j-ellipsis>
                  <template v-else>
                    {{ itemInfo.ybjNum }}
                  </template>
                </a-descriptions-item>
                <a-descriptions-item label="客户信息">
                  <j-ellipsis :value="itemInfo.kh_dictText" :length="10"></j-ellipsis>
                </a-descriptions-item>
                <a-descriptions-item label="强瑞编码">
                  <j-ellipsis :value="itemInfo.qrbm" :length="30"></j-ellipsis>
                  <!-- <j-ellipsis class="wrap-text" :value="itemInfo.qrbm" :length="50"></j-ellipsis> -->
                  <!-- <j-ellipsis :value="itemInfo.qrbm" :length="10"></j-ellipsis> -->
                </a-descriptions-item>
                <a-descriptions-item label="报价进度" class="test">
                  <div class="progress">
                    <div class="progtrss-text">
                      {{ calculatePercentage(itemInfo.totalNum, itemInfo.zdbjNum * 0.5 + itemInfo.ybjNum) }}%
                    </div>
                    <div
                      class="progress-bar"
                      :style="{
                        width: `${calculatePercentage(itemInfo.totalNum, itemInfo.zdbjNum * 0.5 + itemInfo.ybjNum)}%`,
                      }"
                    ></div>
                  </div>
                </a-descriptions-item>
              </a-descriptions>
              <div
                v-if="!disableUpdateUser"
                class="item"
                style="
                  text-align: center;
                  min-width: 125px;
                  max-width: 100%; /* 允许元素宽度达到父容器宽度 */
                  width: auto; /* 保持元素宽度为自适应宽度 */
                "
              >
                <div class="" style="color: rgba(0, 0, 0, 0.85)">总费用(元)</div>
                <div class="total">
                  <template v-if="itemInfo.fyTotal">
                    {{ Number(itemInfo.fyTotal).toFixed(2) | comma }}
                  </template>
                  <template v-else> 0 </template>
                </div>
              </div>
            </div>
            <div class="quotation-right">
              <div class="upload upload_box">
                <!-- 批量-- -->
                <a-upload-dragger
                  :disabled="disableStatus"
                  style="height: 100px"
                  name="file"
                  :accept="acceptFileTypes"
                  :file-list="zipFileListCopy"
                  :multiple="true"
                  :showUploadList="false"
                  :headers="tokenHeader"
                  :action="uploadAction"
                  :customRequest="customRequest"
                  :beforeUpload="beforeUpload"
                  @change="handleChange2"
                >
                  <a-icon style="font-size: 24px; color: #1890ff" type="cloud-upload" />
                  <p style="font-size: 14px">将文件拖到此处，或点击上传</p>
                  <p>
                    支持格式：<span class="upload_label">{{ supportedFormatsText }}</span>
                  </p>
                </a-upload-dragger>
              </div>
              <!-- <div class="btn" @click="handleClickExportXls">
                <div><a-icon type="export" /></div>
                导出全部报价单
              </div> -->
              <!-- <div
                v-if="!disableUpdateUser"
                class="btn"
                :class="{ 'btn-disabled': !isExportEnabled }"
                @click="isExportEnabled ? handleClickExportXls() : null"
              >
                <div><a-icon type="export" /></div>
                导出全部报价单
              </div> -->
              <div v-if="!disableUpdateUser" class="btn" @click="handleClickExportXls()">
                <div><a-icon type="export" /></div>
                导出全部报价单
              </div>
            </div>
          </div>
        </div>
        <ZtLjbjList
          :disableUpdateUser="!disableUpdateUser"
          style="height: calc(100% - 112px); overflow: auto"
          :disableStatus="disableStatus"
          ref="ZtLjbjListRef"
          @dataSource="getCompData"
          @handleModelEdit="handleEdit"
          @preview="handleEdit"
        ></ZtLjbjList>
      </a-spin>
    </a-card>

    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit
      ref="previewFileAndEditRef"
      :visible="visible"
      :preview="previewType"
      @close="closePreviewFile"
      @confirmClose="confirmClose"
    >
      <OperatingArea
        :disableStatus="disableStatus"
        ref="operatingAreaRef"
        @close="closePreviewFile"
        @changeTu="changeTu"
        @successClose="successClose"
      >
      </OperatingArea>
    </PreviewFileAndEdit>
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
import ZtLjbjList from './ZtLjbjList.vue'
import { columns, dataSource, statusList } from './setting'
import { getAction, uploadZipAction, getLongAction, postAction, putAction, deleteAction } from '@api/manage'
import store from '@/store/'
import { ACCESS_TOKEN } from '@/store/mutation-types'
import { mapActions, mapState } from 'vuex'

import { v4 as uuidv4 } from 'uuid'
import Vue from 'vue'
import JSZip from 'jszip'
import {
  SUPPORTED_FILE_TYPES,
  CASE_SENSITIVE,
  getSupportedFormatsText,
  getAcceptFileTypes,
  isValidFileType,
  getFileExtension,
  getFileNameWithoutExtension,
  isZipFile,
  isPdfFile,
  is3DFile,
} from './upload-config'

export default {
  name: 'QuotationDetails',
  mixins: [JeecgListMixin, JEllipsis, mixinDevice],
  components: { ModelStl, AllPreview, PreviewFileAndEdit, OperatingArea, Expense, ZtLjbjList },
  computed: {
    ...mapState('uploadState', ['errorMessages', 'fileList']),
    importExcelUrl: function () {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    },
    tokenHeader() {
      return {
        'X-Access-Token': Vue.ls.get(ACCESS_TOKEN),
      }
    },
    // 动态生成accept属性
    acceptFileTypes() {
      return getAcceptFileTypes()
    },
    // 支持格式的显示文本
    supportedFormatsText() {
      return getSupportedFormatsText()
    },
    isExportEnabled() {
      const progress = this.calculatePercentage(
        this.itemInfo.totalNum,
        this.itemInfo.zdbjNum * 0.5 + this.itemInfo.ybjNum
      )
      return progress === 100
    },
  },
  watch: {
    zipFileList: {
      handler(val) {
        if (val.length === 0) return

        const totalList = val.filter((item) => !(item.status === 2 && item.stop))
        const totalFiles = totalList.length
        const recognizedFiles = totalList.filter((item) => item.status === 5).length

        // const totalFiles = val.length
        // const recognizedFiles = val.filter((file) => file.status === 5).length
        if (recognizedFiles / totalFiles === 1) {
          this.initList()
          //暂时停止-------------------------------------------------
          // this.endTime = performance.now()
          // const total = (this.endTime - this.startTime) / 1000
          // this.$message.success(
          //   `识别成功 总耗时 ${total.toFixed(2)}s ,预计单个 耗时 ${(total / totalFiles).toFixed(2)}s`
          // )
          // this.zipFileList = []
          // this.updateList([]) //更新vuex数据
          // this.openModal(false)
          // this.initList()
          // // this.getDetails() 停止
          // this.endTime = 0
          // this.startTime = 0
        }
        // 排序
        this.dataList2 = this.zipFileList.filter((item) => item.status).sort((a, b) => a.status - b.status)
        const value = isFinite(recognizedFiles / totalFiles) ? (recognizedFiles / totalFiles) * 100 : 0
        console.log('value', value)
        const progressValue = Number(value.toFixed(2))
        this.updateList(this.dataList2, progressValue) //更新vuex数据
      },
      deep: true,
    },
  },
  data() {
    return {
      disableUpdateUser: false,
      description: '报价详情',
      dataList2: [],
      disableStatus: false, // 是否派单状态
      // 从配置文件导入的常量
      SUPPORTED_FILE_TYPES,
      CASE_SENSITIVE,
      columns,
      dataSource,
      statusList,
      // uploadAction: window._CONFIG['domianURL'] + '/sys/common/upload',
      // uploadAction: window._CONFIG['domianURL'] + '/ZtKhBj/ztLjbj/aiZipUpload',
      uploadAction: '/ZtKhBj/ztLjbj/aiZipUpload',
      fileNameList: [],
      zttlBjdId: '',
      uploadData: {
        id: '',
      },
      startTime: 0,
      endTime: 0,
      columns: [
        {
          title: '消息id',
          align: 'center',
          dataIndex: 'msgId',
          scopedSlots: { customRender: 'msgId' },
        },
        {
          title: '文件名',
          align: 'center',
          dataIndex: 'name',
          scopedSlots: { customRender: 'name' },
        },
        {
          title: '状态',
          align: 'center',
          dataIndex: 'status',
          scopedSlots: { customRender: 'status' },
        },
        {
          title: '进度',
          align: 'center',
          dataIndex: 'percent',
          scopedSlots: { customRender: 'percent' },
        },
      ],
      // previewType: false,
      spinning: true,
      uploadShow: false,
      itemInfo: {
        dh: '',
        ljNum: '',
        ybjNum: '',
        kh: '',
        bjjd: '',
      },
      zipFileList: [],
      zipFileListCopy: [],
      debounceTimer: null, // 用于防抖的定时器
      debounceDuration: 300, // 防抖时间间隔（毫秒）
      fileIds: [],
      url: {
        importExcelUrl: 'ztbj/zttlLjlb/importExcel',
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
      timeoutObj: null,
    }
  },
  created() {
    const buttonAuth = window.sessionStorage.getItem('LOGIN_USER_BUTTON_AUTH')
    if (buttonAuth) {
      const list = JSON.parse(buttonAuth)
      console.log('list', list)
      if (list && list.length > 0) {
        list.filter((item) => {
          if (item.action === 'upload:file') {
            this.disableUpdateUser = true
          }
        })
      }
    }
    console.log('buttonAuth', buttonAuth)
    // console.log('created', this.$router)
    // console.log('route', this.$route)
    console.log('created---------------------------------------------------')
    // this.$bus.$on('getNewData', (query) => {
    //   console.log('mounted-getNewData')
    //   this.getZttlBjdId()
    // })
  },
  activated() {
    this.getZttlBjdId()
    // this.getDetails()
    if (this.$route.params && this.$route.params.disableRequest) {
    } else {
      this.initList()
    }
    // this.getFileNameList()
    console.log('activated')
    this.$bus.$on('getNewData', (query) => {
      console.log('activated-getNewData')
      this.getZttlBjdId()
    })
  },
  deactivated() {
    console.log('deactivated')
    this.$bus.$off('getNewData')
    this.$refs.ZtLjbjListRef.onClearSelected() //清空选中状态
    // this.$refs.ZttlLjlbListRef.dataSource = []
  },
  mounted() {
    console.log('itemInfo', this.itemInfo)
    console.log('mounted--------------------------------')
    this.initWebSocket()
    this.heartCheckFun()
    // 监听事件
    this.$bus.$on('event-upload', (data) => {
      console.log('event-upload', data)
      this.zipFileList = data
      this.updateList(data)
      if (data.length === 0) {
        this.openModal(false)
      }
    })

    // 零件列表通知eventbus跳转事件
    this.$bus.$on('cfhandle2', (params) => {
      console.log('cfhandle2', params)
      console.log('on--------', this.$router, this.$route)
      const buttonAuth = window.sessionStorage.getItem('LOGIN_USER_BUTTON_AUTH')
      if (buttonAuth) {
        const list = JSON.parse(buttonAuth)
        console.log('list', list)
        if (list && list.length > 0) {
          list.filter((item) => {
            if (item.action === 'upload:file') {
              this.disableUpdateUser = true
            }
          })
        }
      }
      if (params && params.id) {
        this.zttlBjdId = params.id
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
        this.getAiZipUploadList(item.id)
        this.setItemid(item.id)
      }
      this.$refs.ZtLjbjListRef.queryParam.title = params.title
      this.$refs.ZtLjbjListRef.queryParam.szh = params.szh
      this.$refs.ZtLjbjListRef.search()
    })
    // 零件列表通知eventbus跳转事件 end------------------
  },
  destroyed: function () {
    // 在组件卸载前清除定时器
    if (this.debounceTimer) {
      clearTimeout(this.debounceTimer)
    }
    if (this.timer) {
      clearInterval(this.timer)
    }
    // 离开页面生命周期函数
    this.websocketOnclose()
    this.$bus.$off('event-upload')
    this.$bus.$off('getNewData')
    this.$bus.$off('cfhandle2')
  },
  methods: {
    ...mapActions('uploadState', ['updateList', 'openModal', 'addErrorMessage', 'clearErrorMessages', 'setItemid']),
    test() {
      console.log(`Execution Time: ${this.endTime - this.startTime} milliseconds.`)
    },
    beforeUpload(file, fileList) {
      console.log('file', file)
      console.log('beforeUpload', fileList)

      // 检查文件类型是否支持
      const isValidType = isValidFileType(file.name)
      if (!isValidType) {
        this.$message.error(`不支持的文件格式: ${getFileExtension(file.name)}`)
        return false
      }

      fileList.forEach((item) => {
        if (!item.msgId) {
          const msgId = this.getUuid()
          item.msgId = msgId
          this.fileIds = [...this.fileIds, 'aiZipUpload-' + msgId]
        }
      })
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
    async handleChange2({ file, fileList, event }) {
      // 清除之前的定时器
      if (this.debounceTimer) {
        clearTimeout(this.debounceTimer)
      }
      // 设置新的定时器，延迟执行处理逻辑
      this.debounceTimer = setTimeout(async () => {
        console.log('handleChange2--------------------')
        console.log('file', file)
        console.log('fileList', fileList)
        console.log('event', event)

        console.log('websocket', this.websock)
        if (this.websock && this.websock.readyState !== 1) {
          // this.$message.error('websocket未连接')
          this.reconnect()
        }

        // 处理文件分组和打包
        const processedFiles = await this.processFiles(fileList)

        // 更新 fileList

        this.startTime = performance.now()
        this.openModal(true)
        this.zipFileListCopy = []
        //增加文件校验规则 缺失的不做后续处理
        if (this.errorMessages.length > 0) {
          // 检查是否有致命错误（缺少PDF文件等）
          const hasFatalError = this.errorMessages.some((msg) => msg.message.includes('[致命错误]'))

          if (hasFatalError) {
            this.$message.error('文件校验失败，请查看错误信息')
            return
          } else {
            // 只有重复文件错误，显示警告但继续处理
            this.$message.warning('部分文件已存在，将跳过上传')
          }
        }
        this.zipFileListCopy = processedFiles.map((item, index) => {
          var that = this
          return {
            ...item,
            statusText: '等待上传',
            status: 4,
            timer: null,
            percent: 0,
          }
        })
        this.zipFileList = processedFiles.map((item, index) => {
          var that = this
          return {
            ...item,
            statusText: '等待上传',
            status: 4,
            timer: null,
            percent: 0,
          }
        })
        // 判断是否为最后一次触发
        console.log('this.zipFileList', this.zipFileList.length === processedFiles.length)

        this.uploadZips(this.zipFileList)
      }, this.debounceDuration)
    },
    // 逐个上传压缩包
    async uploadZips(list) {
      console.log('list', list)
      const requestList = list.map((file) => {
        const obj = {
          url: this.uploadAction,
          formData: null,
          msgId: file.msgId,
          name: file.name,
        }
        const formData = new FormData()
        formData.append('file', file.originFileObj)
        formData.append('id', this.zttlBjdId)
        formData.append('msgId', file.msgId)
        obj.formData = formData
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
              console.log('percent-------', percent)
              this.zipFileList.find((i) => i.msgId === msgId).percent = percent // 更新进度
              this.zipFileList.find((i) => i.msgId === msgId).status = 3 //
              this.zipFileList.find((i) => i.msgId === msgId).statusText = '上传中' //
              // 2025-08-18更新
              if (percent === 100) {
                this.zipFileList.find((i) => i.msgId === msgId).status = 2 //
                this.zipFileList.find((i) => i.msgId === msgId).statusText = '等待识别' //
              }
              console.log('msgId-----进度', msgId)
            },
            item.msgId
          )
          if (res.code === 200) {
            console.log('code2000', res)
          } else {
            const info = JSON.parse(res.result)
            console.log('http-----------------', info)
            this.zipFileList.find((i) => i.msgId === info.msgId).status = info.state
            this.zipFileList.find((i) => i.msgId === info.msgId).statusText = info.msg
          }
        } catch (e) {
          console.log(e)
          this.$message.error(`${item.name}上传失败,${e}`)
        }
      }
      console.log('上传完成')
      this.zipFileListCopy = []
      this.getAiZipUploadList(this.itemInfo.id)
    },
    initWebSocket: function () {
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
    websocketOnopen: function () {
      console.log('WebSocket连接成功')
      //心跳检测重置
      this.heartCheck.reset().start()
    },
    websocketOnerror: function (e) {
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
    websocketOnmessage: function (e) {
      console.log('-----接收消息-------', e.data)
      let data = eval('(' + e.data + ')') //解析对象
      console.log('websocketOnmessage', data)
      if (data.cmd === 'heartcheck') {
      } else {
        if (JSON.parse(data.msgTxt)) {
          setTimeout(() => {
            const info = JSON.parse(data.msgTxt)
            console.log('websoket------------------', info)
            const obj = this.zipFileList.find((i) => i.msgId === info.msgId)
            if (!obj) return
            this.zipFileList.find((i) => i.msgId === info.msgId).status = info.state
            this.zipFileList.find((i) => i.msgId === info.msgId).statusText = info.msg
            this.zipFileList.find((i) => i.msgId === info.msgId).success = info.success
            if (info.state === 5 && info.success) {
              // this.getDetails()
              // this.initList()
            }
            if (info.state === 1) {
              this.zipFileList.find((i) => i.msgId === info.msgId).timestamp = new Date().getTime()
            }
          }, 100)
        }
      }
      //心跳检测重置
      this.heartCheck.reset().start()
    },
    websocketOnclose: function (e) {
      console.log('connection closed (' + e + ')')
      if (e) {
        console.log('connection closed (' + e.code + ')')
      }
      this.reconnect()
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
      setTimeout(function () {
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
        reset: function () {
          clearTimeout(this.timeoutObj)
          //clearTimeout(this.serverTimeoutObj);
          return this
        },
        start: function () {
          var self = this
          this.timeoutObj = setTimeout(function () {
            //这里发送一个心跳，后端收到后，返回一个心跳消息，
            //onmessage拿到返回的心跳就说明连接正常
            that.websocketSend('HeartBeat')
            console.info('客户端发送心跳')
          }, this.timeout)
        },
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
    getDetails() {
      const params = { id: this.itemInfo.id, pageNo: 1, pageSize: 10 }
      getAction('/ZtKhBj/ztKhBj/list', params).then((res) => {
        // console.log('res----getDetails', res)
        if (res.code === 200) {
          const { records } = res.result
          if (records.length) {
            this.itemInfo = records[0]
            // console.log('itemInfo-----------', this.itemInfo)
            window.localStorage.setItem('itemInfo', JSON.stringify(this.itemInfo))
            this.disableStatus = this.itemInfo.state === '1' ? true : false
            // console.log('disableStatus',!this.disableStatus)
          }
        }
        // this.itemInfo =  {}
      })
    },
    getAiZipUploadList(id) {
      return getAction(`/ZtKhBj/ztLjbj/getAiZipUploadList?id=${id}`).then((res) => {
        if (res.code === 200) {
          // console.log('res', res)
          if (res.result.length > 0) {
            this.zipFileList = res.result.map((item) => {
              return {
                ...item,
                uid: item.msgId,
              }
            })
          } else {
            this.zipFileList = []
            this.updateList([]) //更新vuex数据
          }
        }
      })
    },
    initList(clear = true) {
      // console.log('this.$refs.ZtLjbjListRef', this.$refs.ZtLjbjListRef)
      if (clear) {
        this.$refs.ZtLjbjListRef.dataSource = []
      }
      this.$refs.ZtLjbjListRef.init()
      // this.$refs.ZtLjbjListRef.currantType = ''
    },
    changeTu() {
      this.$refs.previewFileAndEditRef.handleChange()
    },
    closePreviewFile(load) {
      // console.log('closePreviewFile', load)
      this.$refs.previewFileAndEditRef.close2()
      this.visible = false
      if (load) {
        // this.getDetails()
        this.initList(false)
      }
    },
    confirmClose(flag) {
      if (flag) {
        this.$refs.previewFileAndEditRef.successClose()
      } else {
        this.$refs.operatingAreaRef.confirm()
      }
      // this.$refs.previewFileAndEditRef.successClose()
    },
    successClose() {
      // console.log('successClose11')
      this.$refs.previewFileAndEditRef.successClose()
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
      // console.log('itemStr', itemStr)
      if (itemStr) {
        // 有值，解析 JSON
        const item = JSON.parse(itemStr)
        this.itemInfo = item
        // console.log('------------------------', item.itemInfo)
        this.getAiZipUploadList(item.id)
        this.setItemid(item.id)
      }
    },
    getUuid() {
      return uuidv4().replace(/-/g, '').substring(0, 8) // 取前8位
    },
    sleep(time) {
      return new Promise((resolve) => setTimeout(resolve, time))
    },
    // 处理文件列表：分组并打包非zip文件
    async processFiles(fileList) {
      // 清空之前的错误信息
      this.clearErrorMessages()
      // 获取文件名列表 排除已有文件名称
      await this.getFileNameList()
      await this.getAiZipUploadList(this.itemInfo.id)
      await this.sleep(300) // 等待数据加载
      if (this.fileList && this.fileList.length) {
        this.fileNameList = [...this.fileList.map((item) => item.name.replace('.zip', '').trim()), ...this.fileNameList]
        // 暂时去掉zip文件名，避免重复，后续需要再加上
        // this.fileNameList = []
      }
      console.log('this.fileNameList', this.fileNameList)

      const zipFiles = []
      const nonZipFiles = []

      // 分离zip文件和非zip文件
      fileList.forEach((file) => {
        if (isZipFile(file.name)) {
          zipFiles.push(file)
        } else {
          nonZipFiles.push(file)
        }
      })

      // 过滤已存在的zip文件（根据文件名基名判断），并记录错误
      const filteredZipFiles = []
      zipFiles.forEach((file) => {
        let baseName = getFileNameWithoutExtension(file.name)
        if (!CASE_SENSITIVE) {
          baseName = baseName.toLowerCase()
        }
        const matchKey = this.getMatchKey(baseName)
        if (this.fileNameList.includes(matchKey)) {
          const errorMessage = `[重复文件] 文件组 "${matchKey}" 已存在，跳过上传。原文件: ${file.name}`
          console.warn(errorMessage)
          this.addErrorMessage(errorMessage)
        } else {
          filteredZipFiles.push(file)
        }
      })

      // 按文件名分组非zip文件
      const groupedFiles = this.groupFilesByName(nonZipFiles)
      console.log('groupedFiles', groupedFiles)

      // 为每个分组创建zip文件
      const createdZipFiles = await this.createZipFilesFromGroups(groupedFiles)
      // 合并原有的zip文件和新创建的zip文件
      return [...filteredZipFiles, ...createdZipFiles]
    },
    async getFileNameList() {
      return getAction(`/ZtKhBj/ztLjbj/queryFileNameListByMainId?mainId=${this.zttlBjdId}`).then((res) => {
        if (res.code === 200) {
          console.log('res-------------------------', res.result)
          if (res.result && res.result.length > 0) {
            this.fileNameList = res.result
          } else {
            this.fileNameList = []
          }
        }
      })
    },
    // 按文件名分组文件，支持 _prt 后缀匹配（根据配置决定是否区分大小写）
    groupFilesByName(files) {
      const groups = {}

      files.forEach((file) => {
        let baseName = getFileNameWithoutExtension(file.name)

        // 根据配置决定是否转换为小写
        if (!CASE_SENSITIVE) {
          baseName = baseName.toLowerCase()
        }

        // 获取匹配的基础名称（处理 _prt 后缀）
        const matchKey = this.getMatchKey(baseName)

        if (!groups[matchKey]) {
          groups[matchKey] = []
        }
        groups[matchKey].push(file)
      })

      return groups
    },

    // 获取文件匹配的键值，支持 _prt _asm 后缀匹配
    getMatchKey(baseName) {
      const suffixes = ['_prt', '_asm']
      // 如果文件名以 _prt 结尾，则去掉 _prt 后缀作为匹配键
      const suffix = suffixes.find((s) => baseName.endsWith(s))
      if (suffix) {
        return baseName.slice(0, -suffix.length)
      }
      // 否则直接使用原文件名作为匹配键
      return baseName
    },

    // 从文件分组创建zip文件
    async createZipFilesFromGroups(groups) {
      const zipFiles = []

      for (const [baseName, files] of Object.entries(groups)) {
        // 检查文件组是否同时包含PDF和3D文件
        const hasPdf = files.some((file) => isPdfFile(file.name))
        const has3D = files.some((file) => is3DFile(file.name))
        console.log('baseName', baseName)
        // 若已存在同名文件组，则提示并跳过
        if (this.fileNameList.includes(baseName)) {
          const fileNames = files.map((f) => f.name).join(', ')
          const errorMessage = `[重复文件] 文件组 "${baseName}" 已存在，跳过上传。包含文件: ${fileNames}`
          console.warn(errorMessage)
          this.addErrorMessage(errorMessage)
          continue
        }

        if (!hasPdf || !has3D) {
          // 如果不同时包含PDF和3D文件，则记录错误信息
          const fileNames = files.map((f) => f.name).join(', ')
          const missingType = !hasPdf ? 'PDF文件' : '3D文件'
          const errorMessage = `[致命错误] 文件组 "${baseName}" 缺少${missingType}，无法组合打包。包含文件: ${fileNames}`

          console.warn(errorMessage)
          this.addErrorMessage(errorMessage)

          // 跳过这个文件组，不进行任何处理
          continue
        }

        if (files.length === 1) {
          // 如果只有一个文件，检查是否为zip文件
          const file = files[0]
          if (isZipFile(file.name)) {
            zipFiles.push(file)
          } else {
            // 单个非zip文件也需要打包
            const zipFile = await this.createZipFromFiles(files, `${baseName}.zip`)
            zipFiles.push(zipFile)
          }
        } else {
          // 多个文件，且满足打包条件，打包成zip
          const zipFile = await this.createZipFromFiles(files, `${baseName}.zip`)
          zipFiles.push(zipFile)
        }
      }

      return zipFiles
    },

    // 创建zip文件
    async createZipFromFiles(files, zipFileName) {
      const zip = new JSZip()

      // 添加文件到zip
      for (const file of files) {
        const fileData = await this.readFileAsArrayBuffer(file.originFileObj || file)
        zip.file(file.name, fileData)
      }

      // 生成zip文件
      const zipBlob = await zip.generateAsync({ type: 'blob' })

      // 创建新的File对象
      const zipFile = new File([zipBlob], zipFileName, { type: 'application/zip' })

      // 复制原始文件的属性
      const originalFile = files[0]
      return {
        ...originalFile,
        name: zipFileName,
        originFileObj: zipFile,
        size: zipFile.size,
        type: 'application/zip',
      }
    },

    // 读取文件为ArrayBuffer
    readFileAsArrayBuffer(file) {
      return new Promise((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = () => resolve(reader.result)
        reader.onerror = reject
        reader.readAsArrayBuffer(file)
      })
    },
    downAllFile() {},
    handleClickExportXls() {
      const { id, kh_dictText } = this.itemInfo
      this.$refs.ZtLjbjListRef.handleExportXls(`${id}-${kh_dictText}-零件报价单`)
    },
    getCompData(value) {
      // console.log('getCompData', value)
      this.dataList = value
      this.getDetails()
    },

    handleChange({ file, fileList, event }) {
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
      if (!item.files) {
        this.$message.warning('暂无数据')
        return
      }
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
      return this.threeFileType.some((ext) => lowerName.endsWith(ext))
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
    },
  },
}
</script>

<style scoped>
.big_box {
  height: 100%;
}
.home_box {
  height: 100%;
  /* height: calc(100vh - 52px - 59px - 34px); */
}
.spnning-H {
  height: 100%;
}
.QuotationDetails {
  /* height: 100%; */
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
::v-deep .ant-descriptions-item {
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
  /* flex: 1; */
  width: 39%;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  height: 100%;
}

/* 当 box1 消失时，box2 占满 */
.quotation-info:not(:has(.quotation-left)) .quotation-right {
  flex: 1;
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
  cursor: pointer;
}
.btn-disabled {
  opacity: 0.5;
  cursor: not-allowed !important;
  pointer-events: none;
}

.btn-disabled:hover {
  cursor: not-allowed !important;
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
::v-deep .home_box .ant-spin-nested-loading .ant-spin-container {
  height: 100%;
}
.wrap-text {
  word-wrap: break-word; /* 兼容旧浏览器 */
  overflow-wrap: break-word; /* 标准写法 */
}
</style>
