import request from '@/utils/request'

/**
 * 个人中心API
 */

// 获取用户资料
export function getUserProfile(userId) {
  return request({
    url: '/profile/me',
    method: 'get',
    params: { userId }
  })
}

// 更新用户资料
export function updateUserProfile(data) {
  return request({
    url: '/profile/me',
    method: 'put',
    data
  })
}

// 上传头像
export function uploadAvatar(userId, file) {
  const formData = new FormData()
  formData.append('userId', userId)
  formData.append('file', file)
  
  return request({
    url: '/profile/avatar',
    method: 'post',
    data: formData
  })
}

// 修改密码
export function changePassword(userId, oldPassword, newPassword) {
  return request({
    url: '/profile/change-password',
    method: 'post',
    params: { userId, oldPassword, newPassword }
  })
}

// 生成密码重置令牌
export function generateResetToken(userId) {
  return request({
    url: '/profile/reset-token',
    method: 'post',
    params: { userId }
  })
}

// 重置密码
export function resetPassword(token, newPassword) {
  return request({
    url: '/profile/reset-password',
    method: 'post',
    params: { token, newPassword }
  })
}

// 获取消息列表
export function getMessages(userId, current = 1, size = 10, isRead = null) {
  return request({
    url: '/profile/messages',
    method: 'get',
    params: { userId, current, size, isRead }
  })
}

// 获取未读消息数量
export function getUnreadCount(userId) {
  return request({
    url: '/profile/messages/unread-count',
    method: 'get',
    params: { userId }
  })
}

// 标记消息已读
export function markMessageAsRead(messageId, userId) {
  return request({
    url: `/profile/messages/${messageId}/read`,
    method: 'post',
    params: { userId }
  })
}

// 全部标记已读
export function markAllMessagesAsRead(userId) {
  return request({
    url: '/profile/messages/read-all',
    method: 'post',
    params: { userId }
  })
}

// 删除消息
export function deleteMessage(messageId, userId) {
  return request({
    url: `/profile/messages/${messageId}`,
    method: 'delete',
    params: { userId }
  })
}
