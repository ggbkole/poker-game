<template>
  <div>
    <a-form-model ref="ruleForm" :model="form" :rules="rules">
      <a-form-model-item prop="username">
        <a-input size="large" v-model="form.username" placeholder="请输入用户名称">
          <a-icon slot="prefix" type="user" style="color:rgba(0,0,0,.25)" />
        </a-input>
      </a-form-model-item>
      <a-form-model-item prop="password">
        <a-input size="large" v-model="form.password" type="password" placeholder="请输入密码">
          <a-icon slot="prefix" type="lock" style="color:rgba(0,0,0,.25)" />
        </a-input>
      </a-form-model-item>

      <div class="flex justify-center">
        <drag-verify
          :width="445"
          :height="45"
          ref="dragVerify"
          :isPassing.sync="isPassing"
          text="按住滑块滑动，拖到最右边"
          successText="验证通过"
          handlerIcon="el-icon-arrow-right"
          successIcon="el-icon-circle-check"
          class="drag_verify"
          style="border: 1px solid #d9d9d9;"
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
        <a-button type="primary" @click="handleSubmit" html-type="submit" class="login_button">
          登录
        </a-button>
        <!-- <a-button type="primary" html-type="submit" class="login_button" @click="handleSubmit">
          登录
        </a-button> -->
      </a-form-item>
      <!-- <a-form-model-item :wrapper-col="{ span: 14, offset: 4 }">
        <a-button type="primary" @click="handleSubmit" html-type="submit" class="login_button" >
          登录
        </a-button>
      </a-form-model-item> -->
    </a-form-model>
  </div>
</template>

<script>
import dragVerify from './DragVerify2.vue'
// import dragVerify from 'vue-drag-verify2'
import { setStore, getStore, clearStore } from '@/utils/storage'

export default {
  components: {
    dragVerify
  },
  data() {
    return {
      form: {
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
      rememberPassword: false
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
      console.log('this.$refs.ruleFormRef', this.$refs.ruleForm)
      this.$refs.ruleForm.validate(valid => {
        if (valid && this.isPassing) {
          console.log('登录表单验证通过', this.form)
          // 处理记住密码
          if (this.rememberPassword) {
            // 存储用户名和密码到本地，设置7天过期时间
            setStore('rememberUser', {
              username: this.form.username,
              password: this.form.password
            })
          } else {
            // 清除记住的密码
            clearStore('rememberUser')
          }
          // 这里应该有实际的登录逻辑
          this.$router.push({
            path: '/newHomes/PersonalCenter/index'
          })
        } else if (!this.isPassing) {
          this.$message.warning('请完成滑块验证')
        }
      })
    },
    // 加载缓存的用户信息
    loadRememberUser() {
      const rememberUser = getStore('rememberUser')
      if (rememberUser) {
        this.form.username = rememberUser.username || ''
        this.form.password = rememberUser.password || ''
        this.rememberPassword = true
      }
    }
  },
  mounted() {
    // 页面加载时检查是否有缓存的用户信息
    this.loadRememberUser()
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

  /* background: #fff;
  border-color: #cccccc2e;
  color: #1890ff; */
}

.login_button:hover {
  background-color: #40a9ff;
  border-color: #40a9ff;
}
</style>
