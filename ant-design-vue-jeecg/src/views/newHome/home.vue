<template>
  <div class="newHome">
    <!-- gsap版本 -->
    <div class="container_box">
      <div class="ai_box relative">
        <div class="absolute bgindex">
          <img src="../../assets/newHome/img5.png" style="width: 100%; height: 100%" alt="" />
        </div>
        <div>
          <div class="gap-10 flex justify-center con_title">
            <div class="titleAI">AI</div>
            智能报价平台
          </div>
        </div>
        <div class="home-tips">内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字</div>
        <!-- banner -->
        <div class="index_img">
          <div class="relative index_img_icon flex justify-center" style="gap: 44%">
            <img class="framesicon" src="../../assets/newHome/img8.png" width="282" alt="" />
            <img class="framesicon" src="../../assets/newHome/img6.png" width="174" alt="" />
          </div>
          <div class="flex justify-center">
            <img class="framesBanner" src="../../assets/newHome/img7.png" style="" alt="" />
          </div>
        </div>
        <!-- 公司介绍 -->
        <div class="section-titlep">引导标题文字展示</div>
        <h2 class="section-title">公司介绍/平台介绍</h2>
      </div>

      <section class="features">
        <div class="features_bg">
          <div class="cards">
            <div class="card flex flex-col justify-center items-center">
              <div class="icon">
                <img src="../../assets/newHome/img2.png" style="width: 100%; height: 100%" alt="" />
              </div>
              <div class="card_h3">标题标题标题</div>
              <div class="card_content">内容文字内容文字</div>
            </div>
            <div class="card flex flex-col justify-center items-center">
              <div class="icon">
                <img src="../../assets/newHome/img2.png" style="width: 100%; height: 100%" alt="" />
              </div>
              <div class="card_h3">标题标题标题</div>
              <div class="card_content">内容文字内容文字</div>
            </div>
            <div class="card flex flex-col justify-center items-center">
              <div class="icon">
                <img src="../../assets/newHome/img2.png" style="width: 100%; height: 100%" alt="" />
              </div>
              <div class="card_h3">标题标题标题</div>
              <div class="card_content">内容文字内容文字</div>
            </div>
          </div>
        </div>
      </section>
      <!-- 公司介绍2 -->
      <section class="about" style="background: #fff">
        <div class="container about-inner" id="#about-inner1">
          <div ref="test" class="about-text" id="about-text1">
            <div class="section-titlep" style="text-align: left">引导标题文字展示</div>
            <h2 class="about-title">公司介绍/平台介绍</h2>
            <p style="pstyle">
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
            </p>
          </div>
          <div ref="test2" class="about-art flex flex-col" style="justify-content: space-around; height: 400px">
            <div class="flex" v-for="item in 3" :key="item">
              <div class="flex justify-center items-center">
                <div class="about-icon flex justify-center items-center">
                  <img src="../../assets/newHome/img2.png" style="" alt="" />
                </div>
              </div>
              <div class="details_item">
                <div class="details_title">内容标题</div>
                <div class="details_text flex flex-items-end">内容内容内容内容内容内容内容内容内容内容内容</div>
              </div>
            </div>
            <!-- <img src="../../assets/newHome/img1.png" alt="decoration" /> -->
          </div>
        </div>
      </section>
      <!-- 公司介绍3 -->
      <section class="about" style="margin-top: 144px; margin-top: 122px">
        <div class="container about-inner">
          <div class="about-text" ref="aboutLeft">
            <h2 class="about-title">公司介绍/平台介绍</h2>
            <p style="pstyle">
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
              内容文字内容文字内容文字内容文字内容文字。内容文字内容文字内容文字内容文字。
            </p>
            <div class="getInfo cursor" @click="$router.push({ path: '/newHomes/liveQuotation' })">获取实时报价</div>
          </div>
          <div class="about-art" ref="aboutRight">
            <img class="about-art2" src="../../assets/newHome/img1.png" alt="decoration" />
          </div>
        </div>
      </section>
      <!-- 轮播 -->
      <div class="home_loop">
        <section class="brand-logos">
          <div class="logos-not" ref="logosNot" style="gap: 30px">
            <div class="logo">BRAND1</div>
            <div class="logo">BRAND2</div>
            <div class="logo">BRAND3</div>
            <div class="logo">BRAND4</div>
            <div class="logo">BRAND5</div>
            <div class="logo">BRAND6</div>
            <div class="logo">BRAND1</div>
            <div class="logo">BRAND2</div>
          </div>
          <div class="logos-not2" ref="logosNot" style="margin-top: 71px; gap: 30px; display: flex">
            <div class="logo">BRAND1</div>
            <div class="logo">BRAND2</div>
            <div class="logo">BRAND3</div>
            <div class="logo">BRAND4</div>
            <div class="logo">BRAND5</div>
            <div class="logo">BRAND6</div>
            <div class="logo">BRAND1</div>
            <div class="logo">BRAND2</div>
          </div>
        </section>

        <!-- <VueSlickCarousel style="width: 100%;" v-bind="settings">
          <div style="height: 100%; background: #000; display: flex; justify-content: center; align-items: center;">
            <div style="background-color: rgba(224,229,251,1);">
              1
            </div>
          </div>
          <div style="height: 100%; background: #444; display: flex; justify-content: center; align-items: center;">
            2
          </div>
          <div style="height: 100%; background: #888; display: flex; justify-content: center; align-items: center;">
            3
          </div>
          <div style="height: 100%; background: #888; display: flex; justify-content: center; align-items: center;">
            4
          </div>
          <div style="height: 100%; background: #888; display: flex; justify-content: center; align-items: center;">
            5
          </div>
        </VueSlickCarousel> -->
      </div>
      <!-- 公司介绍4 -->
      <div>
        <h2 class="section-title">公司介绍/平台介绍4</h2>
        <div class="flex justify-center about_list">
          <div class="about_item flex flex-col items-center justify-between" v-for="item in 3" :key="item">
            <div class="about_item_content">
              内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字内容文字
            </div>
            <!--  -->
            <div>
              <div class="about_item_icon"></div>
              <div class="about_item_text" style="margin: 9px 0">////////</div>
              <div class="about_item_text">///</div>
            </div>
          </div>
        </div>
      </div>
      <!-- 模块标题文字展示 -->
      <div class="temp_text flex flex-col justify-center items-center">
        <div class="temp_text_title">模块标题文字展示</div>
        <div style="" class="temp_text_content">内容文字描述内容文字描述内容文字描述内容文字描述内容文字</div>
        <div class="getInfo cursor" style="margin: 0" @click="$router.push({ path: '/newHomes/liveQuotation' })">
          获取实时报价
        </div>
      </div>
    </div>
    <!-- <Footer></Footer> -->
  </div>
