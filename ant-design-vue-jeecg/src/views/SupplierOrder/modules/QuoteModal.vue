<template>
  <a-modal
    :title="title"
    :width="800"
    :visible="visible"
    :confirmLoading="confirmLoading"
    @ok="handleOk"
    @cancel="handleCancel"
    cancelText="取消"
    okText="提交报价"
  >
    <a-spin :spinning="confirmLoading">
      <a-form-model ref="form" :model="model" :rules="validatorRules" :label-col="labelCol" :wrapper-col="wrapperCol">
        <!-- 报价内容 -->
        <a-card title="报价信息" size="small">
          <a-form-model-item label="报价金额（元）" prop="bj">
            <a-input-number v-model="model.bj" placeholder="请输入报价金额" :min="0" :precision="2" style="width: 100%">
              <template slot="addonAfter">元</template>
            </a-input-number>
          </a-form-model-item>
          <a-form-model-item label="报价内容" prop="bz">
            <a-textarea v-model="model.bz" placeholder="请输入备注" :rows="6" :maxLength="1000" show-count />
          </a-form-model-item>

          <!-- <a-form-model-item label="报价金额" prop="price">
            <a-input-number
              v-model="model.price"
              placeholder="请输入报价金额"
              :min="0"
              :precision="2"
              style="width: 100%"
            >
              <template slot="addonAfter">元</template>
            </a-input-number>
          </a-form-model-item>

          <a-form-model-item label="预计交期" prop="deliveryDays">
            <a-input-number v-model="model.deliveryDays" placeholder="请输入预计交期天数" :min="1" style="width: 100%">
              <template slot="addonAfter">天</template>
            </a-input-number>
          </a-form-model-item>

          <a-form-model-item label="备注说明" prop="remark">
            <a-textarea
              v-model="model.remark"
              placeholder="其他说明信息（可选）"
              :rows="3"
              :maxLength="500"
              show-count
            />
          </a-form-model-item> -->
        </a-card>
      </a-form-model>
    </a-spin>
  </a-modal>
</template>

<script>
import { postAction } from '@/api/manage'
export default {
  name: 'QuoteModal',
  data() {
    return {
      title: '订单报价',
      visible: false,
      confirmLoading: false,
      labelCol: {
        xs: { span: 24 },
        sm: { span: 6 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 16 },
      },
      orderInfo: {},
      model: {
        orderId: '',
        bz: '',
        bj: '',

        // price: null,

        // deliveryDays: null,
        // remark: '',
      },
      validatorRules: {
        bz: [
          { required: true, message: '请输入备注', trigger: 'blur' },
          // { min: 10, message: '报价内容至少10个字符', trigger: 'blur' },
        ],
        bj: [
          { required: true, message: '请输入报价金额', trigger: 'blur' },
          { type: 'number', min: 0.01, message: '报价金额必须大于0', trigger: 'blur' },
        ],
        // deliveryDays: [
        //   { required: true, message: '请输入预计交期', trigger: 'blur' },
        //   { type: 'number', min: 1, message: '交期至少1天', trigger: 'blur' },
        // ],
      },
    }
  },
  methods: {
    show(record) {
      this.model = {}
      console.log('record', record)
      this.visible = true
      this.orderInfo = record
      this.model.mainId = record.id
      // this.resetForm()
    },

    resetForm() {
      this.model = {
        // orderId: this.orderInfo.id,
        // bz: '',
        // price: null,
        // deliveryDays: null,
        // remark: '',
      }
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.clearValidate()
        }
      })
    },

    handleOk() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.submitQuote()
        }
      })
    },

    handleCancel() {
      this.visible = false
      this.resetForm()
    },

    async submitQuote() {
      // return
      this.confirmLoading = true
      // 构建提交数据，按照接口要求的格式
      const submitData = {
        mainId: this.model.mainId,
        bj: this.model.bj,
        bz: this.model.bz,
      }
      postAction('/supplier/order/goodsBjAdd', submitData)
        .then((res) => {
          if (res.success) {
            this.visible = false
            this.resetForm()
            this.$emit('ok')
            this.$message.success(res.message || '提交失败')
          } else {
            this.$message.error(res.message || '提交失败')
          }
        })
        .catch((error) => {
          console.error('提交失败:', error)
          this.$message.error('提交失败，请重试')
        })
        .finally(() => {
          this.confirmLoading = false
        })
    },
    // 构建报价消息内容
    // buildQuoteMessage() {
    //   let message = this.model.bz

    //   if (this.model.price) {
    //     message += `\n\n报价金额：${this.model.price}元`
    //   }

    //   if (this.model.deliveryDays) {
    //     message += `\n预计交期：${this.model.deliveryDays}天`
    //   }

    //   if (this.model.remark) {
    //     message += `\n备注说明：${this.model.remark}`
    //   }

    //   return message
    // },
  },
}
</script>

<style scoped>
.ant-card {
  border-radius: 6px;
}

.ant-form-item {
  margin-bottom: 16px;
}

.ant-card-head-title {
  font-weight: 600;
}
</style>
