import request from './request'

export function getAuditLogList(params) {
  return request.get('/sys/audit-log', { params })
}