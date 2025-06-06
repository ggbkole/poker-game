<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="报价单号" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bjdh">
              <a-input v-model="model.bjdh" placeholder="报价单号系统生成" disabled></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="客户信息" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="khxx">
              <!-- <a-input v-model="model.khxx" placeholder="请输入客户信息"></a-input> -->
              <a-select
                placeholder="请选择客户信息"
                v-model="model.khxx"
                style="width: 100%"
                option-filter-prop="children"
                show-search
                :filter-option="filterOption"
              >
                <a-select-option v-for="item in OPTIONSList" :key="item.label" :value="item.label">
                  {{ item.label }}
                </a-select-option>
              </a-select>
            </a-form-model-item>
          </a-col>
          <template v-if="title === '编辑'">
            <a-col :span="24">
              <a-form-model-item label="零件数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ljsl">
                <a-input v-model="model.ljsl" placeholder="请输入零件数量" disabled></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="24">
              <a-form-model-item label="已报价数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="ybjsl">
                <a-input v-model="model.ybjsl" placeholder="请输入已报价数量" disabled></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="24">
              <a-form-model-item label="报价进度" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bjjd">
                <a-input v-model="model.bjjd" placeholder="请输入报价进度" disabled></a-input>
              </a-form-model-item>
            </a-col>
            <a-col :span="24">
              <a-form-model-item label="报价状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bjzt">
                <j-dict-select-tag v-model="model.bjzt" placeholder="请选择报价状态" dictCode="bjzt" disabled />
              </a-form-model-item>
            </a-col>
            <a-col :span="24">
              <a-form-model-item label="报价状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="bjzt">
                <j-dict-select-tag v-model="model.gdzt" placeholder="请选择报价状态" dictCode="gdzt" />
              </a-form-model-item>
            </a-col>
            <a-col :span="24">
              <a-form-model-item label="总费用（元）" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="zfy">
                <a-input v-model="model.zfy" placeholder="请输入总费用（元）" disabled></a-input>
              </a-form-model-item>
            </a-col>
          </template>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>
import { httpAction, getAction } from '@/api/manage'
import { validateDuplicateValue } from '@/utils/util'
import { mapGetters } from 'vuex'

export default {
  name: 'ZttlBjdForm',
  components: {},
  props: {
    //表单禁用
    disabled: {
      type: Boolean,
      default: false,
      required: false
    },
    // 标题判断
    title: {
      type: String,
      default: '',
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
      validatorRules: {},
      url: {
        add: '/ztbj/zttlBjd/add',
        edit: '/ztbj/zttlBjd/edit',
        queryById: '/ztbj/zttlBjd/queryById'
      },
      OPTIONSList: []
    }
  },
  computed: {
    ...mapGetters('user', ['userInfo']),
    formDisabled() {
      return this.disabled
    },
    filteredOptions() {
      return this.OPTIONSList
      // return this.OPTIONSList.filter(o => !this.model.khxx.includes(o))
    }
  },
  created() {
    //备份model原始值
    this.modelDefault = JSON.parse(JSON.stringify(this.model))
    // 请求客户信息
    this.getCustomerInfoList()
  },
  methods: {
    filterOption(input, option) {
      return option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
    },
    getCustomerInfoList() {
      const params = {
        pageNo: 1,
        pageSize: 999
      }

      getAction('/ZtKhxx/ztKhxx/list', params).then(res => {
        console.log('res', res)
        if (res.success && res.code === 200) {
          const { records } = res.result
          this.OPTIONSList = records.map(item => {
            return {
              value: item.khmc,
              label: item.khmc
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
      console.log('this.model', this.model)
      console.log('this.userInfo', this.userInfo)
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
