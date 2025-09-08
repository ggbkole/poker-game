<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="id">
              <a-input v-model="model.id" placeholder="单号系统生成" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="客户信息" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="kh">
              <a-select
                placeholder="请选择客户信息"
                v-model="model.kh"
                style="width: 100%"
                option-filter-prop="children"
                show-search
                :filter-option="filterOption"
              >
                <a-select-option v-for="item in OPTIONSList" :key="item.label" :value="item.value">
                  {{ item.label }}
                </a-select-option>
              </a-select>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="强瑞编码" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="qrbm">
              <a-input v-model="model.qrbm" placeholder="请输入强瑞编码"></a-input>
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
  name: 'ZtKhBjForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false,
    },
  },
  data() {
    return {
      model: {},
      validatorRules: {},
      labelCol: {
        xs: { span: 24 },
        sm: { span: 5 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      OPTIONSList: [],
      confirmLoading: false,
      url: {
        add: '/ZtKhBj/ztKhBj/add',
        edit: '/ZtKhBj/ztKhBj/edit',
        queryById: '/ZtKhBj/ztKhBj/queryById',
      },
    }
  },
  computed: {
    formDisabled() {
      return this.disabled
    },
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
    this.getCustomerInfoList()
  },
  methods: {
    filterOption(input, option) {
      return option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
    },
    getCustomerInfoList() {
      const params = {
        pageNo: 1,
        pageSize: 999,
      }
      getAction('/ZtKhxx/ztKhxx/list', params).then((res) => {
        console.log('res----------------------', res)
        if (res.success && res.code === 200) {
          const { records } = res.result
          console.log('records', records)
          this.OPTIONSList = records.map((item) => {
            return {
              value: item.id,
              label: item.name,
            }
          })
        } else {
          this.$message.warning(res.message)
        }
      })
      this.OPTIONSList = []
    },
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
      this.$refs.form.validate((valid) => {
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
            .then((res) => {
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
    },
  },
}
</script>
