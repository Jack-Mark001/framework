<template>
  <div class="operation-logs">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统操作日志</span>
          <span class="hint">仅管理员可见，用于安全审计与问题排查</span>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="用户ID">
          <el-input v-model="filters.userId" placeholder="可选" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="filters.userName" placeholder="模糊" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-input v-model="filters.operationType" placeholder="如 API_POST、LOGIN" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="模块">
          <el-select v-model="filters.module" placeholder="全部" clearable style="width: 120px">
            <el-option label="AUTH" value="AUTH" />
            <el-option label="USER" value="USER" />
            <el-option label="DOCUMENT" value="DOCUMENT" />
            <el-option label="PROFILE" value="PROFILE" />
            <el-option label="DISCUSSION" value="DISCUSSION" />
            <el-option label="FOLDER" value="FOLDER" />
            <el-option label="ADMIN" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP">
          <el-input v-model="filters.ipAddress" placeholder="模糊" clearable style="width: 130px" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="filters.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="可选"
            style="width: 190px"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="filters.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="可选"
            style="width: 190px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadLogs">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="rows" border stripe max-height="560">
        <el-table-column prop="id" label="ID" width="72" />
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column prop="userName" label="用户" width="110" />
        <el-table-column prop="userId" label="用户ID" width="88" />
        <el-table-column prop="ipAddress" label="IP" width="130" />
        <el-table-column prop="operationType" label="操作类型" width="120" />
        <el-table-column prop="module" label="模块" width="90" />
        <el-table-column prop="description" label="操作内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="requestMethod" label="方法" width="72" />
        <el-table-column prop="requestUrl" label="请求URL" min-width="160" show-overflow-tooltip />
        <el-table-column prop="executionTime" label="耗时ms" width="88" />
        <el-table-column prop="status" label="状态" width="72">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMessage" label="错误信息" min-width="140" show-overflow-tooltip />
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @current-change="loadLogs"
          @size-change="loadLogs"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getOperationLogPage } from '@/api/adminOperationLog'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

const filters = reactive({
  userId: '',
  userName: '',
  operationType: '',
  module: '',
  ipAddress: '',
  startTime: '',
  endTime: ''
})

const buildParams = () => {
  const p = {
    current: currentPage.value,
    size: pageSize.value
  }
  const uid = filters.userId
  if (uid !== '' && uid !== null && uid !== undefined && !Number.isNaN(Number(uid))) {
    p.userId = Number(uid)
  }
  if (filters.userName) p.userName = filters.userName
  if (filters.operationType) p.operationType = filters.operationType
  if (filters.module) p.module = filters.module
  if (filters.ipAddress) p.ipAddress = filters.ipAddress
  if (filters.startTime) p.startTime = filters.startTime
  if (filters.endTime) p.endTime = filters.endTime
  return p
}

const loadLogs = async () => {
  loading.value = true
  try {
    const res = await getOperationLogPage(buildParams())
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filters.userId = ''
  filters.userName = ''
  filters.operationType = ''
  filters.module = ''
  filters.ipAddress = ''
  filters.startTime = ''
  filters.endTime = ''
  currentPage.value = 1
  loadLogs()
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.operation-logs {
  max-width: 1400px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.hint {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.search-form {
  margin-bottom: 16px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
