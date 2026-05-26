/**
 * 文档与当前登录用户相关的权限判断（与后端 author / admin 规则对齐）
 */

export function isAdminUser(userInfo) {
  if (!userInfo) return false
  return String(userInfo.role || '').toLowerCase() === 'admin'
}

export function isDocumentAuthor(doc, userInfo) {
  if (!doc || userInfo == null || userInfo.id == null) return false
  const uid = Number(userInfo.id)
  const aid = doc.authorId != null ? Number(doc.authorId) : NaN
  return Number.isFinite(uid) && Number.isFinite(aid) && uid === aid
}

/** 删除：仅作者或系统管理员（与后端 validateDocumentAuthor 一致） */
export function canDeleteDocument(doc, userInfo) {
  return isAdminUser(userInfo) || isDocumentAuthor(doc, userInfo)
}

/** 提交审核等作者专属操作 */
export function canActAsDocumentAuthor(doc, userInfo) {
  return isAdminUser(userInfo) || isDocumentAuthor(doc, userInfo)
}
