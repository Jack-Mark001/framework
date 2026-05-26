<template>
  <div class="document-editor">
    <el-card>
      <template #header>
        <div class="editor-header">
          <h3>{{ document.title || '文档编辑' }}</h3>
          <div class="editor-actions">
            <el-tag v-for="editor in activeEditors" :key="editor.sessionId" type="info" size="small">
              {{ editor.userName }} 正在编辑
            </el-tag>
            <el-button type="primary" @click="saveDocument" :loading="saving">保存</el-button>
            <el-button @click="goBack">返回</el-button>
          </div>
        </div>
      </template>

      <div class="editor-content">
        <el-input
          v-model="content"
          type="textarea"
          :rows="25"
          placeholder="请输入文档内容..."
          @input="handleContentChange"
        />
      </div>

      <div class="editor-footer">
        <span class="save-status">{{ saveStatus }}</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDocumentContent, saveDocumentContent, joinSession, leaveSession, getActiveEditors } from '@/api/collaboration'
import { usePageRefresh } from '@/composables/usePageRefresh'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const document = ref({})
const content = ref('')
const saving = ref(false)
const saveStatus = ref('')
const activeEditors = ref([])
let ws = null
let sessionId = null
let heartbeatTimer = null

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 初始化WebSocket连接
const initWebSocket = () => {
  const wsUrl = `ws://localhost:8080/ws/collaboration`
  ws = new WebSocket(wsUrl)

  ws.onopen = () => {
    console.log('WebSocket连接成功')
    // 发送加入消息
    ws.send(JSON.stringify({
      type: 'join',
      documentId: document.value.id,
      userId: userInfo.id,
      userName: userInfo.username
    }))
    
    // 启动心跳
    heartbeatTimer = setInterval(() => {
      if (sessionId) {
        ws.send(JSON.stringify({
          type: 'heartbeat',
          sessionId: sessionId
        }))
      }
    }, 30000)
  }

  ws.onmessage = (event) => {
    const data = JSON.parse(event.data)
    handleWebSocketMessage(data)
  }

  ws.onerror = (error) => {
    console.error('WebSocket错误:', error)
  }

  ws.onclose = () => {
    console.log('WebSocket连接关闭')
    clearInterval(heartbeatTimer)
  }
}

// 处理WebSocket消息
const handleWebSocketMessage = (data) => {
  switch (data.type) {
    case 'edit_update':
      // 接收其他用户的编辑更新
      if (data.userId !== userInfo.id.toString()) {
        // 这里可以实现更复杂的冲突处理逻辑
        console.log('收到其他用户的编辑更新')
      }
      break
    case 'user_joined':
      ElMessage.info(data.content)
      loadActiveEditors()
      break
    case 'user_left':
      ElMessage.info(data.content)
      loadActiveEditors()
      break
  }
}

// 加载活跃编辑者
const loadActiveEditors = async () => {
  try {
    const res = await getActiveEditors(document.value.id)
    activeEditors.value = res.data || []
  } catch (error) {
    console.error('加载活跃编辑者失败:', error)
  }
}

// 内容变化处理
let saveTimer = null
const handleContentChange = () => {
  saveStatus.value = '正在输入...'
  
  // 防抖保存
  clearTimeout(saveTimer)
  saveTimer = setTimeout(() => {
    autoSave()
  }, 2000)
}

// 自动保存
const autoSave = async () => {
  if (!document.value.id) return
  
  try {
    await saveDocumentContent({
      documentId: document.value.id,
      content: content.value,
      editorId: userInfo.id,
      editorName: userInfo.username
    })
    saveStatus.value = '已自动保存 ' + new Date().toLocaleTimeString()
  } catch (error) {
    saveStatus.value = '自动保存失败'
    console.error('自动保存失败:', error)
  }
}

// 手动保存
const saveDocument = async () => {
  saving.value = true
  try {
    await saveDocumentContent({
      documentId: document.value.id,
      content: content.value,
      editorId: userInfo.id,
      editorName: userInfo.username
    })
    ElMessage.success('保存成功')
    saveStatus.value = '已保存 ' + new Date().toLocaleTimeString()
  } catch (error) {
    ElMessage.error('保存失败')
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

// 返回
const goBack = () => {
  router.back()
}

// 加载文档内容
const loadDocumentContent = async () => {
  try {
    const res = await getDocumentContent(route.params.id)
    if (res.data) {
      content.value = res.data.content || ''
    }
  } catch (error) {
    console.error('加载文档内容失败:', error)
  }
}

// 初始化编辑器
const initEditor = async () => {
  if (userStore.isAdmin) {
    ElMessage.warning('管理员请使用「阅读文档」在线审阅（只读），不可在此保存正文')
    router.replace(`/user/document/${route.params.id}/read`)
    return
  }
  // 从路由获取文档信息
  document.value = {
    id: route.params.id,
    title: route.query.title || '未命名文档'
  }
  
  // 加载文档内容
  await loadDocumentContent()
  
  // 加入协同编辑会话
  sessionId = 'session_' + Date.now() + '_' + Math.random()
  try {
    await joinSession({
      documentId: document.value.id,
      userId: userInfo.id,
      userName: userInfo.username,
      sessionId: sessionId
    })
  } catch (error) {
    console.error('加入会话失败:', error)
  }
  
  // 初始化WebSocket
  initWebSocket()
  
  // 加载活跃编辑者
  await loadActiveEditors()
}

// 使用页面刷新Hook
usePageRefresh(initEditor)

onUnmounted(() => {
  // 离开会话
  if (sessionId) {
    leaveSession(sessionId).catch(console.error)
  }
  
  // 关闭WebSocket
  if (ws) {
    ws.close()
  }
  
  // 清除定时器
  clearInterval(heartbeatTimer)
  clearTimeout(saveTimer)
})
</script>

<style scoped>
.document-editor {
  padding: 0;
  max-width: 1100px;
  margin: 0 auto;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.editor-header h3 {
  margin: 0;
}

.editor-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.editor-content {
  margin-top: 20px;
}

.editor-footer {
  margin-top: 20px;
  text-align: right;
}

.save-status {
  color: #909399;
  font-size: 12px;
}
</style>
