import { request } from '../common/request.js'

// 设备分页 + 条件查询，params 里可以有 page / size / keyword / labId / status
export function listEquipments(params) {
  return request({ url: '/api/equipments', method: 'GET', data: params })
}

export function getEquipment(id) {
  return request({ url: '/api/equipments/' + id, method: 'GET' })
}

export function createEquipment(data) {
  return request({ url: '/api/equipments', method: 'POST', data })
}

export function updateEquipment(id, data) {
  return request({ url: '/api/equipments/' + id, method: 'PUT', data })
}

export function deleteEquipment(id) {
  return request({ url: '/api/equipments/' + id, method: 'DELETE' })
}
