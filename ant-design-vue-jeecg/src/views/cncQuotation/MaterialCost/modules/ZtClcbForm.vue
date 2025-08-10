<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="材质类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czlx">
              <j-dict-select-tag type="list" v-model="model.czlx" dictCode="clType" placeholder="请选择材质类型" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="材质名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="czmc">
              <a-input v-model="model.czmc" placeholder="请输入材质名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="关键词" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
              <a-input v-model="model.keyWord" placeholder="请输入关键词"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="密度(g/ cm³)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="md">
              <a-input-number v-model="model.md" placeholder="请输入密度(g/ cm³)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="加工难度系数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgxs">
              <a-input-number v-model="model.jgxs" placeholder="请输入加工难度系数" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="含税单价 (元/kg)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="hsdj">
              <a-input-number v-model="model.hsdj" placeholder="请输入含税单价 (元/kg)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="废料回收单价(元/kg)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="flhsDj">
              <a-input-number v-model="model.flhsDj" placeholder="请输入废料回收单价(元/kg)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="真实加工时长系数" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zsjgccXs">
              <a-input-number v-model="model.zsjgccXs" placeholder="请输入真实加工时长系数" style="width: 100%" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'

export default {
  name: 'ZtClcbForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    }
  },
  data() {
    return {
      model: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        czlx: [{ required: true, message: '请选择材质类型!', trigger: 'change' }],
        czmc: [{ required: true, message: '请输入材质名称!', trigger: 'blur' }],
        md: [{ required: true, message: '请输入密度(g/ cm³)!', trigger: 'blur' }],
        hsdj: [{ required: true, message: '请输入含税单价 (元/kg)!', trigger: 'blur' }],
        zsjgccXs: [{ required: true, message: '请输入真实加工时长系数!', trigger: 'blur' }]
      },
      url: {
        add: '/ZtClcb/ztClcb/add',
        edit: '/ZtClcb/ztClcb/edit',
        queryById: '/ZtClcb/ztClcb/queryById'
      }
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    }
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
  },
  methods: {
    add() {
      this.edit(this.modelDefault)
    },
    edit(record) {
      this.model = Object.assign({}, record)
      this.visible = true
    },
    submitForm() {
      const that = this
      // 触发表单验证
      this.$refs.form.validate(valid => {
        if (valid) {
          that.confirmLoading = true
          let httpurl = ''
          let method = ''
          if (!this.model.id) {
            httpurl += this.url.add
            method = 'post'
          } else {
            httpurl += this.url.edit
            method = 'put'
          }
          httpAction(httpurl, this.model, method)
            .then(res => {
              if (res.success) {
                that.$message.success(res.message)
                that.$emit('ok')
              } else {
                that.$message.warning(res.message)
              }
            })
            .finally(() => {
              that.confirmLoading = false
            })
        }
      })
    }
  }
}
</script>
