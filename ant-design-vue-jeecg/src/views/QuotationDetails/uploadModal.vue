<template>
  <div>
    <div class="tips">
      <a-progress
        @click="openModal2"
        size="small"
        :width="50"
        v-show="!fileIsShow && !!fileList.length"
        type="circle"
        :style="{ left: position.x + 'px', top: position.y + 'px' }"
        :percent="total"
      >
      </a-progress>
    </div>

    <a-modal
      title="文件列表"
      width="40vw"
      :zIndex="999"
      :visible="fileIsShow"
      @cancel="onClose"
      :footer="null"
      :closeIcon="render"
    >
      <a-card class="box">
        <div style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center">
          <div>总数: {{ fileList.length }}个， 完成： {{ fileList.filter((item) => item.status === 5).length }}个</div>
          <div>
            <a-button style="margin-right: 10px" type="danger" @click="clearAllFileList"> 清除所有 </a-button>
            <a-button type="danger" @click="confirm"> 暂停所有 </a-button>
          </div>
        </div>
        <!-- 错误信息显示区域 -->
        <div v-if="errorMessages.length > 0" class="error-messages-section" style="margin-bottom: 15px">
          <div class="error-header">
            <a-icon type="exclamation-circle" style="color: #faad14; margin-right: 8px" />
            <span style="font-weight: bold; color: #faad14">文件匹配警告 ({{ errorMessages.length }})</span>
            <a-button type="link" size="small" @click="clearAllErrors" style="float: right; padding: 0">
              清空全部
            </a-button>
          </div>
          <div class="error-list">
            <div v-for="error in errorMessages" :key="error.id" class="error-item">
              <div class="error-content">
                <a-icon type="warning" style="color: #faad14; margin-right: 8px" />
                <span>{{ error.message }}</span>
                <a-button
                  type="link"
                  size="small"
                  @click="removeError(error.id)"
                  style="float: right; padding: 0; color: #999"
                >
                  <a-icon type="close" />
                </a-button>
              </div>
              <div class="error-time">
                {{ formatTime(error.timestamp) }}
              </div>
            </div>
          </div>
        </div>
        <!-- <a-button type="primary" @click="sortArray">重置</a-button>
        <a-button type="primary" @click="resizeArray">重置</a-button>
        <a-button type="primary" @click="handleDetail">详情</a-button> -->
        <!-- {{ fileList }} -->
        <!-- {{ fileList.map((item) => item.status) }} -->

        <a-table
          ref="table"
          size="middle"
          :scroll="{ x: true }"
          rowKey="msgId"
          :columns="columns"
          :dataSource="fileList"
        >
          <template slot="status" slot-scope="text, record">
            <span v-if="record.stop && record.stop === true"> 已停止 </span>
            <span v-else>{{ status[text] }}</span>
            <!-- <span>{{ record.statusText }}</span> -->
          </template>
          <template slot="name" slot-scope="text, record">
            <j-ellipsis :value="text" :length="32"></j-ellipsis>
          </template>

          <!-- <template slot="beizhu" slot-scope="text, record">
            <span>{{ text }}</span>
          </template> -->
          <template slot="percent" slot-scope="text, record">
            <a-progress
              v-if="record.status === 3"
              @click="stopAiZipUpload(record.msgId, record)"
              :percent="text"
              size="small"
            />
            <template v-if="record.status === 2">
              <a-icon type="pause-circle" @click="stopAiZipUpload(record.msgId, record)" />
            </template>
            <template v-if="record.status === 1">
              <a-icon type="stop" v-if="record.stop && record.stop === true" />
              <a-icon type="sync" v-else spin @click="stopAiZipUpload(record.msgId, record)" />
            </template>
            <template v-if="record.status === 4">
              <a-icon type="pause-circle" @click="stopAiZipUpload(record.msgId, record)" />
            </template>
            <template v-if="record.status === 5 && record.success">
              <a-icon type="check-circle" theme="twoTone" two-tone-color="#52c41a" />
            </template>
            <!-- <template v-if="record.status === 5 && !record.success"> -->
            <template v-if="record.status === 5 && !record.success">
              <!-- <a-icon type="check-circle" /> -->
              <a-icon type="close-circle" theme="twoTone" two-tone-color="#fe1010bd" />
            </template>
          </template>
        </a-table>
        <!-- {{ zipFileList.map((item = item.percent)) }} -->
        <!-- <transition-group name="flip-list" tag="ul" v-if="false">
          <li v-for="item in fileList" :key="item.uid" class="list-item">
            <div class="content" style="padding-left: 20px;">
              {{ item.statusText }}
              <template v-if="item.status === 2">
                <a-icon type="pause-circle" />
              </template>
              <template v-if="item.status === 1">
                <a-icon type="sync" spin />
              </template>
              <template v-if="item.status === 4">
                <a-icon type="upload" />
              </template>
              <template v-if="item.status === 5 && item.success">
                <a-icon type="check-circle" theme="twoTone" two-tone-color="#52c41a" />
              </template>
              识别进度
              {{ `${item.percent}%`, }}
              文件进度
              {{ `${item.fileProgress}%`, }}
            </div>
            <div class="progress">
              <div
                class="progress-bar"
                :style="{
                  width: `${item.percent}%`,
                  backgroundColor: getProgressColor(item.percent),
                }"
              ></div>
            </div>
          </li>
        </transition-group> -->
      </a-card>
    </a-modal>

    <a-drawer
      v-if="false"
      title=""
      width="40vw"
      placement="right"
      :closable="false"
      :visible="visible"
      @close="onClose"
    >
    </a-drawer>
  </div>
