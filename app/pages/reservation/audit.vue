<template>
  <view class="page">
    <view class="hero">
      <view class="hero-deco deco-1"></view>
      <view class="hero-deco deco-2"></view>
      <text class="hero-title">预约审核</text>
      <text class="hero-sub">审核学生提交的设备预约，通过后学生即可按时使用</text>

      <view class="stats">
        <view class="stat">
          <text class="stat-num">{{ totalElements }}</text>
          <text class="stat-label">当前筛选</text>
        </view>
        <view class="stat-split"></view>
        <view class="stat">
          <text class="stat-num">{{ items.length }}</text>
          <text class="stat-label">本页记录</text>
        </view>
        <view class="stat-split"></view>
        <view class="stat">
          <text class="stat-num">{{ page + 1 }}</text>
          <text class="stat-label">当前页</text>
        </view>
      </view>
    </view>

    <view class="filter">
      <view class="filter-head">
        <view class="filter-bar"></view>
        <text class="filter-title">按状态筛选</text>
      </view>
      <view class="chips">
        <view
          v-for="item in statusOptions"
          :key="item.value"
          class="chip"
          :class="{ 'chip-active': status === item.value }"
          @click="changeStatus(item.value)">
          {{ item.label }}
        </view>
      </view>
    </view>

    <view class="list">
      <state-view
        v-if="loading || error || empty"
        :loading="loading"
        :error="error"
        :empty="empty"
        empty-text="当前没有需要处理的预约"
        @retry="load" />

      <view v-else>
        <view v-for="item in items" :key="item.id" class="card">
          <view class="accent" :class="'accent-' + item.status"></view>

          <view class="card-head">
            <text class="equip">{{ item.equipment ? item.equipment.name : '设备已删除' }}</text>
            <text class="tag" :class="'tag-' + item.status">{{ statusText(item.status) }}</text>
          </view>

          <view class="meta-row">
            <view class="meta-dot"></view>
            <text class="meta-text">申请人：{{ item.user ? item.user.nickname : '-' }}</text>
            <text class="meta-divider">|</text>
            <text class="meta-text">{{ item.equipment && item.equipment.lab ? item.equipment.lab.name : '实验室未知' }}</text>
          </view>

          <view class="time-box">
            <view class="time-item">
              <text class="time-label">开始</text>
              <text class="time-value">{{ item.startTime }}</text>
            </view>
            <text class="time-arrow">→</text>
            <view class="time-item">
              <text class="time-label">结束</text>
              <text class="time-value">{{ item.endTime }}</text>
            </view>
          </view>

          <view class="purpose-row">
            <text class="purpose-label">用途</text>
            <text class="purpose">{{ item.purpose }}</text>
          </view>

          <view v-if="item.status === 'PENDING'" class="actions">
            <button
              class="btn approve"
              :disabled="auditingId === item.id"
              @click="audit(item, 'APPROVED')">
              通过
            </button>
            <button
              class="btn reject"
              :disabled="auditingId === item.id"
              @click="audit(item, 'REJECTED')">
              驳回
            </button>
          </view>
          <view v-else class="done-row">
            <text class="done-text">该预约已处理，无需再次审核</text>
            <text class="more" @click="goDetail(item.id)">查看详情 ›</text>
          </view>
        </view>

        <view class="pager">
          <button class="pager-btn" size="mini" :disabled="page <= 0" @click="prevPage">上一页</button>
          <text class="pager-text">第 {{ page + 1 }} / {{ totalPages }} 页 · 共 {{ totalElements }} 条</text>
          <button class="pager-btn" size="mini" :disabled="page >= totalPages - 1" @click="nextPage">下一页</button>
        </view>
      </view>
    </view>

    <view class="footer-tip">
      <view class="footer-dot"></view>
      <text class="footer-text">通过前系统会再校验一次时段冲突，避免重复占用</text>
    </view>
  </view>
</template>

<script>
import { listAllReservations, auditReservation } from '../../api/reservation.js'
import { TOKEN_KEY, CURRENT_USER_KEY, PAGE_SIZE } from '../../common/config.js'
import { reservationStatusText } from '../../utils/dict.js'

