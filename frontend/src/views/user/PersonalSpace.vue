<template>
  <div class="personal-space">
    <el-row :gutter="20">
      <!-- 左侧文件夹树 -->
      <el-col :span="6">
        <el-card>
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
            <template #default="{ node, data }">
              <span class="tree-node">
                <el-icon><Folder /></el-icon>
                <span>{{ node.label }}</span>
              </span>
            </template>
          </el-tree>
        </el-card>

        <!-- 存储空间 -->
        <el-card style="margin-top: 20px;">
          <template #header>
            <span>存储空间</span>
          </template>
          <div class="storage-info">
            <el-progress :percentage="storageUsage" :color="customColors" />
            <div class="storage-text">
              已使用 {{ usedStorage }} / {{ totalStorage }}
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧文件列表 -->
      <el-col :span="18">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ currentFolderName }}</span>
              <div>
                <el-button type="primary" @click="handleUpload">
                  <el-icon><Upload /></el-icon>
                  上传文件
                </el-button>
                <el-button @click="handleRefresh">
                  <el-icon><Refresh /></el-icon>
                </el-button>
              </div>
            </div>
          </template>

          <!-- 文件列表 -->
          <el-table :data="fileList" border stripe>
            <el-table-column type="selection" width="55" />
            <el-table-column label="名称" min-width="200">
              <template #default="{ row }">
                <div class="file-name">
                  <el-icon><getFileIcon(row.type) /></el-icon>
                  <span>{{ row.name }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="size" label="大小" width="120" />
            <el-table-column prop="updateTime" label="修改时间" width="180" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="primary" link @click="handleDownload(row)">下载</el-button>
                <el-button size="small" type="primary" link @click="handleRename(row)">重命名</el-button>
                <el-button
                  v-if="canDeleteFile(row)"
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
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Folder, Upload, Refresh, Document, Picture, VideoPlay, Files } from '@element-plus/icons-vue'
import { getFolderList, createFolder, renameFolder, deleteFolder } from '@/api/folder'
import { getDocumentPage, uploadDocument, deleteDocument, downloadDocument } from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'
import { canDeleteDocument } from '@/utils/documentPermissions'

const router = useRouter()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const canDeleteFile = (row) => row?.raw && canDeleteDocument(row.raw, userInfo)

const treeProps = {
  children: 'children',
  label: 'name'
}

const folderTree = ref([])
const currentFolderId = ref(0)
const currentFolderName = ref('全部文件')
const fileList = ref([])
const loading = ref(false)

const storageUsage = ref(0)
const usedStorage = ref('0 MB')
const totalStorage = ref('10 GB')

const customColors = [
  { color: '#2BB673', percentage: 50 },
  { color: '#0ea5e9', percentage: 80 },
  { color: '#64748b', percentage: 100 }
]

// 加载文件夹树
const loadFolders = async () => {
  try {
    const res = await getFolderList(userInfo.id, null)
    folderTree.value = [
      {
        id: 0,
        name: '全部文件',
        children: res.data || []
      }
    ]
  } catch (error) {
    console.error('加载文件夹失败:', error)
  }
}

// 加载文件列表
const loadFiles = async () => {
  loading.value = true
  try {
    const params = {
      current: 1,
      size: 100,
    }
    
    if (currentFolderId.value > 0) {
      params.folderId = currentFolderId.value
    }
    
    const res = await getDocumentPage(params)
    fileList.value = (res.data.records || []).map(doc => ({
      id: doc.id,
      name: doc.fileName,
      type: getFileType(doc.fileType, doc.fileName),
      size: formatFileSize(doc.fileSize),
      updateTime: doc.updateTime,
      raw: doc
    }))
    
    // 计算存储空间使用情况
    calculateStorage()
  } catch (error) {
    console.error('加载文件列表失败:', error)
    ElMessage.error('加载文件列表失败')
  } finally {
    loading.value = false
  }
}

