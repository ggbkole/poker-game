import Vue from 'vue'
const AllPreviewX = {
  state: {
    pdfIsShow:false,
    pdfList:[],
  },
  mutations: {
    pdfIsOn(state, i){
      state.pdfIsShow = i.show
      state.pdfList = i.list
    },
  },
  actions: {}
}
export default AllPreviewX