<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <el-aside width="228px" class="sidebar">
      <div class="logo">
        <span class="logo-mark" aria-hidden="true" />
        <div class="logo-text">
          <h2>管理后台</h2>
          <span class="logo-sub">运营与监控</span>
        </div>
      </div>
      <el-menu
        class="side-menu"
        :default-active="activeMenu"
        router
        background-color="transparent"
        text-color="#475569"
        active-text-color="#2bb673"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据分析</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/audit">
          <el-icon><DocumentChecked /></el-icon>
          <span>文档审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/operation-logs">
          <el-icon><List /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="/admin/settings">
          <el-icon><Setting /></el-icon>
          <span>系统配置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb class="header-crumb" separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              <span>{{ adminName }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="content">
        <router-view v-slot="{ Component }">
          <keep-alive>
            <component :is="Component" :key="route.fullPath" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DataAnalysis, User, DocumentChecked, Setting, UserFilled, List } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { username: displayName } = storeToRefs(userStore)

const adminName = computed(() => displayName.value || '管理员')

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  const titleMap = {
    '/admin/dashboard': '数据分析',
    '/admin/users': '用户管理',
    '/admin/audit': '文档审核',
    '/admin/operation-logs': '操作日志',
    '/admin/settings': '系统配置'
  }
  return titleMap[route.path] || '数据分析'
})

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出成功')
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--app-bg);
}

.sidebar {
  flex-shrink: 0;
  background: var(--app-sidebar-bg);
  color: var(--app-text-strong);
  overflow-y: auto;
  border-right: 1px solid var(--app-sidebar-border);
  box-shadow: var(--app-shadow-soft);
}

.logo {
  min-height: 72px;
  padding: 16px 18px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  border-bottom: 1px solid var(--app-sidebar-border);
}

.logo-mark {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(145deg, var(--app-primary), var(--app-primary-dark));
  box-shadow: 0 4px 14px rgba(43, 182, 115, 0.28);
}

.logo-text h2 {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.02em;
  color: var(--app-text-strong);
}

.logo-sub {
  display: block;
  margin-top: 2px;
  font-size: 11px;
  color: var(--app-text-secondary);
}

.side-menu {
  border-right: none;
  padding: 12px 10px 24px;
}

.side-menu :deep(.el-menu-item) {
  border-radius: 10px;
  margin-bottom: 4px;
  height: 46px;
}

.side-menu :deep(.el-menu-item:hover) {
  background-color: #f8fafc !important;
}

.side-menu :deep(.el-menu-item.is-active) {
  background-color: #f1f5f9 !important;
  font-weight: 600;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.header {
  height: 60px !important;
  background-color: var(--app-card);
  border-bottom: 1px solid var(--app-border-subtle);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: var(--app-shadow-soft);
}

.header-crumb :deep(.el-breadcrumb__inner),
.header-crumb :deep(.el-breadcrumb__separator) {
  color: #606266;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 999px;
  color: #606266;
  transition: color 0.2s, background 0.2s;
}

.user-info:hover {
  color: var(--app-primary);
  background: #f1f5f9;
}

.content {
  flex: 1;
  background-color: var(--app-bg);
  padding: 22px 24px 28px;
  overflow-y: auto;
}
</style>
