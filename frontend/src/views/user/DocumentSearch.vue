<template>
  <div class="document-search">
    <el-card>
      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入文档标题、内容或标签..."
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>

      <!-- 高级筛选 -->
      <el-collapse v-model="activeCollapse">
        <el-collapse-item title="高级筛选" name="1">
          <el-form :inline="true">
            <el-form-item label="文档类型">
              <el-select v-model="filterType" placeholder="请选择" clearable>
                <el-option label="PDF文档" value="pdf" />
                <el-option label="Word文档" value="doc" />
                <el-option label="图片" value="image" />
                <el-option label="视频" value="video" />
              </el-select>
            </el-form-item>
            <el-form-item label="创建时间">
              <el-date-picker
                v-model="filterDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
              />
            </el-form-item>
            <el-form-item label="排序方式">
              <el-select v-model="sortBy" placeholder="请选择">
                <el-option label="相关度" value="relevance" />
                <el-option label="创建时间" value="createTime" />
                <el-option label="更新时间" value="updateTime" />
                <el-option label="浏览量" value="viewCount" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">应用筛选</el-button>
              <el-button @click="resetFilter">重置</el-button>
            </el-form-item>
          </el-form>
        </el-collapse-item>
      </el-collapse>

      <!-- 搜索结果统计 -->
      <div class="search-stats" v-if="hasSearched">
        找到 <strong>{{ total }}</strong> 个相关文档（耗时 {{ searchTime }}秒）
      </div>

      <!-- 搜索结果列表 -->
      <div class="search-results" v-loading="loading">
        <div v-for="item in resultList" :key="item.id" class="result-item">
          <div class="result-header">
            <el-icon :size="24" color="#2BB673"><getFileIcon(item.type) /></el-icon>
            <h3 class="result-title" @click="handleView(item)">
              {{ highlightText(item.title, searchKeyword) }}
            </h3>
            <el-tag size="small">{{ item.type.toUpperCase() }}</el-tag>
          </div>
          <p class="result-description">
            {{ highlightText(item.description, searchKeyword) }}
          </p>
          <div class="result-meta">
            <span><el-icon><User /></el-icon> {{ item.author }}</span>
            <span><el-icon><Clock /></el-icon> {{ item.createTime }}</span>
            <span><el-icon><View /></el-icon> {{ item.viewCount }} 次浏览</span>
          </div>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="!loading && hasSearched && resultList.length === 0" description="未找到相关文档" />

        <!-- 初始状态 -->
        <el-empty v-if="!hasSearched" description="请输入关键词进行搜索">
          <template #image>
            <el-icon :size="100" color="#cbd5e1"><Search /></el-icon>
          </template>
        </el-empty>
      </div>

      <!-- 分页 -->
      <div v-if="resultList.length > 0" style="display: flex; justify-content: center; margin-top: 20px;">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="handleSearch"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, User, Clock, View, Document, Picture, VideoPlay, Files } from '@element-plus/icons-vue'
import { searchDocuments, getSearchSuggestions } from '@/api/document'

const router = useRouter()
const searchKeyword = ref('')
const activeCollapse = ref([])
const filterType = ref('')
const filterDateRange = ref([])
const sortBy = ref('relevance')
const loading = ref(false)
const hasSearched = ref(false)
const searchTime = ref(0)
const resultList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const suggestions = ref([])

const getFileIcon = (type) => {
  const iconMap = {
    pdf: Document,
    doc: Document,
    image: Picture,
    video: VideoPlay
  }
  return iconMap[type] || Files
}

const highlightText = (text, keyword) => {
  if (!keyword || !text) return text
  // 先对文本进行HTML转义，防止XSS攻击
  const escapedText = text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
  
  // 对关键词也进行转义
  const escapedKeyword = keyword
    .replace(/[.*+?^${}()|[\]\\]/g, '\\$&') // 转义正则表达式特殊字符
  
  const regex = new RegExp(`(${escapedKeyword})`, 'gi')
  return escapedText.replace(regex, '<span style="color: #2BB673; font-weight: bold;">$1</span>')
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  loading.value = true
  hasSearched.value = true
  const startTime = Date.now()

  try {
    const res = await searchDocuments({
      keyword: searchKeyword.value,
      category: filterType.value,
      current: currentPage.value,
      size: pageSize.value
    })
    
    resultList.value = (res.data.records || []).map(doc => ({
      id: doc.id,
      title: doc.title,
      description: doc.description || '暂无描述',
      type: getFileTypeFromExtension(doc.fileName),
      author: doc.authorName,
      createTime: doc.createTime,
      viewCount: doc.viewCount || 0
    }))
    total.value = res.data.total || 0
    searchTime.value = ((Date.now() - startTime) / 1000).toFixed(2)
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 从文件名获取文件类型
const getFileTypeFromExtension = (fileName) => {
  if (!fileName) return 'file'
  const ext = fileName.toLowerCase().split('.').pop()
  const typeMap = {
    pdf: 'pdf',
    doc: 'doc',
    docx: 'doc',
    xls: 'xls',
    xlsx: 'xls',
    ppt: 'ppt',
    pptx: 'ppt',
    jpg: 'image',
    jpeg: 'image',
    png: 'image',
    gif: 'image',
    webp: 'image',
    txt: 'text'
  }
  return typeMap[ext] || 'file'
}

const resetFilter = () => {
  filterType.value = ''
  filterDateRange.value = []
  sortBy.value = 'relevance'
  handleSearch()
}

const handleView = (item) => {
  router.push(`/user/document/${item.id}`)
}
</script>

<style scoped>
.document-search {
  padding: 0;
  max-width: 1100px;
  margin: 0 auto;
}

.search-box {
  max-width: 800px;
  margin: 0 auto 20px;
}

.search-stats {
  margin: 20px 0;
  color: #606266;
  font-size: 14px;
}

.search-results {
  min-height: 400px;
}

.result-item {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  transition: background-color 0.3s;
}

.result-item:hover {
  background-color: #f8fafc;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.result-title {
  flex: 1;
  margin: 0;
  font-size: 16px;
  color: #303133;
  cursor: pointer;
}

.result-title:hover {
  color: var(--app-primary);
}

.result-description {
  margin: 10px 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

.result-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 12px;
}

.result-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
