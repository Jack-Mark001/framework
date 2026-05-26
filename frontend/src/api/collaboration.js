import request from '@/utils/request'

// 加入协同编辑会话
export function joinSession(data) {
  return request({
    url: '/collaboration/join',
    method: 'post',
    data
  })
}

// 离开协同编辑会话
export function leaveSession(sessionId) {
  return request({
    url: '/collaboration/leave',
    method: 'post',
    params: { sessionId }
  })
}

// 获取活跃编辑者列表
export function getActiveEditors(documentId) {
  return request({
    url: `/collaboration/editors/${documentId}`,
    method: 'get'
  })
}

// 心跳更新
export function heartbeat(sessionId) {
  return request({
    url: '/collaboration/heartbeat',
    method: 'post',
    params: { sessionId }
  })
}

// 获取文档内容
export function getDocumentContent(documentId) {
  return request({
    url: `/document/content/${documentId}`,
    method: 'get'
  })
}

// 保存文档内容
export function saveDocumentContent(data) {
  return request({
    url: '/document/content',
    method: 'post',
    data
  })
}
