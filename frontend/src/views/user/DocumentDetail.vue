<template>
  <div class="document-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-page-header @back="goBack" :title="'返回'">
            <template #content>
              <span class="page-title">{{ document.title }}</span>
            </template>
          </el-page-header>
          <div class="header-actions">
            <el-button type="primary" @click="handleDownload">
              <el-icon><Download /></el-icon>
              下载文档
            </el-button>
            <el-button 
              type="success" 
              @click="handleRead"
            >
              <el-icon><View /></el-icon>
              阅读文档
            </el-button>
            <el-button 
              type="warning" 
              @click="handleComment"
            >
              <el-icon><ChatDotRound /></el-icon>
              评论
            </el-button>
          </div>
        </div>
      </template>

      <!-- 文档基本信息 -->
      <el-descriptions :column="2" border>
        <el-descriptions-item label="文档标题">
          {{ document.title }}
        </el-descriptions-item>
        <el-descriptions-item label="文档分类">
          <el-tag>{{ getCategoryName(document.category) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="文档状态">
          <el-tag :type="getStatusType(document.status)">
            {{ getStatusName(document.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="作者">
          {{ document.authorName }}
        </el-descriptions-item>
        <el-descriptions-item label="文件大小">
          {{ formatFileSize(document.fileSize) }}
        </el-descriptions-item>
        <el-descriptions-item label="文件类型">
          {{ document.fileType || '未知' }}
        </el-descriptions-item>
        <el-descriptions-item label="浏览量">
          <el-icon><View /></el-icon>
          {{ document.viewCount || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="下载量">
          <el-icon><Download /></el-icon>
          {{ document.downloadCount || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ document.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">
          {{ document.updateTime }}
        </el-descriptions-item>
        <el-descriptions-item label="文档描述" :span="2">
          {{ document.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 审核信息（如果有） -->
      <el-divider content-position="left">审核信息</el-divider>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getStatusType(document.status)">
            {{ getStatusName(document.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核人">
          {{ document.auditorName || '未审核' }}
        </el-descriptions-item>
        <el-descriptions-item label="审核时间" :span="2">
          {{ document.auditTime || '未审核' }}
        </el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2">
          {{ document.auditComment || '无' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 操作按钮区域 -->
      <div v-if="showSubmitButton" style="margin-top: 20px; text-align: center;">
        <el-button type="warning" size="large" @click="handleSubmitAudit">
          <el-icon><Promotion /></el-icon>
          提交审核
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, View, ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { getDocumentById, downloadDocument, submitForAudit } from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const document = ref({})

// 获取当前用户信息
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 判断是否显示提交审核按钮（草稿状态且是作者）
const showSubmitButton = computed(() => {
  return document.value.status === 'draft' && document.value.authorId === userInfo.id
})

// 阅读文档
const handleRead = () => {
  router.push(`/user/document/${document.value.id}/read`)
}

// 评论文档
const handleComment = () => {
  router.push(`/user/document/${document.value.id}/comment`)
}

// 获取分类名称
const getCategoryName = (category) => {
  const map = {
    tech: '技术文档',
    product: '产品文档',
    meeting: '会议记录',
    other: '其他'
  }
  return map[category] || category
}

// 获取状态名称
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

// 获取状态类型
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

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

// 加载文档详情
const loadDocumentDetail = async () => {
  // 支持从路由参数或query参数获取ID
  const id = route.params.id || route.query.id
  if (!id) {
    ElMessage.error('文档ID不存在')
    goBack()
    return
  }

  loading.value = true
  try {
    const res = await getDocumentById(id)
    document.value = res.data
  } catch (error) {
    console.error('加载文档详情失败:', error)
    ElMessage.error('加载文档详情失败')
  } finally {
    loading.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 下载文档
const handleDownload = async () => {
  try {
    // 显示加载状态
    const loadingMessage = ElMessage({
      message: '正在准备下载...',
      type: 'info',
      duration: 0
    })
    
    const response = await downloadDocument(document.value.id)
    
    // 关闭加载提示
    loadingMessage.close()
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', document.value.fileName)
    window.document.body.appendChild(link)
    link.click()
    window.document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('下载成功')
    // 重新加载以更新下载量
    loadDocumentDetail()
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败，请稍后重试')
  }
}

// 提交审核
const handleSubmitAudit = async () => {
  try {
    await ElMessageBox.confirm('确定要提交审核吗？提交后将无法修改。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await submitForAudit(document.value.id, userInfo.id, userInfo.username)
    
    ElMessage.success('提交审核成功')
    // 重新加载文档信息
    loadDocumentDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    }
  }
}

// 使用页面刷新Hook（首次加载和返回时都会执行）
usePageRefresh(loadDocumentDetail)
</script>

<style scoped>
.document-detail {
  padding: 0;
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
}

.header-actions {
  display: flex;
  gap: 10px;
}
</style>
