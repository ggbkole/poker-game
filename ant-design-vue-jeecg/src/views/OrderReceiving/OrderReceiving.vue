<template>
  <div>
    <both-sides-solt boxWidth="27%">
      <template #left>
        <OrderList @change="getOrderId" />
      </template>
      <template #right>
        <OrderDetails @preview="handleEdit" :orderId="orderId" ref="orderDetailsRef" />
      </template>
    </both-sides-solt>

    <!-- 3D文件编辑 / 文件预览 -->
    <PreviewFileAndEdit ref="previewFileAndEditRef" :visible="visible" :preview="previewType" @close="closePreviewFile">
    </PreviewFileAndEdit>
  </div>
</template>

<script>
import bothSidesSolt from '@views/resultMenu/bothSidesSoltCopy'
import OrderList from './modules/OrderList.vue'
import OrderDetails from './modules/OrderDetails.vue'
import PreviewFileAndEdit from '@views/QuotationDetails/PreviewFileAndEdit.vue'
export default {
  name: 'SysVariableMenuList',
  components: {
    bothSidesSolt,
    OrderList,
    OrderDetails,
    PreviewFileAndEdit,
  },
  data() {
    return {
      orderId: '',
      visible: false,
      previewType: false,
      threeFileType: ['.stp', '.step', '.sldprt', '.prt', '.ipt', '.par', '.catpart', '.igs', '.x_t', '.stl'],
    }
  },
  mounted() {
    this.$bus.$on('previewFile', (item, preview, twoFile) => {
      this.handleEdit(item, preview, twoFile)
    })
  },
  destroyed() {
    this.$bus.$off('previewFile')
  },
  methods: {
    getOrderId(data) {
      if (data) {
        this.orderId = data
        this.$refs.orderDetailsRef.queryParam.mainId = data
        this.$refs.orderDetailsRef.mainId = data
        // console.log('this.$refs.orderDetailsRef.mainId',this.$refs.orderDetailsRef.mainId)
        // console.log('this.$refs.orderDetailsRef.queryParam.mainId', this.$refs.orderDetailsRef.queryParam.mainId)
        this.$refs.orderDetailsRef.loadData()
      } else {
        this.$refs.orderDetailsRef.dataSource = []
      }
    },
    handleEdit(item, preview, twoFile) {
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
    isThreeDModelFile(filename) {
      if (typeof filename !== 'string') return false
      const lowerName = filename.toLowerCase()
      return this.threeFileType.some((ext) => lowerName.endsWith(ext))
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

<style scoped>
</style>