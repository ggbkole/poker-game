<template>
  <div class="swiper-wrapper">
    <div class="swiper-container" ref="swiperContainer" :style="swiperStyle">
      <div class="swiper-slide" v-for="(item, index) in items" :key="index">
        {{ item }}
      </div>
    </div>
  </div>
</template>

<script>
import { nextTick } from 'vuedraggable'

export default {
  data() {
    return {
      // items: ['Item 1', 'Item 2', 'Item 3', 'Item 4', 'Item 5'],
      items: ['Item 1', 'Item 2'],
      currentIndex: 0,
      swiperWidth: 0,
      translateX: 0
    }
  },
  computed: {
    swiperStyle() {
      this.translateX = -(this.currentIndex * this.swiperWidth)
      if (this.translateX === 0) {
        return {
          transform: `translateX(${this.translateX}px)`
        }
      }
      return {
        transform: `translateX(${this.translateX}px)`,
        transition: 'transform 15s ease-in-out'
      }
    }
  },
  watch: {
    translateX(newVal, oldVal) {
      console.log(`translateX changed from ${oldVal} to ${newVal}`)
      if (newVal === 0) {
        this.$nextTick(() => {
          this.currentIndex = (this.currentIndex + 1) % this.items.length
        })
      }

      // You can add more logic to react to the change
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.swiperWidth = this.$refs.swiperContainer.offsetWidth
      this.currentIndex = (this.currentIndex + 1) % this.items.length
      console.log('mounted-scurrentIndex', this.currentIndex)
      this.startAutoScroll()
    })
  },
  methods: {
    startAutoScroll() {
      setInterval(() => {
        console.log('1111')
        this.currentIndex = (this.currentIndex + 1) % this.items.length
      }, 15000)
    }
  }
}
</script>

<style scoped>
.swiper-wrapper {
  width: 100%;
  overflow: hidden;
}

.swiper-container {
  display: flex;
}

.swiper-slide {
  min-width: 100%;
  text-align: center;
  padding: 20px;
  background-color: #f1f1f1;
  border: 1px solid #ccc;
}
</style>
