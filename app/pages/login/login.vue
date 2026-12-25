<template>
  <view class="page">
    <view class="deco deco-a"></view>
    <view class="deco deco-b"></view>
    <view class="deco deco-c"></view>

    <view class="brand">
      <view class="logo">
        <view class="logo-bar bar-a"></view>
        <view class="logo-bar bar-b"></view>
        <view class="logo-bar bar-c"></view>
      </view>
      <view class="brand-text">
        <text class="title">实验室设备分时预约</text>
        <text class="subtitle">登录后可查看设备并提交预约</text>
      </view>
    </view>

    <view class="feature-row">
      <view v-for="item in features" :key="item.text" class="feature">
        <view class="feature-dot" :class="'dot-' + item.type"></view>
        <text class="feature-text">{{ item.text }}</text>
      </view>
    </view>

    <view class="form">
      <view class="form-head">
        <text class="form-title">账号登录</text>
        <text class="form-sub">使用学生或管理员账号进入系统</text>
      </view>

      <view class="field">
        <view class="label-row">
          <view class="label-bar"></view>
          <text class="label">用户名</text>
        </view>
        <input class="input" v-model="username" placeholder="请输入用户名" />
      </view>

      <view class="field">
        <view class="label-row">
          <view class="label-bar"></view>
          <text class="label">密码</text>
        </view>
        <input class="input" v-model="password" password placeholder="请输入密码" />
      </view>

      <view v-if="error" class="error-box">
        <view class="error-dot"></view>
        <text class="error">{{ error }}</text>
      </view>

      <button class="submit" :disabled="submitting" @click="submit">
        {{ submitting ? '登录中…' : '登 录' }}
      </button>

      <view class="divider">
        <view class="divider-line"></view>
        <text class="divider-text">演示账号</text>
        <view class="divider-line"></view>
      </view>

      <view class="hint">
        <view class="hint-row">
          <view class="hint-dot dot-student"></view>
          <text class="hint-text">学生：demo / 123456</text>
        </view>
        <view class="hint-row">
          <view class="hint-dot dot-admin"></view>
          <text class="hint-text">管理员：admin / 123456</text>
        </view>
      </view>
    </view>

    <text class="footer">实验室设备分时预约 · 演示版</text>
  </view>
</template>

<script>
import { login } from '../../api/auth.js'
import { TOKEN_KEY, CURRENT_USER_KEY } from '../../common/config.js'

