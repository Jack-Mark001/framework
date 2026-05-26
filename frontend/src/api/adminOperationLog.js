import request from '@/utils/request'

/**
 * 管理员：分页查询系统操作日志（全站用户，普通用户无此接口权限）
 */
export function getOperationLogPage(params) {
  return request({
    url: '/admin/operation-logs/page',
    method: 'get',
    params
  })
}
