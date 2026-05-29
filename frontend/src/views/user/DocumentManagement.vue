<template>
  <div class="document-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文档</span>
          <el-button type="primary" @click="goUpload">
            <el-icon><Upload /></el-icon>
            上传文档
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchKeyword" placeholder="搜索文档标题" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterCategory" placeholder="全部分类" clearable>
            <el-option label="技术文档" value="技术文档" />
            <el-option label="产品文档" value="产品文档" />
            <el-option label="会议记录" value="会议记录" />
            <el-option label="社交媒体" value="社交媒体" />
            <el-option label="新闻资讯" value="新闻资讯" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadDocuments">搜索</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 文档列表 -->
      <el-table :data="documentList" border stripe v-loading="loading">
        <el-table-column prop="title" label="文档标题" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="doc-title-link" @click="handleView(row)">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getCategoryTag(row.category)">{{ row.category || '其他' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="作者" width="100" />
        <el-table-column prop="viewCount" label="浏览" width="80" align="right" />
        <el-table-column prop="createTime" label="发布时间" width="110">
          <template #default="{ row }">
            {{ fmtDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
            <el-button size="small" type="success" link @click="handleDownload(row)">下载</el-button>
            <el-button
              v-if="canDelete(row)"
              size="small"
              type="danger"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div style="display: flex; justify-content: flex-end; margin-top: 20px;">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="loadDocuments"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import {
  getDocumentPage,
  deleteDocument,
  downloadDocument
} from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'
import { canDeleteDocument } from '@/utils/documentPermissions'

const router = useRouter()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const canDelete = (row) => canDeleteDocument(row, userInfo)

const searchKeyword = ref('')
const filterCategory = ref('')
const documentList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

let searchTimer = null

const getCategoryTag = (cat) => {
  const map = { '技术文档': '', '产品文档': 'success', '会议记录': 'warning', '社交媒体': 'danger', '新闻资讯': 'info' }
  return map[cat] || ''
}

const fmtDate = (d) => {
  if (!d) return '-'
  const t = new Date(d)
  return `${t.getMonth()+1}-${String(t.getDate()).padStart(2,'0')} ${String(t.getHours()).padStart(2,'0')}:${String(t.getMinutes()).padStart(2,'0')}`
}

const loadDocuments = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      status: 'approved'   // 只展示已通过的文档
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (filterCategory.value) params.category = filterCategory.value

    const res = await getDocumentPage(params)
    documentList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载文档失败:', error)
    ElMessage.error('加载文档失败')
  } finally {
    loading.value = false
  }
}

watch([searchKeyword, filterCategory], () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadDocuments()
  }, 400)
})

const resetFilter = () => {
  searchKeyword.value = ''
  filterCategory.value = ''
  currentPage.value = 1
}

const goUpload = () => router.push('/user/upload')

const handleView = (row) => router.push(`/user/document/${row.id}/read`)

const handleDownload = async (row) => {
  try {
    const response = await downloadDocument(row.id)
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url; link.setAttribute('download', row.fileName)
    document.body.appendChild(link); link.click()
    document.body.removeChild(link); window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
    loadDocuments()
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

const handleDelete = async (row) => {
  if (!canDelete(row)) { ElMessage.warning('仅作者或管理员可删除'); return }
  try {
    await ElMessageBox.confirm('删除后不可恢复。确定删除？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await deleteDocument(row.id)
    ElMessage.success('已删除')
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error?.message || '删除失败')
  }
}

usePageRefresh(loadDocuments)
</script>

<style scoped>
.document-management { padding: 0; max-width: 1280px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.doc-title-link { color: #303133; cursor: pointer; }
.doc-title-link:hover { color: #2BB673; }
</style>
