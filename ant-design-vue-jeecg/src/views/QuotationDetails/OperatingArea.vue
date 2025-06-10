<template>
  <div class="home">
    <div class="container">
      <div class="right">
        <!-- 操作区域 -->
        <div class="form">
          <div class="form_content">
            <a-form-model v-if="false" ref="form" :model="model" :rules="validatorRules" slot="detail">
              <a-row>
                <a-col :span="12">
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
                <a-col :span="12">
                  <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czlx">
                    <a-input v-model="model.num" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12" style="margin-top: 10px;">
                  <a-form-model-item label="材料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czmc">
                    <div class="select_box">
                      <a-select v-model="model.cl" placeholder="please select your zone"> </a-select>
                      <a-icon type="robot" @click="visible2 = true" />
                    </div>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12" style="height: auto!important;">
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
                <a-col :span="12" style="height: auto!important;">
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
                <a-col :span="12">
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
                <a-col :span="12">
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
                <a-col :span="12">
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
                <a-col :span="12">
                  <a-form-model-item label="废料占比（%）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="工时（分钟）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="装夹次数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="调价费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gjz">
                    <a-input v-model="model.gjz" placeholder="请输入"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12" style="height: auto!important;margin-top: 5px;">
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
            <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
              <a-row>
                <a-col :span="12" v-if="false">
                  <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="state">
                    <j-dict-select-tag
                      disabled
                      type="list"
                      v-model="model.state"
                      dictCode="bjzt"
                      placeholder="请选择状态"
                    />
                  </a-form-model-item>
                </a-col>
                <!-- <a-col :span="12">
                  <a-form-model-item label="文件列表" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="files">
                    <j-upload v-model="model.files"></j-upload>
                  </a-form-model-item>
                </a-col> -->
                <a-col :span="12">
                  <a-form-model-item label="材料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cl">
                    <j-dict-select-tag
                      type="list"
                      v-model="model.cl"
                      dictCode="zt_clcb,czmc,czmc"
                      placeholder="请选择材料"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="表面处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmcl">
                    <j-dict-select-tag
                      type="list"
                      v-model="model.bmcl"
                      dictCode="zt_bmcl,name,name"
                      placeholder="请选择表面处理"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="热处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcl">
                    <j-dict-select-tag
                      type="list"
                      v-model="model.rcl"
                      dictCode="zt_rcl,type,type"
                      placeholder="请选择热处理"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="机床" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jc">
                    <j-dict-select-tag
                      type="list"
                      v-model="model.jc"
                      dictCode="zt_jccb,xh,xh"
                      placeholder="请选择机床"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="精度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jd">
                    <j-dict-select-tag
                      type="list"
                      v-model="model.jd"
                      dictCode="zt_jdcb,type,type"
                      placeholder="请选择精度"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="表面粗糙度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmccd">
                    <j-dict-select-tag
                      type="list"
                      v-model="model.bmccd"
                      dictCode="zt_ccd,type,type"
                      placeholder="请选择表面粗糙度"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="num">
                    <a-input-number v-model="model.num" placeholder="请输入数量" style="width: 100%" />
                  </a-form-model-item>
                </a-col>
                <!-- <a-col :span="12">
                  <a-form-model-item label="实际体积（cm3）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sjtj">
                    <a-input-number
                      disabled
                      v-model="model.sjtj"
                      placeholder="请输入实际体积（cm3）"
                      style="width: 100%"
                    />
                  </a-form-model-item>
                </a-col> -->
                <a-col :span="12">
                  <a-form-model-item label="表面积(dm3)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmj">
                    <a-input-number disabled v-model="model.bmj" placeholder="请输入表面积(dm3)" style="width: 100%" />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="毛坯尺寸(mm)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mpcc">
                    <a-input disabled v-model="model.mpcc" placeholder="请输入毛坯尺寸(mm)"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="加工时长(s)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgTime">
                    <a-input-number v-model="model.jgTime" placeholder="请输入毛坯尺寸(mm)" style="width: 100%" />
                  </a-form-model-item>
                </a-col>
              </a-row>
            </a-form-model>
          </div>
          <div class="price">
            <div class="cost-table">
              <div class="flex" style="justify-content: flex-end;">
                <a-button
                  type="primary"
                  @click="submitForm(true)"
                  style="margin-bottom: 6px;
    margin-top: -9px;"
                >
                  计算价格</a-button
                >
              </div>
              <!-- 总价 -->
              <!-- <div class="cost-row total-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">单价(元)</span>
                  <span class="cost-value highlight">{{ this.model.dj }}</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">总价(元)</span>
                  <span class="cost-value highlight">{{ this.model.zfy.toFixed(2) }}</span>
                </div>
              </div> -->
              <div>
                <a-table :columns="columns" :data-source="model.fymxList" :pagination="false">
                  <span slot="name" slot-scope="text">{{ text }}</span>
                </a-table>
              </div>
              <!-- <div class="cost-row">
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

              <div class="cost-row total-row">
                <div class="cost-item">
                  <span class="cost-label">管理费&利润(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
                <div class="cost-item zero-value">
                  <span class="cost-label">数量折扣(元)</span>
                  <span class="cost-value">0.00</span>
                </div>
              </div> -->
            </div>

            <div class="order">
              <!-- <div class="cost-row total-row">
                <div class="cost-item" style="width: 100%">
                  <span class="cost-label">单价(元)</span>
                  <span class="cost-value highlight">{{ this.model.dj }}</span>
                </div>
              </div>

              <div class="cost-row">
                <div class="cost-item" style="width: 100%"></div>
              </div> -->
              <div>
                <span class="cost-label">单价(元)</span>
                <span class="cost-value highlight">{{ this.model.dj }}</span>
              </div>
              <div>
                <span class="cost-label">总价(元)</span>
                <span class="cost-value highlight">{{ this.model.zfy.toFixed(2) }}</span>
              </div>
              <!-- <a-button type="primary"> 保存并上一件</a-button>
              <a-button type="primary"> 保存并下一件</a-button> -->
              <!-- <a-button type="primary" @click="submitForm()"> 保存并关闭</a-button> -->
              <a-button type="" @click="close"> 关闭 </a-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script>
const formItemLayout = {
  labelCol: { span: 5 },
  wrapperCol: { span: 8 }
}
const formTailLayout = {
  labelCol: { span: 5 },
  wrapperCol: { span: 8, offset: 4 }
}
import { f, ModelStl } from 'vue-3d-model'
import AllPreview from '../../components/common/AllPreview.vue'
import { httpAction, getAction } from '@/api/manage'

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
        sm: { span: 9 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 }
      },
      columns: [
        {
          dataIndex: 'name',
          title: '名称',
          align: 'center',
          slots: { title: 'customTitle' },
          scopedSlots: { customRender: 'name' },
          width: 120
        },
        {
          title: '费用',
          align: 'center',
          dataIndex: 'fy'
        },
        {
          title: '计算公式',
          align: 'center',
          dataIndex: 'jsgsInfo'
        },
        {
          title: '计算过程',
          align: 'center',
          dataIndex: 'jsgs'
        },
        {
          title: '备注',
          align: 'center',
          dataIndex: 'bz'
        }
      ],
      validatorRules: {
        czlx: [{ type: 'date', required: true, message: '请输入数量', trigger: 'change' }],
        cl: [{ required: true, message: '请选择材料', trigger: 'change' }],
        bmcl: [{ required: true, message: '请选择表面处理', trigger: 'change' }],
        jc: [{ required: true, message: '请选择机床', trigger: 'change' }],
        jd: [{ required: true, message: '请选择精度', trigger: 'change' }],
        bmccd: [{ required: true, message: '请选择表面粗糙度', trigger: 'change' }],
        num: [{ required: true, message: '请输入数量', trigger: 'blur' }]
      },
      url: {
        add: '/ZtKhBj/ztLjbj/add',
        count: '/ZtKhBj/ztLjbj/updateBj',
        edit: '/ZtKhBj/ztLjbj/edit',
        queryById: '/ZtKhBj/ztLjbj/queryById'
      }
      // formItemLayout,
      // formTailLayout,
      // form: this.$form.createForm(this, { name: 'dynamic_rule' })
    }
  },
  methods: {
    init(item) {
      this.model = { ...item }
      this.model.dj = (this.model.zfy / this.model.num).toFixed(2)
      console.log('this.model', this.model)
    },
    submitForm(flag) {
      console.log('flag', flag)
      const that = this
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (flag) {
            httpurl += this.url.count
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          httpAction(httpurl, this.model, method)
            .then(res => {
              if (res.success) {
                that.$message.success(res.message)
                console.log('res', res)
                if (!flag) {
                  this.$emit('close', true)
                  this.model = {}
                } else {
                  this.model = res.result
                  this.model.dj = (this.model.zfy / this.model.num).toFixed(2)
                }
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    },
    close() {
      this.model = {}
      this.$emit('close', true)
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
    // submitForm() {
    //   const that = this
    //   console.log(this)
    //   console.log(1111111111111111)
    //   // 触发表单验证
    //   this.$refs.form.validate(valid => {
    //     console.log('valid', valid)
    //     if (valid) {
    //       // that.confirmLoading = true;
    //       // let httpurl = '';
    //       // let method = '';
    //       // if(!this.model.id){
    //       //   httpurl+=this.url.add;
    //       //   method = 'post';
    //       // }else{
    //       //   httpurl+=this.url.edit;
    //       //    method = 'put';
    //       // }
    //       // httpAction(httpurl,this.model,method).then((res)=>{
    //       //   if(res.success){
    //       //     that.$message.success(res.message);
    //       //     that.$emit('ok');
    //       //   }else{
    //       //     that.$message.warning(res.message);
    //       //   }
    //       // }).finally(() => {
    //       //   that.confirmLoading = false;
    //       // })
    //     }
    //   })
    // },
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
  /* width: 30vw; */
  width: 45vw;
  /* flex: 2; */
}
/deep/ .ant-col-12 {
  margin-top: 1vh;
  height: 45px;
}
.order {
  display: flex;
  /* justify-content: flex-end; */
  justify-content: space-around;
  align-items: center;
  gap: 10px;
  height: 38px;
  /* padding-bottom: 10px; */
  background: #f8f9fa;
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
  padding-bottom: 10px;
  height: 336px;
  /* border-bottom: 1px solid #e8e8e8; */
}

/* s */
.cost-table {
  /* margin: 20px auto; */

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
  margin-right: 10px;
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
.price {
  position: absolute;
  left: 0;
  right: 0;
}
</style>
