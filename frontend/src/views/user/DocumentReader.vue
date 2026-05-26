<template>
  <div class="document-reader">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button @click="goBack" icon="ArrowLeft">返回</el-button>
            <span class="page-title">{{ doc.title }}</span>
          </div>
          <div class="header-actions">
            <el-tag v-if="canEditBody" type="success" size="small">可编辑在线正文</el-tag>
            <el-tag v-else-if="userStore.isAdmin" type="info" size="small">管理员只读</el-tag>
            <el-button
              v-if="canEditBody"
              type="primary"
              :loading="saving"
              :disabled="!bodyDirty"
              @click="handleSaveBody"
            >
              保存正文
            </el-button>
            <el-button type="primary" @click="handleDownload">
              <el-icon><Download /></el-icon>
              下载文档
            </el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="作者">
          {{ doc.authorName }}
        </el-descriptions-item>
        <el-descriptions-item label="分类">
          <el-tag size="small">{{ getCategoryName(doc.category) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(doc.status)" size="small">
            {{ getStatusName(doc.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="文件大小">
          {{ formatFileSize(doc.fileSize) }}
        </el-descriptions-item>
        <el-descriptions-item label="浏览量">
          <el-icon><View /></el-icon>
          {{ doc.viewCount || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="下载量">
          <el-icon><Download /></el-icon>
          {{ doc.downloadCount || 0 }}
        </el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <div class="document-content-wrapper">
        <!-- 在线正文：作者可编辑 / 其他只读预览 -->
        <template v-if="showBodySection">
          <div class="section-label">在线正文</div>
          <template v-if="canEditBody">
            <el-alert
              class="body-tip"
              type="success"
              :closable="false"
              show-icon
              title="在此编辑正文"
              :description="bodyEditDesc"
            />
            <el-alert
              v-if="isOfficeAttachment"
              class="body-tip"
              type="warning"
              :closable="false"
              show-icon
              title="关于 Word / Office 附件"
              description="浏览器无法用文本框直接修改 .doc/.docx 等二进制文件。下方编辑的是「在线正文」（补充说明）；若要改原 Word，请下载后在本地编辑，再重新上传覆盖。"
            />
            <el-input
              v-model="editableHtml"
              type="textarea"
              :rows="18"
              :placeholder="bodyPlaceholder"
              class="body-textarea body-editor"
              @update:model-value="bodyDirty = true"
            />
            <el-collapse class="preview-collapse">
              <el-collapse-item :title="previewCollapseTitle" name="preview">
                <div v-if="isMarkdownFile" class="text-preview md-as-preview">
                  <pre>{{ editableHtml || '暂无内容' }}</pre>
                </div>
                <div
                  v-else
                  class="content-html preview-pane"
                  v-html="editableHtml || '<p class=&quot;muted&quot;>暂无内容</p>'"
                />
              </el-collapse-item>
            </el-collapse>
          </template>
          <template v-else>
            <div
              ref="readonlyHtmlEl"
              class="content-html readonly-content"
              v-html="displayHtml || '<p class=&quot;muted&quot;>暂无在线正文</p>'"
              contenteditable="false"
            />
          </template>
        </template>

        <template v-if="hasAttachmentFile">
          <el-divider v-if="showBodySection" content-position="left">附件预览</el-divider>
          <div class="file-preview">
            <div v-if="isPDF" class="pdf-preview">
              <iframe :src="getFileUrl" width="100%" height="600px" frameborder="0" />
            </div>
            <div v-else-if="isImage" class="image-preview">
              <img :src="getFileUrl" alt="文档图片" style="max-width: 100%; height: auto" />
            </div>
            <div v-else-if="isTextFile" class="text-preview">
              <p v-if="canEditBody" class="attach-hint">
                与上方「在线正文」同步；保存后即写入附件文件，下载可得最新内容。
              </p>
              <pre>{{ canEditBody ? editableHtml : textContent }}</pre>
            </div>
            <div v-else class="office-preview">
              <el-empty description="该文件类型不支持在线预览">
                <template #image>
                  <el-icon :size="100"><Document /></el-icon>
                </template>
                <p>文档类型：{{ doc.fileType || '未知' }}</p>
                <p>文件名：{{ doc.fileName }}</p>
                <p>文件大小：{{ formatFileSize(doc.fileSize) }}</p>
                <el-button type="primary" @click="handleDownload">下载查看完整文档</el-button>
                <el-alert
                  title="提示"
                  type="info"
                  description="Word、Excel、PPT 等 Office 文档请下载后本地打开。"
                  :closable="false"
                  style="margin-top: 20px"
                />
              </el-empty>
            </div>
          </div>
        </template>
      </div>

      <el-alert
        :title="readonlyAlertTitle"
        :type="readonlyAlertType"
        :description="readonlyAlertDesc"
        show-icon
        :closable="false"
        style="margin-top: 20px"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onActivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Download, View, Document } from '@element-plus/icons-vue'
import { getDocumentById, downloadDocument } from '@/api/document'
import { getDocumentContent, saveDocumentContent } from '@/api/collaboration'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const doc = ref({})
const onlineHtml = ref('')
const editableHtml = ref('')
const bodyDirty = ref(false)
const textContent = ref('')
const readonlyHtmlEl = ref(null)

const sameAuthor = computed(() => {
  const aid = doc.value.authorId
  const uid = userStore.userId
  if (aid == null || uid == null) return false
  return Number(aid) === Number(uid)
})

const canEditBody = computed(() => {
  if (userStore.isAdmin) return false
  if (!sameAuthor.value) return false
  const st = doc.value.status
  return st === 'draft' || st === 'rejected'
})

const hasOnlineBody = computed(() => (onlineHtml.value || '').trim().length > 0)

const showBodySection = computed(() => hasOnlineBody.value || canEditBody.value)

const hasAttachmentFile = computed(() => !!(doc.value.fileName || doc.value.filePath))

const displayHtml = computed(() => (canEditBody.value ? editableHtml.value : onlineHtml.value))

const getCategoryName = (category) => {
  const map = {
    tech: '技术文档',
    product: '产品文档',
    meeting: '会议记录',
    other: '其他'
  }
  return map[category] || category
}

const getStatusName = (status) => {
  const map = {
    draft: '草稿',
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝',
    archived: '已归档'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    archived: ''
  }
  return map[status] || ''
}

const isPDF = computed(() => {
  const fileType = doc.value.fileType || ''
  const fileName = doc.value.fileName || ''
  return fileType.includes('pdf') || fileName.toLowerCase().endsWith('.pdf')
})

const isImage = computed(() => {
  const fileType = doc.value.fileType || ''
  const fileName = doc.value.fileName || ''
  return (
    fileType.includes('image') ||
    fileName.toLowerCase().endsWith('.jpg') ||
    fileName.toLowerCase().endsWith('.jpeg') ||
    fileName.toLowerCase().endsWith('.png') ||
    fileName.toLowerCase().endsWith('.gif') ||
    fileName.toLowerCase().endsWith('.webp')
  )
})

const isTextFile = computed(() => {
  const fileType = doc.value.fileType || ''
  const fileName = doc.value.fileName || ''
  const fn = fileName.toLowerCase()
  return (
    fileType.includes('text/plain') ||
    fileType.toLowerCase().includes('text/markdown') ||
    fn.endsWith('.txt') ||
    fn.endsWith('.md') ||
    fn.endsWith('.markdown') ||
    fn.endsWith('.log')
  )
})

const isMarkdownFile = computed(() => {
  const fn = (doc.value.fileName || '').toLowerCase()
  const ft = (doc.value.fileType || '').toLowerCase()
  return fn.endsWith('.md') || fn.endsWith('.markdown') || ft.includes('markdown')
})

/** Word / Excel / PPT（不含 PDF：PDF 走 iframe 预览） */
const isOfficeAttachment = computed(() => {
  const fn = (doc.value.fileName || '').toLowerCase()
  const ft = (doc.value.fileType || '').toLowerCase()
  if (fn.endsWith('.pdf') || ft.includes('pdf')) return false
  return (
    ft.includes('wordprocessing') ||
    ft.includes('msword') ||
    ft.includes('spreadsheetml') ||
    ft.includes('ms-excel') ||
    ft.includes('presentationml') ||
    ft.includes('ms-powerpoint') ||
    fn.endsWith('.doc') ||
    fn.endsWith('.docx') ||
    fn.endsWith('.xls') ||
    fn.endsWith('.xlsx') ||
    fn.endsWith('.ppt') ||
    fn.endsWith('.pptx')
  )
})

const previewCollapseTitle = computed(() =>
  isMarkdownFile.value ? '预览（Markdown 源码，只读）' : '预览（HTML 渲染，只读）'
)

const bodyPlaceholder = computed(() => {
  if (isMarkdownFile.value) {
    return '支持 Markdown，例如：# 标题、**粗体**、- 列表（保存后会写回 .md 附件）'
  }
  if (isTextFile.value) {
    return '编辑纯文本内容；保存后会写回 .txt 等附件文件'
  }
  return '无纯文本附件时可输入说明文字或 HTML，例如 &lt;p&gt;段落&lt;/p&gt;'
})

const bodyEditDesc = computed(() => {
  if (isTextFile.value && hasAttachmentFile.value) {
    return '检测到 .txt / .md 等纯文本附件：下方内容与磁盘上的附件一致，点「保存正文」会同时更新数据库与附件文件，重新下载即为最新。'
  }
  if (isOfficeAttachment.value) {
    return '可填写在线说明或摘录；该内容与数据库同步，但不会自动改写已上传的 Word 二进制文件。'
  }
  return '下方是多行文本框；展开折叠可预览。若仅有附件无在线正文，可直接在此撰写。离开前请保存。'
})

const getFileUrl = computed(() => {
  if (!doc.value.id) return ''
  const token = encodeURIComponent(localStorage.getItem('token') || '')
  return `/api/document/download/${doc.value.id}?preview=true&token=${token}`
})

const readonlyAlertTitle = computed(() => {
  if (userStore.isAdmin) return '管理员在线审阅'
  if (canEditBody.value) return '在线正文编辑'
  if (sameAuthor.value && doc.value.status === 'pending') return '待审核文档'
  if (sameAuthor.value && (doc.value.status === 'approved' || doc.value.status === 'archived')) {
    return '已发布 / 归档文档'
  }
  return '只读浏览'
})

const readonlyAlertType = computed(() => {
  if (canEditBody.value) return 'success'
  if (userStore.isAdmin) return 'info'
  return 'info'
})

const readonlyAlertDesc = computed(() => {
  if (userStore.isAdmin) {
    return '您以管理员身份查看，正文与附件均为只读，不可保存修改。'
  }
  if (canEditBody.value) {
    if (isTextFile.value && hasAttachmentFile.value) {
      return '纯文本附件：保存后同时更新附件文件。Office 附件请见上方黄色说明。'
    }
    return '您是作者且为草稿/已拒绝：编辑后点「保存正文」。'
  }
  if (sameAuthor.value && doc.value.status === 'pending') {
    return '文档正在审核中，在线正文不可修改。'
  }
  if (sameAuthor.value && (doc.value.status === 'approved' || doc.value.status === 'archived')) {
    return '已通过或已归档的文档不提供在此修改正文；如需修订请使用业务流程（如新草稿）。'
  }
  return '您正在浏览他人文档或当前账号无编辑权限，仅可阅读与下载附件。'
})

const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

const loadDocumentDetail = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('文档ID不存在')
    goBack()
    return
  }

  loading.value = true
  try {
    const res = await getDocumentById(id)
    doc.value = res.data
    bodyDirty.value = false
    await loadDocumentContent(id)
    if (isTextFile.value && !hasOnlineBody.value) {
      await loadTextFileContent(id)
    }
    // 数据库尚无在线正文时，用纯文本附件内容填满编辑框（与磁盘文件一致）
    const dbEmpty = !(onlineHtml.value || '').trim()
    if (canEditBody.value && dbEmpty && (textContent.value || '').trim()) {
      editableHtml.value = textContent.value
    }
  } catch (error) {
    console.error('加载文档详情失败:', error)
    ElMessage.error('加载文档详情失败')
  } finally {
    loading.value = false
  }
}

const loadDocumentContent = async (documentId) => {
  try {
    const res = await getDocumentContent(documentId)
    const raw = res.data?.content != null ? String(res.data.content) : ''
    onlineHtml.value = raw
    editableHtml.value = raw
  } catch (error) {
    console.warn('加载在线正文:', error)
    onlineHtml.value = ''
    editableHtml.value = ''
    if (isTextFile.value) {
      await loadTextFileContent(documentId)
    }
  }
}

const loadTextFileContent = async (documentId) => {
  try {
    const blob = await downloadDocument(documentId, { preview: true })
    textContent.value = await blob.text()
  } catch (error) {
    console.error('加载文本文件失败:', error)
  }
}

const goBack = () => {
  router.back()
}

const handleSaveBody = async () => {
  if (!doc.value.id || !canEditBody.value) return
  const uid = userStore.userId
  const uname = userStore.userInfo?.username || userStore.username
  if (uid == null) {
    ElMessage.error('未登录')
    return
  }
  saving.value = true
  try {
    await saveDocumentContent({
      documentId: doc.value.id,
      content: editableHtml.value,
      editorId: uid,
      editorName: uname
    })
    onlineHtml.value = editableHtml.value
    if (isTextFile.value) {
      textContent.value = editableHtml.value
    }
    bodyDirty.value = false
    ElMessage.success(isTextFile.value ? '已保存（含附件文件）' : '正文已保存')
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

const handleDownload = async () => {
  try {
    const response = await downloadDocument(doc.value.id)
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = window.document.createElement('a')
    link.href = url
    link.setAttribute('download', doc.value.fileName)
    window.document.body.appendChild(link)
    link.click()
    window.document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

const preventEdit = (event) => {
  if (event.key === 'Backspace' || event.key === 'Delete' || event.ctrlKey || event.metaKey) {
    if (
      (event.ctrlKey || event.metaKey) &&
      (event.key === 'c' || event.key === 'C' || event.key === 'a' || event.key === 'A')
    ) {
      return true
    }
    event.preventDefault()
    return false
  }
  return true
}

const bindReadonlyListeners = () => {
  const el = readonlyHtmlEl.value
  if (!el || canEditBody.value) return
  el.addEventListener('keydown', preventEdit)
  el.addEventListener('paste', (e) => e.preventDefault())
  el.addEventListener('cut', (e) => e.preventDefault())
}

const refreshPage = () => {
  loadDocumentDetail().then(() => {
    nextTick(() => {
      bindReadonlyListeners()
    })
  })
}

watch(readonlyHtmlEl, () => {
  nextTick(() => bindReadonlyListeners())
})

watch(canEditBody, () => {
  nextTick(() => bindReadonlyListeners())
})

/* keep-alive 下避免「返回阅读页」时用 onActivated 整页重载覆盖正在编辑的正文 */
onMounted(() => {
  refreshPage()
})

onActivated(() => {
  if (bodyDirty.value) return
  refreshPage()
})
</script>

<style scoped>
.document-reader {
  padding: 0;
  max-width: 1100px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.document-content-wrapper {
  min-height: 400px;
  padding: 20px;
  background-color: #f8fafc;
  border-radius: 12px;
  border: 1px solid var(--app-border-subtle);
}

.section-label {
  font-weight: 600;
  margin-bottom: 12px;
  color: #303133;
}

.body-tip {
  margin-bottom: 12px;
}

.body-editor {
  margin-bottom: 12px;
}

.body-textarea :deep(textarea) {
  font-family: ui-monospace, monospace;
  font-size: 13px;
}

.preview-collapse {
  background: var(--app-card);
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--app-border-subtle);
}

.md-as-preview pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.attach-hint {
  margin: 0 0 8px;
  font-size: 13px;
  color: #606266;
}

.content-html {
  background-color: var(--app-card);
  padding: 30px;
  border-radius: 12px;
  box-shadow: var(--app-shadow-soft);
  line-height: 1.8;
  font-size: 16px;
}

.preview-pane {
  min-height: 280px;
}

.content-html :deep(.muted) {
  color: #909399;
}

.content-html :deep(h1),
.content-html :deep(h2),
.content-html :deep(h3),
.content-html :deep(h4),
.content-html :deep(h5),
.content-html :deep(h6) {
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
}

.content-html :deep(p) {
  margin-bottom: 16px;
}

.content-html :deep(img) {
  max-width: 100%;
  height: auto;
}

.content-html :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 16px;
}

.content-html :deep(th),
.content-html :deep(td) {
  border: 1px solid var(--app-border-subtle);
  padding: 8px;
}

.content-html :deep(th) {
  background-color: #f1f5f9;
}

.readonly-content {
  user-select: text;
  cursor: default;
  -webkit-user-select: text;
  -moz-user-select: text;
  -ms-user-select: text;
}

.file-preview {
  min-height: 200px;
}

.pdf-preview {
  width: 100%;
  height: 600px;
  background-color: var(--app-card);
  border-radius: 12px;
  box-shadow: var(--app-shadow-soft);
}

.pdf-preview iframe {
  width: 100%;
  height: 100%;
  border: none;
}

.image-preview {
  text-align: center;
  background-color: var(--app-card);
  padding: 20px;
  border-radius: 12px;
  box-shadow: var(--app-shadow-soft);
}

.text-preview {
  background-color: var(--app-card);
  padding: 30px;
  border-radius: 12px;
  box-shadow: var(--app-shadow-soft);
  overflow-x: auto;
}

.text-preview pre {
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}

.office-preview {
  min-height: 300px;
}
</style>
