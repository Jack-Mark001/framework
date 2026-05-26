import request from '@/utils/request'

// 获取文档统计数据
export function getDocumentStatistics() {
  return request({
    url: '/analytics/document-stats',
    method: 'get'
  })
}

// 获取用户活跃度统计
export function getUserActivityStatistics() {
  return request({
    url: '/analytics/user-activity',
    method: 'get'
  })
}

// 获取每日上传量统计
export function getDailyUploadStatistics() {
  return request({
    url: '/analytics/daily-uploads',
    method: 'get'
  })
}

// 获取用户活跃度按天统计
export function getUserActivityByDay() {
  return request({
    url: '/analytics/user-activity-by-day',
    method: 'get'
  })
}
