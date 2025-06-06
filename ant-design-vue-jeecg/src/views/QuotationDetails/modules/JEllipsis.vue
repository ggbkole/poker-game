<template>
  <a-tooltip placement="topLeft">
    <template slot="title">
      <div class="width" v-for="(item, index) in value" :key="index">{{ item }}</div>
    </template>
    <div class="text-ellipsis">{{ value[0] | ellipsis(length) }}</div>
  </a-tooltip>
</template>

<script>
export default {
  name: 'tooltip-ellipsis',
  props: {
    value: {
      type: Array,
      required: false
    },
    length: {
      type: Number,
      required: false,
      default: 25
    }
  }
}
</script>

<style scoped>
.width {
  width: 200px;
}
.text-ellipsis {
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
  width: 150px;
  display: inline-block;
}
</style>
