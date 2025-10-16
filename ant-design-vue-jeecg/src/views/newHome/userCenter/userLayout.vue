<template>
  <div class="flex ">
    <div class="menu">
      用户中心
      <div @click="gourl('/newHomes/myOrder/bj')">报价</div>
      <div @click="gourl('/newHomes/myOrder/submit')">订购</div>
    </div>
    <div style="flex:1">
      <router-view></router-view>
    </div>
  </div>
</template>

<script>
export default {
  methods: {
    gourl(path) {
      this.$router.push({ path })
    }
  }
}
</script>

<style></style>
