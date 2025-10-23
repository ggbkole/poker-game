<template>
  <div class="navtitle">
    <!-- '/newHomes/myOrder/submitList'.indexOf('myOrder111')  -->
    <!-- 0 != -1 -->
    <!-- <span @click="goUrl('/newHomes/myOrder/submitList')">我的订单</span>
    <span @click="goUrl('/newHomes/PersonalCenter/index')">用户中心</span>
    <span>帮助中心</span> -->
    <div>
      <span @click="goUrl('/newHomes/login')">
        登录
      </span>
      <span>|</span>
      <span> 注册</span>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NavTitle',
  watch: {
    $route (to, from) {
      // 路由发生变化时执行的逻辑
      console.log('路由变化了', from, '->', to)
      console.log('path', to.path)
      this.path = to.path
    }
  },
  data () {
    return {
      menukey: ['myOrder', 'PersonalCenter'],
      path: ''
    }
  },
  methods: {
    goUrl (url) {
      this.$router.push({
        path: url
      })
    }
  }
}
</script>

<style scoped>
.navtitle {
  background: #4280ff;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 30px;
  height: 42px;
  color: #fff;
  font-weight: 500;
  padding-right: 24px;
}

.navtitle span {
  cursor: pointer;
}
</style>
