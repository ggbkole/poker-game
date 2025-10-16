<template>
  <div class="newHome">
    <NavTitle></NavTitle>
    <navBar></navBar>
    <div>
      <router-view></router-view>
    </div>
    <Footer></Footer>
  </div>
</template>

<script>
// import { navBar, NavTitle, Footer } from '@/components/newHome'
import NavTitle from '../../components/newHome/NavTitle.vue'
import navBar from '../../components/newHome/navBar.vue'
import Footer from '../../components/newHome/Footer.vue'
export default {
  components: {
    navBar,
    NavTitle,
    Footer
  }
}
</script>

<style scoped></style>
