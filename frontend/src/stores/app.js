import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 应用全局状态管理
 */
export const useAppStore = defineStore('app', () => {
  // State
  const loading = ref(false)
  const sidebarCollapsed = ref(false)
  const theme = ref(localStorage.getItem('theme') || 'light')
  const breadcrumbs = ref([])

  // Actions
  function setLoading(value) {
    loading.value = value
  }

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setTheme(newTheme) {
    theme.value = newTheme
    localStorage.setItem('theme', newTheme)
    document.documentElement.className = newTheme
  }

  function setBreadcrumbs(items) {
    breadcrumbs.value = items
  }

  function addBreadcrumb(item) {
    breadcrumbs.value.push(item)
  }

  function clearBreadcrumbs() {
    breadcrumbs.value = []
  }

  return {
    // State
    loading,
    sidebarCollapsed,
    theme,
    breadcrumbs,
    // Actions
    setLoading,
    toggleSidebar,
    setTheme,
    setBreadcrumbs,
    addBreadcrumb,
    clearBreadcrumbs
  }
})
