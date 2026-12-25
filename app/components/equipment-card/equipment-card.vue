<template>
  <view class="equipment-card" @click="onTap">
    <view class="accent" :class="'accent-' + equipment.status"></view>

    <view class="cover-wrap">
      <image v-if="equipment.imagePath" class="cover" :src="imageUrl" mode="aspectFill" />
      <view v-else class="cover cover-empty">
        <view class="cover-glyph">
          <view class="glyph-bar bar-1"></view>
          <view class="glyph-bar bar-2"></view>
          <view class="glyph-bar bar-3"></view>
        </view>
        <text class="cover-text">暂无图片</text>
      </view>
    </view>

    <view class="info">
      <view class="row">
        <text class="name">{{ equipment.name }}</text>
        <text class="status" :class="'status-' + equipment.status">{{ statusText }}</text>
      </view>
      <text class="code">编号 {{ equipment.code }}</text>
      <view class="lab-row">
        <view class="lab-dot"></view>
        <text class="lab">{{ equipment.lab ? equipment.lab.name + ' · ' + equipment.lab.location : '未分配实验室' }}</text>
      </view>
      <view class="desc-row">
        <text class="desc">{{ equipment.description || '暂无说明' }}</text>
        <text class="more">详情 ›</text>
      </view>
    </view>
  </view>
</template>

<script>
import { fullUrl } from '../../common/config.js'
import { equipmentStatusText } from '../../utils/dict.js'

/**
 * 设备卡片（easycom 组件）：props 接收设备对象，点击后 $emit('open', 设备对象) 交给页面跳转。
 * 事件名不能叫 tap：tap 是 uni-app 的原生事件名，父组件 @tap 会绑成原生事件，
 * 拿到的是事件对象而不是设备对象，设备 id 就会变成 undefined。
 * 放在 components/equipment-card/ 下，页面里直接写 <equipment-card> 即可，不用 import。
 */
export default {
  name: 'equipment-card',
  props: {
    equipment: {
      type: Object,
      required: true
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
  methods: {
    onTap() {
      this.$emit('open', this.equipment)
    }
  }
}
</script>

<style>
.equipment-card {
  position: relative;
  display: flex;
  padding: 24rpx 24rpx 24rpx 32rpx;
  margin-bottom: 20rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
  overflow: hidden;
}

/* 左侧状态色条：让列表更有层次 */
.accent {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 8rpx;
}
.accent-AVAILABLE {
  background: linear-gradient(180deg, #A9DFC9 0%, #7FC8A9 100%);
}
.accent-MAINTENANCE {
  background: linear-gradient(180deg, #F6D9B0 0%, #EFC488 100%);
}
.accent-RETIRED {
  background: linear-gradient(180deg, #D3D8E2 0%, #C3C9D4 100%);
}

.cover-wrap {
  width: 168rpx;
  height: 168rpx;
  margin-right: 22rpx;
  border-radius: 18rpx;
  overflow: hidden;
  background: #F4F6FC;
}
.cover {
  width: 168rpx;
  height: 168rpx;
}
.cover-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #F7F9FE 0%, #EDF2FC 100%);
}
.cover-glyph {
  display: flex;
  align-items: flex-end;
  height: 52rpx;
  margin-bottom: 12rpx;
}
.glyph-bar {
  width: 12rpx;
  margin: 0 5rpx;
  border-radius: 6rpx;
  background: #C9D7F5;
}
.bar-1 {
  height: 26rpx;
  background: #D6E1F8;
}
.bar-2 {
  height: 44rpx;
  background: #BCCFF5;
}
.bar-3 {
  height: 34rpx;
  background: #D6E1F8;
}
.cover-text {
  font-size: 20rpx;
  color: #A9B0BD;
}

.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-width: 0;
}
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.name {
  flex: 1;
  margin-right: 12rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: #2E3440;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.status {
  flex-shrink: 0;
  font-size: 22rpx;
  padding: 4rpx 14rpx;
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
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #A9B0BD;
}
.lab-row {
  display: flex;
  align-items: center;
  margin-top: 10rpx;
}
.lab-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #AFC2F9;
}
.lab {
  flex: 1;
  font-size: 24rpx;
  color: #5C6678;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.desc-row {
  display: flex;
  align-items: center;
  margin-top: 10rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #F3F5FB;
}
.desc {
  flex: 1;
  font-size: 22rpx;
  color: #A9B0BD;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.more {
  flex-shrink: 0;
  margin-left: 12rpx;
  font-size: 22rpx;
  color: #7C9BF5;
}
</style>
