<template>
  <a-form-model ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
    <a-form-model-item style="margin-top: 10px;" label="发票抬头" prop="fptt" :wrapper-col="{ span: 12 }">
      <a-input v-model="form.fptt" />
    </a-form-model-item>
    <a-form-model-item label="税号" prop="TaxID" :wrapper-col="{ span: 6 }">
      <a-input v-model="form.TaxID" />
    </a-form-model-item>
    <a-form-model-item label="发票内容" prop="" :wrapper-col="{ span: 6 }">
      明细
    </a-form-model-item>
    <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
      <a-button type="primary" @click="onSubmit('ruleForm')" class="sutmitButton">
        保存
      </a-button>
    </a-form-model-item>
  </a-form-model>
</template>

<script>
export default {
  name: 'GsFrom',
  data () {
    return {
      labelCol: { span: 3 },
      wrapperCol: { span: 14 },
      rules: {
        fptt: [{ required: true, message: '请输入发票抬头', trigger: 'blur' }],
        TaxID: [{ required: true, message: '请输入税号', trigger: 'blur' }],
      },
      form: {
        fptt: '',
        TaxID: ''
      }
    }
  },
  methods: {
    onSubmit (name) {
      this.$refs[name].validate(valid => {
        if (valid) {
          console.log('通过')
          // alert('submit!');
        } else {
          console.log('error submit!!');
          return false;
        }
      });
    },
  }
}
</script>

<style lang="less" scoped>
.sutmitButton {
  box-sizing: border-box;
  padding: 0 35px;
  height: 44px;
  line-height: 44px;
  border-radius: 12px;
  background-color: rgba(66, 128, 255, 1);
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  text-align: center;
  font-family: PingFangSC-regular;
}
</style>