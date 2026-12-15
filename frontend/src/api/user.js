import request from './request'

// User APIs
export function getUserList(params) {
  return request.get('/sys/user', { params })
}

export function getUserById(id) {
  return request.get(`/sys/user/${id}`)
}

export function createUser(data) {
  return request.post('/sys/user', data)
}

export function updateUser(id, data) {
  return request.put(`/sys/user/${id}`, data)
}

export function deleteUser(id) {
  return request.delete(`/sys/user/${id}`)
}

export function getUserRoles(id) {
  return request.get(`/sys/user/${id}/roles`)
}

export function assignUserRoles(id, roleIds) {
  return request.put(`/sys/user/${id}/roles`, roleIds)
}