export default {
  data() {
    return {
      username: '',
      password: '',
      error: '',
      submitting: false,
      features: [
        { text: '设备查询', type: 'blue' },
        { text: '时段预约', type: 'green' },
        { text: '状态跟踪', type: 'amber' }
      ]
    }
  },
  onLoad() {
    // 已经登录过就直接进列表，不用重复登录
    if (uni.getStorageSync(TOKEN_KEY)) {
      uni.switchTab({ url: '/pages/equipment/list' })
    }
  },
  methods: {
    // 前端校验：两个字段都不能为空
    validate() {
      if (this.username.trim() === '') {
        this.error = '请输入用户名'
        return false
      }
      if (this.password === '') {
        this.error = '请输入密码'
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
      try {
        const body = await login({ username: this.username.trim(), password: this.password })
        this.submitting = false
        if (body.code === 0) {
          uni.setStorageSync(TOKEN_KEY, body.data.token)
          uni.setStorageSync(CURRENT_USER_KEY, {
            userId: body.data.userId,
            nickname: body.data.nickname,
            role: body.data.role
          })
          uni.switchTab({ url: '/pages/equipment/list' })
        } else {
          // 密码错误也返回 code 401，这里只显示提示，不跳页面
          this.error = body.message
        }
      } catch (e) {
        this.submitting = false
        this.error = '连不上后端，请检查 BASE_URL'
      }
    }
  }
}
</script>

<style>
.page {
  position: relative;
  min-height: 100vh;
  background: linear-gradient(180deg, #EDF2FE 0%, #F6F7FB 46%);
  padding: 100rpx 40rpx 60rpx;
  box-sizing: border-box;
  overflow: hidden;
}

/* 背景装饰：三个低饱和圆形色块，填充大面积留白 */
.deco {
  position: absolute;
  border-radius: 50%;
}
.deco-a {
  width: 420rpx;
  height: 420rpx;
  right: -140rpx;
  top: -120rpx;
  background: radial-gradient(circle at 30% 30%, rgba(175, 194, 249, 0.55), rgba(175, 194, 249, 0));
}
.deco-b {
  width: 300rpx;
  height: 300rpx;
  left: -120rpx;
  top: 240rpx;
  background: radial-gradient(circle at 50% 50%, rgba(127, 200, 169, 0.22), rgba(127, 200, 169, 0));
}
.deco-c {
  width: 360rpx;
  height: 360rpx;
  right: -110rpx;
  bottom: 40rpx;
  background: radial-gradient(circle at 50% 50%, rgba(239, 196, 136, 0.20), rgba(239, 196, 136, 0));
}

.brand {
  position: relative;
  display: flex;
  align-items: center;
  margin-bottom: 36rpx;
}
.logo {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  width: 116rpx;
  height: 116rpx;
  margin-right: 24rpx;
  padding-bottom: 30rpx;
  border-radius: 32rpx;
  background: linear-gradient(150deg, #A8BEF8 0%, #7C9BF5 100%);
  box-shadow: 0 14rpx 30rpx rgba(124, 155, 245, 0.32);
  box-sizing: border-box;
}
.logo-bar {
  width: 12rpx;
  margin: 0 5rpx;
  border-radius: 6rpx;
  background: rgba(255, 255, 255, 0.9);
}
.bar-a {
  height: 26rpx;
  opacity: 0.7;
}
.bar-b {
  height: 48rpx;
}
.bar-c {
  height: 36rpx;
  opacity: 0.85;
}
.brand-text {
  flex: 1;
}
.title {
  display: block;
  font-size: 42rpx;
  font-weight: 600;
  color: #2E3440;
  letter-spacing: 1rpx;
}
.subtitle {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #8A94A6;
}

.feature-row {
  position: relative;
  display: flex;
  margin-bottom: 32rpx;
}
.feature {
  display: flex;
  align-items: center;
  margin-right: 16rpx;
  padding: 10rpx 20rpx;
  background: rgba(255, 255, 255, 0.72);
  border: 1rpx solid #E6EAF3;
  border-radius: 24rpx;
}
.feature-dot {
  width: 12rpx;
  height: 12rpx;
  margin-right: 10rpx;
  border-radius: 50%;
}
.dot-blue {
  background: #7C9BF5;
}
.dot-green {
  background: #7FC8A9;
}
.dot-amber {
  background: #EFC488;
}
.feature-text {
  font-size: 22rpx;
  color: #5C6678;
}

.form {
  position: relative;
  background: #ffffff;
  border-radius: 28rpx;
  padding: 40rpx 32rpx 32rpx;
  box-shadow: 0 20rpx 48rpx rgba(124, 155, 245, 0.14);
}
.form-head {
  margin-bottom: 32rpx;
}
.form-title {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #2E3440;
}
.form-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #A9B0BD;
}
.field {
  margin-bottom: 30rpx;
}
.label-row {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.label-bar {
  width: 6rpx;
  height: 24rpx;
  margin-right: 10rpx;
  border-radius: 4rpx;
  background: #AFC2F9;
}
.label {
  font-size: 26rpx;
  color: #5C6678;
}
.input {
  height: 88rpx;
  padding: 0 24rpx;
  background: #F4F6FC;
  border: 1rpx solid #EDF1FA;
  border-radius: 18rpx;
  font-size: 28rpx;
  color: #2E3440;
  box-sizing: border-box;
}
.error-box {
  display: flex;
  align-items: center;
  padding: 16rpx 20rpx;
  margin-bottom: 24rpx;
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
  font-size: 24rpx;
  color: #D98080;
}
.submit {
  margin-top: 8rpx;
  height: 92rpx;
  line-height: 92rpx;
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  color: #ffffff;
  font-size: 30rpx;
  letter-spacing: 4rpx;
  border-radius: 18rpx;
  box-shadow: 0 14rpx 30rpx rgba(124, 155, 245, 0.30);
}
.divider {
  display: flex;
  align-items: center;
  margin: 34rpx 0 20rpx;
}
.divider-line {
  flex: 1;
  height: 1rpx;
  background: #EEF1F8;
}
.divider-text {
  margin: 0 16rpx;
  font-size: 22rpx;
  color: #A9B0BD;
}
.hint-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10rpx;
}
.hint-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 10rpx;
  border-radius: 50%;
}
.dot-student {
  background: #AFC2F9;
}
.dot-admin {
  background: #C9DFD3;
}
.hint-text {
  font-size: 22rpx;
  color: #8A94A6;
}
.footer {
  position: relative;
  display: block;
  margin-top: 60rpx;
  text-align: center;
  font-size: 22rpx;
  color: #B6BCC7;
  letter-spacing: 1rpx;
}
</style>
