<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="state">
              <j-dict-select-tag type="list" v-model="model.state" dictCode="bjzt" placeholder="请选择状态" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="文件列表" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="files">
              <j-upload v-model="model.files"></j-upload>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="材料" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="cl">
              <j-dict-select-tag type="list" v-model="model.cl" dictCode="zt_clcb,czmc,czmc" placeholder="请选择材料" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="表面处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmcl">
              <j-dict-select-tag
                type="list"
                v-model="model.bmcl"
                dictCode="zt_bmcl,name,name"
                placeholder="请选择表面处理"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="热处理" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="rcl">
              <j-dict-select-tag
                type="list"
                v-model="model.rcl"
                dictCode="zt_rcl,type,type"
                placeholder="请选择热处理"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="机床" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jc">
              <j-dict-select-tag type="list" v-model="model.jc" dictCode="zt_jccb,xh,xh" placeholder="请选择机床" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="精度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jd">
              <j-dict-select-tag type="list" v-model="model.jd" dictCode="zt_jdcb,type,type" placeholder="请选择精度" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="表面粗糙度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmccd">
              <j-dict-select-tag
                type="list"
                v-model="model.bmccd"
                dictCode="zt_ccd,type,type"
                placeholder="请选择表面粗糙度"
              />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="num">
              <a-input-number v-model="model.num" placeholder="请输入数量" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="实际体积（cm3）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sjtj">
              <a-input-number v-model="model.sjtj" placeholder="请输入实际体积（cm3）" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="表面积(dm3)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bmj">
              <a-input-number v-model="model.bmj" placeholder="请输入表面积(dm3)" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="毛坯尺寸(mm)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="mpcc">
              <a-input v-model="model.mpcc" placeholder="请输入毛坯尺寸(mm)"></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="毛坯尺寸(mm)" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="jgTime">
              <a-input-number v-model="model.jgTime" placeholder="请输入毛坯尺寸(mm)" style="width: 100%" />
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
  name: 'ZtLjbjForm',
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
      validatorRules: {},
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
      url: {
        add: '/ZtKhBj/ztLjbj/add',
        edit: '/ZtKhBj/ztLjbj/edit',
        queryById: '/ZtKhBj/ztLjbj/queryById'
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
