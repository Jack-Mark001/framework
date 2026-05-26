<template>
  <div v-loading="loading" :element-loading-text="loadingText">
    <slot></slot>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  loading: {
    type: Boolean,
    default: false
  },
  loadingText: {
    type: String,
    default: '加载中...'
  }
})
</script>
