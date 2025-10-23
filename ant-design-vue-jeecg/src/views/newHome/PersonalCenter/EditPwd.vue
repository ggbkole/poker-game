<template>
  <div class="DivBox">
    <div class="condition">
      <h3><span>修改密码</span></h3>
      <a-form-model ref="ruleForm" :model="form" :rules="rules" :label-col="labelCol" :wrapper-col="wrapperCol">
        <a-form-model-item label="当前用户" prop="" :wrapper-col="{ span: 12 }">
          XXXXXXXXX
        </a-form-model-item>

        <a-form-model-item label="当前密码" prop="oldPassword" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.oldPassword" />
        </a-form-model-item>
        <a-form-model-item label="新密码" prop="newPassword" :wrapper-col="{ span: 16 }">
          <a-input v-model="form.newPassword" style="width: 50%;" />
          <div>新密码必须包含数字、小写字母、大写字母,长度不低于6位,且不能与账号相同</div>
        </a-form-model-item>
        <a-form-model-item label="确认密码" prop="password" :wrapper-col="{ span: 6 }">
          <a-input v-model="form.password" />
        </a-form-model-item>

        <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
          <a-button type="primary" @click="onSubmit" class="sutmitButton">
            保存
          </a-button>
        </a-form-model-item>


      </a-form-model>

    </div>

  </div>
</template>

<script>
export default {
  name: 'EditPwd',
  data () {
    const validatePassword = (rule, value, callback) => {
      console.log('value', value)
      if (!value) {
        callback(new Error('新密码不能为空'));
      } else if (value === this.form.username) {
        callback(new Error('新密码不能与账号相同'));
      }
      else if (!/^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{6,}$/.test(value)) {
        callback(new Error('新密码必须包含数字、小写字母、大写字母，长度不低于6位'));
      } else {
        callback();
      }
    };

    const validateConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('确认密码不能为空'));
      } else if (value !== this.form.newPassword) {
        callback(new Error('两次输入的密码不一致'));
      } else {
        callback();
      }
    };

    return {
      labelCol: { span: 2 },
      wrapperCol: { span: 14 },
      form: {
        oldPassword: '',
        newPassword: '',
        password: '',
        username: '13172728925'
      },
      rules: {
        oldPassword: [
          { required: true, message: '当前密码不能为空', trigger: 'blur' },
          { min: 1, message: '请输入当前密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '新密码不能为空', trigger: 'blur' },
          { validator: validatePassword, trigger: 'blur' }
        ],
        password: [
          { required: true, message: '确认密码不能为空', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
    }
  },
  methods: {
    onSubmit () {
      this.$refs.ruleForm.validate(valid => {
        if (valid) {
          // alert('submit!');
        } else {
          console.log('error submit!!');
          return false;
        }
      });
    },
    resetForm () {
      this.$refs.ruleForm.resetFields();
    },
    clearQuery () {
      this.queryParam = {
        DGkgsj: null,
        DGjgsj: null,
        FHkgsj: null,
        FHjgsj: null,
      }
    }
  }
}
</script>

<style scoped>
p,
h3 {
  margin: 0;
}

.DivBox {
  /* min-height: 100vh; */
}

.condition,
.tableBox {
  background: #fff;
  padding: 30px 40px 10px 40px;
  border-radius: 20px;
  width: 100%;
}

.condition {
  margin-bottom: 20px;
}

.condition h3 {
  margin-bottom: 10px;
}

.condition h3 span {
  display: inline-block;
  line-height: 50px;
  font-size: 23px;
  border-bottom: 3px solid #4280ff;
}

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

/deep/ .ant-form-item-with-help {
  margin-bottom: 0px;
}
</style>
