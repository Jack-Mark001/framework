import request from '@/utils/request'

/**
 * 获取用户统计数据
 */
export function getUserStats(userId) {
  return request({
    url: '/stats/user-stats',
    method: 'get',
    params: { userId }
  })
}
