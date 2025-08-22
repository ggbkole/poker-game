<template>
  <a-modal
    :title="title"
    :width="600"
    :visible="visible"
    :maskClosable="false"
    @ok="handleOk"
    @cancel="handleCancel"
    :confirmLoading="confirmLoading"
  >
    <a-form-model ref="form" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
      <a-form-model-item label="零件名称" prop="partName">
        <a-input v-model="form.partName" disabled />
      </a-form-model-item>

      <a-form-model-item label="交付日期" prop="jfTime">
        <a-date-picker
          v-model="form.jfTime"
          placeholder="请选择交付日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </a-form-model-item>

      <a-form-model-item label="数量" prop="num">
        <a-input-number v-model="form.num" :min="1" :max="maxNum" placeholder="请输入交付数量" style="width: 100%" />
      </a-form-model-item>

      <a-form-model-item label="备注" prop="remark">
        <a-textarea v-model="form.remark" placeholder="请输入备注信息（可选）" :rows="3" />
      </a-form-model-item>
    </a-form-model>
  </a-modal>
</template>

<script>
import { postAction } from '@/api/manage'

export default {
  name: 'DeliveryInfoModal',
  data() {
    return {
      title: '提交交付信息',
      visible: false,
      confirmLoading: false,
      labelCol: { span: 6 },
      wrapperCol: { span: 16 },
      form: {
        id: '',
        partName: '',
        jfTime: '',
        num: 0,
        remark: '',
      },
      maxNum: 999999,
      rules: {
        jfTime: [{ required: true, message: '请选择交付日期', trigger: 'change' }],
        num: [
          { required: true, message: '请输入交付数量', trigger: 'blur' },
          { type: 'number', min: 1, message: '数量必须大于0', trigger: 'blur' },
        ],
      },
    }
  },
  methods: {
    show(record) {
      this.visible = true
      // this.form.id = record.id
      this.form.partName = record.ljbj ? record.ljbj.name : '未知零件'
      this.maxNum = record.num || 999999
      // this.form.num = record.num || 1
      this.form.num = ''
      this.form.goodId = record.id
      this.form.jfTime = ''
      this.form.remark = ''

      // 清除表单验证
      this.$nextTick(() => {
        this.$refs.form.clearValidate()
      })
    },

    handleOk() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.submitDeliveryInfo()
        }
      })
    },

    handleCancel() {
      this.visible = false
      this.resetForm()
    },

    resetForm() {
      this.form = {
        id: '',
        partName: '',
        jfTime: '',
        num: 0,
        remark: '',
      }
      this.$refs.form.resetFields()
    },

    async submitDeliveryInfo() {
      try {
        this.confirmLoading = true

        const params = {
          goodId: this.form.goodId,
          jfTime: this.form.jfTime,
          num: this.form.num,
          remark: this.form.remark,
        }

        const res = await postAction('/supplier/order/submitJfInfo', params)

        if (res.success) {
          this.$message.success('提交成功')
          this.visible = false
          this.resetForm()
          this.$emit('ok')
        } else {
          this.$message.error(res.message || '提交失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        this.$message.error('提交失败，请重试', error)
      } finally {
        this.confirmLoading = false
      }
    },
  },
}
</script>

<style scoped>
.ant-form-item {
  margin-bottom: 16px;
}
</style>
