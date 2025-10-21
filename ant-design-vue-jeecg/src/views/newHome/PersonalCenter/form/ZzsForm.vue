<template>
  <a-form-model ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
    <a-form-model-item label="公司名称" prop="gsmz" :wrapper-col="{ span: 6 }" style="margin-top: 10px;">
      <a-input v-model="form.gsmz" />
    </a-form-model-item>
    <a-form-model-item label="纳税人识别码" prop="nsrsb" :wrapper-col="{ span: 6 }" style="margin-top: 10px;">
      <a-input v-model="form.nsrsb" />
    </a-form-model-item>
    <a-form-model-item label="注册地址" prop="zzdd" :wrapper-col="{ span: 6 }" style="margin-top: 10px;">
      <a-input v-model="form.zzdd" />
    </a-form-model-item>
    <a-form-model-item label="注册电话" prop="zcphone" :wrapper-col="{ span: 18 }" style="margin-top: 10px;">
      <a-input v-model="form.zcphone" style="width: 13.5vw;" />
      <span style="color: rgba(74,77,89,1);font-size: 16px;margin-left: 20px;">
        * 格式如：0755-12345678，12345678或11位手机号码 
      </span>
    </a-form-model-item>
    <a-form-model-item label="开户银行" prop="bankDeposit" :wrapper-col="{ span: 6 }" style="margin-top: 10px;">
      <a-input v-model="form.bankDeposit" />
    </a-form-model-item>
    <a-form-model-item label="银行账号" prop="yhid" :wrapper-col="{ span: 6 }" style="margin-top: 10px;">
      <a-input v-model="form.yhid" />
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
  name: 'ZzsForm',
  data () {
    const validatePhone = (_, value, callback) => {
      if (!value) {
        callback(new Error('请输入注册电话'));
      } else {
        // 支持格式：0755-12345678、12345678或11位手机号码
        const phoneRegex = /^(\d{3,4}-?\d{7,8}|\d{7,8}|1[3-9]\d{9})$/;
        if (phoneRegex.test(value)) {
          callback();
        } else {
          callback(new Error('格式如：0755-12345678，12345678或11位手机号码'));
        }
      }
    };
    return {
      labelCol: { span: 3 },
      wrapperCol: { span: 14 },
      rules: {
        gsmz: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
        nsrsb: [{ required: true, message: '请输入纳税人识别码', trigger: 'blur' }],
        zzdd: [{ required: true, message: '请输入注册地址', trigger: 'blur' }],
        zcphone: [{ required: true, validator: validatePhone, trigger: 'blur' }],
        bankDeposit: [{ required: true, message: '请输入开户银行', trigger: 'blur' }],
        yhid: [{ required: true, message: '请输入银行账号', trigger: 'blur' }],
      },
      form: {
        gsmz: '',
        nsrsb: '',
        zzdd: '',
        zcphone: '',
        bankDeposit: '',
        yhid: '',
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