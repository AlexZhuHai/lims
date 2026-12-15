import request from './request'

export function getMenuTree() {
  return request.get('/sys/menu/tree')
}

export function getMenuById(id) {
  return request.get(`/sys/menu/${id}`)
}

export function createMenu(data) {
  return request.post('/sys/menu', data)
}

export function updateMenu(id, data) {
  return request.put(`/sys/menu/${id}`, data)
}

export function deleteMenu(id) {
  return request.delete(`/sys/menu/${id}`)
}