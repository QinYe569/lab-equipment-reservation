<template>
  <view class="page">
    <state-view
      v-if="loading || error"
      :loading="loading"
      :error="error"
      @retry="load" />

    <view v-else>
      <view class="hero">
        <image v-if="equipment.imagePath" class="hero-img" :src="imageUrl" mode="aspectFill" />
        <view v-else class="hero-img hero-empty">
          <view class="hero-glyph">
            <view class="glyph-bar bar-1"></view>
            <view class="glyph-bar bar-2"></view>
            <view class="glyph-bar bar-3"></view>
          </view>
          <text class="hero-empty-text">暂无设备图片</text>
        </view>
      </view>

      <view class="head-card">
        <view class="head-top">
          <text class="name">{{ equipment.name }}</text>
          <text class="status" :class="'status-' + equipment.status">{{ statusText }}</text>
        </view>
        <text class="code">设备编号 {{ equipment.code }}</text>
        <view class="quick">
          <view class="quick-item">
            <text class="quick-num">{{ equipment.lab ? equipment.lab.name : '未分配' }}</text>
            <text class="quick-label">所属实验室</text>
          </view>
          <view class="quick-split"></view>
          <view class="quick-item">
            <text class="quick-num">{{ equipment.lab ? equipment.lab.capacity + ' 人' : '-' }}</text>
            <text class="quick-label">可容纳人数</text>
          </view>
          <view class="quick-split"></view>
          <view class="quick-item">
            <text class="quick-num">{{ equipment.lab ? equipment.lab.location : '-' }}</text>
            <text class="quick-label">位置</text>
          </view>
        </view>
      </view>

      <view class="card">
        <view class="card-head">
          <view class="card-bar"></view>
          <text class="card-title">基础信息</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">设备编号</text>
          </view>
          <text class="value">{{ equipment.code }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">所属实验室</text>
          </view>
          <text class="value">{{ equipment.lab ? equipment.lab.name : '未分配' }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">实验室位置</text>
          </view>
          <text class="value">{{ equipment.lab ? equipment.lab.location : '-' }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">可容纳人数</text>
          </view>
          <text class="value">{{ equipment.lab ? equipment.lab.capacity + ' 人' : '-' }}</text>
        </view>
        <view class="row last">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">录入时间</text>
          </view>
          <text class="value">{{ equipment.createdAt }}</text>
        </view>
      </view>

      <view class="card">
        <view class="card-head">
          <view class="card-bar"></view>
          <text class="card-title">设备说明</text>
        </view>
        <text class="desc">{{ equipment.description || '暂无说明' }}</text>
      </view>

      <view class="card">
        <view class="card-head">
          <view class="card-bar bar-amber"></view>
          <text class="card-title">预约须知</text>
        </view>
        <view class="notice">
          <view class="notice-index">1</view>
          <text class="notice-text">提交预约后需等待管理员审核，通过后方可使用设备</text>
        </view>
        <view class="notice">
          <view class="notice-index">2</view>
          <text class="notice-text">同一时段不可重复预约，请合理规划使用时间</text>
        </view>
        <view class="notice last">
          <view class="notice-index">3</view>
          <text class="notice-text">开始时间之前可在「我的预约」中取消本次预约</text>
        </view>
      </view>

      <view class="actions">
        <button class="btn primary" :disabled="equipment.status !== 'AVAILABLE'" @click="goReserve">
          {{ equipment.status === 'AVAILABLE' ? '预约该设备' : '当前不可预约' }}
        </button>
        <view v-if="isAdmin" class="admin-actions">
          <button class="btn ghost" @click="goEdit">编辑设备</button>
          <button class="btn danger" @click="remove">删除设备</button>
        </view>
      </view>

      <text class="footer">设备信息由实验室管理员维护</text>
    </view>
  </view>
</template>

<script>
import { getEquipment, deleteEquipment } from '../../api/equipment.js'
import { CURRENT_USER_KEY, fullUrl } from '../../common/config.js'
import { equipmentStatusText } from '../../utils/dict.js'

export default {
  data() {
    return {
      id: null,
      equipment: {},
      loading: false,
      error: '',
      isAdmin: false
    }
  },
  computed: {
    imageUrl() {
      return fullUrl(this.equipment.imagePath)
    },
    statusText() {
      return equipmentStatusText(this.equipment.status)
    }
  },
  onLoad(options) {
    this.id = options.id
    const user = uni.getStorageSync(CURRENT_USER_KEY) || {}
    this.isAdmin = user.role === 'ADMIN'
    // id 缺失或非法时不发请求，直接显示错误，避免后端抛 500
    if (!this.id || this.id === 'undefined' || this.id === 'null') {
      this.error = '设备参数缺失，请返回列表重新进入'
    }
  },
  // 从编辑页返回后重新拉一次，保证看到最新数据
  onShow() {
    if (this.id && this.id !== 'undefined' && this.id !== 'null') {
      this.load()
    }
  },
  methods: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        const body = await getEquipment(this.id)
        this.loading = false
        if (body.code === 0) {
          this.equipment = body.data
        } else {
          this.error = body.message
        }
      } catch (e) {
        this.loading = false
        this.error = '连不上后端，请检查网络或 BASE_URL'
      }
    },
    goReserve() {
      uni.navigateTo({ url: '/pages/reservation/create?equipmentId=' + this.id })
    },
    goEdit() {
      uni.navigateTo({ url: '/pages/equipment/edit?id=' + this.id })
    },
    remove() {
      uni.showModal({
        title: '删除设备',
        content: '删除后不可恢复，确定删除「' + this.equipment.name + '」吗？',
        success: async (res) => {
          if (!res.confirm) {
            return
          }
          try {
            const body = await deleteEquipment(this.id)
            if (body.code === 0) {
              uni.showToast({ title: '已删除', icon: 'success' })
              setTimeout(() => uni.navigateBack({ delta: 1 }), 600)
            } else {
              uni.showToast({ title: body.message, icon: 'none' })
            }
          } catch (e) {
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
  padding-bottom: 60rpx;
}

.hero {
  position: relative;
  height: 380rpx;
  background: linear-gradient(160deg, #E6EEFD 0%, #F1F5FD 100%);
  overflow: hidden;
}
.hero-img {
  width: 100%;
  height: 380rpx;
}
.hero-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.hero-glyph {
  display: flex;
  align-items: flex-end;
  height: 90rpx;
  margin-bottom: 16rpx;
}
.glyph-bar {
  width: 22rpx;
  margin: 0 10rpx;
  border-radius: 10rpx;
  background: #C9D8F5;
}
.bar-1 {
  height: 44rpx;
  background: #D6E1F8;
}
.bar-2 {
  height: 86rpx;
}
.bar-3 {
  height: 64rpx;
  background: #D6E1F8;
}
.hero-empty-text {
  font-size: 24rpx;
  color: #A9B0BD;
}

/* 上移压住图片下沿，消除图片与卡片的断层 */
.head-card {
  position: relative;
  margin: -64rpx 24rpx 0;
  padding: 28rpx;
  background: #ffffff;
  border-radius: 26rpx;
  box-shadow: 0 14rpx 34rpx rgba(124, 155, 245, 0.14);
}
.head-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.name {
  flex: 1;
  margin-right: 16rpx;
  font-size: 38rpx;
  font-weight: 600;
  color: #2E3440;
}
.status {
  flex-shrink: 0;
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
}
.status-AVAILABLE {
  color: #5FAF8C;
  background: #EAF7F1;
}
.status-MAINTENANCE {
  color: #C99A56;
  background: #FDF4E7;
}
.status-RETIRED {
  color: #8A94A6;
  background: #F4F5F8;
}
.code {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #A9B0BD;
}
.quick {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
  padding-top: 22rpx;
  border-top: 1rpx solid #F3F5FB;
}
.quick-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.quick-num {
  font-size: 26rpx;
  color: #2E3440;
  font-weight: 500;
  max-width: 200rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.quick-label {
  margin-top: 6rpx;
  font-size: 20rpx;
  color: #A9B0BD;
}
.quick-split {
  width: 1rpx;
  height: 44rpx;
  background: #F0F3FA;
}

.card {
  margin: 24rpx;
  padding: 26rpx 28rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
}
.card-head {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.card-bar {
  width: 6rpx;
  height: 26rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: #AFC2F9;
}
.card-bar.bar-amber {
  background: #F0D3A8;
}
.card-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #2E3440;
}
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F5F7FC;
}
.row.last {
  border-bottom: none;
  padding-bottom: 4rpx;
}
.row-left {
  display: flex;
  align-items: center;
}
.row-dot {
  width: 8rpx;
  height: 8rpx;
  margin-right: 12rpx;
  border-radius: 50%;
  background: #D3DDF3;
}
.label {
  font-size: 26rpx;
  color: #8A94A6;
}
.value {
  font-size: 26rpx;
  color: #2E3440;
}
.desc {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #5C6678;
  line-height: 42rpx;
}
.notice {
  display: flex;
  align-items: flex-start;
  padding: 14rpx 0;
}
.notice.last {
  padding-bottom: 4rpx;
}
.notice-index {
  flex-shrink: 0;
  width: 34rpx;
  height: 34rpx;
  line-height: 34rpx;
  margin-right: 14rpx;
  text-align: center;
  font-size: 20rpx;
  color: #7C9BF5;
  background: #EEF3FE;
  border-radius: 50%;
}
.notice-text {
  flex: 1;
  font-size: 24rpx;
  color: #5C6678;
  line-height: 36rpx;
}

.actions {
  padding: 0 24rpx;
}
.btn {
  font-size: 30rpx;
  border-radius: 18rpx;
}
.primary {
  height: 92rpx;
  line-height: 92rpx;
  margin-bottom: 20rpx;
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  color: #ffffff;
  box-shadow: 0 12rpx 28rpx rgba(124, 155, 245, 0.26);
}
.admin-actions {
  display: flex;
  justify-content: space-between;
}
.ghost {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  margin-right: 20rpx;
  background: #ffffff;
  color: #5C79D9;
  border: 1rpx solid #DCE4F6;
}
.danger {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  background: #ffffff;
  color: #D98080;
  border: 1rpx solid #F3D6D6;
}
.footer {
  display: block;
  margin-top: 34rpx;
  text-align: center;
  font-size: 22rpx;
  color: #B6BCC7;
}
</style>
