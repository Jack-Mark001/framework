<template>
  <div class="quick-upload">
    <el-card class="hero-card">
      <template #header>
        <div class="card-head">
          <div>
            <h2 class="title">极速上传</h2>
            <p class="subtitle">选择文件 → AI 智能分析 → 确认后一键入库{{ folderHint }}</p>
            <div class="switch-page">
              <router-link :to="manualUploadLink" class="switch-link">手动填写标题与描述？使用普通上传</router-link>
            </div>
          </div>
          <el-tag v-if="folderId > 0" type="info">将归档到当前文件夹</el-tag>
        </div>
      </template>

      <el-steps :active="stepActive" align-center finish-status="success" class="steps">
        <el-step title="选择文件" description="本地文件" />
        <el-step title="AI 分析" description="约 2～15 秒" />
        <el-step title="确认上传" description="可修改后提交" />
      </el-steps>

      <div class="upload-zone">
        <el-upload
          ref="uploadRef"
          drag
          :auto-upload="false"
          :limit="1"
          :on-change="onFileChange"
          :show-file-list="true"
          accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.md,.csv,.json,.jpg,.jpeg,.png,.gif,.webp"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="el-upload__text">
            点击或拖拽文件到此处 — <em>开始极速上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              支持 PDF、Word、Excel、PPT、TXT、Markdown、JSON、CSV、图片；单文件不超过 50MB。
              纯文本类文件 AI 可读正文；其它格式将结合<strong>文件名</strong>智能推断。
            </div>
          </template>
        </el-upload>
      </div>

      <div v-if="analyzeLoading" class="analyze-mask">
        <el-icon class="spin"><Loading /></el-icon>
        <span>AI 正在分析文档，请稍候…</span>
      </div>

      <template v-if="analyzed && !analyzeLoading">
        <el-divider content-position="left">AI 智能分析</el-divider>
        <el-alert type="success" show-icon :closable="false" class="hint-alert">
          已生成标题、分类、标签、摘要、关键词与分析说明，可直接修改后再上传。
        </el-alert>

        <el-form label-width="100px" class="meta-form">
          <el-form-item label="标题" required>
            <el-input v-model="form.title" placeholder="文档标题" maxlength="200" show-word-limit />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.category" placeholder="分类">
              <el-option label="技术文档" value="tech" />
              <el-option label="产品文档" value="product" />
              <el-option label="会议记录" value="meeting" />
              <el-option label="其他" value="other" />
            </el-select>
          </el-form-item>
          <el-form-item label="标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="输入后回车添加标签"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="关键词">
            <el-select
              v-model="form.keywords"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="关键词"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="摘要">
            <el-input v-model="form.summary" type="textarea" :rows="4" placeholder="文档摘要" />
          </el-form-item>
          <el-form-item label="AI 分析">
            <el-input v-model="form.analysis" type="textarea" :rows="5" placeholder="模型对文档用途与要点的说明" />
          </el-form-item>
          <el-form-item label="描述入库">
            <el-input v-model="form.description" type="textarea" :rows="6" readonly />
          </el-form-item>
        </el-form>

        <div class="actions">
          <el-button @click="resetAll">重新选择文件</el-button>
          <el-button type="primary" size="large" :loading="uploadLoading" @click="submitUpload">
            上传文档
          </el-button>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch, onDeactivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled, Loading } from '@element-plus/icons-vue'
import { analyzeDocument, uploadDocument } from '@/api/document'

const route = useRoute()
const router = useRouter()

const uploadRef = ref(null)
const selectedFile = ref(null)
const analyzeLoading = ref(false)
const analyzed = ref(false)
const uploadLoading = ref(false)

const folderId = ref(0)

watch(
  () => route.query.folderId,
  (v) => {
    const n = Number(v)
    folderId.value = Number.isFinite(n) && n > 0 ? n : 0
  },
  { immediate: true }
)

const folderHint = computed(() => (folderId.value > 0 ? '（个人空间指定文件夹）' : ''))

const manualUploadLink = computed(() =>
  folderId.value > 0 ? { path: '/user/upload', query: { folderId: String(folderId.value) } } : '/user/upload'
)

const stepActive = computed(() => {
  if (analyzeLoading.value) return 1
  if (analyzed.value) return 2
  return 0
})

const form = ref({
  title: '',
  category: 'other',
  tags: [],
  keywords: [],
  summary: '',
  analysis: '',
  description: ''
})

