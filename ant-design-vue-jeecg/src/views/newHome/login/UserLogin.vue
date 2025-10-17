<template>
  <div>
    <a-form-model ref="ruleForm" :model="form" :rules="rules">
      <a-form-model-item prop="username">
        <a-input v-model="form.username" placeholder="请输入用户名称">
          <a-icon slot="prefix" type="user" style="color:rgba(0,0,0,.25)" />
        </a-input>
      </a-form-model-item>
      <a-form-model-item prop="password">
        <a-input v-model="form.password" type="password" placeholder="请输入密码">
          <a-icon slot="prefix" type="lock" style="color:rgba(0,0,0,.25)" />
        </a-input>
      </a-form-model-item>

      <div class="flex justify-center">
        <drag-verify
          ref="dragVerify"
          :isPassing.sync="isPassing"
          text="按住滑块滑动，拖到最右边"
          successText="验证通过"
          handlerIcon="el-icon-arrow-right"
          successIcon="el-icon-circle-check"
          class="drag_verify"
        >
        </drag-verify>
      </div>
      <a-form-item> </a-form-item>
      <div class="login_options">
        <a-checkbox v-model="rememberPassword">记住密码</a-checkbox>
        <div class="login_links">
          <a href="#" class="quick_register">快速注册</a>
          <a href="#" class="forgot_password">忘记密码?</a>
        </div>
      </div>

      <a-form-item v-if="true">
        <a-button type="primary" html-type="submit" class="login_button" @click="handleSubmit">
          登录
        </a-button>
      </a-form-item>
      <!-- <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
        <a-button type="primary" @click="onSubmit">
          登录
        </a-button>
      </a-form-model-item> -->
    </a-form-model>
  </div>
</template>

<script>
import dragVerify from 'vue-drag-verify2'

export default {
  components: {
    dragVerify
  },
  data() {
    return {
      formState: {
        username: '',
        password: ''
      },
      rules: {
        username: [
          {
            required: true,
            message: '请输入用户名',
            trigger: 'blur'
          }
        ],
        password: [
          {
            required: true,
            message: '请输入密码',
            trigger: 'blur'
          }
        ]
      },
      isPassing: false,
      rememberPassword: false,
      labelCol: { span: 4 },
      wrapperCol: { span: 14 },
      other: '',
      form: {
        name: '',
        region: undefined,
        date1: undefined,
        delivery: false,
        type: [],
        resource: '',
        desc: ''
      }
      //   rules: {
      //     name: [
      //       { required: true, message: 'Please input Activity name', trigger: 'blur' },
      //       { min: 3, max: 5, message: 'Length should be 3 to 5', trigger: 'blur' }
      //     ],
      //     region: [{ required: true, message: 'Please select Activity zone', trigger: 'change' }],
      //     date1: [{ required: true, message: 'Please pick a date', trigger: 'change' }],
      //     type: [
      //       {
      //         type: 'array',
      //         required: true,
      //         message: 'Please select at least one activity type',
      //         trigger: 'change'
      //       }
      //     ],
      //     resource: [{ required: true, message: 'Please select activity resource', trigger: 'change' }],
      //     desc: [{ required: true, message: 'Please input activity form', trigger: 'blur' }]
      //   }
    }
  },
  methods: {
    onSubmit() {
      this.$refs.ruleForm.validate(valid => {
        if (valid) {
          alert('submit!')
        } else {
          console.log('error submit!!')
          return false
        }
      })
    },
    resetForm() {
      this.$refs.ruleForm.resetFields()
    },
    handleSubmit() {
      console.log('this.$refs.ruleFormRef2', this.$refs.ruleFormRef2)
      this.$refs.ruleFormRef2.validate(valid => {
        if (valid && this.isPassing) {
          // 执行登录逻辑
          console.log('登录表单验证通过', this.formState)
          // 这里可以调用登录API
        } else if (!this.isPassing) {
          this.$message.warning('请完成滑块验证')
        }
      })
    }
  },
  mounted() {
    // 检查是否有记住的密码
    const rememberUser = localStorage.getItem('rememberUser')
    if (rememberUser) {
      try {
        const userInfo = JSON.parse(rememberUser)
        this.formState.username = userInfo.username || ''
        this.rememberPassword = true
      } catch (e) {
        console.error('解析记住的用户信息失败', e)
      }
    }
  }
}
</script>

<style scoped>
.login_form {
  padding: 20px 40px;
}

.login_form :deep(.ant-form-item) {
  margin-bottom: 20px;
}

.login_form :deep(.ant-input-affix-wrapper) {
  border-radius: 8px;
  height: 40px;
  font-size: 14px;
}

.user_icon {
  color: rgba(0, 0, 0, 0.25);
}

.drag_verify {
  margin-bottom: 20px;
}

.login_options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.login_links {
  display: flex;
  gap: 16px;
}

.quick_register,
.forgot_password {
  color: #1890ff;
  font-size: 14px;
  text-decoration: none;
}

.quick_register:hover,
.forgot_password:hover {
  color: #40a9ff;
  text-decoration: underline;
}

.login_button {
  width: 100%;
  height: 40px;
  font-size: 16px;
  border-radius: 8px;
  background-color: #1890ff;
  border-color: #1890ff;

  background: #fff;
  border-color: #cccccc2e;
  color: #1890ff;
}

.login_button:hover {
  background-color: #40a9ff;
  border-color: #40a9ff;
}
</style>
