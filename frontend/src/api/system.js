import request from '@/utils/request'

/** 当前登录用户可读：系统名称、公告等 */
export function getSystemBasic() {
  return request({
    url: '/system/basic',
    method: 'get'
  })
}

/** 管理员更新基础配置 */
export function updateAdminSystemBasic(data) {
  return request({
    url: '/admin/system/basic',
    method: 'put',
    data
  })
}
