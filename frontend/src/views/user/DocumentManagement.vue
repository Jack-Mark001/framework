<template>
  <div class="document-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文档管理</span>
          <el-button type="primary" @click="goUpload">
            <el-icon><Upload /></el-icon>
            上传文档
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchKeyword" placeholder="请输入文档标题" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterCategory" placeholder="请选择分类" clearable>
            <el-option label="技术文档" value="tech" />
            <el-option label="产品文档" value="product" />
            <el-option label="会议记录" value="meeting" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadDocuments">搜索</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 文档列表 -->
      <el-table :data="documentList" border stripe>
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="文档标题" min-width="200" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag>{{ getCategoryName(row.category) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" width="350" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
            <el-button size="small" type="success" link @click="handleDownload(row)">下载</el-button>
            <el-button 
              v-if="row.status === 'draft' && canActAsAuthor(row)"
              size="small" 
              type="warning" 
              link 
              @click="handleSubmit(row)"
            >
              提交审核
            </el-button>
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
  downloadDocument,
  submitForAudit
} from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'
import { canDeleteDocument, canActAsDocumentAuthor } from '@/utils/documentPermissions'

const router = useRouter()

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const canDelete = (row) => canDeleteDocument(row, userInfo)
const canActAsAuthor = (row) => canActAsDocumentAuthor(row, userInfo)

const searchKeyword = ref('')
const filterCategory = ref('')
const documentList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 防抖定时器
let searchTimer = null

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

const loadDocuments = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
    }
    
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    if (filterCategory.value) {
      params.category = filterCategory.value
    }
    
    const res = await getDocumentPage(params)
    documentList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载文档列表失败:', error)
    ElMessage.error('加载文档列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索防抖
watch([searchKeyword, filterCategory], () => {
  if (searchTimer) {
    clearTimeout(searchTimer)
  }
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadDocuments()
  }, 500)
})

const resetFilter = () => {
  searchKeyword.value = ''
  filterCategory.value = ''
  currentPage.value = 1
  // 不需要手动调用，watch会自动触发
}

const goUpload = () => {
  router.push('/user/upload')
}

const handleView = (row) => {
  router.push(`/user/document/${row.id}`)
}

const handleDownload = async (row) => {
  try {
    // 显示加载状态
    const loadingMessage = ElMessage({
      message: '正在准备下载...',
      type: 'info',
      duration: 0
    })
    
    const response = await downloadDocument(row.id)
    
    // 关闭加载提示
    loadingMessage.close()
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', row.fileName)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('下载成功')
    // 重新加载文档列表以更新下载量
    loadDocuments()
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败，请稍后重试')
  }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交审核吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await submitForAudit(row.id, userInfo.id, userInfo.username)
    
    ElMessage.success('提交审核成功')
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    }
  }
}

const handleDelete = async (row) => {
  if (!canDelete(row)) {
    ElMessage.warning('仅文档作者或管理员可删除')
    return
  }
  try {
    await ElMessageBox.confirm('删除后不可恢复（含文件）。确定删除该文档吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteDocument(row.id)
    ElMessage.success('删除成功')
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      const msg = error?.message || error?.response?.data?.message || '删除失败'
      ElMessage.error(msg)
    }
  }
}

// 使用页面刷新Hook（首次加载和返回时都会执行）
usePageRefresh(loadDocuments)
</script>

<style scoped>
.document-management {
  padding: 0;
  max-width: 1280px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