</template>

<script>
import { shuffle } from 'lodash'
import { mapState, mapActions } from 'vuex'
import { getAction } from '@api/manage'
import demo from './demo.vue'
import store from '@/store/'

import { h, TransitionGroup } from 'vue'

export default {
  name: 'uploadModal',
  components: { demo },
  computed: {
    ...mapState('uploadState', ['fileList', 'progressValue', 'fileIsShow', 'errorMessages', 'itemId']),
    total() {
      const value = this.fileList.filter((item) => item.status === 5).length
      const total = value / this.fileList.length
      if (isFinite(total)) {
        return Number((total * 100).toFixed(2))
      } else {
        return 0
      }
    },
  },
  watch: {
    fileList: {
      // handler(val) {
        // console.log('modal----------val', val)
        // console.log('数组变化了！')
        // const arr = val.filter(item => {
        //   const threeMinutes = 1 * 60 * 1000
        //   if (item.status === 1) {
        //     if (Math.abs(item.timestamp - new Date().getTime()) > threeMinutes) {
        //       console.log('超过三分钟了！')
        //       return true
        //     } else {
        //       console.log('还没有超过三分钟！')
        //     }
        //   }
        //   // if ((item, (item = new Date().getTime() > 3 * 60 * 1000))) {
        //   //   return true
        //   // }
        // })
        // console.log('超arr', arr)
      // },
      // deep: true
    }
  },
  created(){
    console.log('11111',1)
  },
  mounted() {},

  // 离开页面生命周期函数
  destroyed() {
    // 离开页面生命周期函数
    // this.websocketOnclose()
  },
  //   beforeDestroy() {
  //     // 清除所有定时器
  //     Object.values(this.timers).forEach(timer => clearInterval(timer))
  //   },
  data() {
    return {
      visible: false,
      columns: [
        {
          title: '消息Id',
          align: 'center',
          dataIndex: 'msgId',
          scopedSlots: { customRender: 'msgId' },
        },
        {
          title: '文件名',
          align: 'center',
          dataIndex: 'name',
          scopedSlots: { customRender: 'name' },
          width: 120,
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
          width: 120,
        },
      ],
      // components: {
      //   body: {
      //     wrapper: (props, val) => {
      //       console.log('props', props)
      //       console.log('val', val)
      //       return h(
      //         TransitionGroup,
      //         {
      //           name: 'sort',
      //           tag: 'tbody',
      //           class: 'ant-table-tbody'
      //         },
      //         slots.default && slots.default()
      //       )
      //     }
      //   }
      // },
      array: [5, 3, 8, 4, 2, 7, 1, 6],
      zipFileList: [],
      debounceTimer: null, // 用于防抖的定时器
      debounceDuration: 300, // 防抖时间间隔（毫秒）
      // socket相关
      websock: null,
      lockReconnect: false,
      //websocket错误连接次数
      wsConnectErrorTime: 1,
      heartCheck: null,
      timeoutObj: null,
      //   拖动相关
      position: { x: 0, y: 0 },
      isDragging: false,
      dragOffset: { x: 0, y: 0 },
      //   颜色数组
      timers: null,
      status: {
        1: '识别中',
        2: '等待识别',
        3: '上传中',
        4: '等待上传',
        5: '识别完成',
      },
    }
  },

  methods: {
    ...mapActions('uploadState', ['updateList', 'openModal', 'clearErrorMessages', 'removeErrorMessage']),

    render() {
      return <a-icon type="minus" />
    },
    confirm() {
      this.$confirm({
        title: '提示',
        content: '确定要清除所有吗?',
        onOk: () => {
          this.clearAllFileList()
        },
        onCancel: () => {},
      })
    },
    stopAiZipUpload(msgId = '', record) {
      console.log('itemId', this.itemId)
      console.log('msgId', msgId)
      if (record && record.stop) {
        return
      }
      return getAction(`/ZtKhBj/ztLjbj/stopAiZipUpload?id=${this.itemId}&msgId=${msgId}`).then((res) => {
        if (res.code === 200) {
          console.log('res-----------', res)
          const list = res.result.map((item) => {
            return {
              ...item,
              uid: item.msgId,
            }
          })
          this.$bus.$emit('event-upload', list)
        }
      })
    },
    clearAllFileList() {
      this.stopAiZipUpload().then(() => {
        this.$bus.$emit('event-upload', [])
      })
      // this.$bus.$emit('event-upload', [])
    },
    onClose() {
      this.openModal(false)
    },
    openModal2() {
      this.openModal(true)
    },
    getProgressColor(percent) {
      if (percent === 0) return '#e0e0e0'
      if (percent <= 30) return '#ff5252'
      if (percent <= 40) return '#ffb142'
      if (percent < 100) return '#2e86de'
      return '#1dd1a1'
    },

    startProgressTimer(msgId) {
      // 如果已经存在定时器，先清除
      if (this.timers[msgId]) {
        clearInterval(this.timers[msgId])
      }

      // 设置新的定时器
      this.timers[msgId] = setInterval(() => {
        const fileIndex = this.zipFileList.findIndex((f) => f.msgId === msgId)
        if (fileIndex !== -1) {
          const file = this.zipFileList[fileIndex]
          if (file.percent < 95) {
            // 增加到95%停止
            file.percent += 1

            // 更新文件状态文本
            if (file.percent === 100) {
              file.statusText = '上传完成'
              file.status = 3
            }
          } else {
            clearInterval(this.timers[msgId])
            delete this.timers[msgId]
          }
        } else {
          clearInterval(this.timers[msgId])
          delete this.timers[msgId]
        }
      }, 1000)
    },
    resizeArray() {
      this.updateList([])
    },

    handleDetail() {
      this.updateList([])
      this.$router.push({ name: 'QuotationDetails' })
    },
    sortArray() {
      this.updateList(shuffle(this.fileList))
    },
    // 拖动相关
    startDrag(event) {
      console.log(1111)
      //   this.isDragging = true
      this.dragOffset = {
        x: event.clientX - this.position.x,
        y: event.clientY - this.position.y,
      }
      console.log('dragOffset', this.dragOffset)
      //   document.addEventListener('mousemove', this.drag)
      //   document.addEventListener('mouseup', this.stopDrag)
    },
    drag(event) {
      if (this.isDragging) {
        this.position = {
          x: event.clientX - this.dragOffset.x,
          y: event.clientY - this.dragOffset.y,
        }
      }
    },
    stopDrag() {
      this.isDragging = false
      document.removeEventListener('mousemove', this.drag)
      document.removeEventListener('mouseup', this.stopDrag)
    },

    // 错误信息处理方法
    clearAllErrors() {
      this.clearErrorMessages()
    },

    removeError(messageId) {
      this.removeErrorMessage(messageId)
    },

    formatTime(timestamp) {
      const date = new Date(timestamp)
      return date.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
      })
    },
    // updateProgressSegments(item) {
    //   if (item.percent <= 30) {
    //     item.progressSegments[0].width = item.percent
    //   } else if (item.progress <= 40) {
    //     item.progressSegments.forEach(item => {
    //       item.width = 0
    //       item.transition = 'all'
    //     })
    //     item.progressSegments[1].width = item.percent
    //   } else if (item.progress <= 99) {
    //     item.progressSegments.forEach(item => {
    //       item.width = 0
    //       item.transition = 'all'
    //     })
    //     item.progressSegments[3].width = item.percent
    //   } else if (item.progress === 100) {
    //     item.progressSegments.forEach(item => {
    //       item.width = 0
    //       item.transition = 'all'
    //     })
    //     item.progressSegments[4].width = item.percent
    //   }
    // }
  },
}
</script>

