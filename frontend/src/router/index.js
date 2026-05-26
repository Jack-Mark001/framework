import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '用户登录', requiresAuth: false }
  },
  {
    path: '/',
    redirect: '/user/dashboard'
  },
  // 用户模块
  {
    path: '/user',
    component: () => import('@/views/user/MainLayout.vue'),
    redirect: '/user/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'UserDashboard',
        component: () => import('@/views/user/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'documents',
        name: 'DocumentManagement',
        component: () => import('@/views/user/DocumentManagement.vue'),
        meta: { title: '文档管理' }
      },
      {
        path: 'upload/quick',
        name: 'QuickUploadDocument',
        component: () => import('@/views/user/QuickUploadDocument.vue'),
        meta: { title: '极速上传' }
      },
      {
        path: 'upload',
        name: 'UploadDocument',
        component: () => import('@/views/user/UploadDocument.vue'),
        meta: { title: '上传文档' }
      },
      {
        path: 'space',
        name: 'PersonalSpace',
        component: () => import('@/views/user/PersonalSpace.vue'),
        meta: { title: '个人空间' }
      },
      {
        path: 'search',
        name: 'DocumentSearch',
        component: () => import('@/views/user/DocumentSearch.vue'),
        meta: { title: '文档搜索' }
      },
      {
        path: 'editor/:id',
        name: 'DocumentEditor',
        component: () => import('@/views/user/DocumentEditor.vue'),
        meta: { title: '文档编辑' }
      },
      {
        path: 'document/:id',
        name: 'DocumentDetail',
        component: () => import('@/views/user/DocumentDetail.vue'),
        meta: { title: '文档详情' }
      },
      {
        path: 'document/:id/read',
        name: 'DocumentReader',
        component: () => import('@/views/user/DocumentReader.vue'),
        meta: { title: '阅读文档' }
      },
      {
        path: 'document/:id/comment',
        name: 'DocumentComment',
        component: () => import('@/views/user/DocumentComment.vue'),
        meta: { title: '文档评论' }
      },
      {
        path: 'discussion',
        name: 'DiscussionArea',
        component: () => import('@/views/user/DiscussionArea.vue'),
        meta: { title: '讨论区' }
      }
    ]
  },
  // 管理员模块
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/DataAnalysis.vue'),
        meta: { title: '数据分析' }
      },
      {
        path: 'users',
        name: 'AdminUserManagement',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'audit',
        name: 'DocumentAudit',
        component: () => import('@/views/admin/DocumentAudit.vue'),
        meta: { title: '文档审核' }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/admin/SystemSettings.vue'),
        meta: { title: '系统配置' }
      },
      {
        path: 'operation-logs',
        name: 'AdminOperationLogs',
        component: () => import('@/views/admin/OperationLogs.vue'),
        meta: { title: '操作日志' }
      }
    ]
  },
  // 保留旧路由用于兼容
  {
    path: '/users',
    redirect: '/admin/users'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} · 文档系统` : '文档系统'
  
  const userStore = useUserStore()
  const token = userStore.token
  const userRole = userStore.userRole
  
  // 需要认证的路由
  if (to.meta.requiresAuth) {
    if (!token) {
      ElMessage.warning('请先登录')
      next('/login')
      return
    }
    
    // 检查管理员权限
    if (to.meta.requiresAdmin && userRole !== 'admin') {
      ElMessage.error('无权访问该页面')
      next('/user/dashboard')
      return
    }
  }
  
  // 已登录用户访问登录页，重定向到对应首页
  if (to.path === '/login' && token) {
    next(userRole === 'admin' ? '/admin/dashboard' : '/user/dashboard')
    return
  }
  
  next()
})

export default router
