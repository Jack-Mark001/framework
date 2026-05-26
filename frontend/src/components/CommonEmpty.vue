<template>
  <el-empty 
    v-if="!data || data.length === 0" 
    :description="emptyText"
    :image-size="imageSize"
  >
    <el-button v-if="showButton" type="primary" @click="handleClick">
      {{ buttonText }}
    </el-button>
  </el-empty>
  <slot v-else></slot>
</template>

<script setup>
const props = defineProps({
  data: {
    type: [Array, Object],
    default: null
  },
  emptyText: {
    type: String,
    default: '暂无数据'
  },
  imageSize: {
    type: Number,
    default: 200
  },
  showButton: {
    type: Boolean,
    default: false
  },
  buttonText: {
    type: String,
    default: '操作'
  }
})

const emit = defineEmits(['button-click'])

const handleClick = () => {
  emit('button-click')
}
</script>
