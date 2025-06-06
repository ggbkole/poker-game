<template>
  <div class="PreviewFile">
    <a-drawer
      :title="preview ? '查看图纸' : '加工要求'"
      width="80vw"
      placement="left"
      :closable="true"
      :visible="visible"
      @close="close"
    >
      <!-- src="http://prj.gdzt.net.cn:7010/zt-bjtl/sys/common/static/ddadadq(1)_1747641603810.stl" -->
      <a-spin :spinning="spinning">
        <div class="container">
          <a-button type="primary"> 切换图纸 </a-button>
          <div :class="{ content: true, content2: !preview }">
            <model-stl
              v-if="visible"
              :scale="{ x: 0.65, y: 0.65, z: 0.65 }"
              :src="url"
              @on-load="loadDone"
              @on-error="loadError"
              @on-progress="progress"
            />
            <p v-if="errInfo">
              {{ errInfo }}
            </p>
          </div>
          <template v-if="!preview">
            <div class="right">
              <!-- 插槽 -->
              <slot></slot>
            </div>
          </template>
        </div>
      </a-spin>
    </a-drawer>
    <!-- 弹窗 -->
    <a-modal v-model="visible2" title="热处理AI纠错" @ok="handleOk">
      <p>热处理：淬火</p>
      <div class="search">
        <a-input v-model="searchText" placeholder="请输入关键字"> </a-input>
        <a-button type="primary">添加</a-button>
      </div>
      <div>
        <a-tag style="margin-top: 10px;" closable @close="handleClose(item)" v-for="item in 10" :key="item">
          Tag {{ item }}
        </a-tag>
      </div>
    </a-modal>
  </div>
</template>
<script>
// import axpStp from './testData/02431axp-742-03-002_jig.stp'

import { ModelStl } from 'vue-3d-model'
import { getFileAccessHttpUrl } from '@/api/manage'
export default {
  name: 'PreviewFile',
  components: { ModelStl },
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    urlArr: {
      type: Array,
      default() {
        return []
      },
      required: false
    },
    preview: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      visible2: false,
      searchText: '',
      url: '',
      value: '',
      errInfo: '',
      spinning: false
    }
  },
  methods: {
    init(item) {
      this.spinning = true
      this.url = this.getImgView(item.threeDFile)
      console.log('item-----------------', item.threeDFile)
    },
    progress(val) {
      // console.log('progress', val)
      // this.spinning = false
    },
    loadDone(val) {
      this.spinning = false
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
      this.url = ''
      this.$emit('close')
    },
    handleClose(value) {
      console.log(value)
    },
    handleOk() {}
  }
}
</script>
<style scoped>
.container {
  display: flex;
  height: 87vh;
  width: 100%;
}
/deep/ .ant-drawer-body {
  padding: 0 24px;
}
/deep/ .ant-form-item {
  margin-bottom: 10px;
}
.content {
  width: 80vw;
}
.content2 {
  width: 48vw;
  width: 45vw;
  margin-right: 5vw;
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
.form_content {
  border-bottom: 1px solid #e8e8e8;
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
</style>
