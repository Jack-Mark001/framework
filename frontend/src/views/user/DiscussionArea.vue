<template>
  <div class="discussion-area">
    <!-- 顶部操作栏 -->
    <div class="top-bar">
      <div class="top-bar-left">
        <h2>讨论区</h2>
        <span class="subtitle">自由讨论 · 文档评论动态</span>
      </div>
      <div class="top-bar-right">
        <el-input v-model="searchKeyword" placeholder="搜索讨论..." clearable class="search-input" />
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Edit /></el-icon> 发起讨论
        </el-button>
      </div>
    </div>

    <!-- 最新文档评论动态（横向滚动卡片） -->
    <div class="feed-strip" v-if="documentCommentFeed.length > 0">
      <div class="feed-strip-header">
        <span class="feed-label">最新文档评论</span>
        <span class="feed-count">{{ documentCommentFeed.length }} 条动态</span>
      </div>
      <div class="feed-cards">
        <div
          v-for="item in documentCommentFeed"
          :key="'feed-' + item.commentId"
          class="feed-card"
          @click="goDocumentComment(item.documentId)"
        >
          <div class="feed-card-icon">
            <el-icon :size="20"><ChatDotRound /></el-icon>
          </div>
          <div class="feed-card-body">
            <div class="feed-card-user">{{ item.userName }} 评论了</div>
            <div class="feed-card-doc">{{ item.documentTitle || '文档' }}</div>
            <div class="feed-card-content">{{ item.content }}</div>
            <div class="feed-card-time">{{ formatTime(item.createTime) }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 讨论列表（资讯风格卡片） -->
    <div class="topic-feed">
      <div v-if="topics.length === 0 && !searchKeyword" class="empty-state">
        <el-empty description="还没有讨论，点击上方「发起讨论」开始吧" />
      </div>

      <div
        v-for="topic in topics"
        :key="topic.id"
        class="topic-card"
        @click="openTopic(topic)"
      >
        <div class="topic-card-left">
          <div class="topic-avatar">
            {{ (topic.creatorName || '?')[0] }}
          </div>
        </div>
        <div class="topic-card-body">
          <div class="topic-card-linked-doc" v-if="topic.documentName" @click.stop="goDocumentDetail(topic.documentId)">
            <el-icon :size="14"><Document /></el-icon>
            <span>{{ topic.documentName }}</span>
            <el-icon :size="12"><ArrowRight /></el-icon>
          </div>
          <div class="topic-card-header">
            <span class="topic-card-title">{{ topic.title }}</span>
          </div>
          <div class="topic-card-content" v-if="topic.content">
            {{ topic.content }}
          </div>
          <div class="topic-card-footer">
            <span class="footer-item">
              <el-icon :size="14"><User /></el-icon>
              {{ topic.creatorName }}
            </span>
            <span class="footer-item">
              <el-icon :size="14"><Clock /></el-icon>
              {{ formatTime(topic.createTime) }}
            </span>
            <span class="footer-item">
              <el-icon :size="14"><ChatDotRound /></el-icon>
              {{ topic.replyCount || 0 }} 回复
            </span>
            <span class="footer-item">
              <el-icon :size="14"><View /></el-icon>
              {{ topic.viewCount || 0 }} 浏览
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pager-wrap" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 讨论详情弹窗 -->
    <el-dialog
      v-model="showDetail"
      :title="detailTopic?.title || '讨论详情'"
      width="700px"
      top="5vh"
      destroy-on-close
    >
      <template v-if="detailTopic">
        <div class="detail-meta">
          <span class="detail-author">
            <el-icon><User /></el-icon> {{ detailTopic.creatorName }}
          </span>
          <span>{{ formatTime(detailTopic.createTime) }}</span>
          <span>{{ detailTopic.viewCount || 0 }} 浏览</span>
          <span>{{ detailTopic.replyCount || 0 }} 回复</span>
          <el-tag v-if="detailTopic.documentId" size="small" type="info" class="detail-tag" @click="goDocumentComment(detailTopic.documentId)">
            查看关联文档
          </el-tag>
        </div>
        <div class="detail-content" v-if="detailTopic.content">{{ detailTopic.content }}</div>

        <el-divider />

        <div class="detail-comments">
          <div v-for="c in comments" :key="c.id" class="detail-comment-item">
            <div class="comment-head">
              <strong>{{ c.userName }}</strong>
              <span class="comment-time">{{ formatTime(c.createTime) }}</span>
            </div>
            <div class="comment-text">{{ c.content }}</div>
          </div>
          <el-empty v-if="comments.length === 0" description="暂无回复，来说点什么吧" :image-size="80" />
        </div>

        <div class="reply-box">
          <el-input
            v-model="replyText"
            type="textarea"
            :rows="3"
            placeholder="写下你的回复..."
            maxlength="1000"
            show-word-limit
          />
          <el-button type="primary" @click="submitReply" :loading="replying" style="margin-top:10px">
            发表回复
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 发起讨论弹窗 -->
    <el-dialog v-model="showCreateDialog" title="发起讨论" width="520px" destroy-on-close @closed="resetCreateForm">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="createForm.title" placeholder="讨论主题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="关联文档">
          <el-select
            v-model="createForm.documentId"
            placeholder="选择文档（可选）"
            clearable
            filterable
            style="width:100%"
          >
            <el-option
              v-for="doc in approvedDocuments"
              :key="doc.id"
              :label="doc.title"
              :value="doc.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="createForm.content" type="textarea" :rows="6" placeholder="补充说明（可选）" maxlength="5000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreateTopic" :loading="creating">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, ChatDotRound, User, Clock, View, Document, ArrowRight } from '@element-plus/icons-vue'
import {
  pageTopics, createTopic as createTopicApi,
  getTopic, getComments, addComment,
  getRecentDocumentComments, deleteTopic as deleteTopicApi
} from '@/api/discussion'
import { getDocumentList } from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'

const router = useRouter()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

// 讨论列表
const topics = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

// 文档评论动态
const documentCommentFeed = ref([])

// 详情弹窗
const showDetail = ref(false)
const detailTopic = ref(null)
const comments = ref([])
const replyText = ref('')
const replying = ref(false)

// 创建弹窗
const showCreateDialog = ref(false)
const creating = ref(false)
const createForm = ref({ title: '', content: '', documentId: null })
const approvedDocuments = ref([])

let keywordDebounce = null
watch(searchKeyword, () => {
  clearTimeout(keywordDebounce)
  keywordDebounce = setTimeout(() => { currentPage.value = 1; loadTopics() }, 400)
})

const loadFeed = async () => {
  try {
    const res = await getRecentDocumentComments({ limit: 12 })
    documentCommentFeed.value = res.data || []
  } catch (_) {}
}

const loadTopics = async () => {
  try {
    const kw = searchKeyword.value.trim()
    const res = await pageTopics({
      current: currentPage.value,
      size: pageSize.value,
      ...(kw ? { keyword: kw } : {})
    })
    topics.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (_) {}
}

const openTopic = async (topic) => {
  try {
    const res = await getTopic(topic.id)
    detailTopic.value = res.data
    showDetail.value = true
    const cres = await getComments(topic.id)
    comments.value = cres.data || []
    replyText.value = ''
  } catch (e) {
    ElMessage.error(e?.message || '无法打开')
  }
}

const submitReply = async () => {
  if (!replyText.value.trim()) { ElMessage.warning('请输入内容'); return }
  replying.value = true
  try {
    await addComment({ topicId: detailTopic.value.id, content: replyText.value, parentId: 0 })
    ElMessage.success('回复成功')
    replyText.value = ''
    const cres = await getComments(detailTopic.value.id)
    comments.value = cres.data || []
    // refresh topic meta
    const tr = await getTopic(detailTopic.value.id, { recordView: false })
    if (tr?.data) detailTopic.value = tr.data
    loadTopics(); loadFeed()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '回复失败')
  } finally { replying.value = false }
}

const submitCreateTopic = async () => {
  if (!createForm.value.title?.trim()) { ElMessage.warning('请输入标题'); return }
  creating.value = true
  try {
    const docId = createForm.value.documentId || null
    const selectedDoc = docId ? approvedDocuments.value.find(d => d.id === docId) : null
    await createTopicApi({
      title: createForm.value.title.trim(),
      content: createForm.value.content?.trim() || null,
      documentId: docId,
      documentName: selectedDoc?.title || null
    })
    ElMessage.success('发布成功')
    showCreateDialog.value = false
    resetCreateForm()
    loadTopics()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '创建失败')
  } finally { creating.value = false }
}

