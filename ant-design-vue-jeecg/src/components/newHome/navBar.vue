<template>
  <div class="navbar">
    <div class="img_box flex flex-center">
      <img src="../../assets/newHome/logo.png" style="height: 51.2px;" alt="" />
    </div>
    <div class="right_box">
      <div class="nav_href">
        <div :class="{
          nav_btn: true,
          active: current === index,
          relative: true
        }" v-for="(item, index) in list" :key="index" @click="changeTab(index)">
          <div class="nav_title">{{ item.title }}</div>
          <div v-if="current === index" class="nav_line absolute"></div>
        </div>
      </div>
      <div class="getInfo cursor">
        获取实时报价
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'navBar',
  data () {
    return {
      current: 0,
      list: [
        { title: '官网主页', url: '/newHomes' },
        { title: '供应商合作', url: '/newHomes/supplier' },
        { title: '我的订单', url: '/newHomes/myOrder/submitList' },
        { title: '用户中心', url: '/newHomes/PersonalCenter/index' }
      ]
    }
  },
  watch: {
    $route: {
      handler: function (to, from) {
        this.list.forEach((item, index) => {
          if (item.url === to.path) {
            this.current = index
          }
        })
      },
      immediate: true // 立即执行一次，这样在组件挂载时也能获取当前路由信息
    }
  },
  watch: {
    $route: {
      handler: function (to, from) {
        this.list.forEach((item, index) => {
          if (item.url === to.path) {
            this.current = index
          }
        })
      },
      immediate: true // 立即执行一次，这样在组件挂载时也能获取当前路由信息
    }
  },
  methods: {
    changeTab (index) {
      this.current = index
      this.$router.push({ path: this.list[index].url })
    }
  }
}
</script>

<style scoped>
.navbar {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 7%;
  box-shadow: 10px 10px 15px rgb(0 0 0 / 9%);
  height: 64px;
}

.img_box {
  flex: 1;
}

.right_box {
  /* flex: 1; */
  flex: none;
  display: flex;
}

.nav_href {
  display: flex;
  align-items: center;
  gap: 99px;
}

.nav_btn {
  height: 28px;
  line-height: 28px;
  color: rgba(0, 0, 0, 0.99);
  font-size: 20px;
  text-align: left;
  font-family: PingFangSC-bold;
  cursor: pointer;
  text-align: center;
}

.nav_line {
  width: 52px;
  height: 5px;
  bottom: -18px;
  left: 50%;
  transform: translateX(-50%);
  background-color: rgba(108, 126, 246, 1);
}

.active {
  color: rgba(108, 126, 246, 1);
}

.getInfo {
  margin-left: 100px;
  width: 160px;
  height: 46px;
  line-height: 46px;
  border-radius: 12px;
  background-color: rgba(66, 128, 255, 1);
  color: rgba(255, 255, 255, 1);
  font-size: 18px;
  text-align: center;
  font-family: PingFangSC-bold;
}
</style>