<style>
.tips {
  position: fixed;
  right: 0;
  top: 55%;
  border-radius: 50%;
  background-color: #1890ff52;
  z-index: 1111;
}
/deep/ .ant-progress-inner {
  width: 50px !important;
  height: 50px !important;
}
.list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 400px;
}

.list-item {
  display: flex;
  align-items: center;
  position: relative;
  background: white;
  border-radius: 10px;
  padding: 15px 20px;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.08);
  /* cursor: grab; */
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
  margin: 10px 0;
}
.list-move {
  transition: transform 0.5s ease;
}

.flip-list-move {
  transition: transform 1s;
}
.progress {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: #ccc;
  z-index: 1;
  display: flex;
}
.progress-bar {
  height: 100%;
}
.content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  z-index: 2;
  color: #fff;
}

/* 排序动画 */
/* 排序过渡动画 */
.sort-move {
  transition: transform 0.5s ease;
}
.sort-enter-active,
.sort-leave-active {
  transition: all 0.5s;
  position: absolute;
  width: 100%;
}
.sort-enter-from {
  opacity: 0;
  transform: translateY(-30px);
}
.sort-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

/* 表头样式 */
.sort-header {
  cursor: pointer;
  user-select: none;
  transition: color 0.3s;
}
.sort-header:hover {
  color: #1890ff;
}
.sort-indicator {
  display: inline-block;
  margin-left: 4px;
  font-weight: bold;
  color: #1890ff;
  transition: transform 0.3s;
}

/* 错误信息样式 */
.error-messages-section {
  border: 1px solid #faad14;
  border-radius: 6px;
  background-color: #fffbe6;
  padding: 12px;
}

.error-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ffe58f;
}

.error-list {
  max-height: 200px;
  overflow-y: auto;
}

.error-item {
  margin-bottom: 8px;
  padding: 8px;
  background-color: #fff;
  border-radius: 4px;
  border-left: 3px solid #faad14;
}

.error-item:last-child {
  margin-bottom: 0;
}

.error-content {
  display: flex;
  align-items: flex-start;
  margin-bottom: 4px;
  line-height: 1.4;
}

.error-content span {
  flex: 1;
  word-break: break-word;
}

.error-time {
  font-size: 12px;
  color: #999;
  text-align: right;
}
</style>
