<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="表面处理类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" placeholder="请输入表面处理类型"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="表面处理名称" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="name">
              <a-input v-model="model.name" placeholder="请输入表面处理名称"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="关键词" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="">
              <a-input v-model="model.keyWord" placeholder="请输入关键词"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              label="按面积核算的成本单价(元/dm²)"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="mjdj"
            >
              <a-input-number
                v-model="model.mjdj"
                placeholder="请输入按面积核算的成本单价(元/dm²)"
                style="width: 100%"
                :min="0"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              label="按重量核算的成本单价(元/kg)"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="zldj"
            >
              <a-input-number
                v-model="model.zldj"
                placeholder="请输入按重量核算的成本单价(元/kg)"
                style="width: 100%"
                :min="0"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item
              label="按数量核算的成本单价(元/件）"
              :labelCol="labelCol"
              :wrapperCol="wrapperCol"
              prop="sldj"
            >
              <a-input-number
                v-model="model.sldj"
                placeholder="请输入按数量核算的成本单价(元/件）"
                style="width: 100%"
                :min="0"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="最低消费" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zdxf">
              <a-input-number v-model="model.zdxf" placeholder="请输入最低消费" style="width: 100%" :min="0" />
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
  name: 'ZtBmclForm',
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
        sm: { span: 7 }
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 }
      },
      confirmLoading: false,
      validatorRules: {
        type: [{ required: true, message: '请输入表面处理类型!', trigger: 'blur' }],
        name: [{ required: true, message: '请输入表面处理名称!', trigger: 'blur' }],
        mjdj: [{ required: true, message: '请输入按面积核算的成本单价(元/dm²)!', trigger: 'blur' }],
        zldj: [{ required: true, message: '请输入按重量核算的成本单价(元/kg)!', trigger: 'blur' }],
        sldj: [{ required: true, message: '请输入按数量核算的成本单价(元/件）!', trigger: 'blur' }],
        zdxf: [{ required: true, message: '请输入最低消费!', trigger: 'blur' }]
      },
      url: {
        add: '/ZtBmcl/ztBmcl/add',
        edit: '/ZtBmcl/ztBmcl/edit',
        queryById: '/ZtBmcl/ztBmcl/queryById'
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
