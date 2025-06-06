<template>
  <div class="home">
    <div class="container">
      <div class="right">
        <!-- 操作区域 -->
        <div class="form">
          <div class="form_content">
            <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
              <a-row>
                <a-col :span="24">
                  <a-form-model-item label="坯料(mm)：" :labelCol="labelCol" :wrapperCol="wrapperCol" prop=" ">
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                      <template v-if="swapShow">
                        <span> 长 <a-input-number v-model="model.c" :min="0"/></span>
                        <span> 宽 <a-input-number v-model="model.k" :min="0"/></span>
                        <span>高 <a-input-number v-model="model.g" :min="0"/></span>
                      </template>
                      <template v-else>
                        <span>直径 <a-input-number v-model="model.zj" :min="0"/></span>
                        <span>长度 <a-input-number v-model="model.cd" :min="0"/></span>
                      </template>
                      <a-icon type="swap" @click="handleChange" />
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czlx">
                    <a-input v-model="model.sl" placeholder=""></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24" style="margin-top: 10px;">
                  <a-form-model-item label="材料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czmc">
                    <div class="select_box">
                      <a-select v-model="model.cl" placeholder="please select your zone">
                        <!-- <a-select-option value="shanghai">
                          Zone one
                        </a-select-option>
                        <a-select-option value="beijing">
                          Zone two
                        </a-select-option> -->
                      </a-select>
                      <a-icon type="robot" @click="visible2 = true" />
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24" style="height: auto!important;">
                  <a-form-model-item label="表面处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="md">
                    <div class="select_box" v-for="(item, index) in model.bmList" :key="index">
                      <a-select v-model="model.bmcl" placeholder="please select your zone">
                        <!-- <a-select-option value="shanghai">
                          Zone one
                        </a-select-option>
                        <a-select-option value="beijing">
                          Zone two
                        </a-select-option> -->
                      </a-select>
                      <!-- model.bmList.length <= index -->
                      <div class="select_icon">
                        <a-icon
                          v-if="shouldShowPlus(index, 'bmList')"
                          type="plus-circle"
                          @click="model.bmList.push({})"
                        />
                        <a-icon
                          v-if="model.bmList.length > 1"
                          type="minus-circle"
                          @click="model.bmList.splice(index, 1)"
                        />
                        <a-icon type="robot" />
                      </div>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24" style="height: auto!important;">
                  <a-form-model-item label="热处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgndxs">
                    <div class="select_box" v-for="(item, index) in model.rclList" :key="index">
                      <a-select v-model="model.rcl" placeholder="please select your zone">
                        <!-- <a-select-option value="shanghai">
                          Zone one
                        </a-select-option>
                        <a-select-option value="beijing">
                          Zone two
                        </a-select-option> -->
                      </a-select>
                      <!-- model.bmList.length <= index -->
                      <div class="select_icon">
                        <a-icon
                          v-if="shouldShowPlus(index, 'rclList')"
                          type="plus-circle"
                          @click="model.rclList.push({})"
                        />
                        <a-icon
                          v-if="model.rclList.length > 1"
                          type="minus-circle"
                          @click="model.rclList.splice(index, 1)"
                        />
                        <a-icon type="robot" />
                      </div>
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="机床" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hsdj">
                    <a-select v-model="model.jc" placeholder="please select your zone">
                      <!-- <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option> -->
                    </a-select>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="精度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flhsdj">
                    <a-select v-model="model.jdu" placeholder="please select your zone">
                      <!-- <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option> -->
                    </a-select>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="表面粗糙度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mrbcl">
                    <a-select v-model="model.bmccd" placeholder="please select your zone">
                      <!-- <a-select-option value="shanghai">
                        Zone one
                      </a-select-option>
                      <a-select-option value="beijing">
                        Zone two
                      </a-select-option> -->
                    </a-select>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="废料占比（%）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="工时（分钟）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="装夹次数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24">
                  <a-form-model-item label="调价费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="24" style="height: auto!important;margin-top: 5px;">
                  <a-form-model-item label="备注要求" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-textarea
                      :auto-size="{ minRows: 3, maxRows: 5 }"
                      v-model="model.gjz"
                      :maxLength="300"
                      placeholder="请输入"
                    ></a-textarea>
                  </a-form-model-item>
                </a-col>
              </a-row>
            </a-form-model>
          </div>
          <div class="price">
            <div class="cost-table">
              <!-- 费用明细 -->
              <div class="cost-row">
                <div class="cost-item">
                  <span class="cost-label">材料费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item zero-value">
                  <span class="cost-label">表处费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item zero-value">
                  <span class="cost-label">热处费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item">
                  <span class="cost-label">机加费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item">
                  <span class="cost-label">人工费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item">
                  <span class="cost-label">其他费(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <!-- 统计行 -->
              <div class="cost-row total-row">
                <div class="cost-item">
                  <span class="cost-label">管理费&利润(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item zero-value">
                  <span class="cost-label">数量折扣(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div>

              <!-- 总价 -->
              <div class="cost-row total-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">单价(元)</span>
                  <span class="cost-value highlight">0.00</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">总价(元)</span>
                  <span class="cost-value highlight">1241.00</span>
                </div>
              </div>
              <div class="flex" style="justify-content: flex-end;">
                <a-button type="primary"> 计算价格</a-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="order">
      <a-button type="primary"> 保存并上一件</a-button>
      <a-button type="primary"> 保存并下一件</a-button>
      <a-button type="primary" @click="submitForm"> 保存并关闭</a-button>
      <a-button type="" @click="close"> 取消</a-button>
    </div>
    <!-- 弹窗 -->
    <a-modal v-model="visible2" title="热处理AI纠错" @ok="handleOk">
      <p>热处理：淬火</p>
      <div class="search">
        <a-input v-model="searchText" placeholder="请输入"> </a-input>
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
const formItemLayout = {
  labelCol: { span: 4 },
  wrapperCol: { span: 8 }
}
const formTailLayout = {
  labelCol: { span: 4 },
  wrapperCol: { span: 8, offset: 4 }
}
import { ModelStl } from 'vue-3d-model'
import AllPreview from '../../components/common/AllPreview.vue'
export default {
  name: 'PreviewFile',
  components: { ModelStl, AllPreview },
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
    }
  },
  data() {
    return {
      visible2: false,
      searchText: '',
      url: '',
      model: {
        bmList: [{}],
        rclList: [{}]
      },
      value: '',
      swapShow: true,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 }
      },
      validatorRules: {
        czlx: [{ type: 'date', required: true, message: '请输入数量', trigger: 'change' }]
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      }
      // formItemLayout,
      // formTailLayout,
      // form: this.$form.createForm(this, { name: 'dynamic_rule' })
    }
  },
  methods: {
    init(item) {
      this.model = { ...item, ...this.model }
      console.log(this.model)
    },
    close() {
      this.$emit('close')
    },
    handleOk() {},
    handleClose(value) {
      console.log(value)
    },
    handleChange() {
      this.swapShow = !this.swapShow
    },

    shouldShowPlus(index, fildName) {
      // 仅当同时满足以下条件时显示：
      // 1. 当前是最后一个元素
      // 2. 总条目数小于3
      return index === this.model[fildName].length - 1 && this.model[fildName].length < 3
    },
    submitForm() {
      const that = this
      console.log(this)
      console.log(1111111111111111)
      // 触发表单验证
      this.$refs.form.validate(valid => {
        console.log('valid', valid)
        if (valid) {
          // that.confirmLoading = true;
          // let httpurl = '';
          // let method = '';
          // if(!this.model.id){
          //   httpurl+=this.url.add;
          //   method = 'post';
          // }else{
          //   httpurl+=this.url.edit;
          //    method = 'put';
          // }
          // httpAction(httpurl,this.model,method).then((res)=>{
          //   if(res.success){
          //     that.$message.success(res.message);
          //     that.$emit('ok');
          //   }else{
          //     that.$message.warning(res.message);
          //   }
          // }).finally(() => {
          //   that.confirmLoading = false;
          // })
        }
      })
    },
    check() {
      this.form.validateFields(err => {
        if (!err) {
          console.info('success')
        }
      })
    }
  }
}
</script>
<style scoped>
.home {
}
.container {
  display: flex;
  height: 87vh;
}
/deep/ .ant-drawer-body {
  padding: 0 24px;
}
/deep/ .ant-form-item {
  margin-bottom: 10px;
}

.right {
  width: 450px;
  /* flex: 2; */
}
.order {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  height: 38px;
  padding-bottom: 10px;
}
.form {
  height: 84vh;
  /* height: 50vh; */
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
