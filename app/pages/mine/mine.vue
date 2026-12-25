<template>
  <view class="page">
    <view class="profile">
      <view class="profile-deco deco-1"></view>
      <view class="profile-deco deco-2"></view>

      <image v-if="user.avatar" class="avatar" :src="avatarUrl" mode="aspectFill" @click="chooseAvatar" />
      <view v-else class="avatar avatar-empty" @click="chooseAvatar">
        <view class="avatar-glyph">
          <view class="glyph-head"></view>
          <view class="glyph-body"></view>
        </view>
        <text class="avatar-text">{{ uploading ? '上传中' : '上传头像' }}</text>
      </view>

      <view class="profile-info">
        <text class="nickname">{{ user.nickname || '-' }}</text>
        <text class="username">账号：{{ user.username || '-' }}</text>
        <view class="role-chip">{{ roleText }}</view>
      </view>
    </view>

    <view class="quick-card">
      <view class="quick-item" @click="goReservations">
        <view class="quick-icon icon-blue">
          <view class="icon-bar bar-a"></view>
          <view class="icon-bar bar-b"></view>
        </view>
        <text class="quick-text">我的预约</text>
        <text class="quick-arrow">›</text>
      </view>
      <view class="quick-split"></view>
      <view class="quick-item" @click="goEquipments">
        <view class="quick-icon icon-green">
          <view class="icon-dot"></view>
        </view>
        <text class="quick-text">设备大厅</text>
        <text class="quick-arrow">›</text>
      </view>
    </view>

    <view v-if="isAdmin" class="admin-card" @click="goAudit">
      <view class="admin-icon">
        <text class="admin-icon-text">✓</text>
      </view>
      <view class="admin-body">
        <text class="admin-title">预约审核</text>
        <text class="admin-sub">审核学生提交的设备预约申请</text>
      </view>
      <text class="admin-arrow">›</text>
    </view>

    <view class="card">
      <view class="card-head">
        <view class="card-bar"></view>
        <text class="card-title">账号信息</text>
      </view>
      <view class="row">
        <view class="row-left">
          <view class="row-dot"></view>
          <text class="label">用户编号</text>
        </view>
        <text class="value">{{ user.id || '-' }}</text>
      </view>
      <view class="row">
        <view class="row-left">
          <view class="row-dot"></view>
          <text class="label">联系电话</text>
        </view>
        <text class="value">{{ user.phone || '-' }}</text>
      </view>
      <view class="row last">
        <view class="row-left">
          <view class="row-dot"></view>
          <text class="label">注册时间</text>
        </view>
        <text class="value">{{ user.createdAt || '-' }}</text>
      </view>
    </view>

    <view class="about-card">
      <view class="about-head">
        <view class="about-dot"></view>
        <text class="about-title">关于演示</text>
      </view>
      <view class="about-row">
        <text class="about-label">演示账号</text>
        <text class="about-value">demo / 123456</text>
      </view>
      <view class="about-row">
        <text class="about-label">管理员</text>
        <text class="about-value">admin / 123456</text>
      </view>
      <view class="about-row last">
        <text class="about-label">后端地址</text>
        <text class="about-value">在 common/config.js 中修改</text>
      </view>
    </view>

    <button class="logout" @click="logout">退出登录</button>
    <text class="footer">退出后需重新登录才能查看设备与预约</text>
  </view>
</template>

<script>
import { me, updateAvatar, logout as logoutApi } from '../../api/auth.js'
import { TOKEN_KEY, CURRENT_USER_KEY, BASE_URL, fullUrl } from '../../common/config.js'

