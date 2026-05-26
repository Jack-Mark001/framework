<template>
  <div class="document-audit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文档审核</span>
          <el-badge :value="pendingCount" class="badge">
            <el-button type="primary" @click="loadPendingDocuments">
              <el-icon><Refresh /></el-icon>
              刷新待审核
            </el-button>
          </el-badge>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="审核状态">
          <el-select v-model="filterStatus" placeholder="请选择状态" @change="handleFilterChange">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item label="文档类型">
          <el-select v-model="filterType" placeholder="请选择类型" clearable @change="handleFilterChange">
            <el-option label="技术文档" value="tech" />
            <el-option label="产品文档" value="product" />
            <el-option label="会议记录" value="meeting" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearchAudit">搜索</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 审核列表 -->
      <el-table :data="auditList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="文档标题" min-width="200" />
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag>{{ getCategoryName(row.category) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
            <el-button 
              v-if="row.status === 'pending'"
              size="small" 
              type="success" 
              link 
              @click="handleApprove(row)"
            >
              通过
            </el-button>
            <el-button 
              v-if="row.status === 'pending'"
              size="small" 
              type="danger" 
              link 
              @click="handleReject(row)"
            >
              拒绝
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
          @size-change="handlePageSizeChange"
        />
      </div>
    </el-card>

    <!-- 拒绝原因对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝原因"
      width="500px"
    >
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        placeholder="请输入拒绝原因"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { 
  getDocumentPage,
  approveDocument,
  rejectDocument
} from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'

const router = useRouter()

const filterStatus = ref('pending')
const filterType = ref('')
const auditList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const pendingCount = ref(0)
const loading = ref(false)

const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentDocument = ref(null)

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

const refreshPendingBadge = async () => {
  try {
    const res = await getDocumentPage({
      current: 1,
      size: 1,
      status: 'pending'
    })
    pendingCount.value = res.data?.total ?? 0
  } catch {
    pendingCount.value = 0
  }
}

const loadDocuments = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      status: filterStatus.value
    }
    
    if (filterType.value) {
      params.category = filterType.value
    }
    
    const res = await getDocumentPage(params)
    auditList.value = res.data?.records || []
    total.value = res.data?.total || 0

    await refreshPendingBadge()
  } catch (error) {
    console.error('加载审核列表失败:', error)
    ElMessage.error('加载审核列表失败')
  } finally {
    loading.value = false
  }
}

const handlePageSizeChange = () => {
  currentPage.value = 1
  loadDocuments()
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadDocuments()
}

const handleSearchAudit = () => {
  currentPage.value = 1
  loadDocuments()
}

const loadPendingDocuments = () => {
  filterStatus.value = 'pending'
  currentPage.value = 1
  loadDocuments()
  ElMessage.success('刷新成功')
}

const resetFilter = () => {
  filterStatus.value = 'pending'
  filterType.value = ''
  currentPage.value = 1
  loadDocuments()
}

const handleView = (row) => {
  router.push(`/user/document/${row.id}/read`)
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要通过该文档吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await approveDocument(row.id)
    
    ElMessage.success('审核通过')
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const handleReject = (row) => {
  currentDocument.value = row
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }

  try {
    await rejectDocument(currentDocument.value.id, rejectReason.value)
    
    rejectDialogVisible.value = false
    ElMessage.success('已拒绝')
    loadDocuments()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 使用页面刷新Hook
usePageRefresh(loadDocuments)
</script>

<style scoped>
.document-audit {
  padding: 0;
  max-width: 1280px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.badge {
  margin-left: 10px;
}

.search-form {
  margin-bottom: 20px;
}
</style>
