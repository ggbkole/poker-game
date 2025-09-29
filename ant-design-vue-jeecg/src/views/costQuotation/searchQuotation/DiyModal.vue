<template>
  <div class="ant-modal-content diyModal" ref="modalContent" v-if="visible">
    <div
      class="ant-modal-header"
      ref="modalHeader"
      @mousedown="handleMouseDown"
      @dblclick="resetPosition"
      style="display: flex; align-items: center; justify-content: space-between"
    >
      <div id="rcDialogTitle0" class="ant-modal-title">文件识别列表</div>
      <div>
        <!-- <button type="button" aria-label="Close" class="ant-modal-close">
          <span class="ant-modal-close-x" @click="toRight">
            <a-icon style="font-size: 16px" type="minus-square" />
          </span>
        </button> -->
        <button type="button" aria-label="Close" class="ant-modal-close">
          <span class="ant-modal-close-x" @click="close">
            <a-icon style="font-size: 16px" type="close" />
          </span>
        </button>
      </div>
    </div>
    <div class="ant-modal-body">
      <div data-v-2f4de5bd="" class="ant-card ant-card-bordered">
        <!-- <div class="ant-card-body">
          <div
            data-v-2f4de5bd=""
            style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center"
          >
            <div data-v-2f4de5bd="">总数: 0 个</div>
            <div data-v-2f4de5bd="">识别中: 0 个</div>
            <div data-v-2f4de5bd="">等待识别: 0 个</div>
            <div data-v-2f4de5bd="">完成数: 0 个</div>
          </div>
        </div> -->
        <slot></slot>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DiyModal',
  props:{
    visible: {
      type: Boolean,
      default: false,
    },
    title: {
      type: String,
      default: '文件识别列表',
    },
  },
  data() {
    return {
      isDragging: false,
      dragStartX: 0,
      dragStartY: 0,
      initialX: 0,
      initialY: 0,
    }
  },
  mounted() {
    this.initDrag()
  },
  methods: {
    close() {
      this.$emit('cancel')
    },
    toRight() {
      const modalContent = this.$refs.modalContent
      if (modalContent) {
        modalContent.style.left = '120%'
        // modalContent.style.top = '10vh'
        // modalContent.style.transform = 'translateX(-50%)'
      }
    },
    initDrag() {
      // 设置拖拽样式
      if (this.$refs.modalHeader) {
        this.$refs.modalHeader.style.cursor = 'move'
      }
    },
    resetPosition() {
      // 重置模态框到初始位置
      const modalContent = this.$refs.modalContent
      if (modalContent) {
        modalContent.style.left = '50%'
        modalContent.style.top = '10vh'
        modalContent.style.transform = 'translateX(-50%)'
      }
    },
    handleMouseDown(e) {
      // 防止在关闭按钮上触发拖拽
      if (e.target.closest('.ant-modal-close')) {
        return
      }

      this.isDragging = true
      this.dragStartX = e.clientX
      this.dragStartY = e.clientY

      // 获取当前模态框位置
      const modalContent = this.$refs.modalContent
      if (modalContent) {
        const rect = modalContent.getBoundingClientRect()
        this.initialX = rect.left
        this.initialY = rect.top
      }

      // 禁止文字选择
      document.onselectstart = () => false

      // 添加全局事件监听
      document.addEventListener('mousemove', this.handleMouseMove)
      document.addEventListener('mouseup', this.handleMouseUp)

      // 添加拖拽样式
      if (modalContent) {
        modalContent.classList.add('dragging')
      }
    },
    handleMouseMove(e) {
      if (!this.isDragging) return

      e.preventDefault()

      const deltaX = e.clientX - this.dragStartX
      const deltaY = e.clientY - this.dragStartY

      const newX = this.initialX + deltaX
      const newY = this.initialY + deltaY

      // 边界检测
      const modalContent = this.$refs.modalContent
      if (modalContent) {
        const rect = modalContent.getBoundingClientRect()
        const modalWidth = rect.width
        const modalHeight = rect.height
        const screenWidth = window.innerWidth
        const screenHeight = window.innerHeight

        // 限制在屏幕范围内，但允许部分超出边界（更灵活的拖拽）
        const margin = 9999 // 允许模态框超出屏幕边界50px
        const constrainedX = Math.max(-margin, Math.min(newX, screenWidth - modalWidth + margin))
        const constrainedY = Math.max(-margin, Math.min(newY, screenHeight - modalHeight + margin))

        modalContent.style.left = `${constrainedX}px`
        modalContent.style.top = `${constrainedY}px`
        modalContent.style.transform = 'none'
      }
    },
    handleMouseUp() {
      this.isDragging = false

      // 移除事件监听
      document.removeEventListener('mousemove', this.handleMouseMove)
      document.removeEventListener('mouseup', this.handleMouseUp)

      // 恢复文字选择
      document.onselectstart = null

      // 移除拖拽样式
      const modalContent = this.$refs.modalContent
      if (modalContent) {
        modalContent.classList.remove('dragging')
      }
    },
  },
  beforeDestroy() {
    // 清理事件监听
    document.removeEventListener('mousemove', this.handleMouseMove)
    document.removeEventListener('mouseup', this.handleMouseUp)
  },
}
</script>

<style scoped lang="less">
.diyModal {
  position: fixed;
  top: 10vh;
  left: 50%;
  right: 0;
  transform: translate(-50%);
  width: 50vw;
  z-index: 9999;
  transition: box-shadow 0.2s ease;

  // 拖拽状态样式
  &.dragging {
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
    user-select: none;

    .ant-modal-header {
      background-color: #f5f5f5;
    }
  }

  .ant-modal-header {
    transition: background-color 0.2s ease;
    user-select: none;
    position: relative;
    padding: 0 24px;

    &:hover {
      background-color: #fafafa;

      &::after {
        content: '拖拽移动 | 双击重置';
        position: absolute;
        top: 100%;
        left: 50%;
        transform: translateX(-50%);
        background: rgba(0, 0, 0, 0.8);
        color: white;
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 12px;
        white-space: nowrap;
        z-index: 1000;
        pointer-events: none;
        opacity: 0.9;
      }
    }

    &:active {
      background-color: #f0f0f0;
    }
  }

  .ant-modal-close {
    z-index: 10;
    position: relative;

    &:hover {
      background-color: rgba(0, 0, 0, 0.06);
    }
  }
}

// 全局拖拽时禁用文字选择
:global(body.dragging) {
  user-select: none;
  cursor: move !important;

  * {
    cursor: move !important;
  }
}
</style>