export default {
  data() {
    return {
      status: 'PENDING',
      statusOptions: [
        { label: '待审核', value: 'PENDING' },
        { label: '全部', value: '' },
        { label: '已通过', value: 'APPROVED' },
        { label: '已驳回', value: 'REJECTED' },
        { label: '已取消', value: 'CANCELLED' }
      ],
      items: [],
      loading: false,
      error: '',
      auditingId: null,
      page: 0,
      totalPages: 0,
      totalElements: 0
    }
  },
  computed: {
    empty() {
      return this.items.length === 0
    }
  },
  onShow() {
    if (!uni.getStorageSync(TOKEN_KEY)) {
      uni.reLaunch({ url: '/pages/login/login' })
      return
    }
    const user = uni.getStorageSync(CURRENT_USER_KEY) || {}
    if (user.role !== 'ADMIN') {
      uni.showToast({ title: '仅管理员可审核预约', icon: 'none' })
      setTimeout(() => uni.navigateBack({ delta: 1 }), 800)
      return
    }
    this.load()
  },
  methods: {
    statusText(status) {
      return reservationStatusText(status)
    },
    async load() {
      this.loading = true
      this.error = ''
      const params = { page: this.page, size: PAGE_SIZE }
      if (this.status !== '') {
        params.status = this.status
      }
      try {
        const body = await listAllReservations(params)
        this.loading = false
        if (body.code === 0) {
          this.items = body.data.content
          this.totalPages = body.data.totalPages
          this.totalElements = body.data.totalElements
        } else {
          this.error = body.message
        }
      } catch (e) {
        this.loading = false
        this.error = '连不上后端，请检查网络或 BASE_URL'
      }
    },
    changeStatus(value) {
      this.status = value
      this.page = 0
      this.load()
    },
    prevPage() {
      if (this.page > 0) {
        this.page = this.page - 1
        this.load()
      }
    },
    nextPage() {
      if (this.page < this.totalPages - 1) {
        this.page = this.page + 1
        this.load()
      }
    },
    goDetail(id) {
      uni.navigateTo({ url: '/pages/reservation/detail?id=' + id })
    },
    // 审核：status 只能是 APPROVED 或 REJECTED，且只有 PENDING 的记录能审
    audit(item, status) {
      if (this.auditingId) {
        return
      }
      const isApprove = status === 'APPROVED'
      uni.showModal({
        title: isApprove ? '审核通过' : '驳回预约',
        content: isApprove
          ? '通过后「' + (item.user ? item.user.nickname : '该学生') + '」即可按时使用该设备，确定通过吗？'
          : '驳回后该预约将变为已驳回状态，确定驳回吗？',
        success: async (res) => {
          if (!res.confirm) {
            return
          }
          this.auditingId = item.id
          try {
            const body = await auditReservation(item.id, status)
            this.auditingId = null
            if (body.code === 0) {
              uni.showToast({ title: isApprove ? '已通过' : '已驳回', icon: 'success' })
              this.load()
            } else {
              // 时段冲突等业务错误由后端返回 code 400
              uni.showModal({ title: '审核失败', content: body.message, showCancel: false })
            }
          } catch (e) {
            this.auditingId = null
            uni.showToast({ title: '连不上后端', icon: 'none' })
          }
        }
      })
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  background: #F6F7FB;
  padding-bottom: 40rpx;
}

.hero {
  position: relative;
  padding: 44rpx 32rpx 88rpx;
  background: linear-gradient(160deg, #EAF7F1 0%, #F1F7FD 58%, #F6F7FB 100%);
  overflow: hidden;
}
.hero-deco {
  position: absolute;
  border-radius: 50%;
}
.deco-1 {
  width: 300rpx;
  height: 300rpx;
  right: -100rpx;
  top: -120rpx;
  background: radial-gradient(circle at 40% 40%, rgba(169, 223, 201, 0.5), rgba(169, 223, 201, 0));
}
.deco-2 {
  width: 200rpx;
  height: 200rpx;
  left: -70rpx;
  bottom: -50rpx;
  background: radial-gradient(circle at 50% 50%, rgba(168, 190, 248, 0.24), rgba(168, 190, 248, 0));
}
.hero-title {
  position: relative;
  display: block;
  font-size: 42rpx;
  font-weight: 600;
  color: #2E3440;
  letter-spacing: 1rpx;
}
.hero-sub {
  position: relative;
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #8A94A6;
  line-height: 34rpx;
}
.stats {
  position: relative;
  display: flex;
  align-items: center;
  margin-top: 30rpx;
  padding: 22rpx 0;
  background: rgba(255, 255, 255, 0.75);
  border: 1rpx solid #E6EAF3;
  border-radius: 20rpx;
}
.stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stat-num {
  font-size: 34rpx;
  font-weight: 600;
  color: #5FAF8C;
}
.stat-label {
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #8A94A6;
}
.stat-split {
  width: 1rpx;
  height: 40rpx;
  background: #E6EAF3;
}

.filter {
  position: relative;
  margin: -56rpx 24rpx 0;
  padding: 22rpx 24rpx 8rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 10rpx 30rpx rgba(124, 155, 245, 0.12);
}
.filter-head {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}
.filter-bar {
  width: 6rpx;
  height: 24rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: #A9DFC9;
}
.filter-title {
  font-size: 26rpx;
  font-weight: 600;
  color: #2E3440;
}
.chips {
  display: flex;
  flex-wrap: wrap;
}
.chip {
  padding: 8rpx 24rpx;
  margin: 0 14rpx 16rpx 0;
  font-size: 24rpx;
  color: #5C6678;
  background: #F6F7FB;
  border-radius: 24rpx;
}
.chip-active {
  color: #ffffff;
  background: linear-gradient(135deg, #A9DFC9 0%, #7FC8A9 100%);
  box-shadow: 0 6rpx 14rpx rgba(127, 200, 169, 0.28);
}

.list {
  padding: 24rpx 24rpx 0;
}
.card {
  position: relative;
  padding: 24rpx 24rpx 20rpx 32rpx;
  margin-bottom: 20rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
  overflow: hidden;
}
.accent {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 8rpx;
}
.accent-PENDING {
  background: linear-gradient(180deg, #F6D9B0 0%, #EFC488 100%);
}
.accent-APPROVED {
  background: linear-gradient(180deg, #A9DFC9 0%, #7FC8A9 100%);
}
.accent-REJECTED {
  background: linear-gradient(180deg, #F3BDBD 0%, #EB9A9A 100%);
}
.accent-CANCELLED {
  background: linear-gradient(180deg, #D3D8E2 0%, #C3C9D4 100%);
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}
.equip {
  flex: 1;
  margin-right: 12rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: #2E3440;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.tag {
  flex-shrink: 0;
  font-size: 22rpx;
  padding: 4rpx 14rpx;
  border-radius: 20rpx;
}
.tag-PENDING {
  color: #C99A56;
  background: #FDF4E7;
}
.tag-APPROVED {
  color: #5FAF8C;
  background: #EAF7F1;
}
.tag-REJECTED {
  color: #D98080;
  background: #FDEDED;
}
.tag-CANCELLED {
  color: #8A94A6;
  background: #F4F5F8;
}
.meta-row {
  display: flex;
  align-items: center;
  margin-bottom: 14rpx;
}
.meta-dot {
  flex-shrink: 0;
  width: 10rpx;
  height: 10rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #A9DFC9;
}
.meta-text {
  font-size: 24rpx;
  color: #8A94A6;
}
.meta-divider {
  margin: 0 12rpx;
  font-size: 20rpx;
  color: #D5DBE8;
}
.time-box {
  display: flex;
  align-items: center;
  padding: 16rpx 18rpx;
  background: #F8FAFE;
  border-radius: 16rpx;
}
.time-item {
  flex: 1;
}
.time-label {
  display: block;
  font-size: 20rpx;
  color: #A9B0BD;
}
.time-value {
  display: block;
  margin-top: 4rpx;
  font-size: 23rpx;
  color: #2E3440;
}
.time-arrow {
  flex-shrink: 0;
  margin: 0 14rpx;
  font-size: 24rpx;
  color: #C3CDE4;
}
.purpose-row {
  display: flex;
  align-items: center;
  margin-top: 14rpx;
}
.purpose-label {
  flex-shrink: 0;
  margin-right: 12rpx;
  padding: 2rpx 12rpx;
  font-size: 20rpx;
  color: #8A94A6;
  background: #F4F6FC;
  border-radius: 10rpx;
}
.purpose {
  flex: 1;
  font-size: 24rpx;
  color: #5C6678;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.actions {
  display: flex;
  margin-top: 20rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #F3F5FB;
}
.btn {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 28rpx;
  border-radius: 16rpx;
}
.approve {
  margin-right: 20rpx;
  background: linear-gradient(135deg, #A9DFC9 0%, #7FC8A9 100%);
  color: #ffffff;
  box-shadow: 0 8rpx 18rpx rgba(127, 200, 169, 0.24);
}
.reject {
  background: #ffffff;
  color: #D98080;
  border: 1rpx solid #F3D6D6;
}
.done-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #F3F5FB;
}
.done-text {
  font-size: 22rpx;
  color: #A9B0BD;
}
.more {
  font-size: 22rpx;
  color: #7C9BF5;
}
.pager {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16rpx;
  padding: 18rpx 20rpx;
  background: #ffffff;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 14rpx rgba(124, 155, 245, 0.08);
}
.pager-btn {
  height: 56rpx;
  line-height: 56rpx;
  padding: 0 24rpx;
  background: #F4F6FC;
  color: #5C79D9;
  font-size: 22rpx;
  border: 1rpx solid #E6EAF3;
  border-radius: 28rpx;
}
.pager-text {
  font-size: 22rpx;
  color: #8A94A6;
}
.footer-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 30rpx;
  padding: 0 40rpx;
}
.footer-dot {
  flex-shrink: 0;
  width: 8rpx;
  height: 8rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #C9D4EC;
}
.footer-text {
  font-size: 22rpx;
  color: #B6BCC7;
}
</style>
