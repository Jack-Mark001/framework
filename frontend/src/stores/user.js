import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', () => {
  // State
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const userRole = ref(localStorage.getItem('userRole') || '')

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userRole.value === 'admin')
  const username = computed(() => userInfo.value?.username || '')
  /** 登录接口返回的 User 对象字段为 id；兼容旧缓存或其它字段名 */
  const userId = computed(() => {
    const u = userInfo.value
    if (!u || typeof u !== 'object') return null
    const raw = u.id ?? u.userId
    if (raw === undefined || raw === null || raw === '') return null
    const n = Number(raw)
    return Number.isNaN(n) ? null : n
  })

  // Actions
  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    userRole.value = info.role || 'user'
    localStorage.setItem('userInfo', JSON.stringify(info))
    localStorage.setItem('userRole', userRole.value)
    if (info.username) {
      localStorage.setItem('username', info.username)
    }
  }

  function login(token, userInfo) {
    sessionStorage.removeItem('sys_notice_banner_sig')
    sessionStorage.removeItem('sys_notice_toast_sig')
    setToken(token)
    setUserInfo(userInfo)
  }

  function logout() {
    sessionStorage.removeItem('sys_notice_banner_sig')
    sessionStorage.removeItem('sys_notice_toast_sig')
    token.value = ''
    userInfo.value = {}
    userRole.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('userRole')
    localStorage.removeItem('username')
  }

  function updateUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  return {
    // State
    token,
    userInfo,
    userRole,
    // Getters
    isLoggedIn,
    isAdmin,
    username,
    userId,
    // Actions
    setToken,
    setUserInfo,
    login,
    logout,
    updateUserInfo
  }
})
