<template>
  <div>
    <a-form-model ref="ruleFormRef" :model="form" :rules="rules">
      <a-form-model-item prop="phone">
        <a-input size="large" v-model="form.phone" placeholder="请输入手机号" allowClear>
          <template #prefix>
            <a-icon type="mobile" class="user_icon" />
          </template>
        </a-input>
      </a-form-model-item>

      <a-form-model-item prop="code">
        <a-input size="large" v-model="form.code" placeholder="请输入验证码" allowClear>
          <template #prefix>
            <a-icon type="lock" class="user_icon" />
          </template>
          <template #suffix>
            <a-button type="link" :disabled="countdown > 0" @click="sendCode" class="send_code_btn">
              {{ countdown > 0 ? `${countdown}秒后重发` : '获取验证码' }}
            </a-button>
          </template>
        </a-input>
      </a-form-model-item>
      <div class="login_options">
        <a-checkbox v-model="rememberPhone">记住手机号</a-checkbox>
        <div class="login_links">
          <a href="#" class="quick_register">快速注册</a>
          <a href="#" class="forgot_password">忘记密码?</a>
        </div>
      </div>

      <a-form-item v-if="true">
        <a-button type="primary" @click="handleSubmit" html-type="submit" class="login_button">
          登录
        </a-button>
      </a-form-item>
    </a-form-model>

    <a-form :model="form" :rules="rules" ref="ruleFormRef" class="login_form" v-if="false">
      <a-form-item label="" name="phone">
        <a-input size="large" v-model="form.phone" placeholder="请输入手机号" allowClear>
          <template #prefix>
            <a-icon type="mobile" class="user_icon" />
          </template>
        </a-input>
      </a-form-item>

      <a-form-item label="" name="code">
        <a-input size="large" v-model="form.code" placeholder="请输入验证码" allowClear>
          <template #prefix>
            <a-icon type="lock" class="user_icon" />
          </template>
          <template #suffix>
            <a-button type="link" :disabled="countdown > 0" @click="sendCode" class="send_code_btn">
              {{ countdown > 0 ? `${countdown}秒后重发` : '获取验证码' }}
            </a-button>
          </template>
        </a-input>
      </a-form-item>
      <div class="login_options">
        <a-checkbox v-model="rememberPhone">记住手机号</a-checkbox>
        <div class="login_links">
          <a href="#" class="quick_register">快速注册</a>
          <a href="#" class="forgot_password">忘记密码?</a>
        </div>
      </div>

      <a-form-item>
        <a-button type="primary" html-type="submit" class="login_button" @click="handleSubmit">
          登录
        </a-button>
      </a-form-item>
    </a-form>
  </div>
</template>

<script>
export default {
  components: {},
  data() {
    return {
      form: {
        phone: '',
        code: ''
      },
      rules: {
        phone: [
          {
            required: true,
            message: '请输入手机号',
            trigger: 'blur'
          },
          {
            pattern: /^1[3-9]\d{9}$/,
            message: '请输入正确的手机号',
            trigger: 'blur'
          }
        ],
        code: [
          {
            required: true,
            message: '请输入验证码',
            trigger: 'blur'
          }
          // {
          //   pattern: /^\d{4,6}$/,
          //   message: '请输入4-6位验证码',
          //   trigger: 'blur'
          // }
        ]
      },
      rememberPhone: false,
      countdown: 0,
      timer: null
    }
  },
  methods: {
    handleSubmit() {
      this.$refs.ruleFormRef.validate(valid => {
        if (valid) {
          // 保存或清除记住的手机号
          if (this.rememberPhone) {
            localStorage.setItem(
              'rememberPhone',
              JSON.stringify({
                phone: this.form.phone
              })
            )
          } else {
            localStorage.removeItem('rememberPhone')
          }
          // 执行登录逻辑
          console.log('短信登录表单验证通过', this.form)
          this.$router.push({
            path: '/newHomes/PersonalCenter/index'
          })
          // 这里可以调用登录API
        }
      })
    },
    sendCode() {
      // 验证手机号
      this.$refs.ruleFormRef.validateField('phone', valid => {
        if (!valid) {
          // 开始倒计时
          this.countdown = 60
          this.startCountdown()
          // 发送验证码
          console.log('发送验证码到手机号:', this.form.phone)
          // 这里可以调用发送验证码API
        }
      })
    },
    startCountdown() {
      if (this.timer) {
        clearInterval(this.timer)
      }
      this.timer = setInterval(() => {
        if (this.countdown > 0) {
          this.countdown--
        } else {
          clearInterval(this.timer)
        }
      }, 1000)
    }
  },
  mounted() {
    // 检查是否有记住的手机号
    const rememberPhone = localStorage.getItem('rememberPhone')
    if (rememberPhone) {
      try {
        const phoneInfo = JSON.parse(rememberPhone)
        this.form.phone = phoneInfo.phone || ''
        this.rememberPhone = true
      } catch (e) {
        console.error('解析记住的手机号信息失败', e)
      }
    }
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  }
}
</script>

<style scoped>
.login_form {
  /* padding: 20px 0; */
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

.send_code_btn {
  padding: 0;
  min-width: 0;
  font-size: 14px;
  color: #1890ff;
}

.send_code_btn:hover {
  color: #40a9ff;
}

.send_code_btn:disabled {
  color: #d9d9d9;
  cursor: not-allowed;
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
}

.login_button:hover {
  background-color: #40a9ff;
  border-color: #40a9ff;
}
</style>
