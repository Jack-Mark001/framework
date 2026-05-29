<template>
  <div class="upload-document">
    <el-card class="hero-card">
      <template #header>
        <div class="card-head">
          <div>
            <h2 class="title">上传文档</h2>
            <p class="subtitle">手动填写标题、描述与分类，选择文件后提交{{ folderHint }}</p>
            <div class="switch-page">
              <router-link :to="quickUploadLink" class="switch-link">想用 AI 自动生成标题与摘要？前往极速上传</router-link>
            </div>
          </div>
          <el-tag v-if="folderId > 0" type="info">将归档到当前文件夹</el-tag>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="upload-form">
        <el-form-item label="文档标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入文档标题" maxlength="200" show-word-limit clearable />
        </el-form-item>

        <el-form-item label="文档描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="可选：简要说明文档内容"
          />
        </el-form-item>

        <el-form-item label="文档分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 220px">
            <el-option label="技术文档" value="tech" />
            <el-option label="产品文档" value="product" />
            <el-option label="会议记录" value="meeting" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="选择文件" prop="file">
          <el-upload
            ref="uploadRef"
            drag
            :auto-upload="false"
            :limit="1"
            :on-change="onFileChange"
            :on-remove="onFileRemove"
            :show-file-list="true"
            accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.md,.csv,.json,.jpg,.jpeg,.png,.gif,.webp"
          >
            <el-icon class="upload-icon"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处或 <em>点击选择</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 PDF、Word、Excel、PPT、TXT、Markdown、JSON、CSV、图片；单文件不超过 50MB
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="uploadLoading" @click="submitUpload">
            上传文档
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch, onDeactivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { uploadDocument } from '@/api/document'

const route = useRoute()
const router = useRouter()

const formRef = ref(null)
const uploadRef = ref(null)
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

// 离开时清空，避免 keep-alive 缓存旧数据
onDeactivated(() => {
  resetForm()
})

const folderHint = computed(() => (folderId.value > 0 ? '（个人空间指定文件夹）' : ''))

const quickUploadLink = computed(() =>
  folderId.value > 0
    ? { path: '/user/upload/quick', query: { folderId: String(folderId.value) } }
    : '/user/upload/quick'
)

const form = ref({
  title: '',
  description: '',
  category: 'tech',
  file: null
})

const rules = {
  title: [{ required: true, message: '请输入文档标题', trigger: 'blur' }],
  file: [
    {
      required: true,
      validator: (_rule, _val, cb) => {
        if (!form.value.file) cb(new Error('请选择要上传的文件'))
        else cb()
      },
      trigger: 'change'
    }
  ]
}

function validateFileType(file) {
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

function onFileChange(uploadFile) {
  const raw = uploadFile.raw
  if (!raw || !validateFileType(raw)) {
    uploadRef.value?.clearFiles()
    form.value.file = null
    return
  }
  form.value.file = raw
  formRef.value?.validateField('file')
}

function onFileRemove() {
  form.value.file = null
}

function resetForm() {
  form.value = {
    title: '',
    description: '',
    category: 'tech',
    file: null
  }
  uploadRef.value?.clearFiles()
  formRef.value?.clearValidate()
}

async function submitUpload() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      ElMessage.error('请重新登录')
      return
    }
    uploadLoading.value = true
    try {
      await uploadDocument({
        file: form.value.file,
        title: form.value.title.trim(),
        description: form.value.description?.trim() || undefined,
        category: form.value.category,
        folderId: folderId.value > 0 ? folderId.value : undefined,
        authorId: userInfo.id,
        authorName: userInfo.username
      })
      ElMessage.success('上传成功')
      resetForm()
      router.push('/user/space')
    } catch (e) {
      console.error(e)
    } finally {
      uploadLoading.value = false
    }
  })
}
</script>

<style scoped>
.upload-document {
  padding: 0;
  max-width: 720px;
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

.upload-form {
  margin-top: 8px;
}

.upload-icon {
  font-size: 48px;
  color: var(--app-primary);
}
</style>
