<template>
  <div class="home">
    <div class="container">
      <div class="right_box_operation">
        <!-- 操作区域 -->
        <div class="form">
          <div class="form_content">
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
                      disabled
                      type="list"
                      v-model="model.cl"
                      dictCode="zt_clcb,czmc,id"
                      placeholder="请选择材料"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="表面处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
                    <j-dict-select-tag
                      disabled
                      type="list"
                      v-model="model.bmcl"
                      dictCode="zt_bmcl,name,id"
                      placeholder="请选择表面处理"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="热处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcl">
                    <j-dict-select-tag
                      disabled
                      type="list"
                      v-model="model.rcl"
                      dictCode="zt_rcl,type,id"
                      placeholder="请选择热处理"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="机床" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jc">
                    <a-select disabled v-model="model.jc" placeholder="请选择机床">
                      <a-select-option :value="item.id" v-for="item in selectList" :key="item.id">
                        {{ item.xh }}
                      </a-select-option>
                    </a-select>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="精度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jd">
                    <j-dict-select-tag
                      disabled
                      type="list"
                      v-model="model.jd"
                      dictCode="zt_jdcb,type,id"
                      placeholder="请选择精度"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="表面粗糙度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmccd">
                    <j-dict-select-tag
                      disabled
                      type="list"
                      v-model="model.bmccd"
                      dictCode="zt_ccd,type,id"
                      placeholder="请选择表面粗糙度"
                    />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="num">
                    <a-input-number
                      disabled
                      :min="1"
                      v-model="model.num"
                      placeholder="请输入数量"
                      style="width: 100%"
                    />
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
                  <a-form-model-item label="表面积(dm²)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmj">
                    <a-input-number disabled v-model="model.bmj" placeholder="请输入表面积(dm²)" style="width: 100%" />
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="毛坯尺寸(mm)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mpcc">
                    <a-input disabled v-model="model.mpcc" placeholder="请输入毛坯尺寸(mm)"></a-input>
                  </a-form-model-item>
                </a-col>
                <a-col :span="12">
                  <a-form-model-item label="加工时长(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgTime">
                    <a-input-number
                      disabled
                      :value="jgTimeInMinutes"
                      @change="onJgTimeChange"
                      placeholder="请输入加工时长(分钟)"
                      :precision="2"
                      :min="0"
                      style="width: 100%"
                    />
                  </a-form-model-item>
                </a-col>
              </a-row>
            </a-form-model>
            <div class="flex-center">
              <a-button disabled type="primary" @click="computeBj()" style="margin-bottom: 6px"> 计算价格</a-button>
              <!-- <a-button type="primary" @click="submitForm(true)" style="margin-bottom: 6px;"> 计算价格并保存</a-button> -->
            </div>
          </div>

          <div class="price">
            <div class="cost-table">
              <!-- <div class="price2">
                <a-button type="primary" @click="changeTu" style="margin-bottom: 6px;margin-left: 1vw;">
                  切换图纸</a-button
                >
                <a-button type="primary" @click="submitForm(true)" style="margin-bottom: 6px;"> 计算价格</a-button>
              </div> -->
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
                <a-table :columns="columns" :data-source="model.fymxList" :pagination="false" rowKey="number">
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

            <!-- <div class="order">
              <div>
                <span class="cost-label">单价(元)</span>
                <span class="cost-value highlight">{{ this.model.dj }}</span>
              </div>
              <div>
                <span class="cost-label">总价(元)</span>
                <span class="cost-value highlight">{{ NumberToFixed(this.model.zfy) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; align-items: center; gap: 10px">
                <span class="cost-label">最终成交总价(元)</span>
                <span v-if="!isEditingPrice" class="cost-value highlight editable-price" @click="startEditPrice">
                  {{ model.zzJg ? NumberToFixed(this.model.zzJg) : NumberToFixed(this.model.zfy) }}
                </span>
                <div v-else style="display: flex; align-items: center; gap: 8px">
                  <a-input-number
                    v-model="model.zzJg"
                    ref="priceInput"
                    placeholder="请输入最终成交价"
                    :min="0"
                    :step="0.1"
                    :precision="2"
                    style="width: 120px"
                  />
                  <a-button disabled size="small" @click="cancelEditPrice">取消</a-button>
                </div>
                <a-button v-if="false" type="primary" size="small" @click="finishEditPrice">保存</a-button>
              </div>
            </div> -->

            <div class="order" style="padding-top: 5px">
              <div>
                <div>
                  <span class="cost-label">单价(元)</span>
                  <span class="cost-value highlight">{{ this.model.dj }}</span>
                </div>
                <div style="display: flex; justify-content: space-between; align-items: center; gap: 10px">
                  <span class="cost-label">最终成交单价(元)</span>
                  <span v-if="!isEditingPrice" class="cost-value highlight editable-price" @click="startEditPrice">
                    {{ model.zzJg ? NumberToFixed(this.model.zzJg) : NumberToFixed(this.model.zfy) }}
                  </span>
                  <div v-else style="display: flex; align-items: center; gap: 8px">
                    <a-input-number
                      v-model="model.zzJg"
                      @blur="editDone"
                      ref="priceInput"
                      placeholder="最终成交价"
                      :min="0"
                      :step="0.1"
                      :precision="2"
                      style="width: 120px"
                    />
                  </div>
                </div>
              </div>
              <div>
                <div>
                  <span class="cost-label">总价(元)</span>
                  <span class="cost-value highlight">{{ NumberToFixed(this.model.zfy) }}</span>
                </div>
                <div>
                  <span class="cost-label">最终成交总价(元)</span>

                  <span class="cost-value highlight">{{ NumberToFixed(model.zzJg * model.num) }}</span>
                </div>
              </div>
              <!-- <div style="display: flex; justify-content:flex-end;flex-direction:row;">
                <a-button style="width:88px;height:32px;" type="primary" @click="finishEditPrice">保存</a-button>
              </div> -->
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
  wrapperCol: { span: 8 },
}
const formTailLayout = {
  labelCol: { span: 5 },
  wrapperCol: { span: 8, offset: 4 },
}
import { f, ModelStl } from 'vue-3d-model'
import AllPreview from '../../components/common/AllPreview.vue'
import { httpAction, getAction } from '@/api/manage'
import { toFixed } from '@/utils/util'

export default {
  name: 'PreviewFile',
  components: { ModelStl, AllPreview },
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
  },
  data() {
    return {
      visible2: false,
      searchText: '',
      url: '',
      model: {
        bmList: [{}],
        rclList: [{}],
        fymxList: [],
        zzJg: '',
      },
      value: '',
      swapShow: true,
      isEditingPrice: false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 9 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 14 },
      },
      columns: [
        {
          dataIndex: 'name',
          title: '名称',
          align: 'center',
          slots: { title: 'customTitle' },
          scopedSlots: { customRender: 'name' },
          width: 120,
        },
        {
          title: '费用',
          align: 'center',
          dataIndex: 'fy',
        },
        {
          title: '计算公式',
          align: 'center',
          dataIndex: 'jsgsInfo',
        },
        {
          title: '计算过程',
          align: 'center',
          dataIndex: 'jsgs',
        },
        {
          title: '备注',
          align: 'center',
          dataIndex: 'bz',
        },
      ],
      validatorRules: {
        czlx: [{ type: 'date', required: true, message: '请输入数量', trigger: 'change' }],
        cl: [{ required: true, message: '请选择材料', trigger: 'change' }],
        bmcl: [{ required: true, message: '请选择表面处理', trigger: 'change' }],
        jc: [{ required: true, message: '请选择机床', trigger: 'change' }],
        jd: [{ required: true, message: '请选择精度', trigger: 'change' }],
        bmccd: [{ required: true, message: '请选择表面粗糙度', trigger: 'change' }],
        num: [{ required: true, message: '请输入数量', trigger: 'blur' }],
      },
      url: {
        add: '/ZtKhBj/ztLjbj/add',
        count: '/ZtKhBj/ztLjbj/updateBj',
        compute: '/ZtKhBj/ztLjbj/computeBj',
        edit: '/ZtKhBj/ztLjbj/edit',
        queryById: '/ZtKhBj/ztLjbj/queryById',
        updateFinalPrice: '/ZtKhBj/ztLjbj/updateFinalPrice',
      },
      selectList: [],
      // formItemLayout,
      // formTailLayout,
      // form: this.$form.createForm(this, { name: 'dynamic_rule' })
    }
  },
  computed: {
    // 将秒转换为分钟显示
    jgTimeInMinutes() {
      console.log('this.model.jgTime', this.model.jgTime)
      return this.model.jgTime ? (Number(this.model.jgTime) / 60).toFixed(2) : 0
    },
  },
  methods: {
    // 处理加工时长分钟输入变化，转换为秒存储
    onJgTimeChange(minutes) {
      if (minutes !== null && minutes !== undefined) {
        this.model.jgTime = Math.round(minutes * 60) // 转换为秒并四舍五入
      } else {
        this.model.jgTime = 0
      }
    },
    changeEditPrice(val) {
      if (val !== null && val !== undefined) {
        this.model.zzJg = val
      } else {
        this.model.zzJg = this.model.zfy
      }
    },
    NumberToFixed(value) {
      console.log('value', value)
      if (isFinite(value)) {
        return Number(value).toFixed(2)
      } else {
        return 0
      }
    },
    init(item) {
      this.model = { ...item }
      this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
      console.log('this.model', this.model)
      this.getDictCode()
    },
    getDictCode() {
      if (this.model.mpcc && this.model.cl) {
        const params = { mpcc: this.model.mpcc, clId: this.model.cl }
        getAction('/ZtJccb/ztJccb/matchJcList', params)
          .then((res) => {
            console.log('selectList', res)
            if (res.code === 200) {
              this.selectList = res.result
              if (this.selectList.length > 0) {
                this.model.jc = this.selectList[0].id
              } else {
                this.model.jc = ''
              }
            } else {
              this.model.jc = ''
              this.selectList = []
            }
            this.$nextTick(() => {
              this.$refs.form.validateField('jc')
            })
          })
          .catch((err) => {
            console.log('err', err)
            this.model.jc = ''
            this.selectList = []
          })
      }
    },
    changeTu() {
      this.$emit('changeTu')
    },
    computeBj() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate((valid) => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          httpurl += this.url.compute
          method = 'post'
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                console.log('res', res)
                this.model = res.result
                this.model.fymxList = this.model.fymxList.map((item) => {
                  return {
                    ...item,
                    fy: toFixed(item.fy),
                  }
                })
                this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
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
    submitForm(flag) {
      console.log('flag', flag)
      const that = this
      // 触发表单验证
      this.$refs.form.validate((valid) => {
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
          if (!this.model.zzJg) {
            this.model.zzJg = this.NumberToFixed(this.model.zfy)
          }
          httpAction(httpurl, this.model, method)
            .then((res) => {
              if (res.success) {
                that.$message.success(res.message)
                console.log('res', res)
                if (!flag) {
                  this.$emit('close', true)
                  this.model = {}
                } else {
                  this.model = res.result
                  this.model.fymxList = this.model.fymxList.map((item) => {
                    return {
                      ...item,
                      fy: toFixed(item.fy),
                    }
                  })
                  this.model.dj = this.NumberToFixed(this.model.zfy / this.model.num)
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
    // 开始编辑价格
    startEditPrice() {
      return
      this.isEditingPrice = true
      this.$nextTick(() => {
        if (this.$refs.priceInput) {
          this.$refs.priceInput.focus()
        }
      })
    },
    // 完成编辑价格
    finishEditPrice() {
      this.isEditingPrice = false
      // 调用接口保存数据
      this.submitForm(true)
    },
    // 取消编辑价格
    cancelEditPrice() {
      this.isEditingPrice = false
    },
    // 保存最终成交价格
    saveFinalPrice() {
      const that = this
      that.confirmLoading = true

      // 构建提交数据
      const submitData = {
        id: this.model.id,
        zzJg: this.model.zzJg,
      }

      httpAction(this.url.updateFinalPrice, submitData, 'put')
        .then((res) => {
          if (res.success) {
            that.$message.success('最终成交价格保存成功')
            console.log('价格保存成功:', res)
          } else {
            that.$message.warning(res.message || '保存失败')
          }
        })
        .catch((error) => {
          console.error('保存价格失败:', error)
          that.$message.error('保存失败，请重试')
        })
        .finally(() => {
          that.confirmLoading = false
        })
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
      this.form.validateFields((err) => {
        if (!err) {
          console.info('success')
        }
      })
    },
  },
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

.right_box_operation {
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
  /* height: 38px; */
  /* height: 60px; */
  height: 8vh;
  /* background: #f8f9fa; */
}
.order:nth-child(2) {
  padding-bottom: 5px;
}
.order > div > div {
  min-width: 256px;
  display: flex;
  justify-content: space-between;
  /* flex-direction: column; */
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
  /* height: 336px; */
  /* height: 365px; */
  /* border-bottom: 1px solid #e8e8e8; */
}

/* s */
.cost-table {
  /* margin: 20px auto; */
  position: relative;
  font-family: Arial, sans-serif;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  /* height: 53.5vh; */
  /* height: 56.5vh; */
  height: 51.5vh;
  overflow: auto;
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

.editable-price {
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.editable-price:hover {
  background-color: #f5f5f5;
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
.price2 {
  position: absolute;
  /* top: -45px; */
  top: -60px;
  left: 0;
  right: 0;
  padding: 0 1vw;
  /* height: 100px; */
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.flex-center {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}
</style>
