<template>
  <div class="data-analysis">
    <SystemNoticeBanner />
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon--users">
              <el-icon :size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">总用户数</div>
              <div class="stat-trend stat-trend--accent">
                活跃: {{ stats.activeUsers }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon--docs">
              <el-icon :size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalDocuments }}</div>
              <div class="stat-label">文档总数</div>
              <div class="stat-trend stat-trend--accent">
                今日: {{ stats.todayUploads }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon--views">
              <el-icon :size="30"><View /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalViews }}</div>
              <div class="stat-label">总浏览量</div>
              <div class="stat-trend">
                下载: {{ stats.totalDownloads }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon stat-icon--uploads">
              <el-icon :size="30"><Upload /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.weekUploads }}</div>
              <div class="stat-label">本周上传</div>
              <div class="stat-trend">
                近7天统计
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 用户增长趋势 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>用户活跃趋势</span>
          </template>
          <div id="userGrowthChart" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>

      <!-- 文档分类统计 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>文档分类统计</span>
          </template>
          <div id="categoryChart" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 每日上传量 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>近7天文档上传量</span>
          </template>
          <div id="dailyUploadChart" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
      
      <!-- 热门文档排行榜 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>热门文档排行榜</span>
          </template>
          <div id="hotDocumentsChart" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>



    <!-- 最近活动 -->
    <el-card class="activity-card">
      <template #header>
        <span>最近活动</span>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="activity in recentActivities"
          :key="activity.id"
          :timestamp="activity.time"
          placement="top"
        >
          <el-card>
            <p>{{ activity.content }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Document, View, Upload } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getDocumentStatistics, getUserActivityStatistics, getDailyUploadStatistics, getUserActivityByDay } from '@/api/analytics'
import { usePageRefresh } from '@/composables/usePageRefresh'
import SystemNoticeBanner from '@/components/SystemNoticeBanner.vue'

const stats = ref({
  totalUsers: 0,
  activeUsers: 0,
  totalDocuments: 0,
  todayUploads: 0,
  weekUploads: 0,
  totalDownloads: 0,
  totalViews: 0
})

const hotDocuments = ref([])
const activeUsers = ref([])
const recentActivities = ref([])

// 图表实例
let userGrowthChart = null
let categoryChart = null
let dailyUploadChart = null
let hotDocumentsChart = null

function disposeCharts() {
  const domIds = ['userGrowthChart', 'categoryChart', 'dailyUploadChart', 'hotDocumentsChart']
  domIds.forEach(id => {
    const dom = document.getElementById(id)
    if (dom) {
      const inst = echarts.getInstanceByDom(dom)
      if (inst) inst.dispose()
    }
  })
  userGrowthChart = null
  categoryChart = null
  dailyUploadChart = null
  hotDocumentsChart = null
}

// 初始化用户增长趋势图
const initUserGrowthChart = async () => {
  const chartDom = document.getElementById('userGrowthChart')
  if (!chartDom) return
  
  userGrowthChart = echarts.init(chartDom)
  
  // 默认数据
  let dates = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  let activeCounts = [120, 132, 101, 134, 90, 230, 210]
  let newCounts = [220, 182, 191, 234, 290, 330, 310]
  
  try {
    const res = await getUserActivityByDay()
    const activeUsersData = res.data || []
    
    if (activeUsersData && activeUsersData.length > 0) {
      dates = activeUsersData.map(item => item.date)
      activeCounts = activeUsersData.map(item => item.activeCount)
      newCounts = activeUsersData.map(item => item.newCount || 0)
    }
  } catch (error) {
    console.warn('加载用户活跃度数据失败，使用默认数据:', error.message)
  }
  
  const option = {
    color: ['#2BB673', '#64748b'],
    title: {
      text: '近7天用户活跃度',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#64748b'
        }
      }
    },
    legend: {
      data: ['活跃用户', '新用户'],
      top: 'bottom'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '活跃用户',
        type: 'line',
        stack: '总量',
        smooth: true,
        lineStyle: {
          width: 3
        },
        showSymbol: false,
        areaStyle: {
          opacity: 0.8,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            {
              offset: 0,
              color: 'rgba(43, 182, 115, 0.82)'
            },
            {
              offset: 1,
              color: 'rgba(43, 182, 115, 0.06)'
            }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: activeCounts
      },
      {
        name: '新用户',
        type: 'line',
        stack: '总量',
        smooth: true,
        lineStyle: {
          width: 3
        },
        showSymbol: false,
        areaStyle: {
          opacity: 0.8,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            {
              offset: 0,
              color: 'rgba(100, 116, 139, 0.78)'
            },
            {
              offset: 1,
              color: 'rgba(100, 116, 139, 0.06)'
            }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: newCounts
      }
    ]
  }
  userGrowthChart.setOption(option)
}

// 初始化文档分类统计图
const initCategoryChart = async () => {
  const chartDom = document.getElementById('categoryChart')
  if (!chartDom) return
  
  categoryChart = echarts.init(chartDom)
  
  // 默认数据
  let pieData = [
    { value: 1048, name: '技术文档' },
    { value: 735, name: '产品文档' },
    { value: 580, name: '会议记录' },
    { value: 484, name: '其他' }
  ]
  
  try {
    const res = await getDocumentStatistics()
    const categoryData = res.data?.categoryStats || []
    
    if (categoryData && categoryData.length > 0) {
      pieData = categoryData.map(item => ({ value: item.count, name: item.category }))
    }
  } catch (error) {
    console.warn('加载文档分类数据失败，使用默认数据:', error.message)
  }
  
  const option = {
    color: ['#2BB673', '#64748b', '#0ea5e9', '#f59e0b'],
    title: {
      text: '文档分类分布',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'middle'
    },
    series: [
      {
        name: '文档分类',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 18,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: pieData
      }
    ]
  }
  categoryChart.setOption(option)
}

