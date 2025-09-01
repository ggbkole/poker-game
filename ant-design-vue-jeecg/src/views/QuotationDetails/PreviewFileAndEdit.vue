<template>
  <div class="PreviewFile">
    <a-drawer
      :title="preview ? '查看图纸' : '加工要求'"
      width="80vw"
      placement="left"
      :closable="true"
      :visible="visible"
      :destroyOnClose="true"
      :zIndex="1001"
      @close="close"
    >
      <!-- src="http://prj.gdzt.net.cn:7010/zt-bjtl/sys/common/static/ddadadq(1)_1747641603810.stl" -->
      <div class="container">
        <!-- {{ url }} -->
        <!-- <a-button style="position: absolute;top: 0;left: 0;" type="primary" @click="handleChange">
            切换图纸
        </a-button>-->
        <div :class="{ content_file: preview, content_file_2: !preview }">
          <a-spin :spinning="spinning">
            <!-- v-if="visible2 && isShow" -->
            <div class="modelHeight" v-if="visible2 && isShow">
              <model-stl
                v-if="visible2 && isShow"
                :scale="{ x: 0.65, y: 0.65, z: 0.65 }"
                :src="url"
                @on-load="loadDone"
                @on-error="loadError"
                @on-progress="progress"
              />
              <p
                style="width: 100%; position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%)"
                v-if="errInfo"
              >
                {{ errInfo }}
              </p>
            </div>
          </a-spin>

          <div class="tuzImg" v-if="!isShow">
            <!-- @click="lookPdf(getImgView(model.mc))" -->
            <img
              style="width: 100%; height: 100%; cursor: pointer"
              class="img"
              @click="showPreview"
              :src="getImgView(model.mc)"
              height="100%"
              alt
            />
          </div>
          <div class="flex-center">
            <a-button type="primary" @click="handleChange">切换 {{ !isShow ? '模型' : '图纸' }}</a-button>
          </div>
        </div>
        <template v-if="!preview">
          <div class="right">
            <!-- 插槽 -->
            <slot></slot>
          </div>
        </template>
      </div>
      <!-- 预览弹窗 -->
      <!-- <div v-if="previewVisible" class="preview-modal" @click="closePreview">
        <img :src="getImgView(model.mc)" alt="预览图片" class="preview-img" />
        <a-icon
          type="close-circle"
          @click="closePreview"
          style="position: fixed; top: 2vh; right: 1vw; color: #fff;font-size: 20px;"
        />
      </div> -->
    </a-drawer>
  </div>
</template>
<script>
// import axpStp from './testData/02431axp-742-03-002_jig.stp'

import { ModelStl } from 'vue-3d-model'
import { getFileAccessHttpUrl } from '@/api/manage'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import { simpleDebounce } from '@/utils/util'

export default {
  name: 'PreviewFile',
  components: { ModelStl },
  mixins: [JeecgListMixin, mixinDevice],

  props: {
    visible: {
      type: Boolean,
      default: false,
    },
    urlArr: {
      type: Array,
      default() {
        return []
      },
      required: false,
    },
    preview: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      disableMixinCreated: true,
      visible2: false,
      searchText: '',
      url: '',
      value: '',
      errInfo: '',
      spinning: false,
      isShow: true,
      model: {},
      previewVisible: false,
    }
  },
  methods: {
    handleChange: simpleDebounce(function () {
      this.spinning = false
      this.isShow = !this.isShow
      if (this.isShow) {
        this.spinning = true
      }
      console.log('this.isShow', this.isShow)
    }, 100),
    show() {
      this.$viewerApi({
        images: [this.getImgView(this.model.mc)],
      })
    },
    showPreview() {
      // this.previewVisible = true
      this.show()
    },
    // closePreview() {
    //   this.previewVisible = false
    // },
    init(item) {
      this.errInfo = ''
      this.model = item
      this.url = this.getImgView(item.threeDFile)
      this.visible2 = true
      if (this.isShow) {
        this.spinning = true
      }
      console.log('item-----------------', item.threeDFile)
    },
    progress(val) {
      // console.log('progress', val)
      // this.spinning = false
    },
    loadDone(val) {
      this.spinning = false
      console.log('val', val)
      console.log('loadDone')
    },
    loadError(err) {
      console.log('err', err)
      this.errInfo = err
      this.spinning = false
    },
    getImgView(text) {
      if (text && text.indexOf(',') > 0) {
        text = text.substring(0, text.indexOf(','))
      }
      return getFileAccessHttpUrl(text)
    },
    close() {
      console.log('11111', this.preview)
      if (!this.preview) {
        //编辑模式
        this.$emit('confirmClose')
      } else {
        // 预览模式直接关闭
        this.$emit('confirmClose', true)
        this.successClose()
      }
      // this.url = ''
      // this.visible2 = false
      // this.spinning = false
      // this.isShow = true
      // this.$emit('close', true)
    },
    successClose() {
      this.url = ''
      this.visible2 = false
      this.spinning = false
      this.isShow = true
      this.$emit('close', true)
    },
    close2() {
      this.url = ''
      this.visible2 = false
      this.spinning = false
      this.isShow = true
    },
    handleClose(value) {
      console.log('value', value)
    },
    handleOk() {},
  },
}
</script>
<style scoped>
.container {
  display: flex;
  justify-content: space-between;
  height: 87vh;
  width: 100%;
}
/deep/ .ant-drawer-body {
  padding: 0 24px;
}
/deep/ .ant-form-item {
  margin-bottom: 10px;
}
.content_file {
  width: 80vw;
}
.content_file_2 {
  /* width: 48vw; */
  /* width: 30vw; */
  /* width: 40vw; */
  width: calc(30vw - 120px);
  height: 320px;
  height: 270px;
  margin-right: 2vw;
  margin-left: 2vw;
}
.content_file .modelHeight {
  position: relative;
  height: 100%;
}
.content_file_2 .modelHeight {
  position: relative;
  height: 270px;
}
.content_file .tuzImg {
  width: 100%;
  height: calc(100% - 40px);
}
.content_file_2 .tuzImg {
  /* height: calc(100% - 40px); */
  height: calc(100%);
}
.right {
  /* width: 200px; */
}
.order {
  display: flex;
  /* justify-content: flex-end; */
  gap: 10px;
  height: 38px;
  padding-bottom: 10px;
}
.form {
  height: 84vh;
  overflow: auto;
}
.select_box {
  width: 96%;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
.select_icon {
  width: 80px !important;
  display: flex;
  justify-content: space-between;
  gap: 10px;
}
.select_icon /deep/ .ant-select {
  flex: 1;
}
.flex {
  display: flex;
}
.align_center {
  align-items: center;
}
.ant-col-24 {
  /* height: 37px; */
}
/deep/ .ant-form-item {
  margin-bottom: 0 !important;
}

/* s */
.cost-table {
  margin: 20px auto;
  font-family: Arial, sans-serif;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.cost-row {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
}

.cost-item {
  width: 48%;
  display: flex;
  justify-content: space-between;
  padding: 6px 12px;
  background: #f8f9fa;
  border-radius: 4px;
}

.cost-label {
  color: #666;
}

.cost-value {
  color: #2c3e50;
  font-weight: 500;
}

.zero-value .cost-value {
  color: #95a5a6;
}

.total-row {
  border-top: 2px solid #3498db;
  padding-top: 12px;
  margin-top: 12px;
}

.highlight {
  color: #e74c3c;
  font-weight: bold;
}
/* e */

/* 弹窗 */
.search {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}
/* 图片预览 */
.preview-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 10009;
}

.preview-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}
.flex-center {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}
</style>
