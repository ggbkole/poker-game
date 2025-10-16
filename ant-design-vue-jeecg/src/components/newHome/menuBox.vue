<template>
  <div class="menuBox">
    <div>
        
    </div>
    <div>
      <router-view></router-view>
    </div>
  </div>
</template>

<script>
// import { navBar, NavTitle, Footer } from '@/components/newHome'
export default {
  components: {
  },
  data() {
    return {
      list: [
        { title: '订单记录', url: '/newHomes/order/orderRecord' }
      ]
    }
  },
  
  watch: {
    $route: {
      handler: function(to, from) {
        console.log('路由变化了:', to, from);
        // 可以在这里访问路由编号，例如 to.params.id 或 to.query.id
        console.log('路由名称:', to.name);
        console.log('路由路径:', to.path);
        console.log('路由参数:', to.params);
        console.log('查询参数:', to.query);
      },
      immediate: true // 立即执行一次，这样在组件挂载时也能获取当前路由信息
    }
  }
}
</script>

<style scoped></style>
