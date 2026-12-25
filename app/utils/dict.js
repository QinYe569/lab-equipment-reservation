// 页面里重复用到的状态文案与格式化都放这里，避免每个页面各写一份

export function equipmentStatusText(status) {
  const map = {
    AVAILABLE: '可预约',
    MAINTENANCE: '维护中',
    RETIRED: '已报废'
  }
  return map[status] || status
}

export function reservationStatusText(status) {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

// 日期补零：2026-1-5 → 2026-01-05
export function pad(num) {
  return num < 10 ? '0' + num : '' + num
}

// 把 Date 格式化为 yyyy-MM-dd，日期选择器要这个格式
export function formatDate(d) {
  return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
}
