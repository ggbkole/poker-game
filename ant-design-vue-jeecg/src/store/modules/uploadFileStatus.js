import Vue from 'vue'
// import { cloneDeep } from 'lodash'
const uploadState = {
  namespaced: true,
  state: {
    itemId:'',
    fileIsShow: false,
    progressValue: 0,
    // zipFileList:[],
    // fileList: [],
    progressSegments: [
      { width: 0, color: '#ff0000', transition: 'width 0.5s ease' }, // 0-30%
      { width: 0, color: '#ffa700', transition: 'width 0.5s ease' }, // 30-40%
      { width: 0, color: '#810081', transition: 'width 0.5s ease' }, // 40-99%
      { width: 0, color: '#1f87ff', transition: 'width 0.5s ease' }, // 99-100%
      { width: 0, color: '#3ec156', transition: 'width 0.5s ease' } // 100%
    ],
    fileList: [],
    // 错误信息列表
    errorMessages: []
    // fileList: []
  },
  mutations: {
    SET_FILE_LIST(state, fileList, progressValue) {
      state.fileList = fileList
      // state.zipFileList = fileList
      // state.fileList = fileList.map((item, index) => {
      //   console.log('vuex', this)
      //   var that = this
      //   return {
      //     ...item,
      //     timer: null,

      //     start: function () {
      //       console.log('item.msgId', item.msgId)
      //       item.timer = setInterval(() => {
      //         console.log('this', this)
      //         console.log(`${item.msgId}定时器`, item)
      //         console.log(++item.percent)
      //         console.log('item', item.percent)
      //         console.log('index', index)
      //         that.commit('uploadState/updateListM', state.fileList, progressValue)
      //         // if (item.percent < 100) {
      //         //   item.percent++
      //         // } else {
      //         //   clearInterval(item.timer)
      //         // }
      //       }, 1000)
      //     }
      //   }
      // })
      // console.log('fileList', state.fileList)
      state.progressValue = progressValue
      console.log('progressValue', state.progressValue)
    },
    SET_Modal(state, show) {
      state.fileIsShow = show
    },
    ADD_ERROR_MESSAGE(state, errorMessage) {
      state.errorMessages.push({
        id: Date.now() + Math.random(),
        message: errorMessage,
        timestamp: new Date(),
        type: 'warning'
      })
    },
    CLEAR_ERROR_MESSAGES(state) {
      state.errorMessages = []
    },
    REMOVE_ERROR_MESSAGE(state, messageId) {
      state.errorMessages = state.errorMessages.filter(msg => msg.id !== messageId)
    },
    SET_ITEMID(state, id) {
      state.itemId = id
    }
  },
  actions: {
    /**
     * @description: Update the list of uploaded files
     * @param {Object} fileList The list of uploaded files
     * @return {void}
     */
    updateList({ commit }, fileList, progressValue) {
      // console.log('this', this)
      // console.log('fileList', fileList)
      // console.log('progressValue', progressValue)
      // const arr = 
      // console.log('arr', arr)
      commit('SET_FILE_LIST', fileList, progressValue)
    },
    openModal({ commit }, show) {
      commit('SET_Modal', show)
    },
    /**
     * @description: 添加错误信息
     * @param {String} errorMessage 错误信息
     * @return {void}
     */
    addErrorMessage({ commit }, errorMessage) {
      commit('ADD_ERROR_MESSAGE', errorMessage)
    },
    /**
     * @description: 清空所有错误信息
     * @return {void}
     */
    clearErrorMessages({ commit }) {
      commit('CLEAR_ERROR_MESSAGES')
    },
    /**
     * @description: 移除指定错误信息
     * @param {String} messageId 错误信息ID
     * @return {void}
     */
    removeErrorMessage({ commit }, messageId) {
      commit('REMOVE_ERROR_MESSAGE', messageId)
    },
    setItemid({ commit }, id) {
      commit('SET_ITEMID', id)
    }
  },
  getters: {

  }
}


export default uploadState