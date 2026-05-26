import request from '@/utils/request'

// 创建讨论主题
export function createTopic(data) {
  return request({
    url: '/discussion/topic',
    method: 'post',
    data
  })
}

// 分页查询讨论主题
export function pageTopics(params) {
  return request({
    url: '/discussion/topic/page',
    method: 'get',
    params
  })
}

/** 最新文档评论动态（讨论区首页） */
export function getRecentDocumentComments(params) {
  return request({
    url: '/discussion/feed/document-comments',
    method: 'get',
    params
  })
}

// 获取主题详情
export function getTopic(id, options = {}) {
  const recordView = options.recordView === undefined ? true : options.recordView
  return request({
    url: `/discussion/topic/${id}`,
    method: 'get',
    params: { recordView }
  })
}

// 删除讨论主题（发起人或管理员）
export function deleteTopic(id) {
  return request({
    url: `/discussion/topic/${id}`,
    method: 'delete'
  })
}

// 发表评论
export function addComment(data) {
  return request({
    url: '/discussion/comment',
    method: 'post',
    data
  })
}

// 获取评论列表
export function getComments(topicId) {
  return request({
    url: `/discussion/comment/list/${topicId}`,
    method: 'get'
  })
}

// 获取文档的评论列表
export function getDocumentComments(documentId) {
  return request({
    url: `/discussion/comment/document/${documentId}`,
    method: 'get'
  })
}

// 对文档发表评论
export function addDocumentComment(data) {
  return request({
    url: '/discussion/comment',
    method: 'post',
    data
  })
}

// 删除评论
export function deleteComment(id) {
  return request({
    url: `/discussion/comment/${id}`,
    method: 'delete'
  })
}
