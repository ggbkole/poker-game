<template>
  <div class="file-upload-container">
    <input type="file" @change="handleFileChange" />
    <div class="progress-container">
      <div
        v-for="(segment, index) in progressSegments"
        :key="index"
        class="progress-segment"
        :style="{
          width: `${segment.width}%`,
          backgroundColor: segment.color,
          transition: segment.transition
        }"
      ></div>
    </div>
    <p>Progress: {{ value }}%</p>
  </div>
</template>

<script>
export default {
  props: ['value'],
  watch: {
    value(newValue) {
      this.progress = newValue
      this.updateProgressSegments()
    }
  },
  data() {
    return {
      file: null,
      progress: 0,
      progressSegments: [
        { width: 0, color: '#ff6b6b', transition: 'width 0.5s ease' }, // 0-30%
        { width: 0, color: '#feca57', transition: 'width 0.5s ease' }, // 30-40%
        { width: 0, color: '#1dd1a1', transition: 'width 0.5s ease' }, // 40-99%
        { width: 0, color: '#5f27cd', transition: 'width 0.5s ease' }, // 99-100%
        { width: 0, color: '#ff9ff3', transition: 'width 0.5s ease' } // 100%
      ],
      timer: null
    }
  },
  methods: {
    handleFileChange(event) {
      this.file = event.target.files[0]
      this.startUpload()
    },
    startUpload() {
      this.progress = 0
      this.updateProgressSegments()

      // Simulate upload progress
      this.simulateUpload()
    },
    simulateUpload() {
      // Simulate initial progress up to 30%
      setTimeout(() => {
        this.progress = 30
        this.updateProgressSegments()
      }, 1000)

      // Simulate progress from 30% to 40%
      setTimeout(() => {
        this.progress = 40
        this.updateProgressSegments()
      }, 2000)

      // Start timer to increase progress from 40% to 95%
      this.timer = setInterval(() => {
        if (this.progress < 95) {
          this.progress += 1
          this.updateProgressSegments()
        } else {
          clearInterval(this.timer)
          this.progress = 100
          this.updateProgressSegments()
        }
      }, 1000)
    },
    updateProgressSegments() {
      if (this.progress <= 30) {
        this.progressSegments[0].width = this.progress
      } else if (this.progress <= 40) {
        this.progressSegments.forEach(item => {
          item.width = 0
          item.transition = 'all'
        })
        this.progressSegments[1].width = this.progress
      } else if (this.progress <= 99) {
        this.progressSegments.forEach(item => {
          item.width = 0
          item.transition = 'all'
        })
        this.progressSegments[3].width = this.progress
      } else if (this.progress === 100) {
        this.progressSegments.forEach(item => {
          item.width = 0
          item.transition = 'all'
        })
        this.progressSegments[4].width = this.progress
      }
    }
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  }
}
</script>

<style scoped>
.file-upload-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 50px;
}

input[type='file'] {
  margin-bottom: 20px;
}

.progress-container {
  width: 100%;
  height: 20px;
  border: 1px solid #ccc;
  border-radius: 10px;
  overflow: hidden;
  display: flex;
}

.progress-segment {
  height: 100%;
  transition: width 0.5s ease;
}
</style>
