import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'

/**
 * 统一错误处理工具
 */

// 错误消息映射
const errorMessageMap = {
  400: '请求参数错误',
  401: '未授权，请登录',
  403: '禁止访问',
  404: '请求的资源不存在',
  405: '请求方法不允许',
  408: '请求超时',
  413: '文件过大',
  500: '服务器内部错误',
  502: '网关错误',
  503: '服务不可用',
  504: '网关超时'
}

/**
 * 处理HTTP错误
 * @param {Error} error - 错误对象
 * @param {Object} options - 配置选项
 */
export function handleHttpError(error, options = {}) {
  const { 
    showMessage = true, 
    showConfirm = false,
    onConfirm = null,
    customMessage = null
  } = options

  if (!error) return

  // 获取状态码和错误信息
  const status = error.response?.status
  const message = customMessage || error.response?.data?.message || error.message || '未知错误'

  // 根据状态码处理
  switch (status) {
    case 401:
      if (showMessage) {
        ElMessage.error('登录已过期，请重新登录')
      }
      // 清除本地存储并跳转登录
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userRole')
      localStorage.removeItem('username')
      window.location.href = '/login'
      break

    case 403:
      if (showMessage) {
        ElMessage.error('没有权限执行此操作')
      }
      break

    case 404:
      if (showMessage) {
        ElMessage.error('请求的资源不存在')
      }
      break

    case 413:
      if (showMessage) {
        ElMessage.error('文件大小超过限制')
      }
      break

    case 500:
      if (showMessage) {
        ElMessage.error('服务器内部错误')
      }
      break

    default:
      if (showMessage) {
        ElMessage.error(errorMessageMap[status] || message)
      }
  }

  // 如果需要确认对话框
  if (showConfirm && onConfirm) {
    ElMessageBox.confirm(message, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      onConfirm()
    }).catch(() => {})
  }

  // 记录错误日志
  console.error('HTTP Error:', {
    status,
    message,
    url: error.config?.url,
    method: error.config?.method,
    timestamp: new Date().toISOString()
  })

  return Promise.reject(error)
}

/**
 * 处理业务错误
 * @param {Error} error - 错误对象
 * @param {Object} options - 配置选项
 */
export function handleBusinessError(error, options = {}) {
  const { showMessage = true, customMessage = null } = options
  
  if (!error) return

  const message = customMessage || error.message || '操作失败'
  
  if (showMessage) {
    ElMessage.error(message)
  }

  console.error('Business Error:', {
    message,
    timestamp: new Date().toISOString()
  })

  return Promise.reject(error)
}

/**
 * 显示加载状态
 * @param {String} text - 加载文本
 * @returns {Object} loading实例
 */
export function showLoading(text = '加载中...') {
  return ElLoading.service({
    lock: true,
    text,
    background: 'rgba(0, 0, 0, 0.7)'
  })
}

/**
 * 隐藏加载状态
 * @param {Object} loadingInstance - loading实例
 */
export function hideLoading(loadingInstance) {
  if (loadingInstance) {
    loadingInstance.close()
  }
}

/**
 * 异步操作包装器（自动处理loading和错误）
 * @param {Function} asyncFn - 异步函数
 * @param {Object} options - 配置选项
 * @returns {Promise}
 */
export async function withLoading(asyncFn, options = {}) {
  const {
    loadingText = '加载中...',
    successMessage = null,
    errorMessage = null,
    showError = true,
    showSuccess = false
  } = options

  let loadingInstance = null
  
  try {
    // 显示loading
    if (!options.skipLoading) {
      loadingInstance = showLoading(loadingText)
    }

    // 执行异步操作
    const result = await asyncFn()

    // 隐藏loading
    if (loadingInstance) {
      hideLoading(loadingInstance)
    }

    // 显示成功消息
    if (showSuccess && successMessage) {
      ElMessage.success(successMessage)
    }

    return result
  } catch (error) {
    // 隐藏loading
    if (loadingInstance) {
      hideLoading(loadingInstance)
    }

    // 处理错误
    if (error.response) {
      handleHttpError(error, { showMessage: showError, customMessage: errorMessage })
    } else {
      handleBusinessError(error, { showMessage: showError, customMessage: errorMessage })
    }

    throw error
  }
}

/**
 * 确认对话框
 * @param {String} message - 确认消息
 * @param {String} title - 标题
 * @param {Object} options - 配置选项
 * @returns {Promise}
 */
export function showConfirm(message, title = '提示', options = {}) {
  const {
    confirmButtonText = '确定',
    cancelButtonText = '取消',
    type = 'warning',
    dangerouslyUseHTMLString = false
  } = options

  return ElMessageBox.confirm(message, title, {
    confirmButtonText,
    cancelButtonText,
    type,
    dangerouslyUseHTMLString
  })
}

/**
 * 成功提示
 * @param {String} message - 成功消息
 */
export function showSuccess(message = '操作成功') {
  ElMessage.success(message)
}

/**
 * 警告提示
 * @param {String} message - 警告消息
 */
export function showWarning(message = '警告') {
  ElMessage.warning(message)
}

/**
 * 信息提示
 * @param {String} message - 信息消息
 */
export function showInfo(message = '提示') {
  ElMessage.info(message)
}
