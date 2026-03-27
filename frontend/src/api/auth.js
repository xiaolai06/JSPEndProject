import request from '../utils/request'

/** 注册 */
export function registerApi(payload) {
  return request.post('/auth/register', payload)
}

/** 登录 */
export function loginApi(payload) {
  return request.post('/auth/login', payload)
}

export function saveToken(token) {
  localStorage.setItem('token', token)
}

export function clearToken() {
  localStorage.removeItem('token')
}

export function getToken() {
  return localStorage.getItem('token') || ''
}
