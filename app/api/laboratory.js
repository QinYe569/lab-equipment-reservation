import { request } from '../common/request.js'

// 实验室列表，给筛选下拉和设备表单用
export function listLaboratories() {
  return request({ url: '/api/laboratories', method: 'GET' })
}
