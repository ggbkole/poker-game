import Vue from 'vue'
// import { cloneDeep } from 'lodash'
const uploadState = {
  namespaced: true,
  state: {
    fileIsShow: false,
    progressValue: 0,
    // fileList: [],
    progressSegments: [
      { width: 0, color: '#ff0000', transition: 'width 0.5s ease' }, // 0-30%
      { width: 0, color: '#ffa700', transition: 'width 0.5s ease' }, // 30-40%
      { width: 0, color: '#810081', transition: 'width 0.5s ease' }, // 40-99%
      { width: 0, color: '#1f87ff', transition: 'width 0.5s ease' }, // 99-100%
      { width: 0, color: '#3ec156', transition: 'width 0.5s ease' } // 100%
    ],
    fileList: []
    // fileList: []
  },
  mutations: {
    SET_FILE_LIST(state, fileList, progressValue) {
      state.fileList = fileList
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
      console.log('fileList', state.fileList)
      state.progressValue = progressValue
      console.log('progressValue', state.progressValue)
    },
    SET_Modal(state, show) {
      state.fileIsShow = show
    }
  },
  actions: {
    /**
     * @description: Update the list of uploaded files
     * @param {Object} fileList The list of uploaded files
     * @return {void}
     */
    updateList({ commit }, fileList, progressValue) {
      console.log('this', this)
      // const arr = 
      // console.log('arr', arr)
      commit('SET_FILE_LIST', fileList, progressValue)
    },
    openModal({ commit }, show) {
      commit('SET_Modal', show)
    }
  },
  getters: {

  }
}


export default uploadState