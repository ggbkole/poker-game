<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="机床类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" placeholder="请输入机床类型"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="机床型号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="xh">
              <a-input v-model="model.xh" placeholder="请输入机床型号"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="最大夹次" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zdjc">
              <a-input-number v-model="model.zdjc" placeholder="请输入最大夹次" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="单次装夹费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="dczjfy">
              <a-input-number v-model="model.dczjfy" placeholder="请输入单次装夹费用" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="最大行程(mm)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zdxc">
              <a-input v-model="model.zdxc" placeholder="请输入最大行程(mm)"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="优先加工材科" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="yxcl">
              <j-dict-select-tag type="list" v-model="model.yxcl" dictCode="clType" placeholder="请选择优先加工材科" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="工时单价(元/小时)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="gsdj">
              <a-input-number v-model="model.gsdj" placeholder="请输入工时单价(元/小时)" style="width: 100%" />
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
  name: 'ZtJccbForm',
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
        type: [{ required: true, message: '请输入机床类型!', trigger: 'blur' }],
        xh: [{ required: true, message: '请输入机床型号!', trigger: 'blur' }],
        // zdjc: [{ required: true, message: '请输入最大夹次!', trigger: 'blur' }],
        // dczjfy: [{ required: true, message: '请输入单次装夹费用!', trigger: 'blur' }],
        zdxc: [{ required: true, message: '请输入最大行程(mm)!', trigger: 'blur' }],
        yxcl: [{ required: true, message: '请选择优先加工材科!', trigger: 'change' }],
        gsdj: [{ required: true, message: '请输入工时单价(元/小时)!', trigger: 'blur' }]
      },
      url: {
        add: '/ZtJccb/ztJccb/add',
        edit: '/ZtJccb/ztJccb/edit',
        queryById: '/ZtJccb/ztJccb/queryById'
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
