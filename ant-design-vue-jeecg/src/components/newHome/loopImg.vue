<template>
  <div>
    <VueSlickCarousel v-bind="settings">
      <div>1</div>
      <div>2</div>
      <div>3</div>
      <div>4</div>
    </VueSlickCarousel>
  </div>
</template>

<script>
// import VueSlickCarousel from 'vue-slick-carousel'
// optional style for arrows & dots
// import 'vue-slick-carousel/dist/vue-slick-carousel-theme.css'

export default {
  //   components: { VueSlickCarousel },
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
        cssEase: 'linear'
      },
      logos: ['BRAND LOGO', 'BRAND LOGO', 'BRAND LOGO', 'BRAND LOGO', 'BRAND LOGO', 'BRAND LOGO'],
      speed: 2 // Controls scrolling speed
    }
  },
  mounted() {
    this.startScrolling()
  },
  methods: {
    startScrolling() {
      const logosContainer = this.$refs.logos
      let scrollDistance = 0

      const scrollLogos = () => {
        scrollDistance += this.speed
        if (scrollDistance >= logosContainer.scrollWidth / 2) {
          scrollDistance = 0
        }
        logosContainer.style.transform = `translateX(-${scrollDistance}px)`
      }

      setInterval(scrollLogos, 20)
    }
  }
}
</script>

<style scoped>
.slick-slider div {
  /* line-height: 296px; */
  margin: 10px;
  /* font-size: 2em; */
  height: 100;
  background: #000;
}
.brand-logos {
  width: 100%;
  overflow: hidden;
}

.logos {
  display: flex;
  width: max-content; /* Ensure container width is dynamic based on content */
  transition: transform 0.2s ease;
}

.logo {
  background-color: #f3f6ff;
  height: 80px;
  width: 150px;
  margin: 0 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #aaa;
  border-radius: 6px;
}
</style>
