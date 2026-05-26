import request from '@/utils/request'

// 创建文件夹
export function createFolder(data) {
  return request({
    url: '/folder',
    method: 'post',
    data
  })
}

// 获取文件夹列表
export function getFolderList(userId, parentId) {
  return request({
    url: '/folder/list',
    method: 'get',
    params: { userId, parentId }
  })
}

// 重命名文件夹
export function renameFolder(folderId, name) {
  return request({
    url: `/folder/${folderId}/rename`,
    method: 'put',
    params: { name }
  })
}

// 删除文件夹
export function deleteFolder(folderId) {
  return request({
    url: `/folder/${folderId}`,
    method: 'delete'
  })
}

// 移动文件夹
export function moveFolder(folderId, newParentId) {
  return request({
    url: `/folder/${folderId}/move`,
    method: 'put',
    params: { newParentId }
  })
}
