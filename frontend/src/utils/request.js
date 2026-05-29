import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'

let isRedirectingToLogin = false

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

function handleUnauthorized(message) {
  if (isRedirectingToLogin) return
  isRedirectingToLogin = true

  ElMessage.error(message || '登录已过期，请重新登录')

  const userStore = useUserStore()
  userStore.logout()

  router.push('/login').then(() => {
    isRedirectingToLogin = false
  }).catch(() => {
    isRedirectingToLogin = false
  })
}

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    if (response.config.skipErrorHandler) {
      return response.data
    }

    const res = response.data
    if (res.code !== 200) {
      if (res.code === 401) {
        handleUnauthorized(res.message || '未登录或令牌无效')
        return Promise.reject(new Error(res.message || '未登录或令牌无效'))
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  async error => {
    if (error.response?.status === 401) {
      handleUnauthorized('登录已过期，请重新登录')
    } else if (error.response?.data?.code === 401) {
      handleUnauthorized(error.response.data.message || '登录已过期，请重新登录')
    } else {
      // blob 响应出错时，尝试从 blob 中提取错误信息
      if (error.config?.responseType === 'blob' && error.response?.data instanceof Blob) {
        // 直接读 blob 为 text 会因 XHR responseType='blob' 导致 InvalidStateError
        // 改用 Response + .text() 读取
        try {
          const text = await error.response.data.text()
          try {
            const errorData = JSON.parse(text)
            ElMessage.error(errorData.message || '下载失败')
          } catch (_) {
            ElMessage.error('下载失败')
          }
        } catch (_) {
          ElMessage.error('下载失败，请稍后重试')
        }
      } else {
        const d = error.response?.data
        const serverMsg =
          d && typeof d === 'object' && typeof d.message === 'string' ? d.message : null
        ElMessage.error(serverMsg || error.message || '网络错误')
      }
    }
    return Promise.reject(error)
  }
)

export default request
