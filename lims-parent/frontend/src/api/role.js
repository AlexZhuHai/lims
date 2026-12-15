import request from './request'

export function getRoleList(params) {
  return request.get('/sys/role', { params })
}

export function getAllRoles() {
  return request.get('/sys/role/all')
}

export function getRoleById(id) {
  return request.get(`/sys/role/${id}`)
}

export function createRole(data) {
  return request.post('/sys/role', data)
}

export function updateRole(id, data) {
  return request.put(`/sys/role/${id}`, data)
}

export function deleteRole(id) {
  return request.delete(`/sys/role/${id}`)
}

export function getRoleMenus(id) {
  return request.get(`/sys/role/${id}/menus`)
}

export function assignRoleMenus(id, menuIds) {
  return request.put(`/sys/role/${id}/menus`, menuIds)
}