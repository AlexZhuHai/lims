import request from './request'

export function loginApi(username, password) {
  return request.post('/auth/login', { username, password })
}

export function logoutApi() {
  return request.post('/auth/logout')
}

export function getUserInfoApi() {
  return request.get('/auth/userinfo')
}

export function getCurrentMenusApi() {
  return request.get('/auth/menus')
}