function buildDescription() {
  const lines = []
  if (form.value.summary) lines.push(`【摘要】${form.value.summary}`)
  if (form.value.keywords?.length) lines.push(`【关键词】${form.value.keywords.join('、')}`)
  if (form.value.tags?.length) lines.push(`【标签】${form.value.tags.join('、')}`)
  if (form.value.analysis) lines.push(`【AI分析】${form.value.analysis}`)
  form.value.description = lines.join('\n')
}

watch(
  () => [form.value.summary, form.value.keywords, form.value.tags, form.value.analysis],
  () => buildDescription(),
  { deep: true }
)

// 离开页面时清空，避免 keep-alive 缓存旧数据
onDeactivated(() => {
  resetAll()
})

function validateFile(file) {
  const okTypes = [
    'application/pdf',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'application/vnd.ms-excel',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    'application/vnd.ms-powerpoint',
    'application/vnd.openxmlformats-officedocument.presentationml.presentation',
    'text/plain',
    'text/markdown',
    'text/csv',
    'application/json',
    'image/jpeg',
    'image/png',
    'image/gif',
    'image/webp'
  ]
  const ok = okTypes.includes(file.type) || /\.(pdf|doc|docx|xls|xlsx|ppt|pptx|txt|md|csv|json)$/i.test(file.name)
  if (!ok) {
    ElMessage.error('不支持的文件类型')
    return false
  }
  if (file.size / 1024 / 1024 >= 50) {
    ElMessage.error('文件不能超过 50MB')
    return false
  }
  return true
}

async function onFileChange(uploadFile) {
  const raw = uploadFile.raw
  if (!raw || !validateFile(raw)) {
    return
  }
  selectedFile.value = raw
  analyzed.value = false
  analyzeLoading.value = true
  try {
    const res = await analyzeDocument(raw)
    const data = res.data || {}
    form.value.title = data.title || raw.name.replace(/\.[^/.]+$/, '')
    form.value.category = ['tech', 'product', 'meeting', 'other'].includes(data.category)
      ? data.category
      : 'other'
    form.value.tags = Array.isArray(data.tags) ? [...data.tags] : []
    form.value.keywords = Array.isArray(data.keywords) ? [...data.keywords] : []
    form.value.summary = data.summary || ''
    form.value.analysis = data.analysis || ''
    buildDescription()
    analyzed.value = true
    ElMessage.success('AI 分析完成，请确认信息后上传')
  } catch (e) {
    console.error(e)
    ElMessage.error(e.message || 'AI 分析失败')
  } finally {
    analyzeLoading.value = false
  }
}

function resetAll() {
  selectedFile.value = null
  analyzed.value = false
  analyzeLoading.value = false
  uploadRef.value?.clearFiles()
  form.value = {
    title: '',
    category: 'other',
    tags: [],
    keywords: [],
    summary: '',
    analysis: '',
    description: ''
  }
}

async function submitUpload() {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件并完成 AI 分析')
    return
  }
  if (!form.value.title?.trim()) {
    ElMessage.warning('请填写标题')
    return
  }
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (!userInfo.id) {
    ElMessage.error('请重新登录')
    return
  }
  buildDescription()
  uploadLoading.value = true
  try {
    await uploadDocument({
      file: selectedFile.value,
      title: form.value.title.trim(),
      description: form.value.description,
      category: form.value.category,
      folderId: folderId.value > 0 ? folderId.value : undefined,
      authorId: userInfo.id,
      authorName: userInfo.username
    })
    ElMessage.success('上传成功')
    resetAll()
    router.push('/user/space')
  } catch (e) {
    console.error(e)
    const msg =
      e?.response?.data?.message ||
      e?.message ||
      '上传失败，请检查网络或控制台 Network 中接口返回信息'
    ElMessage.error(msg)
  } finally {
    uploadLoading.value = false
  }
}
</script>

<style scoped>
.quick-upload {
  padding: 0;
  max-width: 880px;
  margin: 0 auto;
}

.hero-card {
  position: relative;
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--app-text-strong, #0f172a);
}

.subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  color: var(--app-text-secondary, #64748b);
}

.switch-page {
  margin-top: 10px;
}

.switch-link {
  font-size: 13px;
  color: var(--app-primary);
  text-decoration: none;
}

.switch-link:hover {
  text-decoration: underline;
}

.steps {
  margin: 24px 0;
}

.upload-zone {
  margin-top: 8px;
}

.upload-icon {
  font-size: 48px;
  color: var(--app-primary);
}

.analyze-mask {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
  margin-top: 16px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px dashed var(--app-border-subtle);
  color: #475569;
}

.spin {
  font-size: 22px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.hint-alert {
  margin-bottom: 16px;
}

.meta-form {
  margin-top: 8px;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  flex-wrap: wrap;
}
</style>
