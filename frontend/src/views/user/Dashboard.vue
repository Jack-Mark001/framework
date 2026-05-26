<template>
  <div class="dashboard">
    <SystemNoticeBanner />
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToDocuments">
          <div class="stat-content">
            <div class="stat-icon stat-icon--documents">
              <el-icon :size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.documentCount }}</div>
              <div class="stat-label">我的文档</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToFolders">
          <div class="stat-content">
            <div class="stat-icon stat-icon--folders">
              <el-icon :size="30"><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.folderCount }}</div>
              <div class="stat-label">文件夹</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToDocuments">
          <div class="stat-content">
            <div class="stat-icon stat-icon--views">
              <el-icon :size="30"><View /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.viewCount }}</div>
              <div class="stat-label">总浏览量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover" @click="goToFavorites">
          <div class="stat-content">
            <div class="stat-icon stat-icon--favorites">
              <el-icon :size="30"><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.favoriteCount }}</div>
              <div class="stat-label">收藏夹</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近文档 -->
    <el-card class="recent-documents" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>最近文档</span>
          <el-button type="primary" size="small" @click="$router.push('/user/documents')">
            查看全部
          </el-button>
        </div>
      </template>
      <el-table :data="recentDocs" stripe>
        <el-table-column prop="title" label="文档标题" />
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="viewDocument(row.id)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 快捷操作 -->
    <el-card class="quick-actions" style="margin-top: 20px;">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/user/documents?action=create')">
            <el-icon :size="40" color="#2BB673"><Plus /></el-icon>
            <div>新建文档</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/user/upload')">
            <el-icon :size="40" color="#64748b"><Upload /></el-icon>
            <div>上传文档</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="action-item" @click="$router.push('/user/search')">
            <el-icon :size="40" color="#0ea5e9"><Search /></el-icon>
            <div>搜索文档</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="action-item">
            <el-icon :size="40" color="#f59e0b"><Setting /></el-icon>
            <div>个人设置</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import { Document, FolderOpened, View, Star, Plus, Upload, Search, Setting } from '@element-plus/icons-vue'
import { getDocumentPage } from '@/api/document'
import { getFolderList } from '@/api/folder'
import { getUserStats } from '@/api/stats'
import { usePageRefresh } from '@/composables/usePageRefresh'
import { useUserStore } from '@/stores/user'
import SystemNoticeBanner from '@/components/SystemNoticeBanner.vue'

const router = useRouter()
const userStore = useUserStore()
const { userId } = storeToRefs(userStore)

const stats = ref({
  documentCount: 0,
  folderCount: 0,
  viewCount: 0,
  favoriteCount: 0
})

const recentDocs = ref([])

// 跳转到文档管理页
const goToDocuments = () => {
  router.push('/user/documents')
}

// 跳转到文件夹（在文档管理页中展示）
const goToFolders = () => {
  router.push('/user/documents?tab=folders')
}

// 跳转到收藏夹（暂时跳转到文档搜索页）
const goToFavorites = () => {
  router.push('/user/search')
}

// 查看文档
const viewDocument = (id) => {
  router.push(`/user/document/${id}`)
}

// 加载统计数据（优化版：一次请求获取所有统计）
const loadStats = async () => {
  try {
    // 检查用户信息是否存在
    if (!userId.value) {
      console.warn('用户信息不存在，使用备用方案')
      await loadStatsFallback()
      return
    }
    
    // 尝试使用新接口
    const res = await getUserStats(userId.value)
    if (res.data) {
      stats.value = {
        documentCount: res.data.documentCount || 0,
        folderCount: res.data.folderCount || 0,
        viewCount: res.data.viewCount || 0,
        favoriteCount: res.data.favoriteCount || 0
      }
    }
  } catch (error) {
    console.warn('新接口不可用，使用备用方案:', error.message)
    // 备用方案：使用旧的方式加载
    await loadStatsFallback()
  }
}

// 备用加载方案（当新接口不可用时）
const loadStatsFallback = async () => {
  try {
    // 检查用户信息是否存在
    if (!userId.value) {
      console.warn('用户信息不存在')
      return
    }
    
    // 获取用户的文档数量
    const docRes = await getDocumentPage({
      current: 1,
      size: 1,
      authorId: userId.value
    })
    stats.value.documentCount = docRes.data?.total || 0
    
    // 计算总浏览量（限制最多100条，避免性能问题）
    const allDocs = await getDocumentPage({
      current: 1,
      size: 100,
      authorId: userId.value
    })
    stats.value.viewCount = allDocs.data?.records?.reduce((sum, doc) => sum + (doc.viewCount || 0), 0) || 0
    
    // 获取文件夹数量
    const folderRes = await getFolderList(userId.value, null)
    stats.value.folderCount = folderRes.data?.length || 0
    
    // 收藏夹数量（暂时为0）
    stats.value.favoriteCount = 0
  } catch (error) {
    console.error('加载统计数据失败:', error)
    // 不显示错误提示，静默失败
  }
}

// 加载最近文档
const loadRecentDocs = async () => {
  try {
    const res = await getDocumentPage({
      current: 1,
      size: 5
    })
    recentDocs.value = res.data?.records || []
  } catch (error) {
    console.error('加载最近文档失败:', error)
  }
}

// 统一的页面刷新逻辑
const refreshPage = () => {
  loadStats()
  loadRecentDocs()
}

// 使用页面刷新Hook（首次加载和返回时都会执行）
usePageRefresh(refreshPage)
</script>

<style scoped>
.dashboard {
  padding: 0;
  max-width: 1400px;
  margin: 0 auto;
}

.stat-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--app-shadow-card);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.12);
}

.stat-icon--documents {
  background: linear-gradient(145deg, #2bb673, #249c63);
}

.stat-icon--folders {
  background: linear-gradient(145deg, #64748b, #475569);
}

.stat-icon--views {
  background: linear-gradient(145deg, #0ea5e9, #0284c7);
}

.stat-icon--favorites {
  background: linear-gradient(145deg, #f59e0b, #d97706);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-item {
  text-align: center;
  padding: 20px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.action-item:hover {
  background-color: #f8fafc;
  transform: translateY(-2px);
}

.action-item div {
  margin-top: 10px;
  color: #606266;
  font-size: 14px;
}
</style>
