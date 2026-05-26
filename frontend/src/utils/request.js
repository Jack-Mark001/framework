import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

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
    // 如果配置了skipErrorHandler,直接返回response
    if (response.config.skipErrorHandler) {
      return response.data
    }
    
    const res = response.data
    if (res.code !== 200) {
      if (res.code === 401) {
        ElMessage.error(res.message || '登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        localStorage.removeItem('userRole')
        localStorage.removeItem('username')
        router.push('/login')
        return Promise.reject(new Error(res.message || '未登录或令牌无效'))
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response && error.response.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userRole')
      localStorage.removeItem('username')
      router.push('/login')
    } else if (error.response && error.response.data && error.response.data.code === 401) {
      ElMessage.error(error.response.data.message || '登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userRole')
      localStorage.removeItem('username')
      router.push('/login')
    } else {
      // 对于blob类型的响应,错误信息可能在不同格式
      if (error.config?.responseType === 'blob' && error.response?.data instanceof Blob) {
        // 尝试读取blob中的错误信息
        const reader = new FileReader()
        reader.onload = () => {
          try {
            const errorData = JSON.parse(reader.result)
            ElMessage.error(errorData.message || '下载失败')
          } catch (e) {
            ElMessage.error('下载失败，请稍后重试')
          }
        }
        reader.onerror = () => {
          ElMessage.error('下载失败，请稍后重试')
        }
        reader.readAsText(error.response.data)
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
