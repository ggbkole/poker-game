<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    switchFullscreen
    @ok="handleOk"
    :okButtonProps="{ class: { 'jee-hidden': disableSubmit && !examine } }"
    @cancel="handleCancel"
    :okText="examine ? '审核' : '确认'"
    cancelText="关闭"
  >
    <zttl-ljlb-form
      ref="realForm"
      @ok="submitCallback"
      :disabled="disableSubmit"
      style="height: 60vh;overflow: auto;"
    ></zttl-ljlb-form>
  </j-modal>
</template>

<script>
import ZttlLjlbForm from './ZttlLjlbForm'
export default {
  name: 'ZttlLjlbModal',
  components: {
    ZttlLjlbForm
  },
  data() {
    return {
      title: '',
      width: 1000,
      visible: false,
      disableSubmit: false,
      examine: false
    }
  },
  methods: {
    add() {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.add()
      })
    },
    edit(record) {
      this.visible = true
      this.$nextTick(() => {
        this.$refs.realForm.edit(record)
      })
    },
    close() {
      this.$emit('close')
      this.visible = false
      this.examine = false
    },
    handleOk() {
      if (this.examine) {
        this.$refs.realForm.examine()
        console.log('审核')
      } else {
        this.$refs.realForm.submitForm()
      }
    },
    examineOk() {
      this.$refs.realForm.examine()
    },
    submitCallback() {
      this.$emit('ok')
      this.visible = false
      this.examine = false
    },
    handleCancel() {
      this.close()
    }
  }
}
</script>