export default {
  data() {
    return {
      user: {},
      uploading: false
    }
  },
  computed: {
    avatarUrl() {
      return fullUrl(this.user.avatar)
    },
    roleText() {
      return this.user.role === 'ADMIN' ? '实验室管理员' : '学生'
    },
    isAdmin() {
      return this.user.role === 'ADMIN'
    }
  },
  onShow() {
    if (!uni.getStorageSync(TOKEN_KEY)) {
      uni.reLaunch({ url: '/pages/login/login' })
      return
    }
    this.load()
  },
  methods: {
    async load() {
      try {
        const body = await me()
        if (body.code === 0) {
          this.user = body.data
        }
      } catch (e) {
        uni.showToast({ title: '连不上后端', icon: 'none' })
      }
    },
    // 设备能力：选图/拍照上传头像
    chooseAvatar() {
      if (this.uploading) {
        return
      }
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['camera', 'album'],
        success: (chooseRes) => {
          this.uploadAvatar(chooseRes.tempFilePaths[0])
        }
      })
    },
    uploadAvatar(tempPath) {
      this.uploading = true
      const token = uni.getStorageSync(TOKEN_KEY)
      uni.uploadFile({
        url: BASE_URL + '/api/upload',
        filePath: tempPath,
        name: 'file',
        header: { Authorization: 'Bearer ' + token },
        success: async (res) => {
          let body = null
          try {
            body = JSON.parse(res.data)
          } catch (e) {
            this.uploading = false
            uni.showToast({ title: '上传返回内容无法解析', icon: 'none' })
            return
          }
          if (body.code !== 0) {
            this.uploading = false
            uni.showToast({ title: body.message, icon: 'none' })
            return
          }
          // 把相对路径写回用户表
          try {
            const saved = await updateAvatar(body.data)
            this.uploading = false
            if (saved.code === 0) {
              this.user = saved.data
              uni.showToast({ title: '头像已更新', icon: 'success' })
            } else {
              uni.showToast({ title: saved.message, icon: 'none' })
            }
          } catch (e) {
            this.uploading = false
            uni.showToast({ title: '保存头像失败', icon: 'none' })
          }
        },
        fail: () => {
          this.uploading = false
          uni.showToast({ title: '上传失败', icon: 'none' })
        }
      })
    },
    goReservations() {
      uni.switchTab({ url: '/pages/reservation/mine' })
    },
    goEquipments() {
      uni.switchTab({ url: '/pages/equipment/list' })
    },
    goAudit() {
      uni.navigateTo({ url: '/pages/reservation/audit' })
    },
    logout() {
      uni.showModal({
        title: '退出登录',
        content: '确定退出当前账号吗？',
        success: async (res) => {
          if (!res.confirm) {
            return
          }
          try {
            await logoutApi()
          } catch (e) {
            // 后端不可用时也要能退出，本地清干净即可
          }
          uni.removeStorageSync(TOKEN_KEY)
          uni.removeStorageSync(CURRENT_USER_KEY)
          // 登录成功后用的是 switchTab，登录页已不在页面栈里，
          // 因此用 reLaunch 重建页面栈回到登录页
          uni.reLaunch({ url: '/pages/login/login' })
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

/* 渐变资料卡 */
.profile {
  position: relative;
  display: flex;
  align-items: center;
  padding: 36rpx 28rpx;
  margin-bottom: 24rpx;
  border-radius: 28rpx;
  background: linear-gradient(140deg, #E9F0FE 0%, #F3F7FE 62%, #EFF6F3 100%);
  box-shadow: 0 14rpx 34rpx rgba(124, 155, 245, 0.14);
  overflow: hidden;
}
.profile-deco {
  position: absolute;
  border-radius: 50%;
}
.deco-1 {
  width: 240rpx;
  height: 240rpx;
  right: -90rpx;
  top: -100rpx;
  background: radial-gradient(circle at 40% 40%, rgba(168, 190, 248, 0.55), rgba(168, 190, 248, 0));
}
.deco-2 {
  width: 180rpx;
  height: 180rpx;
  left: -60rpx;
  bottom: -90rpx;
  background: radial-gradient(circle at 50% 50%, rgba(127, 200, 169, 0.25), rgba(127, 200, 169, 0));
}
.avatar {
  position: relative;
  width: 148rpx;
  height: 148rpx;
  margin-right: 26rpx;
  border-radius: 50%;
  background: #ffffff;
  border: 6rpx solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 10rpx 24rpx rgba(124, 155, 245, 0.20);
}
.avatar-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
}
.avatar-glyph {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.glyph-head {
  width: 30rpx;
  height: 30rpx;
  border-radius: 50%;
  background: #C6D4F4;
}
.glyph-body {
  width: 56rpx;
  height: 28rpx;
  margin-top: 6rpx;
  border-radius: 28rpx 28rpx 0 0;
  background: #C6D4F4;
}
.avatar-text {
  margin-top: 8rpx;
  font-size: 18rpx;
  color: #8A94A6;
}
.profile-info {
  position: relative;
  flex: 1;
  min-width: 0;
}
.nickname {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #2E3440;
}
.username {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #8A94A6;
}
.role-chip {
  display: inline-block;
  margin-top: 14rpx;
  padding: 6rpx 20rpx;
  font-size: 20rpx;
  color: #5C79D9;
  background: rgba(255, 255, 255, 0.85);
  border-radius: 20rpx;
}

/* 快捷入口 */
.quick-card {
  display: flex;
  align-items: center;
  padding: 22rpx 12rpx;
  margin-bottom: 24rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
}
.quick-item {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 0 16rpx;
}
.quick-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 68rpx;
  height: 68rpx;
  margin-right: 18rpx;
  border-radius: 20rpx;
}
.icon-blue {
  background: #EEF3FE;
}
.icon-green {
  background: #EAF7F1;
}
.icon-bar {
  width: 8rpx;
  margin: 0 4rpx;
  border-radius: 4rpx;
  background: #A8BCF0;
}
.bar-a {
  height: 24rpx;
}
.bar-b {
  height: 36rpx;
}
.icon-dot {
  width: 28rpx;
  height: 28rpx;
  border-radius: 50%;
  background: #A9DFC9;
}
.quick-text {
  flex: 1;
  font-size: 26rpx;
  color: #2E3440;
}
.quick-arrow {
  font-size: 30rpx;
  color: #C3CDE4;
}
.quick-split {
  width: 1rpx;
  height: 56rpx;
  background: #F0F3FA;
}

/* 管理员专属入口 */
.admin-card {
  display: flex;
  align-items: center;
  padding: 24rpx 26rpx;
  margin-bottom: 24rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
}
.admin-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  background: #EAF7F1;
}
.admin-icon-text {
  font-size: 34rpx;
  color: #5FAF8C;
}
.admin-body {
  flex: 1;
  margin-left: 20rpx;
}
.admin-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #2E3440;
}
.admin-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #A9B0BD;
}
.admin-arrow {
  font-size: 30rpx;
  color: #C3CDE4;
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
  margin-bottom: 10rpx;
}
.card-bar {
  width: 6rpx;
  height: 26rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: #AFC2F9;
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
  padding: 18rpx 0;
  border-bottom: 1rpx solid #F5F7FC;
}
.row.last {
  border-bottom: none;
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

.about-card {
  padding: 24rpx 28rpx;
  margin-bottom: 24rpx;
  background: #FDFAF4;
  border: 1rpx solid #F6EBD8;
  border-radius: 24rpx;
}
.about-head {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.about-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #EFC488;
}
.about-title {
  font-size: 24rpx;
  font-weight: 600;
  color: #B98C4E;
}
.about-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 0;
}
.about-label {
  font-size: 22rpx;
  color: #B3A086;
}
.about-value {
  font-size: 22rpx;
  color: #9C8A70;
}
.logout {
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
