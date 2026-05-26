import { onMounted, onActivated } from 'vue'

/**
 * 页面刷新Hook - 在页面首次加载和从其他页面返回时自动刷新数据
 * @param {Function} loadData - 加载数据的函数
 */
export function usePageRefresh(loadData) {
  // 首次挂载时加载数据
  onMounted(() => {
    loadData()
  })
  
  // 从keep-alive缓存中激活时重新加载数据（即从其他页面返回时）
  onActivated(() => {
    loadData()
  })
}
