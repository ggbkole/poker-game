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
import { postAction } from '../../../../api/manage'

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
      validatorRules: {
        kh: [{ required: true, message: '请选择客户信息!', trigger: 'change' }],
        qrbm: [
          { required: true, message: '请输入强瑞编码!', trigger: 'blur' },
          { validator: this.validateQrbm, trigger: 'blur' }, // 自定义异步校验，触发于失焦
        ],
      },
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
    async validateQrbm(rule, value) {
      console.log('rule',rule)
      if (!value) {
        return Promise.resolve() // 必填已处理，此处跳过
      }
      try {
        // 发送请求（替换为你的 API）
        const res = await postAction(`/ZtKhBj/ztKhBj/checkSzh?str=${this.model.qrbm}`)
        if (res.code === 200) {
          if (res.message) {
            // this.$message.warning(res.message + '请检查')
            return Promise.resolve()
            // this.$confirm({
            //   title: res.message + '请检查',
            //   content: (h) => <div style="color:red;">是否确认提交</div>,
            //   onOk() {
            //     that.request()
            //     return Promise.resolve()
            //   },
            //   onCancel() {},
            // })
          } else {
            // that.request()
            return Promise.resolve()
          }
        } else if (res.code === 500) {
          // this.$message.warning(res.message)
          return Promise.reject(new Error(res.message || '强瑞编码无效！'))
        }

        // const response = await postAction(`/api/validate-qrbm?qrbm=${value}`) // 或使用 axios
        // const data = await response.json()
        // if (!data.valid) {
        //   return Promise.reject(new Error(data.message || '强瑞编码无效！'))
        // }
        // return Promise.resolve()
      } catch (error) {
        return Promise.reject(new Error('校验请求失败，请重试！'))
      }
    },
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
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          if (this.model.id) {
            this.request()
            return
          }
          //  新增校验
          console.log('qrbm', this.model.qrbm)
          const res = await postAction(`/ZtKhBj/ztKhBj/checkSzh?str=${this.model.qrbm}`)
          if (res.code === 200) {
            if (res.message) {
              this.$message.warning(res.message + '请检查')
              this.$confirm({
                title: res.message + '请检查',
                content: (h) => <div style="color:red;">是否确认提交</div>,
                onOk() {
                  that.request()
                  console.log('OK')
                },
                onCancel() {
                  console.log('Cancel')
                },
              })
            } else {
              that.request()
            }
          } else if (res.code === 500) {
            this.$message.warning(res.message)
            return
          }
          console.log('res', res)
        }
      })
    },
    request() {
      // return
      const that = this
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
    },
  },
}
</script>
