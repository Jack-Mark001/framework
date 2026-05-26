<template>
  <div class="discussion-area">
    <el-row :gutter="20">
      <!-- 左侧：文档评论动态 + 自由讨论列表 -->
      <el-col :span="8">
        <el-card class="left-card">
          <template #header>
            <div class="card-header">
              <span>讨论区</span>
              <el-button type="primary" size="small" @click="openCreateDialog">
                发起讨论
              </el-button>
            </div>
          </template>

          <el-input
            v-model="searchKeyword"
            placeholder="筛选讨论标题..."
            clearable
            style="margin-bottom: 12px"
          />

          <div class="section-label">最新文档评论</div>
          <div class="feed-list">
            <div
              v-for="item in documentCommentFeed"
              :key="'feed-' + item.commentId"
              class="feed-item"
              :class="{ active: selectedFeed?.commentId === item.commentId }"
              @click="selectFeedItem(item)"
            >
              <div class="feed-doc">
                <el-icon><Document /></el-icon>
                <span class="feed-doc-title">{{ item.documentTitle || '文档' }}</span>
              </div>
              <div class="feed-snippet">{{ item.content }}</div>
              <div class="feed-meta">
                <span>{{ item.userName }}</span>
                <span>{{ formatTime(item.createTime) }}</span>
              </div>
            </div>
            <el-empty v-if="documentCommentFeed.length === 0" description="暂无文档评论" />
          </div>

          <el-divider />

          <div class="section-label">自由讨论</div>
          <div class="topic-list">
            <div
              v-for="topic in topics"
              :key="topic.id"
              class="topic-item"
              :class="{ active: currentTopic?.id === topic.id && !selectedFeed }"
              @click="selectTopic(topic)"
            >
              <div class="topic-title-row">
                <span class="topic-title">{{ topic.title }}</span>
                <el-tag v-if="topic.documentId" size="small" type="info">关联文档</el-tag>
                <el-tag v-else size="small" type="success">独立讨论</el-tag>
              </div>
              <div class="topic-meta">
                <span>{{ topic.creatorName }}</span>
                <span>{{ formatTime(topic.createTime) }}</span>
                <span>回复 {{ topic.replyCount }}</span>
              </div>
            </div>
            <el-empty v-if="topics.length === 0" description="暂无讨论主题" />
          </div>

          <el-pagination
            v-if="total > 0"
            small
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            :current-page="currentPage"
            class="topic-pager"
            @current-change="handlePageChange"
          />
        </el-card>
      </el-col>

      <!-- 右侧：详情 -->
      <el-col :span="16">
        <el-card v-if="selectedFeed" class="detail-card">
          <template #header>
            <div class="card-header detail-header">
              <div>
                <h3>文档评论动态</h3>
                <div class="topic-info">
                  <span class="meta-text">来自文档：</span>
                  <el-link type="primary" @click="goDocumentComment(selectedFeed.documentId)">
                    {{ selectedFeed.documentTitle || '查看文档' }}
                  </el-link>
                </div>
              </div>
              <el-button type="primary" @click="goDocumentComment(selectedFeed.documentId)">
                进入该文档评论区
              </el-button>
            </div>
          </template>

          <div class="highlight-comment">
            <div class="comment-header">
              <strong>{{ selectedFeed.userName }}</strong>
              <span class="comment-time">{{ formatTime(selectedFeed.createTime) }}</span>
            </div>
            <div class="comment-body">{{ selectedFeed.content }}</div>
          </div>

          <el-alert
            type="info"
            :closable="false"
            show-icon
            title="此处仅展示单条动态；完整评论区仅显示该文档下的全部评论。"
          />
        </el-card>

        <el-card v-else-if="currentTopic" class="detail-card">
          <template #header>
            <div class="card-header detail-header">
              <div>
                <h3>{{ currentTopic.title }}</h3>
                <div class="topic-info" v-if="currentTopic.content">
                  <p class="topic-body">{{ currentTopic.content }}</p>
                </div>
                <div class="topic-info">
                  <el-tag v-if="currentTopic.documentId" size="small">{{ currentTopic.documentName || '已关联文档' }}</el-tag>
                  <el-tag v-else size="small" type="success">未关联文档</el-tag>
                  <span class="meta-text">发起人：{{ currentTopic.creatorName }}</span>
                  <span class="meta-text">浏览 {{ currentTopic.viewCount }}</span>
                  <span class="meta-text">回复 {{ currentTopic.replyCount }}</span>
                </div>
              </div>
              <el-button
                v-if="currentTopic.documentId"
                type="primary"
                @click="goDocumentComment(currentTopic.documentId)"
              >
                文档评论区
              </el-button>
              <el-button
                v-if="canDeleteCurrentTopic"
                type="danger"
                plain
                @click="handleDeleteTopic"
              >
                删除主题
              </el-button>
            </div>
          </template>

          <div class="comment-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-header">
                <strong>{{ comment.userName }}</strong>
                <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
            </div>
            <el-empty v-if="comments.length === 0" description="暂无回复" />
          </div>

          <div class="comment-input">
            <el-input
              v-model="newComment"
              type="textarea"
              :rows="3"
              placeholder="发表你的看法..."
            />
            <el-button type="primary" @click="submitComment" :loading="submitting" style="margin-top: 10px">
              发表评论
            </el-button>
          </div>
        </el-card>

        <el-empty v-else description="请选择左侧一条动态或讨论主题" />
      </el-col>
    </el-row>

    <el-dialog v-model="showCreateDialog" title="发起讨论" width="520px" @closed="resetCreateForm">
      <el-form :model="createForm" label-width="96px">
        <el-form-item label="标题" required>
          <el-input v-model="createForm.title" placeholder="讨论标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="createForm.content" type="textarea" :rows="4" placeholder="可选：补充背景说明" />
        </el-form-item>
        <el-form-item label="关联文档">
          <el-select
            v-model="createForm.documentId"
            placeholder="不选则表示独立讨论；可选已通过审核的文档"
            clearable
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="doc in approvedDocuments"
              :key="doc.id"
              :label="doc.title"
              :value="doc.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreateTopic" :loading="creating">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import {
  pageTopics,
  createTopic as createTopicApi,
  getTopic,
  getComments,
  addComment,
  getRecentDocumentComments,
  deleteTopic as deleteTopicApi
} from '@/api/discussion'
import { getDocumentList } from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'