</template>

<script>
// import { navBar, NavTitle, Footer } from '@/components/newHome'
import loopImg from '../../components/newHome/loopImg.vue'
// import navBar from '../../components/newHome/navBar.vue'
// import Footer from '../../components/newHome/Footer.vue'
// import VueSlickCarousel from 'vue-slick-carousel'
// optional style for arrows & dots
// import 'vue-slick-carousel/dist/vue-slick-carousel.css'
// import 'vue-slick-carousel/dist/vue-slick-carousel-theme.css'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'
gsap.registerPlugin(ScrollTrigger) // 注册插件 ✅
export default {
  components: {
    loopImg,
    // VueSlickCarousel
    // navBar,
    // NavTitle,
    // Footer
  },
  mounted() {
    const totalWidth = document.querySelector('.logos-not').scrollWidth
    console.log('this.$refs.logosNot', this.$refs.logosNot)
    const xn = -(totalWidth / 1.5) - 120 - 90
    console.log('xn', xn)
    gsap.to('.logos-not', {
      x: -2574,
      opacity: 1,
      duration: 40,
      repeat: -1,
      delay: 1,
    })
    gsap.from('.logos-not2', {
      x: -2578,
      opacity: 1,
      duration: 40,
      repeat: -1,
      delay: 1,
      stagger: 1,
    })
    // 首页
    const tl = gsap.timeline()
    gsap.from('.con_title', {
      y: -100,
      opacity: 0,
      scale: 0.9,
      duration: 1,
      ease: 'bounce.out',
      // ease: "bounce.in",
    })
    gsap.from('.home-tips', {
      y: 50,
      opacity: 0,
      duration: 1,
      delay: 0.3,
    })
    // 公司介绍
    gsap.from(this.$refs.test, {
      scrollTrigger: {
        trigger: this.$refs.test,
        start: 'top 90%',
        end: '+=500',
        // markers: true,
        scrub: true, // 滚动控制动画进度
      },
      x: -150,
      scale: 0.9,
      opacity: 0.5,
      ease: 'power2.inOut',
    })
    gsap.from(this.$refs.test2, {
      scrollTrigger: {
        trigger: this.$refs.test2,
        start: 'top 90%',
        end: '+=500',
        // markers: true,
        scrub: true, // 滚动控制动画进度
        // pin: true,               // 固定该区域
      },
      x: 150,
      scale: 0.9,
      opacity: 0.5,
      ease: 'power2.inOut',
    })
    // 公司介绍3
    gsap.from(this.$refs.aboutLeft, {
      scrollTrigger: {
        trigger: this.$refs.aboutLeft,
        start: 'top 90%',
        end: '+=500',
        // markers: true,
        scrub: true, // 滚动控制动画进度
      },
      ease: 'power2.inOut',
      x: -50,
      opacity: 0.5,
    })
    gsap.from(
      this.$refs.aboutRight,
      {
        scrollTrigger: {
          trigger: this.$refs.aboutRight,
          start: 'top 90%',
          end: '+=500',
          // markers: true,
          scrub: true, // 滚动控制动画进度
        },
        x: 50,
        opacity: 0.5,
        rotation: -90,
        ease: 'power2.inOut',
      },
      '<'
    )

    // 卡片进入动画
    gsap.from('.card', {
      scrollTrigger: {
        trigger: '.features',
        start: 'top 80%',
        end: 'top 20%',
        toggleActions: 'play none none reverse',
      },
      y: 100,
      opacity: 0,
      duration: 0.8,
      stagger: 0.2,
    })

    // 底部内容动画
    gsap.from('.about_item', {
      scrollTrigger: {
        trigger: '.about_list',
        start: 'top 80%',
        end: 'top 20%',
        toggleActions: 'play none none reverse',
        markers: false,
      },
      y: 80,
      opacity: 0,
      duration: 0.8,
      stagger: 0.2,
    })

    // 最后部分标题动画
    gsap.from('.temp_text_title', {
      scrollTrigger: {
        trigger: '.temp_text',
        start: 'top 80%',
        end: 'top 80%',
        toggleActions: 'play none none reverse',
        // markers: true,
      },
      y: 50,
      opacity: 0,
      duration: 0.8,
    })

    gsap.from('.temp_text_content', {
      scrollTrigger: {
        trigger: '.temp_text',
        start: 'top 75%',
        end: 'top 75%',
        toggleActions: 'play none none reverse',
        // markers: true,
      },
      y: 50,
      opacity: 0,
      duration: 0.8,
      delay: 0.2,
    })
  },
  beforeDestroy() {
    // 清理当前页面的 ScrollTrigger
    ScrollTrigger.getAll().forEach((trigger) => trigger.kill())
  },
  data() {
    return {
      settings: {
        arrows: false,
        dots: false,
        infinite: true,
        slidesToShow: 3,
        slidesToScroll: 1,
        autoplay: true,
        speed: 2000,
        autoplaySpeed: 2000,
        cssEase: 'linear',
      },
    }
  },
}
</script>

