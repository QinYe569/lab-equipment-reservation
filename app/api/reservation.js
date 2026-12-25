import { request } from '../common/request.js'

// 提交预约：data 为 { equipmentId, startTime, endTime, purpose }
export function createReservation(data) {
  return request({ url: '/api/reservations', method: 'POST', data })
}

// 我的预约（分页 + 可选 status）
export function listMyReservations(params) {
  return request({ url: '/api/reservations/my', method: 'GET', data: params })
}

export function getReservation(id) {
  return request({ url: '/api/reservations/' + id, method: 'GET' })
}

export function cancelReservation(id) {
  return request({ url: '/api/reservations/' + id + '/cancel', method: 'PUT' })
}

// 管理员：全部预约（分页 + 可选 status）
export function listAllReservations(params) {
  return request({ url: '/api/reservations', method: 'GET', data: params })
}

// 管理员：审核，status 只能是 APPROVED 或 REJECTED
export function auditReservation(id, status) {
  return request({ url: '/api/reservations/' + id + '/audit', method: 'PUT', data: { status } })
}