// 初始化每日上传量图表
const initDailyUploadChart = async () => {
  const chartDom = document.getElementById('dailyUploadChart')
  if (!chartDom) return
  
  try {
    const res = await getDailyUploadStatistics()
    const dailyStats = res.data?.dailyStats || []
    
    dailyUploadChart = echarts.init(chartDom)
    const option = {
      color: ['#0ea5e9'],
      title: {
        text: '近7天文档上传量',
        left: 'center',
        textStyle: {
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: dailyStats.map(item => item.date),
        axisTick: {
          alignWithLabel: true
        }
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '上传量',
          type: 'bar',
          barWidth: '60%',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: '#38bdf8'
              },
              {
                offset: 1,
                color: '#0ea5e9'
              }
            ])
          },
          data: dailyStats.map(item => item.count)
        }
      ]
    }
    dailyUploadChart.setOption(option)
  } catch (error) {
    console.error('加载每日上传量数据失败:', error)
  }
}

// 初始化热门文档排行榜图表
const initHotDocumentsChart = async () => {
  const chartDom = document.getElementById('hotDocumentsChart')
  if (!chartDom) return
  
  hotDocumentsChart = echarts.init(chartDom)
  
  // 默认数据
  let docNames = ['需求分析文档', '系统设计说明书', '项目进度报告', '用户手册', '技术规范']
  let viewCounts = [18203, 23489, 29034, 104970, 131744]
  
  try {
    const res = await getDocumentStatistics()
    const hotDocsData = res.data?.hotDocuments || []
    
    if (hotDocsData && hotDocsData.length > 0) {
      docNames = hotDocsData.map(item => item.title).reverse()
      viewCounts = hotDocsData.map(item => item.viewCount).reverse()
    }
  } catch (error) {
    console.warn('加载热门文档数据失败，使用默认数据:', error.message)
  }
  
  const option = {
    color: ['#2BB673'],
    title: {
      text: '热门文档排行榜',
      left: 'center',
      textStyle: {
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      boundaryGap: [0, 0.01]
    },
    yAxis: {
      type: 'category',
      data: docNames,
      inverse: true // 让排名靠前的在上面
    },
    series: [
      {
        name: '浏览量',
        type: 'bar',
        data: viewCounts,
        itemStyle: {
          color: function(params) {
            // 根据排名设置不同颜色，第一名最突出
            const colors = ['#2BB673', '#0ea5e9', '#64748b', '#f59e0b', '#a855f7']
            return colors[params.dataIndex] || '#94a3b8'
          }
        },
        label: {
          show: true,
          position: 'right'
        }
      }
    ]
  }
  hotDocumentsChart.setOption(option)
}



// 加载统计数据
const loadStatistics = async () => {
  try {
    const [docStats, userStats] = await Promise.all([
      getDocumentStatistics(),
      getUserActivityStatistics()
    ])

    stats.value = {
      totalUsers: Number(userStats.data?.totalUsers) || 0,
      activeUsers: Number(userStats.data?.activeUsers) || 0,
      totalDocuments: Number(docStats.data?.totalDocuments) || 0,
      todayUploads: Number(docStats.data?.todayUploads) || 0,
      weekUploads: Number(docStats.data?.weekUploads) || 0,
      totalDownloads: Number(docStats.data?.totalDownloads) || 0,
      totalViews: Number(docStats.data?.totalViews) || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  }
}

// 初始化图表
const initCharts = async () => {
  await nextTick()
  disposeCharts()
  await initUserGrowthChart()
  await initCategoryChart()
  await initDailyUploadChart()
  await initHotDocumentsChart()
}

const handleResize = () => {
  userGrowthChart?.resize()
  categoryChart?.resize()
  dailyUploadChart?.resize()
  hotDocumentsChart?.resize()
}

// 统一的页面刷新逻辑
const refreshPage = async () => {
  await loadStatistics()
  await initCharts()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  disposeCharts()
})

// 使用页面刷新Hook
usePageRefresh(refreshPage)
</script>

<style scoped>
.data-analysis {
  padding: 0;
  max-width: 1440px;
  margin: 0 auto;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 20px;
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

.stat-icon--users {
  background: linear-gradient(145deg, #2bb673, #249c63);
}

.stat-icon--docs {
  background: linear-gradient(145deg, #64748b, #475569);
}

.stat-icon--views {
  background: linear-gradient(145deg, #0ea5e9, #0284c7);
}

.stat-icon--uploads {
  background: linear-gradient(145deg, #f59e0b, #d97706);
}

.stat-trend--accent {
  color: #64748b !important;
  font-weight: 600;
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
  margin-bottom: 5px;
}

.stat-trend {
  font-size: 12px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 4px;
}

.chart-row {
  margin-bottom: 20px;
}

.activity-card {
  margin-top: 20px;
}
</style>
