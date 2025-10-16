<template>
  <div class="newHome">
    <NavTitle></NavTitle>
    <navBar></navBar>
    <div>
      <router-view></router-view>
    </div>
    <ztFooter></ztFooter>
  </div>
</template>

<script>
// import { navBar, NavTitle, Footer } from '@/components/newHome'
import NavTitle from '../../components/newHome/NavTitle.vue'
import navBar from '../../components/newHome/navBar.vue'
import ztFooter from '../../components/newHome/Footer.vue'
export default {
  components: {
    navBar,
    NavTitle,
    ztFooter
  }
}
</script>

<style scoped></style>
