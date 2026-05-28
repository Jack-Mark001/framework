<template>
  <div class="data-analysis">
    <SystemNoticeBanner />

    <!-- 页面标题和刷新 -->
    <div class="page-header">
      <div class="page-title">
        <h2>数据分析看板</h2>
        <span class="page-subtitle">实时数据概览 · 上次更新: {{ lastRefreshTime }}</span>
      </div>
      <div class="header-actions">
        <el-button @click="refreshAll" :loading="refreshing" size="default">
          <el-icon><Refresh /></el-icon> 刷新数据
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon stat-icon--users">
              <el-icon :size="28"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                <span v-if="!loadingStats">{{ stats.totalUsers.toLocaleString() }}</span>
                <el-skeleton animated :rows="1" v-else style="width:60px" />
              </div>
              <div class="stat-label">总用户数</div>
              <div class="stat-trend" :class="stats.userTrend >= 0 ? 'trend-up' : 'trend-down'">
                <el-icon :size="14"><component :is="stats.userTrend >= 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
                活跃 {{ stats.activeUsers }} 人
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon stat-icon--docs">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                <span v-if="!loadingStats">{{ stats.totalDocuments.toLocaleString() }}</span>
                <el-skeleton animated :rows="1" v-else style="width:60px" />
              </div>
              <div class="stat-label">文档总数</div>
              <div class="stat-trend trend-up">
                <el-icon :size="14"><CaretTop /></el-icon>
                今日 +{{ stats.todayUploads }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon stat-icon--views">
              <el-icon :size="28"><View /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                <span v-if="!loadingStats">{{ formatLargeNumber(stats.totalViews) }}</span>
                <el-skeleton animated :rows="1" v-else style="width:60px" />
              </div>
              <div class="stat-label">总浏览量</div>
              <div class="stat-trend">
                <el-icon :size="14"><Download /></el-icon>
                下载 {{ formatLargeNumber(stats.totalDownloads) }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon stat-icon--uploads">
              <el-icon :size="28"><Upload /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">
                <span v-if="!loadingStats">{{ stats.weekUploads }}</span>
                <el-skeleton animated :rows="1" v-else style="width:60px" />
              </div>
              <div class="stat-label">本周上传</div>
              <div class="stat-trend trend-up">
                <el-icon :size="14"><CaretTop /></el-icon>
                近7天统计
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第一行 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">用户活跃趋势</span>
              <span class="chart-desc">近7天活跃用户与新用户对比</span>
            </div>
          </template>
          <div v-loading="loadingCharts" class="chart-container">
            <div ref="userGrowthChartRef" class="chart-body"></div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">文档分类分布</span>
              <span class="chart-desc">各类别文档数量占比</span>
            </div>
          </template>
          <div v-loading="loadingCharts" class="chart-container">
            <div ref="categoryChartRef" class="chart-body"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 - 第二行 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">近7天文档上传趋势</span>
              <span class="chart-desc">每日上传数量变化</span>
            </div>
          </template>
          <div v-loading="loadingCharts" class="chart-container">
            <div ref="dailyUploadChartRef" class="chart-body"></div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">热门文档 Top 8</span>
              <span class="chart-desc">按浏览量排序</span>
            </div>
          </template>
          <div v-loading="loadingCharts" class="chart-container">
            <div ref="hotDocumentsChartRef" class="chart-body"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格区域 -->
    <el-row :gutter="20" class="table-row">
      <el-col :xs="24" :lg="14">
        <el-card class="table-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">最近上传文档</span>
              <span class="chart-desc">最新录入系统的文档列表</span>
            </div>
          </template>
          <el-table :data="recentDocuments" stripe style="width: 100%" v-loading="loadingTable" size="small">
            <el-table-column prop="title" label="文档标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="category" label="分类" width="100">
              <template #default="{ row }">
                <el-tag :type="getCategoryTagType(row.category)" size="small">{{ row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="authorName" label="作者" width="100" />
            <el-table-column prop="viewCount" label="浏览量" width="90" sortable />
            <el-table-column prop="createTime" label="上传时间" width="110">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="10">
        <el-card class="table-card" shadow="hover">
          <template #header>
            <div class="chart-header">
              <span class="chart-title">文档分类统计明细</span>
              <span class="chart-desc">各类别汇总数据</span>
            </div>
          </template>
          <el-table :data="categoryDetails" stripe style="width: 100%" v-loading="loadingTable" size="small">
            <el-table-column prop="name" label="分类" min-width="100">
              <template #default="{ row }">
                <div class="category-cell">
                  <span class="category-dot" :style="{ background: row.color }"></span>
                  {{ row.name }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="数量" width="80" sortable align="right" />
            <el-table-column prop="percentage" label="占比" width="80" align="right">
              <template #default="{ row }">
                {{ row.percentage }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted, onBeforeUnmount, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  UserFilled, Document, View, Upload, Download,
  CaretTop, CaretBottom, Refresh
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getDocumentStatistics,
  getUserActivityStatistics,
  getDailyUploadStatistics,
  getUserActivityByDay
} from '@/api/analytics'
import { getDocumentPage } from '@/api/document'
import { usePageRefresh } from '@/composables/usePageRefresh'
import SystemNoticeBanner from '@/components/SystemNoticeBanner.vue'

// ---- 状态 ----
const loadingStats = ref(true)
const loadingCharts = ref(true)
const loadingTable = ref(true)
const refreshing = ref(false)
const lastRefreshTime = ref('')

const stats = reactive({
  totalUsers: 0,
  activeUsers: 0,
  totalDocuments: 0,
  todayUploads: 0,
  weekUploads: 0,
  totalDownloads: 0,
  totalViews: 0,
  userTrend: 0
})

const recentDocuments = ref([])
const categoryDetails = ref([])

// 图表 DOM refs
const userGrowthChartRef = ref(null)
const categoryChartRef = ref(null)
const dailyUploadChartRef = ref(null)
const hotDocumentsChartRef = ref(null)

// 图表实例
let charts = {}

// ---- 工具函数 ----
function formatLargeNumber(num) {
  if (num >= 10000) return (num / 10000).toFixed(1) + 'w'
  if (num >= 1000) return (num / 1000).toFixed(1) + 'k'
  return String(num)
}

function formatTime(dateStr) {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${m}-${day} ${h}:${min}`
}

function getCategoryTagType(cat) {
  const map = { '技术文档': '', '产品文档': 'success', '会议记录': 'warning', '其他': 'info' }
  return map[cat] || ''
}

const CATEGORY_COLORS = ['#2BB673', '#0ea5e9', '#f59e0b', '#64748b', '#a855f7', '#ec4899']

// ---- 销毁图表 ----
function disposeAllCharts() {
  Object.values(charts).forEach(c => {
    try { c.dispose() } catch (_) { /* ignore */ }
  })
  charts = {}
}

// ---- 图表初始化 ----
function initChart(refKey, optionFn) {
  return nextTick().then(() => {
    const dom = refKey
    if (!dom) return
    const existing = echarts.getInstanceByDom(dom)
    if (existing) existing.dispose()
    const instance = echarts.init(dom)
    charts[refKey] = instance
    optionFn(instance)
  })
}

// 用户活跃趋势
async function buildUserGrowthOption(instance) {
  let dates = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  let activeData = [0, 0, 0, 0, 0, 0, 0]
  let newData = [0, 0, 0, 0, 0, 0, 0]

  try {
    const res = await getUserActivityByDay()
    const raw = res.data || []
    if (raw.length > 0) {
      dates = raw.map(d => d.date)
      activeData = raw.map(d => d.activeCount || 0)
      newData = raw.map(d => d.newCount || 0)
    }
  } catch (_) { /* 使用空数据 */ }

  instance.setOption({
    color: ['#2BB673', '#94a3b8'],
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e2e8f0',
      textStyle: { color: '#334155', fontSize: 13 },
      boxShadow: '0 4px 12px rgba(0,0,0,0.08)'
    },
    legend: {
      data: ['活跃用户', '新用户'],
      bottom: 0,
      textStyle: { color: '#64748b' }
    },
    grid: { left: '3%', right: '5%', bottom: '14%', top: '5%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisLabel: { color: '#94a3b8' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } },
      axisLabel: { color: '#94a3b8' }
    },
    series: [
      {
        name: '活跃用户', type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
        lineStyle: { width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(43,182,115,0.25)' },
            { offset: 1, color: 'rgba(43,182,115,0.02)' }
          ])
        },
        data: activeData
      },
      {
        name: '新用户', type: 'line', smooth: true, symbol: 'circle', symbolSize: 6,
        lineStyle: { width: 2, type: 'dashed' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(148,163,184,0.2)' },
            { offset: 1, color: 'rgba(148,163,184,0.02)' }
          ])
        },
        data: newData
      }
    ]
  })
}

// 文档分类
async function buildCategoryOption(instance) {
  let pieData = [{ value: 0, name: '暂无数据', itemStyle: { color: '#e2e8f0' } }]

  try {
    const res = await getDocumentStatistics()
    const raw = res.data?.categoryStats || []
    if (raw.length > 0) {
      pieData = raw.map((item, i) => ({
        value: item.count,
        name: item.category || '其他',
        itemStyle: { color: CATEGORY_COLORS[i % CATEGORY_COLORS.length] }
      }))
    }
  } catch (_) { /* 空数据 */ }

  instance.setOption({
    color: CATEGORY_COLORS,
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 篇 ({d}%)',
      backgroundColor: '#fff',
      borderColor: '#e2e8f0',
      textStyle: { color: '#334155' }
    },
    legend: {
      orient: 'vertical', left: 10, top: 'center',
      textStyle: { color: '#64748b', fontSize: 12 },
      itemWidth: 10, itemHeight: 10
    },
    series: [{
      name: '文档分类', type: 'pie',
      radius: ['50%', '78%'],
      center: ['58%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 16, fontWeight: 'bold' },
        scaleSize: 8
      },
      data: pieData
    }]
  })
}

// 每日上传
async function buildDailyUploadOption(instance) {
  let dates = []
  let counts = []

  try {
    const res = await getDailyUploadStatistics()
    const raw = res.data?.dailyStats || []
    dates = raw.map(d => d.date)
    counts = raw.map(d => d.count)
  } catch (_) {
    // 生成近7天空日期
    const fmt = new Intl.DateTimeFormat('zh-CN', { month: '2-digit', day: '2-digit' })
    for (let i = 6; i >= 0; i--) {
      const d = new Date(); d.setDate(d.getDate() - i)
      dates.push(fmt.format(d))
      counts.push(0)
    }
  }

  instance.setOption({
    color: ['#0ea5e9'],
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#e2e8f0',
      textStyle: { color: '#334155' }
    },
    grid: { left: '3%', right: '5%', bottom: '5%', top: '8%', containLabel: true },
    xAxis: {
      type: 'category', data: dates,
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisLabel: { color: '#94a3b8' }
    },
    yAxis: {
      type: 'value', minInterval: 1,
      splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } },
      axisLabel: { color: '#94a3b8' }
    },
    series: [{
      name: '上传量', type: 'bar', barWidth: '50%',
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#38bdf8' },
          { offset: 1, color: '#0ea5e9' }
        ])
      },
      data: counts,
      label: {
        show: true, position: 'top',
        color: '#64748b', fontSize: 12
      }
    }]
  })
}

// 热门文档
async function buildHotDocumentsOption(instance) {
  let names = []
  let values = []

  try {
    const res = await getDocumentStatistics()
    const raw = res.data?.hotDocuments || []
    if (raw.length > 0) {
      // 按浏览量降序，取前8
      const sorted = [...raw].sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0)).slice(0, 8)
      names = sorted.map(d => d.title || '无标题')
      values = sorted.map(d => d.viewCount || 0)
    }
  } catch (_) { /* empty */ }

  if (names.length === 0) {
    names = ['暂无数据']; values = [0]
  }

  const barColors = [
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#2BB673' }, { offset: 1, color: '#4ade80' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#0ea5e9' }, { offset: 1, color: '#38bdf8' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#64748b' }, { offset: 1, color: '#94a3b8' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#f59e0b' }, { offset: 1, color: '#fbbf24' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#a855f7' }, { offset: 1, color: '#c084fc' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#ec4899' }, { offset: 1, color: '#f472b6' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#14b8a6' }, { offset: 1, color: '#2dd4bf' }]),
    new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#f97316' }, { offset: 1, color: '#fb923c' }])
  ]

  instance.setOption({
    tooltip: {
      trigger: 'axis', axisPointer: { type: 'shadow' },
      backgroundColor: '#fff', borderColor: '#e2e8f0',
      textStyle: { color: '#334155' },
      formatter: function(params) {
        const p = params[0]
        return `<b>${p.name}</b><br/>浏览量: ${p.value.toLocaleString()}`
      }
    },
    grid: { left: '3%', right: '10%', bottom: '3%', top: '5%', containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { color: '#94a3b8', formatter: v => formatLargeNumber(v) },
      splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
    },
    yAxis: {
      type: 'category', data: names.reverse(), inverse: true,
      axisLabel: {
        color: '#475569', fontSize: 12, width: 120,
        overflow: 'truncate',
        formatter: v => v.length > 14 ? v.slice(0, 13) + '...' : v
      },
      axisLine: { show: false }, axisTick: { show: false }
    },
    series: [{
      name: '浏览量', type: 'bar',
      data: values.reverse().map((v, i) => ({
        value: v,
        itemStyle: { color: barColors[i], borderRadius: [0, 4, 4, 0] }
      })),
      barWidth: '60%',
      label: { show: true, position: 'right', color: '#64748b', fontSize: 11 }
    }]
  })
}

// ---- 加载数据 ----
let lastDocStats = null

async function loadStatistics() {
  loadingStats.value = true
  try {
    const [docRes, userRes] = await Promise.all([
      getDocumentStatistics(),
      getUserActivityStatistics()
    ])
    const doc = docRes.data || {}
    const user = userRes.data || {}
    lastDocStats = doc  // 缓存供 buildCategoryDetails 使用

    stats.totalUsers = Number(user.totalUsers) || 0
    stats.activeUsers = Number(user.activeUsers) || 0
    stats.totalDocuments = Number(doc.totalDocuments) || 0
    stats.todayUploads = Number(doc.todayUploads) || 0
    stats.weekUploads = Number(doc.weekUploads) || 0
    stats.totalDownloads = Number(doc.totalDownloads) || 0
    stats.totalViews = Number(doc.totalViews) || 0
    stats.userTrend = stats.activeUsers > 0 ? 1 : 0
  } catch (e) {
    console.warn('加载统计失败:', e.message)
  } finally {
    loadingStats.value = false
  }
}

async function loadRecentDocuments() {
  loadingTable.value = true
  try {
    const res = await getDocumentPage({ current: 1, size: 10 })
    if (res.code === 200) {
      recentDocuments.value = (res.data?.records || []).slice(0, 10)
    }
  } catch (_) { /* ignore */ }
  loadingTable.value = false
}

function buildCategoryDetails() {
  const raw = lastDocStats?.categoryStats || []
  const total = raw.reduce((s, i) => s + (i.count || 0), 0)
  categoryDetails.value = raw.map((item, i) => ({
    name: item.category || '其他',
    count: item.count || 0,
    percentage: total > 0 ? ((item.count / total) * 100).toFixed(1) : '0.0',
    color: CATEGORY_COLORS[i % CATEGORY_COLORS.length]
  }))
}

async function loadCharts() {
  loadingCharts.value = true
  await nextTick()

  const tasks = []
  if (userGrowthChartRef.value) tasks.push(initChart(userGrowthChartRef.value, buildUserGrowthOption))
  if (categoryChartRef.value) tasks.push(initChart(categoryChartRef.value, buildCategoryOption))
  if (dailyUploadChartRef.value) tasks.push(initChart(dailyUploadChartRef.value, buildDailyUploadOption))
  if (hotDocumentsChartRef.value) tasks.push(initChart(hotDocumentsChartRef.value, buildHotDocumentsOption))

  await Promise.all(tasks)
  loadingCharts.value = false
}

async function refreshAll() {
  refreshing.value = true
  try {
    await Promise.all([loadStatistics(), loadRecentDocuments(), loadCharts(), buildCategoryDetails()])
    lastRefreshTime.value = new Date().toLocaleTimeString('zh-CN')
  } finally {
    refreshing.value = false
  }
}

// 统一刷新入口
usePageRefresh(refreshAll)

// 窗口 resize
function handleResize() {
  Object.values(charts).forEach(c => {
    try { c.resize() } catch (_) { /* ignore */ }
  })
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  disposeAllCharts()
})
</script>

<style scoped>
.data-analysis {
  padding: 0;
  max-width: 1440px;
  margin: 0 auto;
}

/* ---- Page Header ---- */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.page-title h2 {
  margin: 0 0 4px 0;
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
}

.page-subtitle {
  font-size: 13px;
  color: #94a3b8;
}

/* ---- Stat Cards ---- */
.stats-row { margin-bottom: 20px; }

.stat-card {
  border: none;
  border-radius: 14px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-icon--users  { background: linear-gradient(135deg, #2BB673, #249c63); }
.stat-icon--docs   { background: linear-gradient(135deg, #64748b, #475569); }
.stat-icon--views  { background: linear-gradient(135deg, #0ea5e9, #0284c7); }
.stat-icon--uploads { background: linear-gradient(135deg, #f59e0b, #d97706); }

.stat-info { flex: 1; min-width: 0; }

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #94a3b8;
  margin: 2px 0 4px;
}

.stat-trend {
  font-size: 12px;
  color: #64748b;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  padding: 1px 8px;
  border-radius: 20px;
  background: #f8fafc;
}

.stat-trend.trend-up   { color: #16a34a; background: #f0fdf4; }
.stat-trend.trend-down { color: #dc2626; background: #fef2f2; }

/* ---- Charts ---- */
.chart-row  { margin-bottom: 20px; }
.table-row { margin-bottom: 20px; }

.chart-card, .table-card {
  border: none;
  border-radius: 14px;
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

.chart-desc {
  font-size: 12px;
  color: #94a3b8;
}

.chart-container {
  position: relative;
}

.chart-body {
  width: 100%;
  height: 360px;
}

/* ---- Table extras ---- */
.category-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

/* ---- Skeleton override ---- */
:deep(.el-skeleton__item) {
  margin: 2px 0;
}

/* ---- Responsive ---- */
@media (max-width: 768px) {
  .stat-value { font-size: 20px; }
  .stat-icon { width: 44px; height: 44px; }
  .stat-icon .el-icon { font-size: 20px !important; }
  .chart-body { height: 280px; }
  .page-header { flex-direction: column; align-items: flex-start; }
}
</style>
