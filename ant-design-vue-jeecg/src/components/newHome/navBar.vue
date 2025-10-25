<template>
  <div class="navbar relative">
    <div class="img_box flex flex-center" @click="$router.push({path:'/newHomes/index'})">
      <img src="../../assets/newHome/logo.png" style="height: 51.2px" alt="" />
    </div>
    <div class="right_box">
      <div class="nav_href">
        <div
          :class="{
            nav_btn: true,
            active: current === index,
            relative: true,
          }"
          v-for="(item, index) in list"
          :key="index"
          @click="changeTab(index)"
        >
          <div class="nav_title">{{ item.title }}</div>
          <div v-if="current === index" class="nav_line absolute"></div>
        </div>
      </div>
      <div class="getInfo cursor" @click="$router.push({ path: '/newHomes/liveQuotation' })">获取实时报价</div>
    </div>
    <div class="cursor right_menu relative" @click="showMenu = !showMenu">
      <a-icon style="font-size: 25px" type="menu-unfold" />
    </div>
    <div class="absolute right_menu_children" v-if="showMenu">
      <div
        :class="{
          nav_btn: true,
          active: current === index,
          relative: true,
        }"
        v-for="(item, index) in list"
        :key="index"
        @click="changeTab(index)"
      >
        <div class="nav_title">{{ item.title }}</div>
        <div v-if="current === index" class="nav_line absolute"></div>
      </div>
      <div class="nav_btn nav_btn" @click="$router.push({ path: '/newHomes/liveQuotation' })">
        <div class="nav_title">获取实时报价</div>
      </div>
      <!-- <div class="getInfo cursor" @click="$router.push({ path: '/newHomes/liveQuotation' })">获取实时报价</div> -->
    </div>
  </div>
</template>

<script>
export default {
  name: 'navBar',
  data() {
    return {
      current: 0,
      showMenu:false,
      list: [
        { title: '官网主页', indexUrl: '/newHomes', urls: ['/newHomes/index'] },
        { title: '供应商合作', indexUrl: '/newHomes/supplier', urls: ['/newHomes/supplier'] },
        {
          title: '我的订单',
          indexUrl: '/newHomes/myOrder/submitList',
          urls: [
            '/newHomes/myOrder/submitList',
            '/newHomes/myOrder/bjList',
            '/newHomes/myOrder/bj',
            '/newHomes/myOrder/submit',
          ],
        },
        {
          title: '用户中心',
          indexUrl: '/newHomes/PersonalCenter/index',
          urls: [
            '/newHomes/PersonalCenter/index',
            '/newHomes/PersonalCenter/EditPwd',
            '/newHomes/PersonalCenter/addree',
            '/newHomes/PersonalCenter/InvoiceInfo',
          ],
        },
      ],
    }
  },
  watch: {
    $route: {
      handler: function (to, from) {
        this.showMenu = false
        let flag = false
        this.list.forEach((item, index) => {
          console.log('item.urls', item.urls)
          if (item.urls.includes(to.path)) {
            flag = true
            this.current = index
          }
        })
        if (!flag) {
          this.current = ''
        }
      },
      immediate: true, // 立即执行一次，这样在组件挂载时也能获取当前路由信息
    },
  },
  methods: {
    changeTab(index) {
      this.current = index
      this.$router.push({ path: this.list[index].indexUrl })
    },
  },
}
</script>

<style scoped>
.right_menu {
  display: none;
}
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
.nav_title{
  user-select: none;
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

@media screen and (max-width: 1200px) {
  .right_menu {
    display: block;
  }
  .right_box {
    display: none;
  }
  .right_menu_children {
    top: 66px;
    left: 0;
    width: 100vw;
    height: 182px;
    background: #fff;
    box-shadow: 4px 4px 4px rgba(0, 0, 0, 0.1);
  }
  .nav_btn {
    margin-bottom: 5px;
    font-size: 15px;
  }
  .nav_line {
    bottom: -4px;
  }
}
/* @media screen and (max-width: 1200px) {
  .right_box{
    display: none;
  }
} */
</style>
