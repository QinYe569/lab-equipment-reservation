<template>
  <view v-if="loading || error || empty" class="state-view">
    <view v-if="loading" class="state-inner">
      <view class="dots">
        <view class="dot dot-1"></view>
        <view class="dot dot-2"></view>
        <view class="dot dot-3"></view>
      </view>
      <text class="state-text">正在加载数据…</text>
      <text class="state-sub">正在与服务器同步，请稍候</text>
    </view>

    <view v-else-if="error" class="state-inner">
      <view class="illu illu-error">
        <view class="illu-ring"></view>
        <view class="error-mark">
          <view class="mark-bar"></view>
          <view class="mark-dot"></view>
        </view>
      </view>
      <text class="state-text">{{ error }}</text>
      <text class="state-sub">网络或服务异常时，可以稍后重新加载</text>
      <button class="state-retry" @click="$emit('retry')">重新加载</button>
    </view>

    <view v-else class="state-inner">
      <view class="illu illu-empty">
        <view class="sheet">
          <view class="sheet-line"></view>
          <view class="sheet-line short"></view>
          <view class="sheet-line"></view>
        </view>
        <view class="illu-bubble"></view>
        <view class="illu-dot"></view>
      </view>
      <text class="state-text">{{ emptyText }}</text>
      <text class="state-sub">换个筛选条件，或者稍后再来看看</text>
    </view>
  </view>
</template>

<script>
/**
 * 三态占位组件（第 31 课）。
 *
 * 三个状态互斥，优先级是 loading > error > empty；三个都为假时什么都不渲染，
 * 页面用 v-else 显示真正的列表。
 *
 * 用法：
 *   <state-view v-if="loading || error || empty"
 *               :loading="loading" :error="error" :empty="items.length === 0"
 *               @retry="load" />
 *   <view v-else>...列表...</view>
 */
export default {
  name: 'state-view',
  props: {
    loading: {
      type: Boolean,
      default: false
    },
    error: {
      type: String,
      default: ''
    },
    empty: {
      type: Boolean,
      default: false
    },
    emptyText: {
      type: String,
      default: '没有数据'
    }
  }
}
</script>

<style>
.state-view {
  padding: 72rpx 40rpx 80rpx;
  text-align: center;
}
.state-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.state-text {
  display: block;
  margin-top: 28rpx;
  font-size: 28rpx;
  color: #5C6678;
  line-height: 40rpx;
}
.state-sub {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #A9B0BD;
}

/* Loading：三个呼吸圆点 */
.dots {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 120rpx;
}
.dot {
  width: 20rpx;
  height: 20rpx;
  margin: 0 10rpx;
  border-radius: 50%;
  background: #AFC2F9;
  animation: dot-breath 1.2s ease-in-out infinite;
}
.dot-1 {
  animation-delay: 0s;
}
.dot-2 {
  animation-delay: 0.18s;
  background: #93ADF7;
}
.dot-3 {
  animation-delay: 0.36s;
  background: #7C9BF5;
}
@keyframes dot-breath {
  0%,
  100% {
    transform: translateY(0) scale(1);
    opacity: 0.45;
  }
  50% {
    transform: translateY(-14rpx) scale(1.15);
    opacity: 1;
  }
}

/* 空态插画：一张淡色纸张 + 气泡 + 小圆点 */
.illu {
  position: relative;
  width: 260rpx;
  height: 200rpx;
}
.illu-empty {
  display: flex;
  align-items: center;
  justify-content: center;
}
.sheet {
  width: 168rpx;
  height: 190rpx;
  padding: 28rpx 20rpx;
  border-radius: 20rpx;
  background: linear-gradient(180deg, #FFFFFF 0%, #F3F6FD 100%);
  border: 2rpx solid #E6EAF3;
  box-shadow: 0 12rpx 28rpx rgba(124, 155, 245, 0.12);
  box-sizing: border-box;
  transform: rotate(-6deg);
}
.sheet-line {
  height: 12rpx;
  border-radius: 8rpx;
  background: #E1E8F8;
  margin-bottom: 16rpx;
}
.sheet-line.short {
  width: 60%;
  background: #D8E2F8;
}
.illu-bubble {
  position: absolute;
  right: 18rpx;
  top: 18rpx;
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #E9F3EF;
  border: 2rpx solid #D6EBE2;
}
.illu-dot {
  position: absolute;
  left: 24rpx;
  bottom: 14rpx;
  width: 26rpx;
  height: 26rpx;
  border-radius: 50%;
  background: #F2E7D8;
  border: 2rpx solid #EBDCC6;
}

/* 错误插画：淡珊瑚圆环 + 感叹号 */
.illu-error {
  display: flex;
  align-items: center;
  justify-content: center;
}
.illu-ring {
  position: absolute;
  width: 168rpx;
  height: 168rpx;
  border-radius: 50%;
  background: #FDEDED;
  border: 2rpx solid #F6D9D9;
}
.error-mark {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 2;
}
.mark-bar {
  width: 12rpx;
  height: 62rpx;
  border-radius: 8rpx;
  background: #EB9A9A;
}
.mark-dot {
  width: 12rpx;
  height: 12rpx;
  margin-top: 10rpx;
  border-radius: 50%;
  background: #EB9A9A;
}
.state-retry {
  margin-top: 32rpx;
  padding: 0 56rpx;
  height: 72rpx;
  line-height: 72rpx;
  font-size: 26rpx;
  color: #7C9BF5;
  background: #ffffff;
  border: 1rpx solid #DCE4F6;
  border-radius: 36rpx;
  box-shadow: 0 8rpx 20rpx rgba(124, 155, 245, 0.12);
}
</style>
