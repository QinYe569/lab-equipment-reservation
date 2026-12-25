<template>
  <view class="page">
    <view class="hero">
      <view class="hero-deco deco-1"></view>
      <view class="hero-deco deco-2"></view>
      <text class="hero-title">提交预约</text>
      <text class="hero-sub">选择使用时段并说明用途，提交后等待管理员审核</text>

      <view class="steps">
        <view class="step">
          <view class="step-dot step-dot-active">1</view>
          <text class="step-text step-text-active">填写信息</text>
        </view>
        <view class="step-line"></view>
        <view class="step">
          <view class="step-dot">2</view>
          <text class="step-text">等待审核</text>
        </view>
        <view class="step-line"></view>
        <view class="step">
          <view class="step-dot">3</view>
          <text class="step-text">按时使用</text>
        </view>
      </view>
    </view>

    <view v-if="equipment.id" class="equip-card">
      <view class="equip-accent"></view>
      <view class="equip-body">
        <text class="equip-name">{{ equipment.name }}</text>
        <text class="equip-lab">{{ equipment.lab ? equipment.lab.name + ' · ' + equipment.lab.location : '实验室未知' }}</text>
        <text class="equip-code">设备编号 {{ equipment.code }}</text>
      </view>
      <view class="equip-badge">待预约</view>
    </view>

    <view class="card">
      <view class="card-head">
        <view class="card-bar"></view>
        <text class="card-title">时间安排</text>
        <text class="card-hint">带 * 为必填</text>
      </view>

      <view class="field">
        <text class="label">预约日期 <text class="required">*</text></text>
        <picker mode="date" :value="date" :start="today" @change="onDateChange">
          <view class="picker">{{ date || '请选择日期' }} ▾</view>
        </picker>
      </view>

      <view class="time-row">
        <view class="field half">
          <text class="label">开始时间 <text class="required">*</text></text>
          <picker mode="time" :value="startTime" @change="onStartChange">
            <view class="picker">{{ startTime }} ▾</view>
          </picker>
        </view>
        <view class="field half">
          <text class="label">结束时间 <text class="required">*</text></text>
          <picker mode="time" :value="endTime" @change="onEndChange">
            <view class="picker">{{ endTime }} ▾</view>
          </picker>
        </view>
      </view>
    </view>

    <view class="card">
      <view class="card-head">
        <view class="card-bar bar-green"></view>
        <text class="card-title">用途说明</text>
      </view>

      <view class="field last">
        <textarea class="textarea" v-model="purpose" maxlength="255" placeholder="例如：单片机课程设计调试" />
        <text class="counter">{{ purpose.length }} / 255</text>
      </view>
    </view>

    <view class="tips-card">
      <view class="tips-head">
        <view class="tips-dot"></view>
        <text class="tips-title">预约提示</text>
      </view>
      <text class="tips-text">同一时段不可重复预约；开始时间必须晚于当前时间；提交后可在「我的预约」中取消。</text>
    </view>

    <view v-if="error" class="error-box">
      <view class="error-dot"></view>
      <text class="error">{{ error }}</text>
    </view>

    <button class="submit" :disabled="submitting" @click="submit">
      {{ submitting ? '提交中…' : '提交预约' }}
    </button>

    <text class="footer">提交成功后请留意「我的预约」中的审核状态</text>
  </view>
</template>

<script>
import { getEquipment } from '../../api/equipment.js'
import { createReservation } from '../../api/reservation.js'
import { TOKEN_KEY } from '../../common/config.js'
import { formatDate } from '../../utils/dict.js'