<style scoped>
.slick-slider div {
  /* line-height: 296px; */
  margin: 10px;
  /* font-size: 2em; */
  width: 450px;
  height: 219px;
}

.newHome {
  height: 100%;
  width: 100%;
  position: relative;
  overflow-x: hidden;
}

.container {
  max-width: var(--container);
  margin: 0 auto;
  padding: 0 20px;
}

.con_title {
  margin-top: 65px;
  margin-bottom: 24px;
  height: 66px;
  line-height: 66px;
  color: #1d2130;
  font-size: 56px;
  text-align: center;
  font-family: HarmonyOS_Sans_TC-bold;
}

.ai_box {
  overflow: hidden;
  /* height: 1300px; */
  z-index: 1;
  /* background: radial-gradient(circle at 80% 20%, rgba(120, 160, 255, 0.12), transparent 30%),
      linear-gradient(180deg, #fff, #f3f9ff); */
  background: radial-gradient(circle at 80% 20%, rgba(120, 160, 255, 0.12), transparent 30%),
    linear-gradient(321deg, #fff, #f3f9ff);

  /* height: 1300px; */
  /* background: url(../../assets/newHome/img5.png) center center; */
}

.bgindex {
  top: 0;
  left: 26%;
  width: 100vw;
  height: 1300px;
  z-index: -1;
}

.titleAI {
  color: rgba(108, 126, 246, 1);
}

.home-tips {
  height: 25px;
  line-height: 25px;
  color: rgba(29, 33, 48, 1);
  font-size: 18px;
  text-align: center;
  font-family: HarmonyOS_Sans_TC-medium;
  /* margin-bottom: 191px; */
  margin-bottom: 45px;
}

.framesicon {
  opacity: 0;
  /* 初始透明度为 0 */
  animation: slideUpIcon 2s forwards;
  /* 使用动画 */
}

.framesBanner {
  width: 1024px;
  height: 667px;
  transform: translateY(54vh);
  /* 初始位置偏移 54% 的视窗高度 */
  opacity: 0;
  /* 初始透明度为 0 */
  animation: slideUp 1s forwards;
  /* 使用动画 */
}

/* 动画效果 */
@keyframes slideUpIcon {
  0% {
    opacity: 0;
    /* 透明度为 0 */
  }

  100% {
    opacity: 1;
    /* 最终透明度为 1 */
  }
}

@keyframes slideUp {
  0% {
    transform: translateY(54vh);
    /* 从 54vh 开始 */
    opacity: 0;
    /* 透明度为 0 */
  }

  100% {
    transform: translateY(0);
    /* 最终位置为 0 */
    opacity: 1;
    /* 最终透明度为 1 */
  }
}

/* 公司介绍1 */
/* Features */

.features {
  padding: 0 5%;
}

.features_bg {
  padding-top: 50px;
  background: #f4f5ff;
  border-radius: 10px;
}

.section-titlep {
  margin-top: 100px;
  margin-bottom: 12px;
  color: rgba(35, 46, 209, 1);
  font-size: 18px;
  text-align: center;
}

.section-title {
  height: 68px;
  line-height: 68px;
  color: rgba(29, 33, 48, 1);
  font-size: 48px;
  text-align: center;
}

.cards {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.card {
  /* background: linear-gradient(180deg, #fbfdff, #f5f8ff); */
  padding: 110px 0;
  width: 23%;
  border-radius: 12px;
  /* box-shadow: 0 6px 18px rgba(15, 25, 60, 0.04); */
  text-align: center;
}

.card .icon {
  font-size: 28px;
  margin-bottom: 10px;
  width: 72px;
  height: 72px;
}

.card .card_h3 {
  margin-top: 60px;
  margin-bottom: 17px;
  height: 38px;
  line-height: 38px;
  color: rgba(29, 33, 48, 1);
  font-size: 32px;
}

.card .card_content {
  height: 28px;
  line-height: 28px;
  color: rgba(29, 33, 48, 0.8);
  font-size: 20px;
}

/* About */
.about {
  padding: 48px 0;
  background: linear-gradient(
    90.06deg,
    rgba(230, 248, 241, 1) -0.15%,
    rgba(220, 233, 247, 1) 59.67%,
    rgba(238, 242, 251, 1) 99.55%
  );
  /* background: linear-gradient(90deg, rgba(230, 250, 245, 0.6), rgba(240, 245, 255, 0.6)); */
}

.about-inner {
  display: flex;
  align-items: center;
  gap: 40px;
  padding: 40px 13%;
}

.about-text {
  flex: 1;
}

.about-title {
  height: 68px;
  line-height: 68px;
  color: rgba(29, 33, 48, 1);
  font-size: 48px;
  margin-bottom: 76px;
}

.about-art {
  /* width: 600px; */

}

.about-art img {
  width: 600px;
  border-radius: 12px;
  opacity: 0.95;
}

.about-icon {
  width: 72px;
  height: 72px;
  background: #f0f2fe;
  border-radius: 50%;
  margin-right: 40px;
}

.about-icon > img {
  width: 42px;
  height: 42px;
}

.details_title {
  height: 29px;
  line-height: 29px;
  color: rgba(29, 33, 48, 1);
  font-size: 24px;
}

.details_text {
  /* height: 48px; */
  /* line-height: 25px; */
  color: rgba(29, 33, 48, 0.5);
  font-size: 18px;
}

.getInfo {
  margin-top: 44px;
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

.about_list {
  gap: 24px;
}

.about_item {
  padding: 54px;
  box-sizing: border-box;
  width: 411px;
  height: 451px;
  border-radius: 24px;
  /* background-color: rgba(224, 229, 251, 1); */
  background: #fff;
  box-shadow: 0px 28px 24px 0px rgba(0, 0, 0, 0.07);
}

.about_item_content {
  min-height: 150px;
  line-height: 25px;
  color: rgba(29, 33, 48, 0.5);
  font-size: 18px;
}

.about_item_icon {
  width: 56px;
  height: 56px;
  background-color: rgba(108, 126, 246, 1);
  border-radius: 50%;
}

.about_item_text {
  line-height: 28px;
  color: rgba(29, 33, 48, 1);
  font-size: 20px;
  text-align: center;
}

.temp_text {
  height: 700px;
  background-image: url(../../assets/newHome/img4.png);
  background-position: 100px 50px;
  background-size: 100% 100%;
  /* 强制背景图拉伸到容器大小 */
}

.temp_text_title {
  line-height: 66px;
  color: rgba(29, 33, 48, 1);
  font-size: 56px;
  text-align: center;
}

.temp_text_content {
  width: 560px;
  line-height: 28px;
  color: rgba(29, 33, 48, 0.8);
  font-size: 20px;
  text-align: center;
  margin-top: 35px;
  margin-bottom: 45px;
}

/* 轮播图 */
.home_loop {
  margin: 133px 0;
}

.brand-logos {
  width: 100%;
  overflow: hidden;
}

.logos {
  display: flex;
  animation: scroll 15s linear infinite;
}

.logos-not {
  display: flex;
}

.logos-not2 {
  display: flex;
}

.animation-delay {
  animation-delay: 3.5s;
  /* 延迟 2 秒开始动画 */
}

.logo {
  flex: none;
  background-color: #f3f6ff;
  width: 450px;
  height: 219px;
  /* height: 80px; */
  /* width: 150px; */
  margin: 0 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #aaa;
  border-radius: 6px;
}
.pstyle {
  width: 80%;
  min-width: 450px;
}
@keyframes scroll {
  0% {
    transform: translateX(0);
  }

  100% {
    transform: translateX(-50%);
  }
}
@media screen and (max-width: 1080px) {
  .con_title{
    font-size: 10vw;
  }
  .home-tips {
    font-size: 3vw;
  }
  .framesBanner {
    width: 80vw;
    height: auto;
  }
  .index_img_icon {
    gap: 5% !important;
  }
  .section-title {
    font-size: 5vw;
  }
  .cards {
    flex-direction: column;
  }
  .card {
    width: 100%;
  }
  .about-title{
    text-align: center;
    font-size: 8vw;

  }
  .about-inner {
    flex-direction: column;
  }
  .about-art > div {
    justify-content: flex-end;
  }
  .about-art{
    display: flex;
    justify-content: center;
    align-items: center;
    width: 100%;
  }
  .about-art2{
    width: 80%!important;
  }
  .pstyle {
    width: 80%;
    min-width: auto;
  }
  .about_list{
    flex-direction: column;
    align-items: center;
  }
  .temp_text_title{
    font-size: 10vw;
  }
  .temp_text_content{
    width: auto;
  }
}
</style>
