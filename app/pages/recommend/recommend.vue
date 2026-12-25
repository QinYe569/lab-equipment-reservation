<template>
  <view class="page">
    <view class="hero">
      <view class="hero-deco deco-1"></view>
      <view class="hero-deco deco-2"></view>
      <text class="hero-title">实验推荐</text>
      <text class="hero-sub">按年级看看适合做的实验，再挑设备预约</text>

      <view class="stats">
        <view class="stat">
          <text class="stat-num">{{ items.length }}</text>
          <text class="stat-label">推荐条数</text>
        </view>
        <view class="stat-split"></view>
        <view class="stat">
          <text class="stat-num">{{ grade }}</text>
          <text class="stat-label">当前年级</text>
        </view>
        <view class="stat-split"></view>
        <view class="stat">
          <text class="stat-num source-num">{{ sourceText }}</text>
          <text class="stat-label">数据来源</text>
        </view>
      </view>
    </view>

    <view class="filter">
      <view class="filter-head">
        <view class="filter-bar"></view>
        <text class="filter-title">选择年级</text>
      </view>
      <view class="chips">
        <view
          v-for="item in gradeOptions"
          :key="item"
          class="chip"
          :class="{ 'chip-active': grade === item }"
          @click="changeGrade(item)">
          {{ item }}
        </view>
      </view>
      <text class="filter-tip">切换年级后自动重新获取推荐</text>
    </view>

    <view class="list">
      <state-view
        v-if="loading || error || empty"
        :loading="loading"
        :error="error"
        :empty="empty"
        empty-text="这个年级暂时没有推荐结果"
        @retry="load" />

      <view v-else>
        <view v-for="(item, index) in items" :key="item.name" class="card">
          <view class="accent" :class="accentClass(item.difficulty)"></view>

          <view class="card-head">
            <text class="rank">{{ index + 1 }}</text>
            <text class="name">{{ item.name }}</text>
            <text class="tag" :class="tagClass(item.difficulty)">{{ item.difficulty }}</text>
          </view>

          <text class="reason">{{ item.reason }}</text>
        </view>

        <view class="source-row">
          <view class="source-dot"></view>
          <text class="source-text">数据来源：{{ sourceText }}</text>
        </view>

        <view class="tip-box">
          <text class="tip-text">{{ tip }}</text>
        </view>
      </view>
    </view>

    <view class="footer-tip">
      <view class="footer-dot"></view>
      <text class="footer-text">推荐仅供参考，具体以设备当前状态为准</text>
    </view>
  </view>
</template>

<script>
import { getRecommend } from '../../api/recommend.js'
import { TOKEN_KEY } from '../../common/config.js'

export default {
  data() {
    return {
      grade: '大一',
      gradeOptions: ['大一', '大二', '大三', '大四'],
      items: [],
      source: '',
      tip: '',
      loading: false,
      error: ''
    }
  },
  computed: {
    empty() {
      return this.items.length === 0
    },
    // 大模型不可用时后端会自动降级，前端只改这行小字，不做额外处理
    sourceText() {
      if (!this.source) {
        return '—'
      }
      return this.source === 'RULE' ? '本地规则' : '大模型'
    }
  },
  onShow() {
    if (!uni.getStorageSync(TOKEN_KEY)) {
      uni.reLaunch({ url: '/pages/login/login' })
      return
    }
    // 已经拿到过结果就不重复请求，年级切换时才重新拉取
    if (this.items.length === 0 && !this.loading) {
      this.load()
    }
  },
  methods: {
    async load() {
      this.loading = true
      this.error = ''
      try {
        const body = await getRecommend(this.grade)
        this.loading = false
        if (body.code === 0) {
          this.items = body.data.items || []
          this.source = body.data.source
          this.tip = body.data.tip || ''
        } else {
          this.error = body.message
        }
      } catch (e) {
        this.loading = false
        this.error = '连不上后端，请检查网络或 BASE_URL'
      }
    },
    changeGrade(value) {
      if (this.grade === value) {
        return
      }
      this.grade = value
      this.items = []
      this.source = ''
      this.tip = ''
      this.load()
    },
    // 难度是中文，样式类名用英文，避免中文类名在不同端解析不一致
    accentClass(difficulty) {
      if (difficulty === '进阶') {
        return 'accent-advanced'
      }
      if (difficulty === '综合') {
        return 'accent-full'
      }
      return 'accent-basic'
    },
    tagClass(difficulty) {
      if (difficulty === '进阶') {
        return 'tag-advanced'
      }
      if (difficulty === '综合') {
        return 'tag-full'
      }
      return 'tag-basic'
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
  background: linear-gradient(160deg, #E9F0FE 0%, #F1F5FD 58%, #F6F7FB 100%);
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
  background: radial-gradient(circle at 40% 40%, rgba(168, 190, 248, 0.52), rgba(168, 190, 248, 0));
}
.deco-2 {
  width: 200rpx;
  height: 200rpx;
  left: -70rpx;
  bottom: -50rpx;
  background: radial-gradient(circle at 50% 50%, rgba(127, 200, 169, 0.24), rgba(127, 200, 169, 0));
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
  color: #5C79D9;
}
.source-num {
  font-size: 28rpx;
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
  padding: 22rpx 24rpx 18rpx;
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
  background: #AFC2F9;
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
  padding: 8rpx 28rpx;
  margin: 0 14rpx 8rpx 0;
  font-size: 24rpx;
  color: #5C6678;
  background: #F6F7FB;
  border-radius: 24rpx;
}
.chip-active {
  color: #ffffff;
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  box-shadow: 0 6rpx 14rpx rgba(124, 155, 245, 0.26);
}
.filter-tip {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #A9B0BD;
}

.list {
  padding: 24rpx 24rpx 0;
}
.card {
  position: relative;
  padding: 24rpx 24rpx 22rpx 32rpx;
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
.accent-basic {
  background: linear-gradient(180deg, #A9DFC9 0%, #7FC8A9 100%);
}
.accent-advanced {
  background: linear-gradient(180deg, #F6D9B0 0%, #EFC488 100%);
}
.accent-full {
  background: linear-gradient(180deg, #AFC2F9 0%, #7C9BF5 100%);
}
.card-head {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}
.rank {
  width: 40rpx;
  height: 40rpx;
  margin-right: 14rpx;
  font-size: 22rpx;
  line-height: 40rpx;
  text-align: center;
  color: #5C79D9;
  background: #EAF0FE;
  border-radius: 12rpx;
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
.tag {
  flex-shrink: 0;
  padding: 4rpx 14rpx;
  font-size: 22rpx;
  border-radius: 20rpx;
}
.tag-basic {
  color: #5FAF8C;
  background: #EAF7F1;
}
.tag-advanced {
  color: #C99A56;
  background: #FDF4E7;
}
.tag-full {
  color: #5C79D9;
  background: #EAF0FE;
}
.reason {
  display: block;
  font-size: 24rpx;
  color: #5C6678;
  line-height: 36rpx;
}

.source-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 8rpx;
}
.source-dot {
  width: 8rpx;
  height: 8rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #AFC2F9;
}
.source-text {
  font-size: 22rpx;
  color: #8A94A6;
}

.tip-box {
  margin-top: 20rpx;
  padding: 20rpx 24rpx;
  background: #F1F5FD;
  border-radius: 20rpx;
}
.tip-text {
  font-size: 22rpx;
  color: #5C79D9;
  line-height: 34rpx;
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
