<template>
  <div class="login_page">
    <div class="login_topbar"></div>
    <div class="login_content flex">
      <div class="login_left flex flex-col items-center justify-center">
        <div>
          <div class="login_img">
            <img src="@/assets/newHome/logo.png" style="height: 51.2px;" alt="" />
          </div>
          <div class="login_title ">
            强瑞AI智能报价
          </div>
        </div>
        <!-- 图片 -->
        <div class="login_img_box relative">
          <img src="@/assets/newHome/index.png" alt="" />
          <!-- <div class="login_img_icon absolute"></div>
          <div class="login_img_icon2 absolute"></div>
          <div class="login_img_icon3 absolute"></div>
          <div class="login_img_icon4 absolute"></div> -->
        </div>
      </div>
      <!-- 登录表单 -->
      <div class="login_right flex items-center justify-center">
        <div class="login_main">
          <div class="login_weclome">欢迎登录</div>
          <div class="login_form_box">
            <a-tabs default-active-key="1" v-model="activeName" @change="callback">
              <a-tab-pane key="1" style="color: #4a4a48; font-weight: bold" tab="账号登录"> </a-tab-pane>
              <a-tab-pane key="2" style="color: #4a4a48; font-weight: bold" tab="短信登录"> </a-tab-pane>
            </a-tabs>
            <UserLogin v-if="activeName === '1'"></UserLogin>
            <Phone v-if="activeName === '2'"></Phone>

            <!-- {{ isPassing2 }}
            <drag-verify
              ref="dragVerify"
              :isPassing.sync="isPassing2"
              text="请按住滑块拖动"
              successText="验证通过"
              handlerIcon="arrow-right"
              successIcon="el-icon-circle-check"
            >
            </drag-verify> -->
          </div>
        </div>
      </div>
    </div>
    <div class="login_footer">
      Copyright © 2025深圳市强瑞精密技术股份有限公司
    </div>
  </div>
</template>

<script>
// 基本滑块验证组件
// import dragVerify from '@/components/dragVerify'
// import dragVerify from 'vue-drag-verify2'
import Phone from './Phone.vue'
import UserLogin from './UserLogin.vue'
export default {
  components: {
    // dragVerify,
    Phone,
    UserLogin
  },
  data() {
    return {
      activeName: '1',
      isPassing2: false,
      model: {}
    }
  },
  methods: {
    callback() {},
    handleClick() {
      console.log(121212)
    }
  }
}
</script>

<style scoped>
.login_page {
  height: 100vh;
  width: 100%;
  background-image: url(../../../assets/newHome/img5.png);
  background-repeat: no-repeat; /* 禁止重复 */
  background-position: 2vw -25vh;
  background-size: 140% 140%;
}
.login_topbar {
  height: 50px;
  background-color: rgba(66, 128, 255, 1);
}
.login_footer {
  height: 27px;
  line-height: 20px;
  color: rgba(201, 201, 201, 1);
  font-size: 14px;
  text-align: center;
}
.login_content {
  height: calc(100vh - 50px - 27px);
}
.login_img {
  margin-top: 40px;
}
.login_title {
  margin-top: 28px;
  line-height: 66px;
  color: rgba(29, 33, 48, 1);
  font-size: 66px;
}
.login_left,
.login_right {
  flex: 1;
}
.login_left {
  /* gap: 10vh; */
  justify-content: space-evenly !important;
}

/* 表单 */
.login_main {
  width: 505px;
  height: 571px;
  border-radius: 24px;
  background-color: rgba(255, 255, 255, 1);
}
.login_weclome {
  height: 35px;
  line-height: 29px;
  color: rgba(29, 33, 48, 1);
  font-size: 30px;
  text-align: center;
  margin-top: 37px;
  margin-bottom: 13px;
}
.login_form_box {
  padding: 0 30px;
}
</style>
