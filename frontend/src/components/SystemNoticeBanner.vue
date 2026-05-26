<template>
  <transition name="notice-fade">
    <div v-if="visible" class="system-notice-banner">
      <el-alert type="info" :closable="true" show-icon title="系统公告" @close="onClose">
        <div class="notice-body">{{ noticeText }}</div>
      </el-alert>
    </div>
  </transition>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import { getSystemBasic } from '@/api/system'

const noticeText = ref('')
/** 同一会话内关闭顶栏后隐藏（sessionStorage 不参与响应式，需配合此状态） */
const dismissOverride = ref(false)

function sigFor(text) {
  const s = (text || '').trim()
  if (!s) return ''
  let h = 0
  for (let i = 0; i < s.length; i++) {
    h = (Math.imul(31, h) + s.charCodeAt(i)) | 0
  }
  return `${s.length}_${h}`
}

const currentSig = computed(() => sigFor(noticeText.value))

const visible = computed(() => {
  if (dismissOverride.value) return false
  const s = (noticeText.value || '').trim()
  if (!s) return false
  return sessionStorage.getItem('sys_notice_banner_sig') !== currentSig.value
})

async function load() {
  try {
    const res = await getSystemBasic()
    const d = res.data || {}
    noticeText.value = typeof d.notice === 'string' ? d.notice : ''
    maybeToast()
  } catch {
    noticeText.value = ''
  }
}

function maybeToast() {
  const s = (noticeText.value || '').trim()
  if (!s) return
  const sig = currentSig.value
  if (!sig) return
  const key = 'sys_notice_toast_sig'
  if (sessionStorage.getItem(key) === sig) return
  sessionStorage.setItem(key, sig)
  ElNotification({
    title: '系统公告',
    message: s.length > 200 ? `${s.slice(0, 200)}…` : s,
    type: 'info',
    duration: 6500,
    position: 'top-right'
  })
}

function onClose() {
  const sig = currentSig.value
  if (sig) {
    sessionStorage.setItem('sys_notice_banner_sig', sig)
  }
  dismissOverride.value = true
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.system-notice-banner {
  margin-bottom: 16px;
}

.notice-body {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.55;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.system-notice-banner :deep(.el-alert__title) {
  font-weight: 700;
}

.notice-fade-enter-active,
.notice-fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.notice-fade-enter-from,
.notice-fade-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>