const openCreateDialog = () => {
  showCreateDialog.value = true
  // 加载可选文档列表
  getDocumentList({ status: 'approved' }).then(res => {
    approvedDocuments.value = res.data || []
  }).catch(() => {})
}
const resetCreateForm = () => { createForm.value = { title: '', content: '', documentId: null } }

const goDocumentComment = (documentId) => {
  if (!documentId) return
  router.push(`/user/document/${documentId}/comment`)
}
const goDocumentDetail = (documentId) => {
  if (!documentId) return
  router.push(`/user/document/${documentId}/read`)
}

const handlePageChange = (page) => { currentPage.value = page; loadTopics() }

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  return date.toLocaleDateString()
}

const refreshPage = () => { loadTopics(); loadFeed() }
usePageRefresh(refreshPage)
loadTopics(); loadFeed()
</script>

<style scoped>
.discussion-area {
  padding: 0;
  max-width: 860px;
  margin: 0 auto;
}

/* ---- Top Bar ---- */
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}
.top-bar-left h2 { margin: 0; font-size: 22px; font-weight: 700; color: #1e293b; }
.subtitle { font-size: 13px; color: #94a3b8; margin-left: 4px; }
.top-bar-right { display: flex; gap: 10px; align-items: center; }
.search-input { width: 200px; }

/* ---- Feed Strip ---- */
.feed-strip { margin-bottom: 28px; }
.feed-strip-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.feed-label { font-size: 15px; font-weight: 600; color: #334155; }
.feed-count { font-size: 12px; color: #94a3b8; }
.feed-cards { display: flex; gap: 12px; overflow-x: auto; padding-bottom: 4px; }
.feed-cards::-webkit-scrollbar { height: 4px; }
.feed-cards::-webkit-scrollbar-thumb { background: #e2e8f0; border-radius: 2px; }
.feed-card {
  flex: 0 0 280px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  gap: 12px;
}
.feed-card:hover { border-color: #2BB673; background: #f0fdf4; transform: translateY(-1px); }
.feed-card-icon { color: #2BB673; flex-shrink: 0; margin-top: 2px; }
.feed-card-body { flex: 1; min-width: 0; }
.feed-card-user { font-size: 12px; color: #64748b; }
.feed-card-doc { font-size: 14px; font-weight: 600; color: #1e293b; margin: 2px 0 4px; }
.feed-card-content {
  font-size: 13px; color: #64748b;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.feed-card-time { font-size: 11px; color: #94a3b8; margin-top: 6px; }

/* ---- Topic Cards ---- */
.topic-feed { display: flex; flex-direction: column; gap: 12px; }
.topic-card {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s;
}
.topic-card:hover {
  border-color: #2BB673;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  transform: translateX(4px);
}
.topic-avatar {
  width: 40px; height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #2BB673, #249c63);
  color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 16px;
  flex-shrink: 0;
}
.topic-card-body { flex: 1; min-width: 0; }
.topic-card-linked-doc {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 12px; color: #0ea5e9;
  background: #f0f9ff; border: 1px solid #bae6fd;
  padding: 3px 10px; border-radius: 6px;
  margin-bottom: 8px; cursor: pointer;
  transition: all 0.2s;
}
.topic-card-linked-doc:hover { background: #e0f2fe; border-color: #7dd3fc; }
.topic-card-linked-doc span {
  max-width: 280px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.topic-card-header { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.topic-card-title { font-size: 16px; font-weight: 600; color: #1e293b; }
.topic-card-content {
  font-size: 14px; color: #64748b; line-height: 1.5;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
  margin-bottom: 10px;
}
.topic-card-footer {
  display: flex; gap: 16px; flex-wrap: wrap;
  font-size: 13px; color: #94a3b8;
}
.footer-item { display: flex; align-items: center; gap: 4px; }

/* ---- Pager ---- */
.pager-wrap { display: flex; justify-content: center; margin-top: 28px; }

/* ---- Detail Dialog ---- */
.detail-meta {
  display: flex; gap: 14px; align-items: center;
  font-size: 13px; color: #64748b; flex-wrap: wrap; margin-bottom: 12px;
}
.detail-author { font-weight: 600; color: #334155; }
.detail-tag { cursor: pointer; }
.detail-content {
  background: #f8fafc; border-radius: 10px; padding: 16px;
  font-size: 14px; line-height: 1.7; color: #334155; white-space: pre-wrap;
}
.detail-comments { max-height: 360px; overflow-y: auto; }
.detail-comment-item {
  padding: 14px 0; border-bottom: 1px solid #f1f5f9;
}
.comment-head { display: flex; justify-content: space-between; margin-bottom: 6px; }
.comment-time { font-size: 12px; color: #94a3b8; }
.comment-text { font-size: 14px; line-height: 1.6; color: #334155; }
.reply-box { margin-top: 16px; padding-top: 16px; border-top: 1px solid #e2e8f0; }

/* ---- Empty ---- */
.empty-state { padding: 60px 0; }

@media (max-width: 768px) {
  .top-bar { flex-direction: column; align-items: flex-start; }
  .top-bar-right { width: 100%; }
  .search-input { flex: 1; }
  .topic-card-footer { gap: 8px; font-size: 12px; }
}
</style>