const router = useRouter()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const topics = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const currentTopic = ref(null)
const selectedFeed = ref(null)

const documentCommentFeed = ref([])
const comments = ref([])
const newComment = ref('')
const submitting = ref(false)

const showCreateDialog = ref(false)
const creating = ref(false)
const createForm = ref({
  title: '',
  content: '',
  documentId: null
})
const approvedDocuments = ref([])

const canDeleteCurrentTopic = computed(() => {
  const t = currentTopic.value
  if (!t?.id) return false
  if (String(userInfo.role || '').toLowerCase() === 'admin') return true
  const uid = userInfo.id != null ? Number(userInfo.id) : NaN
  const cid = t.creatorId != null ? Number(t.creatorId) : NaN
  return Number.isFinite(uid) && Number.isFinite(cid) && uid === cid
})

let keywordDebounce = null
watch(
  () => searchKeyword.value,
  () => {
    if (keywordDebounce) clearTimeout(keywordDebounce)
    keywordDebounce = setTimeout(() => {
      currentPage.value = 1
      loadTopics()
    }, 400)
  }
)

const loadFeed = async () => {
  try {
    const res = await getRecentDocumentComments({ limit: 30 })
    documentCommentFeed.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadTopics = async () => {
  try {
    const kw = (searchKeyword.value || '').trim()
    const res = await pageTopics({
      current: currentPage.value,
      size: pageSize.value,
      ...(kw ? { keyword: kw } : {})
    })
    topics.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载讨论列表失败:', error)
  }
}

const loadApprovedDocuments = async () => {
  try {
    const res = await getDocumentList({ status: 'approved' })
    approvedDocuments.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const selectFeedItem = (item) => {
  selectedFeed.value = item
  currentTopic.value = null
  comments.value = []
  newComment.value = ''
}

const selectTopic = async (topic) => {
  selectedFeed.value = null
  try {
    const res = await getTopic(topic.id)
    currentTopic.value = res.data
    await loadComments(topic.id)
  } catch (e) {
    console.error(e)
    currentTopic.value = null
    comments.value = []
    ElMessage.error(e?.message || '无法打开该主题')
  }
}

const loadComments = async (topicId) => {
  try {
    const res = await getComments(topicId)
    comments.value = res.data || []
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const submitComment = async () => {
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
    await addComment({
      topicId: currentTopic.value.id,
      content: newComment.value,
      parentId: 0
    })
    ElMessage.success('评论成功')
    newComment.value = ''
    await loadComments(currentTopic.value.id)
    try {
      const tr = await getTopic(currentTopic.value.id, { recordView: false })
      if (tr?.data) currentTopic.value = tr.data
    } catch (_) { /* ignore */ }
    await loadTopics()
    await loadFeed()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '评论失败')
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const submitCreateTopic = async () => {
  if (!createForm.value.title?.trim()) {
    ElMessage.warning('请填写讨论标题')
    return
  }

  creating.value = true
  try {
    const docId = createForm.value.documentId
    const selectedDoc = docId ? approvedDocuments.value.find((d) => d.id === docId) : null
    await createTopicApi({
      title: createForm.value.title.trim(),
      content: createForm.value.content?.trim() || null,
      documentId: docId || null,
      documentName: selectedDoc?.title || null
    })
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    resetCreateForm()
    await loadTopics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '创建失败')
    console.error(error)
  } finally {
    creating.value = false
  }
}

const openCreateDialog = () => {
  showCreateDialog.value = true
  loadApprovedDocuments()
}

const resetCreateForm = () => {
  createForm.value = { title: '', content: '', documentId: null }
}

const goDocumentComment = (documentId) => {
  if (!documentId) return
  router.push(`/user/document/${documentId}/comment`)
}

const handleDeleteTopic = async () => {
  if (!currentTopic.value?.id || !canDeleteCurrentTopic.value) return
  try {
    await ElMessageBox.confirm('删除主题将一并逻辑删除其下评论展示，确定删除？', '提示', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteTopicApi(currentTopic.value.id)
    ElMessage.success('已删除')
    currentTopic.value = null
    comments.value = []
    await loadTopics()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e?.message || '删除失败')
    }
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadTopics()
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return date.toLocaleDateString()
}

const refreshPage = () => {
  loadTopics()
  loadFeed()
}

usePageRefresh(refreshPage)
loadTopics()
loadFeed()
</script>

<style scoped>
.discussion-area {
  padding: 0;
  max-width: 1200px;
  margin: 0 auto;
}

.left-card {
  margin-bottom: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-header {
  align-items: flex-start;
  gap: 12px;
}

.section-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.feed-list,
.topic-list {
  max-height: 280px;
  overflow-y: auto;
}

.feed-item {
  padding: 10px;
  border-radius: 8px;
  border: 1px solid var(--app-border-subtle, #ebeef5);
  margin-bottom: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.feed-item:hover {
  background: #f5f7fa;
}

.feed-item.active {
  border-color: var(--el-color-primary);
  background: #ecf5ff;
}

.feed-doc {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--el-color-primary);
  margin-bottom: 6px;
}

.feed-doc-title {
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.feed-snippet {
  font-size: 13px;
  color: #606266;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.feed-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
}

.topic-item {
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.topic-item:hover {
  background-color: #f5f7fa;
}

.topic-item.active {
  background-color: #ecf5ff;
  border-left: 3px solid var(--el-color-primary);
}

.topic-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.topic-title {
  font-weight: bold;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.topic-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}

.topic-info {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.topic-body {
  width: 100%;
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.meta-text {
  font-size: 12px;
  color: #909399;
}

.comment-list {
  max-height: 400px;
  overflow-y: auto;
  margin-bottom: 20px;
}

.comment-item {
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  line-height: 1.6;
}

.highlight-comment {
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  margin-bottom: 16px;
}

.comment-body {
  line-height: 1.7;
  color: #303133;
}

.comment-input {
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.topic-pager {
  margin-top: 12px;
  justify-content: center;
}

.detail-card h3 {
  margin: 0 0 8px;
}
</style>
