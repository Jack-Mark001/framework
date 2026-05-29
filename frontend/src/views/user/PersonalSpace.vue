<template>
  <div class="personal-space">
    <el-row :gutter="20">
      <!-- 左侧：文件夹 + 存储 -->
      <el-col :span="5">
        <el-card class="side-card">
          <template #header>
            <div class="card-header">
              <span>我的文件夹</span>
              <el-button size="small" type="primary" @click="handleCreateFolder">
                <el-icon><Plus /></el-icon>
              </el-button>
            </div>
          </template>
          <el-tree
            :data="folderTree"
            :props="treeProps"
            node-key="id"
            default-expand-all
            @node-click="handleNodeClick"
          >
            <template #default="{ node }">
              <span class="tree-node">
                <el-icon><Folder /></el-icon>
                <span>{{ node.label }}</span>
              </span>
            </template>
          </el-tree>
        </el-card>
        <el-card class="side-card" style="margin-top:16px">
          <template #header><span>快捷入口</span></template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/user/upload')">
              <el-icon><Upload /></el-icon> 上传文档
            </el-button>
            <el-button @click="$router.push('/user/upload/quick')">
              <el-icon><MagicStick /></el-icon> 极速上传
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：我的文档列表 -->
      <el-col :span="19">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ currentFolderName }}</span>
              <el-button size="small" @click="loadDocuments">
                <el-icon><Refresh /></el-icon> 刷新
              </el-button>
            </div>
          </template>

          <!-- 状态筛选 -->
          <el-radio-group v-model="filterStatus" size="small" @change="loadDocuments" style="margin-bottom:16px">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="draft">草稿</el-radio-button>
            <el-radio-button value="pending">待审核</el-radio-button>
            <el-radio-button value="approved">已通过</el-radio-button>
            <el-radio-button value="rejected">已拒绝</el-radio-button>
          </el-radio-group>

          <!-- 文档表格 -->
          <el-table :data="documentList" border stripe v-loading="loading" size="small">
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="category" label="分类" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ row.category || '其他' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ statusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="viewCount" label="浏览" width="70" align="right" />
            <el-table-column prop="createTime" label="创建" width="100">
              <template #default="{ row }">{{ fmtDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="handleView(row)">查看</el-button>
                <el-button size="small" type="success" link @click="handleDownload(row)">下载</el-button>
                <el-button
                  v-if="row.status === 'draft'"
                  size="small" type="warning" link
                  @click="handleSubmit(row)"
                >提交审核</el-button>
                <el-button size="small" type="danger" link @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div style="display:flex;justify-content:flex-end;margin-top:16px">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              layout="total, prev, pager, next"
              @current-change="loadDocuments"
              small
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Folder, Upload, Refresh, MagicStick } from '@element-plus/icons-vue'
import { getFolderList, createFolder } from '@/api/folder'
import { getDocumentPage, deleteDocument, downloadDocument, submitForAudit } from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'

const router = useRouter()

const userInfo = computed(() => {
  try { return JSON.parse(localStorage.getItem('userInfo') || '{}') } catch { return {} }
})

const treeProps = { children: 'children', label: 'name' }

const folderTree = ref([])
const currentFolderId = ref(0)
const currentFolderName = ref('我的全部文档')
const documentList = ref([])
const currentPage = ref(1)
const pageSize = ref(15)
const total = ref(0)
const loading = ref(false)
const filterStatus = ref('')

const statusName = (s) => ({ draft:'草稿', pending:'待审核', approved:'已通过', rejected:'已拒绝', archived:'已归档' }[s] || s)
const statusType = (s) => ({ draft:'info', pending:'warning', approved:'success', rejected:'danger', archived:'' }[s] || '')

const fmtDate = (d) => {
  if (!d) return '-'
  const t = new Date(d)
  return `${t.getMonth()+1}-${String(t.getDate()).padStart(2,'0')}`
}

// 加载文件夹
const loadFolders = async () => {
  try {
    const uid = userInfo.value.id
    if (!uid) return
    const res = await getFolderList(uid, null)
    folderTree.value = [{ id: 0, name: '全部文件', children: res.data || [] }]
  } catch (e) { console.error('加载文件夹失败:', e) }
}

// 加载文档
const loadDocuments = async () => {
  loading.value = true
  try {
    const uid = userInfo.value.id
    if (!uid) { documentList.value = []; total.value = 0; return }

    const params = {
      current: currentPage.value,
      size: pageSize.value,
      authorId: uid   // 只看自己的
    }
    if (filterStatus.value) params.status = filterStatus.value
    if (currentFolderId.value > 0) params.folderId = currentFolderId.value

    const res = await getDocumentPage(params)
    documentList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('加载文档失败:', e)
    ElMessage.error('加载文档失败')
  } finally { loading.value = false }
}

const handleNodeClick = (data) => {
  currentFolderId.value = data.id
  currentFolderName.value = data.id === 0 ? '我的全部文档' : data.name
  currentPage.value = 1
  loadDocuments()
}

const handleCreateFolder = async () => {
  try {
    const { value: name } = await ElMessageBox.prompt('文件夹名称', '新建', { confirmButtonText: '确定', cancelButtonText: '取消', inputPattern: /.+/, inputErrorMessage: '名称不能为空' })
    await createFolder({ name, parentId: currentFolderId.value, ownerId: userInfo.value.id, ownerName: userInfo.value.username })
    ElMessage.success('创建成功')
    await loadFolders()
  } catch (e) { if (e !== 'cancel') ElMessage.error('创建失败') }
}

const handleView = (row) => router.push(`/user/document/${row.id}`)

const handleDownload = async (row) => {
  try {
    const response = await downloadDocument(row.id)
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url; link.download = row.fileName
    document.body.appendChild(link); link.click()
    document.body.removeChild(link); window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (e) { ElMessage.error('下载失败') }
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定提交审核吗？提交后不可编辑。', '确认', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' })
    await submitForAudit(row.id, userInfo.value.id, userInfo.value.username)
    ElMessage.success('已提交审核')
    loadDocuments()
  } catch (e) { if (e !== 'cancel') ElMessage.error('提交失败') }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title}」？不可恢复。`, '警告', { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' })
    await deleteDocument(row.id)
    ElMessage.success('已删除')
    loadDocuments()
  } catch (e) { if (e !== 'cancel') ElMessage.error(e?.message || '删除失败') }
}

const refreshPage = () => { loadFolders(); loadDocuments() }
usePageRefresh(refreshPage)
</script>

<style scoped>
.personal-space { padding: 0; max-width: 1320px; margin: 0 auto; }
.side-card { margin-bottom: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.tree-node { display: flex; align-items: center; gap: 5px; font-size: 13px; }
.quick-actions { display: flex; flex-direction: column; gap: 8px; }
.quick-actions :deep(.el-button) { width: 100%; margin-left: 0; justify-content: center; }
</style>