// 获取文件类型
const getFileType = (fileType, fileName) => {
  if (fileType?.includes('image') || /\.(jpg|jpeg|png|gif|webp)$/i.test(fileName)) {
    return 'image'
  }
  if (fileType?.includes('pdf') || fileName?.endsWith('.pdf')) {
    return 'pdf'
  }
  if (fileType?.includes('word') || /\.(doc|docx)$/i.test(fileName)) {
    return 'doc'
  }
  if (fileType?.includes('excel') || /\.(xls|xlsx)$/i.test(fileName)) {
    return 'xls'
  }
  if (fileType?.includes('powerpoint') || /\.(ppt|pptx)$/i.test(fileName)) {
    return 'ppt'
  }
  if (fileType?.includes('text') || fileName?.endsWith('.txt')) {
    return 'text'
  }
  return 'file'
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

// 计算存储空间
const calculateStorage = () => {
  // 直接使用原始文档数据计算，避免从格式化字符串解析带来的精度损失
  const totalBytes = fileList.value.reduce((sum, file) => {
    // 使用原始文档的文件大小
    if (file.raw && file.raw.fileSize) {
      return sum + file.raw.fileSize
    }
    return sum
  }, 0)
  
  usedStorage.value = formatFileSize(totalBytes)
  const totalBytesLimit = 10 * 1024 * 1024 * 1024 // 10GB
  storageUsage.value = Math.min((totalBytes / totalBytesLimit) * 100, 100)
}

const getFileIcon = (type) => {
  const iconMap = {
    pdf: Document,
    doc: Document,
    xls: Document,
    ppt: Document,
    image: Picture,
    video: VideoPlay,
    text: Document,
    folder: Folder
  }
  return iconMap[type] || Files
}

// 创建文件夹
const handleCreateFolder = async () => {
  try {
    const { value: folderName } = await ElMessageBox.prompt('请输入文件夹名称', '新建文件夹', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '文件夹名称不能为空'
    })
    
    await createFolder({
      name: folderName,
      parentId: currentFolderId.value,
      ownerId: userInfo.id,
      ownerName: userInfo.username
    })
    
    ElMessage.success('创建成功')
    await loadFolders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('创建文件夹失败:', error)
      ElMessage.error('创建失败')
    }
  }
}

// 节点点击
const handleNodeClick = (data) => {
  currentFolderId.value = data.id
  currentFolderName.value = data.name
  loadFiles()
}

// 上传文件 → 统一使用「上传文档」页（可带上当前文件夹）
const handleUpload = () => {
  if (currentFolderId.value > 0) {
    router.push({ path: '/user/upload', query: { folderId: String(currentFolderId.value) } })
  } else {
    router.push('/user/upload')
  }
}

// 刷新
const handleRefresh = () => {
  loadFolders()
  loadFiles()
  ElMessage.success('刷新成功')
}

// 下载文件
const handleDownload = async (row) => {
  try {
    const response = await downloadDocument(row.raw.id)
    const url = window.URL.createObjectURL(new Blob([response]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', row.name)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

// 重命名
const handleRename = async (row) => {
  try {
    const { value: newName } = await ElMessageBox.prompt('请输入新名称', '重命名', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputValue: row.name,
      inputPattern: /.+/,
      inputErrorMessage: '名称不能为空'
    })
    
    // 这里需要后端支持重命名接口
    ElMessage.info('重命名功能待完善')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('重命名失败')
    }
  }
}

// 删除文件
const handleDelete = async (row) => {
  if (!canDeleteFile(row)) {
    ElMessage.warning('仅文档作者或管理员可删除')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除 "${row.name}" 吗？删除后不可恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteDocument(row.raw.id)
    ElMessage.success('删除成功')
    await loadFiles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      const msg = error?.message || error?.response?.data?.message || '删除失败'
      ElMessage.error(msg)
    }
  }
}

// 统一的页面刷新逻辑
const refreshPage = () => {
  loadFolders()
  loadFiles()
}

// 使用页面刷新Hook（首次加载和返回时都会执行）
usePageRefresh(refreshPage)
</script>

<style scoped>
.personal-space {
  padding: 0;
  max-width: 1320px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 5px;
}

.storage-info {
  padding: 10px 0;
}

.storage-text {
  margin-top: 10px;
  text-align: center;
  color: #606266;
  font-size: 14px;
}

.file-name {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