export default {
  data() {
    return {
      equipmentId: null,
      equipment: {},
      date: '',
      startTime: '09:00',
      endTime: '11:00',
      purpose: '',
      today: '',
      error: '',
      submitting: false
    }
  },
  onLoad(options) {
    if (!uni.getStorageSync(TOKEN_KEY)) {
      uni.navigateBack({ delta: 1 })
      return
    }
    this.equipmentId = options.equipmentId
    this.today = formatDate(new Date())
    this.date = this.today
    this.loadEquipment()
  },
  methods: {
    async loadEquipment() {
      try {
        const body = await getEquipment(this.equipmentId)
        if (body.code === 0) {
          this.equipment = body.data
        } else {
          this.error = body.message
        }
      } catch (e) {
        this.error = '连不上后端'
      }
    },
    onDateChange(e) {
      this.date = e.detail.value
    },
    onStartChange(e) {
      this.startTime = e.detail.value
    },
    onEndChange(e) {
      this.endTime = e.detail.value
    },
    // 前端校验：日期、时间先后、用途必填，全部通过才发请求
    validate() {
      if (!this.date) {
        this.error = '请选择预约日期'
        return false
      }
      if (this.startTime >= this.endTime) {
        this.error = '结束时间必须晚于开始时间'
        return false
      }
      if (this.purpose.trim() === '') {
        this.error = '请填写用途说明'
        return false
      }
      if (this.purpose.trim().length > 255) {
        this.error = '用途说明不能超过 255 字'
        return false
      }
      const start = new Date(this.date.replace(/-/g, '/') + ' ' + this.startTime + ':00')
      if (start.getTime() < Date.now()) {
        this.error = '开始时间必须晚于当前时间'
        return false
      }
      return true
    },
    async submit() {
      this.error = ''
      if (!this.validate()) {
        return
      }
      this.submitting = true
      const payload = {
        equipmentId: Number(this.equipmentId),
        startTime: this.date + ' ' + this.startTime + ':00',
        endTime: this.date + ' ' + this.endTime + ':00',
        purpose: this.purpose.trim()
      }
      try {
        const body = await createReservation(payload)
        this.submitting = false
        if (body.code === 0) {
          uni.showToast({ title: '预约已提交', icon: 'success' })
          setTimeout(() => uni.navigateBack({ delta: 1 }), 800)
        } else {
          // 时段冲突、设备不可预约等业务错误由后端返回 code 400
          this.error = body.message
        }
      } catch (e) {
        this.submitting = false
        this.error = '连不上后端'
      }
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
  background: linear-gradient(140deg, #EAF0FE 0%, #F2F6FD 100%);
  overflow: hidden;
}
.hero-deco {
  position: absolute;
  border-radius: 50%;
}
.deco-1 {
  width: 220rpx;
  height: 220rpx;
  right: -80rpx;
  top: -90rpx;
  background: radial-gradient(circle at 40% 40%, rgba(168, 190, 248, 0.5), rgba(168, 190, 248, 0));
}
.deco-2 {
  width: 170rpx;
  height: 170rpx;
  right: 80rpx;
  bottom: -90rpx;
  background: radial-gradient(circle at 50% 50%, rgba(127, 200, 169, 0.24), rgba(127, 200, 169, 0));
}
.hero-title {
  position: relative;
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #2E3440;
}
.hero-sub {
  position: relative;
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #8A94A6;
  line-height: 34rpx;
}
.steps {
  position: relative;
  display: flex;
  align-items: center;
  margin-top: 26rpx;
}
.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 120rpx;
}
.step-dot {
  width: 40rpx;
  height: 40rpx;
  line-height: 40rpx;
  text-align: center;
  font-size: 22rpx;
  color: #A9B0BD;
  background: #ffffff;
  border: 1rpx solid #E1E7F4;
  border-radius: 50%;
}
.step-dot-active {
  color: #ffffff;
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  border-color: transparent;
  box-shadow: 0 6rpx 14rpx rgba(124, 155, 245, 0.28);
}
.step-text {
  margin-top: 10rpx;
  font-size: 20rpx;
  color: #A9B0BD;
}
.step-text-active {
  color: #5C79D9;
}
.step-line {
  flex: 1;
  height: 1rpx;
  margin: 0 -10rpx 30rpx;
  background: #E1E7F4;
}

.equip-card {
  position: relative;
  display: flex;
  align-items: center;
  padding: 26rpx 26rpx 26rpx 32rpx;
  margin-bottom: 24rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
  overflow: hidden;
}
.equip-accent {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 8rpx;
  background: linear-gradient(180deg, #A8BEF8 0%, #7C9BF5 100%);
}
.equip-body {
  flex: 1;
  min-width: 0;
}
.equip-name {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #2E3440;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.equip-lab {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #5C6678;
}
.equip-code {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #A9B0BD;
}
.equip-badge {
  flex-shrink: 0;
  margin-left: 16rpx;
  padding: 8rpx 18rpx;
  font-size: 20rpx;
  color: #5C79D9;
  background: #EEF3FE;
  border-radius: 20rpx;
}

.card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 26rpx 28rpx 12rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
}
.card-head {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}
.card-bar {
  width: 6rpx;
  height: 26rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: #AFC2F9;
}
.card-bar.bar-green {
  background: #A9DFC9;
}
.card-title {
  flex: 1;
  font-size: 28rpx;
  font-weight: 600;
  color: #2E3440;
}
.card-hint {
  font-size: 20rpx;
  color: #A9B0BD;
}
.field {
  margin-bottom: 26rpx;
}
.field.last {
  margin-bottom: 14rpx;
}
.half {
  flex: 1;
}
.time-row {
  display: flex;
}
.time-row .half:first-child {
  margin-right: 20rpx;
}
.label {
  display: block;
  font-size: 26rpx;
  color: #5C6678;
  margin-bottom: 12rpx;
}
.required {
  color: #EB9A9A;
}
.picker {
  height: 84rpx;
  line-height: 84rpx;
  padding: 0 22rpx;
  background: #F4F6FC;
  border: 1rpx solid #EDF1FA;
  border-radius: 16rpx;
  font-size: 26rpx;
  color: #2E3440;
}
.textarea {
  width: 100%;
  height: 180rpx;
  padding: 18rpx 22rpx;
  background: #F4F6FC;
  border: 1rpx solid #EDF1FA;
  border-radius: 16rpx;
  font-size: 26rpx;
  line-height: 38rpx;
  box-sizing: border-box;
}
.counter {
  display: block;
  margin-top: 8rpx;
  text-align: right;
  font-size: 20rpx;
  color: #B6BCC7;
}

.tips-card {
  padding: 22rpx 26rpx;
  margin-bottom: 24rpx;
  background: #FDFAF4;
  border: 1rpx solid #F6EBD8;
  border-radius: 20rpx;
}
.tips-head {
  display: flex;
  align-items: center;
  margin-bottom: 10rpx;
}
.tips-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #EFC488;
}
.tips-title {
  font-size: 24rpx;
  font-weight: 600;
  color: #B98C4E;
}
.tips-text {
  font-size: 22rpx;
  color: #A79377;
  line-height: 34rpx;
}

.error-box {
  display: flex;
  align-items: center;
  padding: 16rpx 20rpx;
  margin-bottom: 20rpx;
  background: #FDEDED;
  border-radius: 14rpx;
}
.error-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 12rpx;
  border-radius: 50%;
  background: #EB9A9A;
}
.error {
  flex: 1;
  font-size: 24rpx;
  color: #D98080;
}
.submit {
  height: 92rpx;
  line-height: 92rpx;
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  color: #ffffff;
  font-size: 30rpx;
  border-radius: 18rpx;
  box-shadow: 0 12rpx 28rpx rgba(124, 155, 245, 0.26);
}
.footer {
  display: block;
  margin-top: 26rpx;
  text-align: center;
  font-size: 22rpx;
  color: #B6BCC7;
}
</style>
