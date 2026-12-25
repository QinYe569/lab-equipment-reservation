<template>
  <view class="page">
    <view class="hero">
      <view class="hero-deco deco-1"></view>
      <view class="hero-deco deco-2"></view>
      <text class="hero-title">设备大厅</text>
      <text class="hero-sub">按实验室与状态筛选，快速找到可预约的设备</text>

      <view class="stats">
        <view class="stat">
          <text class="stat-num">{{ totalElements }}</text>
          <text class="stat-label">设备总数</text>
        </view>
        <view class="stat-split"></view>
        <view class="stat">
          <text class="stat-num">{{ labs.length }}</text>
          <text class="stat-label">实验室</text>
        </view>
        <view class="stat-split"></view>
        <view class="stat">
          <text class="stat-num">{{ items.length }}</text>
          <text class="stat-label">本页结果</text>
        </view>
      </view>
    </view>

    <view class="filter">
      <view class="search-row">
        <input
          class="search"
          v-model="keyword"
          confirm-type="search"
          placeholder="搜索设备名称"
          @confirm="onSearch" />
        <button class="search-btn" size="mini" @click="onSearch">查询</button>
      </view>

      <view class="picker-row">
        <view class="picker-box">
          <view class="picker-dot"></view>
          <picker class="lab-picker" :range="labNames" @change="onLabChange">
            <view class="picker-text">{{ labNames[labIndex] }} ▾</view>
          </picker>
        </view>
        <button v-if="isAdmin" class="add-btn" size="mini" @click="goCreate">新增设备</button>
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

    <view class="rec-card" @click="goRecommend">
      <view class="rec-icon">
        <text class="rec-icon-text">✦</text>
      </view>
      <view class="rec-body">
        <text class="rec-title">实验推荐</text>
        <text class="rec-sub">按年级推荐适合做的实验</text>
      </view>
      <text class="rec-arrow">›</text>
    </view>

    <view class="section">
      <view class="section-bar"></view>
      <text class="section-title">设备列表</text>
      <text class="section-tip">共 {{ totalElements }} 台</text>
    </view>

    <view class="list">
      <state-view
        v-if="loading || error || empty"
        :loading="loading"
        :error="error"
        :empty="empty"
        empty-text="没有找到符合条件的设备"
        @retry="load" />

      <view v-else>
        <equipment-card
          v-for="item in items"
          :key="item.id"
          :equipment="item"
          @open="goDetail" />

        <view class="pager">
          <button class="pager-btn" size="mini" :disabled="page <= 0" @click="prevPage">上一页</button>
          <text class="pager-text">第 {{ page + 1 }} / {{ totalPages }} 页 · 共 {{ totalElements }} 条</text>
          <button class="pager-btn" size="mini" :disabled="page >= totalPages - 1" @click="nextPage">下一页</button>
        </view>
      </view>
    </view>

    <view class="footer-tip">
      <view class="footer-dot"></view>
      <text class="footer-text">点击卡片查看设备详情与预约入口</text>
    </view>
  </view>
</template>

<script>
import { listEquipments } from '../../api/equipment.js'
import { listLaboratories } from '../../api/laboratory.js'
import { TOKEN_KEY, CURRENT_USER_KEY, PAGE_SIZE } from '../../common/config.js'

