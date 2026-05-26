<template>
  <div class="document-comment">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-page-header @back="goBack" :title="'返回'">
            <template #content>
              <span class="page-title">{{ document.title }} - 评论区</span>
            </template>
          </el-page-header>
        </div>
      </template>

      <!-- 文档基本信息 -->
      <el-alert
        :title="`文档：${document.title}`"
        :description="`作者：${document.authorName} | 分类：${getCategoryName(document.category)}`"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />

      <el-alert
        v-if="!canComment"
        title="当前文档尚未通过审核，暂不可发表评论。"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 16px;"
      />

      <!-- 发表评论区域（仅已通过审核的文档） -->
      <el-card shadow="never" style="margin-bottom: 20px;">
        <template #header>
          <div class="comment-input-header">
            <span><el-icon><ChatDotRound /></el-icon> 发表评论（仅本篇文档）</span>
          </div>
        </template>
        <el-input
          v-model="newComment"
          type="textarea"
          :rows="4"
          placeholder="请输入您的评论..."
          maxlength="500"
          show-word-limit
          :disabled="!canComment"
        />
        <div style="margin-top: 10px; text-align: right;">
          <el-button type="primary" @click="submitComment" :loading="submitting" :disabled="!canComment">
            <el-icon><Promotion /></el-icon>
            发表评论
          </el-button>
        </div>
      </el-card>

      <!-- 评论列表：只包含当前文档 -->
      <el-divider content-position="left">
        本篇评论 ({{ comments.length }})
      </el-divider>

      <div v-if="comments.length === 0" class="empty-comments">
        <el-empty description="暂无评论，快来发表第一条评论吧！" />
      </div>

      <div v-else class="comments-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-avatar">
            <el-avatar :size="40">
              {{ comment.userName?.charAt(0)?.toUpperCase() || 'U' }}
            </el-avatar>
          </div>
          <div class="comment-content">
            <div class="comment-header">
              <span class="comment-user">{{ comment.userName }}</span>
              <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
            </div>
            <div class="comment-text">
              {{ comment.content }}
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { getDocumentById } from '@/api/document'
import { getDocumentComments, addDocumentComment } from '@/api/discussion'
import { usePageRefresh } from '@/composables/usePageRefresh'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const document = ref({})
const comments = ref([])
const newComment = ref('')

// 获取当前用户信息
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const canComment = computed(() => document.value?.status === 'approved')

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

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  // 小于1分钟
  if (diff < 60000) {
    return '刚刚'
  }
  // 小于1小时
  if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  }
  // 小于24小时
  if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  }
  // 其他情况显示完整日期
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 加载文档详情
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
    document.value = res.data
  } catch (error) {
    console.error('加载文档详情失败:', error)
    ElMessage.error('加载文档详情失败')
  } finally {
    loading.value = false
  }
}

// 加载评论列表
const loadComments = async () => {
  const id = route.params.id
  try {
    const res = await getDocumentComments(id)
    comments.value = res.data || []
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

// 提交评论
const submitComment = async () => {
  if (!canComment.value) {
    ElMessage.warning('仅已通过审核的文档可以发表评论')
    return
  }
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  if (!userInfo.id) {
    ElMessage.error('请先登录')
    return
  }

  submitting.value = true
  try {
    await addDocumentComment({
      documentId: route.params.id,
      content: newComment.value,
      userId: userInfo.id,
      userName: userInfo.username
    })
    
    ElMessage.success('评论成功')
    newComment.value = ''
    await loadComments()
  } catch (error) {
    console.error('评论失败:', error)
    ElMessage.error('评论失败')
  } finally {
    submitting.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 统一的页面刷新逻辑
const refreshPage = () => {
  loadDocumentDetail()
  loadComments()
}

// 使用页面刷新Hook
usePageRefresh(refreshPage)
</script>

<style scoped>
.document-comment {
  padding: 0;
  max-width: 960px;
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

.comment-input-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.empty-comments {
  padding: 40px 0;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  background-color: #f8fafc;
  border-radius: 12px;
  border: 1px solid var(--app-border-subtle);
  transition: background-color 0.3s;
}

.comment-item:hover {
  background-color: #f1f5f9;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.comment-user {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.comment-time {
  color: #909399;
  font-size: 12px;
}

.comment-text {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  word-wrap: break-word;
}
</style>
