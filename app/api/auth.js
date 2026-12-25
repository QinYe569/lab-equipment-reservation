import { request } from '../common/request.js'

// 登录：返回体里的 data 是 { token, userId, nickname, role }
export function login(data) {
  return request({ url: '/api/auth/login', method: 'POST', data })
}

// 退出登录：后端把 token 从内存 Map 里删掉
export function logout() {
  return request({ url: '/api/auth/logout', method: 'POST' })
}

// 当前登录用户
export function me() {
  return request({ url: '/api/auth/me', method: 'GET' })
}

// 更新头像：只传上传接口返回的相对路径
export function updateAvatar(avatar) {
  return request({ url: '/api/auth/avatar', method: 'PUT', data: { avatar } })
}
