<template>
  <view class="page">
    <state-view v-if="loading || error" :loading="loading" :error="error" @retry="load" />

    <view v-else>
      <view class="hero" :class="'hero-' + reservation.status">
        <view class="hero-deco"></view>
        <text class="hero-label">预约状态</text>
        <text class="hero-status">{{ statusText }}</text>
        <text class="hero-hint">{{ statusHint }}</text>
        <view class="hero-foot">
          <text class="hero-id">预约编号 #{{ reservation.id }}</text>
          <text class="hero-equip">{{ reservation.equipment ? reservation.equipment.name : '设备已删除' }}</text>
        </view>
      </view>

      <view class="card">
        <view class="card-head">
          <view class="card-bar"></view>
          <text class="card-title">预约进度</text>
        </view>

        <view v-for="(step, index) in steps" :key="step.label" class="step">
          <view class="step-left">
            <view class="step-dot" :class="'dot-' + step.state">
              <text v-if="step.state === 'done'" class="dot-text">✓</text>
              <text v-else-if="step.state === 'error'" class="dot-text">×</text>
              <text v-else class="dot-text">{{ index + 1 }}</text>
            </view>
            <view v-if="index < steps.length - 1" class="step-line" :class="{ 'line-done': step.state === 'done' }"></view>
          </view>
          <view class="step-body">
            <text class="step-label" :class="'label-' + step.state">{{ step.label }}</text>
            <text class="step-tip">{{ step.tip }}</text>
          </view>
        </view>
      </view>

      <view class="card">
        <view class="card-head">
          <view class="card-bar bar-blue"></view>
          <text class="card-title">预约信息</text>
        </view>

        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">预约编号</text>
          </view>
          <text class="value">#{{ reservation.id }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">实验室</text>
          </view>
          <text class="value">{{ reservation.equipment && reservation.equipment.lab ? reservation.equipment.lab.name : '-' }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">预约人</text>
          </view>
          <text class="value">{{ reservation.user ? reservation.user.nickname : '-' }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">开始时间</text>
          </view>
          <text class="value">{{ reservation.startTime }}</text>
        </view>
        <view class="row">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">结束时间</text>
          </view>
          <text class="value">{{ reservation.endTime }}</text>
        </view>
        <view class="row last">
          <view class="row-left">
            <view class="row-dot"></view>
            <text class="label">提交时间</text>
          </view>
          <text class="value">{{ reservation.createdAt }}</text>
        </view>
      </view>

      <view class="card">
        <view class="card-head">
          <view class="card-bar bar-green"></view>
          <text class="card-title">用途说明</text>
        </view>
        <text class="desc">{{ reservation.purpose || '未填写' }}</text>
      </view>

      <button
        v-if="canCancel"
        class="cancel-btn"
        :disabled="submitting"
        @click="cancel">
        {{ submitting ? '处理中…' : '取消预约' }}
      </button>

      <text class="footer">取消后该时段会释放，其他同学可继续预约</text>
    </view>
  </view>
</template>

<script>
import { getReservation, cancelReservation } from '../../api/reservation.js'
import { reservationStatusText } from '../../utils/dict.js'

export default {
  data() {
    return {
      id: null,
      reservation: {},
      loading: false,
      error: '',
      submitting: false
    }
  },
  computed: {
    statusText() {
      return reservationStatusText(this.reservation.status)
    },
    statusHint() {
      const status = this.reservation.status
      if (status === 'PENDING') {
        return '已提交申请，等待管理员审核'
      }
      if (status === 'APPROVED') {
        return '审核已通过，请按预约时段使用设备'
      }
      if (status === 'REJECTED') {
        return '本次申请未通过，可重新提交预约'
      }
      if (status === 'CANCELLED') {
        return '本次预约已取消，如需使用请重新预约'
      }
      return '正在读取预约状态'
    },
    // 根据预约状态推导三个节点的显示样式
    steps() {
      const status = this.reservation.status
      const list = [
        { label: '提交预约', state: 'done', tip: '预约信息已提交' },
        { label: '管理员审核', state: 'wait', tip: '等待管理员处理' },
        { label: '使用设备', state: 'wait', tip: '按预约时段使用' }
      ]
      if (status === 'PENDING') {
        list[1].state = 'current'
        list[1].tip = '正在等待审核结果'
      } else if (status === 'APPROVED') {
        list[1].state = 'done'
        list[1].tip = '审核已通过'
        list[2].state = 'current'
      } else if (status === 'REJECTED') {
        list[1].state = 'error'
        list[1].tip = '审核未通过'
        list[2].tip = '未进入使用环节'
      } else if (status === 'CANCELLED') {
        list[1].state = 'error'
        list[1].tip = '预约已被取消'
        list[2].tip = '未进入使用环节'
      }
      return list
    },
    canCancel() {
      return this.reservation.status === 'PENDING' || this.reservation.status === 'APPROVED'
    }
  },
  onLoad(options) {
    this.id = options.id
    this.load()
  },
  methods: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        const body = await getReservation(this.id)
        this.loading = false
        if (body.code === 0) {
          this.reservation = body.data
        } else {
          this.error = body.message
        }
      } catch (e) {
        this.loading = false
        this.error = '连不上后端，请检查网络或 BASE_URL'
      }
    },
    cancel() {
      uni.showModal({
        title: '取消预约',
        content: '确定取消这条预约吗？',
        success: async (res) => {
          if (!res.confirm) {
            return
          }
          this.submitting = true
          try {
            const body = await cancelReservation(this.id)
            this.submitting = false
            if (body.code === 0) {
              this.reservation = body.data
              uni.showToast({ title: '已取消', icon: 'success' })
            } else {
              uni.showToast({ title: body.message, icon: 'none' })
            }
          } catch (e) {
            this.submitting = false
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
  padding: 24rpx 24rpx 60rpx;
  box-sizing: border-box;
}

.hero {
  position: relative;
  padding: 32rpx 28rpx;
  margin-bottom: 24rpx;
  border-radius: 26rpx;
  overflow: hidden;
}
.hero-PENDING {
  background: linear-gradient(140deg, #FDF6EA 0%, #FEFAF3 100%);
}
.hero-APPROVED {
  background: linear-gradient(140deg, #EBF8F2 0%, #F5FCF8 100%);
}
.hero-REJECTED {
  background: linear-gradient(140deg, #FDEFEF 0%, #FEF7F7 100%);
}
.hero-CANCELLED {
  background: linear-gradient(140deg, #F1F3F8 0%, #F8F9FC 100%);
}
.hero-deco {
  position: absolute;
  width: 200rpx;
  height: 200rpx;
  right: -70rpx;
  top: -80rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.55);
}
.hero-label {
  position: relative;
  display: block;
  font-size: 22rpx;
  color: #A9B0BD;
}
.hero-status {
  position: relative;
  display: block;
  margin-top: 10rpx;
  font-size: 44rpx;
  font-weight: 600;
  color: #2E3440;
}
.hero-hint {
  position: relative;
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #8A94A6;
  line-height: 34rpx;
}
.hero-foot {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.9);
}
.hero-id {
  font-size: 22rpx;
  color: #A9B0BD;
}
.hero-equip {
  font-size: 24rpx;
  color: #5C6678;
  max-width: 360rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 26rpx 28rpx 14rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
}
.card-head {
  display: flex;
  align-items: center;
  margin-bottom: 22rpx;
}
.card-bar {
  width: 6rpx;
  height: 26rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: #AFC2F9;
}
.card-bar.bar-blue {
  background: #B9C9EE;
}
.card-bar.bar-green {
  background: #A9DFC9;
}
.card-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #2E3440;
}

/* 竖向时间轴 */
.step {
  display: flex;
}
.step-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 48rpx;
}
.step-dot {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: #F1F4FA;
  border: 1rpx solid #E1E7F4;
}
.dot-done {
  background: #EAF7F1;
  border-color: #CFEADF;
}
.dot-current {
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  border-color: transparent;
  box-shadow: 0 6rpx 14rpx rgba(124, 155, 245, 0.26);
}
.dot-error {
  background: #FDEDED;
  border-color: #F6D9D9;
}
.dot-text {
  font-size: 20rpx;
  color: #A9B0BD;
}
.dot-done .dot-text {
  color: #5FAF8C;
}
.dot-current .dot-text {
  color: #ffffff;
}
.dot-error .dot-text {
  color: #D98080;
}
.step-line {
  flex: 1;
  width: 2rpx;
  margin: 6rpx 0;
  background: #EEF1F8;
}
.line-done {
  background: #D8EDE4;
}
.step-body {
  flex: 1;
  padding: 2rpx 0 26rpx 16rpx;
}
.step-label {
  display: block;
  font-size: 26rpx;
  color: #8A94A6;
}
.label-done {
  color: #2E3440;
}
.label-current {
  color: #5C79D9;
  font-weight: 600;
}
.label-error {
  color: #D98080;
}
.step-tip {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #A9B0BD;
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
  padding-bottom: 14rpx;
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
  margin-bottom: 16rpx;
  font-size: 26rpx;
  color: #5C6678;
  line-height: 42rpx;
}
.cancel-btn {
  height: 88rpx;
  line-height: 88rpx;
  background: #ffffff;
  color: #D98080;
  border: 1rpx solid #F3D6D6;
  font-size: 30rpx;
  border-radius: 18rpx;
}
.footer {
  display: block;
  margin-top: 26rpx;
  text-align: center;
  font-size: 22rpx;
  color: #B6BCC7;
}
</style>