export default {
  data() {
    return {
      keyword: '',
      labs: [],
      labIndex: 0,
      status: '',
      statusOptions: [
        { label: '全部', value: '' },
        { label: '可预约', value: 'AVAILABLE' },
        { label: '维护中', value: 'MAINTENANCE' },
        { label: '已报废', value: 'RETIRED' }
      ],
      items: [],
      loading: false,
      error: '',
      page: 0,
      totalPages: 0,
      totalElements: 0,
      isAdmin: false
    }
  },
  computed: {
    labNames() {
      const names = ['全部实验室']
      this.labs.forEach((lab) => names.push(lab.name))
      return names
    },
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
    this.isAdmin = user.role === 'ADMIN'
    this.loadLabs()
    // 第 17 课的刷新机制：每次进入页面都重新请求
    this.load()
  },
  methods: {
    async loadLabs() {
      try {
        const body = await listLaboratories()
        if (body.code === 0) {
          this.labs = body.data
        }
      } catch (e) {
        // 实验室列表失败不阻塞主列表，筛选下拉退化为「全部实验室」
      }
    },
    async load() {
      this.loading = true
      this.error = ''
      // 查询参数交给 uni.request 拼接，中文关键字会被自动编码
      const params = { page: this.page, size: PAGE_SIZE }
      const kw = this.keyword.trim()
      if (kw !== '') {
        params.keyword = kw
      }
      if (this.labIndex > 0) {
        params.labId = this.labs[this.labIndex - 1].id
      }
      if (this.status !== '') {
        params.status = this.status
      }

      try {
        const body = await listEquipments(params)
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
    onSearch() {
      // 换筛选条件必须把页码重置为 0，否则可能拿到空列表
      this.page = 0
      this.load()
    },
    onLabChange(e) {
      this.labIndex = Number(e.detail.value)
      this.page = 0
      this.load()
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
    goDetail(equipment) {
      // 防御：拿不到设备对象或 id 时不跳转，避免请求 /api/equipments/undefined
      if (!equipment || !equipment.id) {
        return
      }
      uni.navigateTo({ url: '/pages/equipment/detail?id=' + equipment.id })
    },
    goCreate() {
      uni.navigateTo({ url: '/pages/equipment/edit' })
    },
    goRecommend() {
      uni.navigateTo({ url: '/pages/recommend/recommend' })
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

/* 顶部渐变头图 + 统计 */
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
  width: 320rpx;
  height: 320rpx;
  right: -110rpx;
  top: -120rpx;
  background: radial-gradient(circle at 40% 40%, rgba(168, 190, 248, 0.55), rgba(168, 190, 248, 0));
}
.deco-2 {
  width: 220rpx;
  height: 220rpx;
  left: -80rpx;
  bottom: -60rpx;
  background: radial-gradient(circle at 50% 50%, rgba(127, 200, 169, 0.22), rgba(127, 200, 169, 0));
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
}
.stats {
  position: relative;
  display: flex;
  align-items: center;
  margin-top: 30rpx;
  padding: 22rpx 0;
  background: rgba(255, 255, 255, 0.72);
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

/* 筛选卡片：上移压住头图边缘，避免空白感 */
.filter {
  position: relative;
  margin: -56rpx 24rpx 0;
  padding: 24rpx 24rpx 16rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 10rpx 30rpx rgba(124, 155, 245, 0.12);
}
.search-row {
  display: flex;
  align-items: center;
}
.search {
  flex: 1;
  height: 72rpx;
  padding: 0 24rpx;
  background: #F4F6FC;
  border-radius: 36rpx;
  font-size: 26rpx;
}
.search-btn {
  margin-left: 16rpx;
  height: 68rpx;
  line-height: 68rpx;
  padding: 0 32rpx;
  background: linear-gradient(135deg, #9AB2F9 0%, #7C9BF5 100%);
  color: #ffffff;
  font-size: 24rpx;
  border-radius: 34rpx;
  box-shadow: 0 8rpx 18rpx rgba(124, 155, 245, 0.24);
}
.picker-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8rpx;
}
.picker-box {
  display: flex;
  align-items: center;
  flex: 1;
}
.picker-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 10rpx;
  border-radius: 50%;
  background: #7FC8A9;
}
.lab-picker {
  flex: 1;
}
.picker-text {
  font-size: 26rpx;
  color: #5C79D9;
  line-height: 60rpx;
}
.add-btn {
  height: 56rpx;
  line-height: 56rpx;
  padding: 0 24rpx;
  background: #EAF7F1;
  color: #5FAF8C;
  font-size: 22rpx;
  border-radius: 28rpx;
}
.chips {
  display: flex;
  margin-top: 4rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #F3F5FB;
}
.chip {
  padding: 8rpx 24rpx;
  margin-right: 14rpx;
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

/* 实验推荐入口卡片 */
.rec-card {
  display: flex;
  align-items: center;
  margin: 20rpx 24rpx 0;
  padding: 22rpx 26rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 6rpx 18rpx rgba(124, 155, 245, 0.10);
}
.rec-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 72rpx;
  height: 72rpx;
  border-radius: 22rpx;
  background: #EAF0FE;
}
.rec-icon-text {
  font-size: 32rpx;
  color: #7C9BF5;
}
.rec-body {
  flex: 1;
  margin-left: 20rpx;
}
.rec-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #2E3440;
}
.rec-sub {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #8A94A6;
}
.rec-arrow {
  font-size: 30rpx;
  color: #C3CDE4;
}

/* 区块标题：小色条 + 标题 + 数量 */
.section {
  display: flex;
  align-items: center;
  padding: 30rpx 28rpx 12rpx;
}
.section-bar {
  width: 6rpx;
  height: 26rpx;
  margin-right: 12rpx;
  border-radius: 4rpx;
  background: #AFC2F9;
}
.section-title {
  flex: 1;
  font-size: 28rpx;
  font-weight: 600;
  color: #2E3440;
}
.section-tip {
  font-size: 22rpx;
  color: #A9B0BD;
}

.list {
  padding: 0 24rpx;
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
}
.footer-dot {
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
