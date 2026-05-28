import request from '@/utils/request'

/**
 * 上传文档
 */
export function uploadDocument(data) {
  const formData = new FormData()
  formData.append('file', data.file)
  formData.append('title', data.title)
  if (data.description) {
    formData.append('description', data.description)
  }
  if (data.category) {
    formData.append('category', data.category)
  }
  if (data.folderId != null && data.folderId !== '' && Number(data.folderId) > 0) {
    formData.append('folderId', String(data.folderId))
  }
  if (data.authorId) {
    formData.append('authorId', data.authorId)
  }
  if (data.authorName) {
    formData.append('authorName', data.authorName)
  }
  
  // 勿手动设置 Content-Type：multipart 必须由浏览器自动带 boundary，否则后端解析失败易 500
  return request({
    url: '/document/upload',
    method: 'post',
    data: formData
  })
}

/**
 * 通义千问智能分析（服务端调用 DashScope；密钥由后端进程的环境变量 DEEPSEEK / deepseek / DASHSCOPE_API_KEY 提供）
 */
export function analyzeDocument(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/document/ai-analyze',
    method: 'post',
    data: formData,
    timeout: 120000
  })
}

/**
 * 下载或拉取文件流（blob）
 * @param id 文档 id
 * @param {{ preview?: boolean }} options preview=true 时为在线预览/静默读取：inline、不计下载次数
 */
export function downloadDocument(id, options = {}) {
  const preview = !!options.preview
  return request({
    url: `/document/download/${id}`,
    method: 'get',
    responseType: 'blob',
    params: preview ? { preview: true } : {},
    skipErrorHandler: true
  })
}

/**
 * 获取文档列表
 */
export function getDocumentList(params) {
  return request({
    url: '/document/list',
    method: 'get',
    params
  })
}

/**
 * 分页查询文档
 */
export function getDocumentPage(params) {
  return request({
    url: '/document/page',
    method: 'get',
    params
  })
}

/**
 * 获取文档详情
 */
export function getDocumentById(id) {
  return request({
    url: `/document/${id}`,
    method: 'get'
  })
}

/**
 * 更新文档信息
 */
export function updateDocument(data) {
  return request({
    url: '/document',
    method: 'put',
    data
  })
}

/**
 * 删除文档
 */
export function deleteDocument(id) {
  return request({
    url: `/document/${id}`,
    method: 'delete'
  })
}

/**
 * 提交审核
 */
export function submitForAudit(id, userId, userName) {
  return request({
    url: `/document/${id}/submit`,
    method: 'post',
    params: { userId, userName }
  })
}

/**
 * 审核通过
 */
export function approveDocument(id) {
  return request({
    url: `/document/${id}/approve`,
    method: 'post'
  })
}

/**
 * 审核拒绝
 */
export function rejectDocument(id, comment) {
  return request({
    url: `/document/${id}/reject`,
    method: 'post',
    params: { comment }
  })
}

/**
 * 全文搜索文档
 */
export function searchDocuments(params) {
  return request({
    url: '/search/documents',
    method: 'get',
    params
  })
}

/**
 * 获取搜索建议
 */
export function getSearchSuggestions(keyword) {
  return request({
    url: '/search/suggestions',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 获取文档内容（在线阅读正文）
 */
export function getDocumentContent(documentId) {
  return request({
    url: `/document/content/${documentId}`,
    method: 'get'
  })
}

/**
 * 保存文档内容（在线保存正文）
 */
export function saveDocumentContent(data) {
  return request({
    url: '/document/content',
    method: 'post',
    data
  })
}
