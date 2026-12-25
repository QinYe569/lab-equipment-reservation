import { request } from '../common/request.js'

// F17 按年级获取实验推荐；大模型不可用时后端会降级为本地规则，此时 source 为 RULE
export function getRecommend(grade) {
  return request({ url: '/api/recommend', method: 'GET', data: { grade } })
}
