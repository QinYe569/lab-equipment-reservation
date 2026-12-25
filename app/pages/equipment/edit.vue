<template>
  <view class="page">
    <view class="intro">
      <view class="intro-deco deco-1"></view>
      <view class="intro-deco deco-2"></view>
      <text class="intro-title">{{ isEdit ? '编辑设备' : '新增设备' }}</text>
      <text class="intro-sub">{{ isEdit ? '保存后学生会立即看到最新设备信息' : '完善设备信息后即可开放给学生预约' }}</text>
      <view class="intro-tags">
        <view class="intro-tag">
          <view class="tag-dot dot-blue"></view>
          <text class="tag-text">信息完整</text>
        </view>
        <view class="intro-tag">
          <view class="tag-dot dot-green"></view>
          <text class="tag-text">图片可选</text>
        </view>
      </view>
    </view>

    <view class="card">
      <view class="card-head">
        <view class="card-bar"></view>
        <text class="card-title">基础信息</text>
        <text class="card-hint">带 * 为必填</text>
      </view>

      <view class="field">
        <text class="label">设备名称 <text class="required">*</text></text>
        <input class="input" v-model="form.name" placeholder="例如：示波器 DS1102" />
      </view>

      <view class="field">
        <text class="label">设备编号 <text class="required">*</text></text>
        <input class="input" v-model="form.code" placeholder="例如：EQ-A301-01" />
      </view>

      <view class="field">
        <text class="label">设备状态 <text class="required">*</text></text>
        <picker :range="statusLabels" :value="statusIndex" @change="onStatusChange">
          <view class="picker">{{ statusLabels[statusIndex] }} ▾</view>
        </picker>
      </view>

      <view class="field last">
        <text class="label">所属实验室 <text class="required">*</text></text>
        <picker :range="labNames" :value="labIndex" @change="onLabChange">
          <view class="picker">{{ labIndex >= 0 ? labNames[labIndex] : '请选择实验室' }} ▾</view>
        </picker>
      </view>
    </view>

    <view class="card">
      <view class="card-head">
        <view class="card-bar bar-green"></view>
        <text class="card-title">描述与图片</text>
      </view>

      <view class="field">
        <text class="label">设备说明</text>
        <textarea class="textarea" v-model="form.description" maxlength="500" placeholder="不超过 500 字，可写型号、可做的实验等" />
        <text class="counter">{{ form.description.length }} / 500</text>
      </view>

      <view class="field last">
        <text class="label">设备图片</text>
        <view class="image-row">
          <image v-if="form.imagePath" class="preview" :src="imageUrl" mode="aspectFill" @click="chooseImage" />
          <view v-else class="preview preview-empty" @click="chooseImage">
            <view class="plus-h"></view>
            <view class="plus-v"></view>
            <text class="preview-text">{{ uploading ? '上传中…' : '选图上传' }}</text>
          </view>
          <text class="image-tip">点击从相册或相机选择图片，上传后只保存相对路径，列表与详情页会自动拼上 BASE_URL 显示。</text>
        </view>
      </view>
    </view>

    <view v-if="error" class="error-box">
      <view class="error-dot"></view>
      <text class="error">{{ error }}</text>
    </view>

    <button class="submit" :disabled="submitting" @click="submit">
      {{ submitting ? '保存中…' : (isEdit ? '保存修改' : '新增设备') }}
    </button>

    <text class="footer">设备信息修改会记录在数据库中，不会影响已有预约记录</text>
  </view>
</template>

<script>
import { getEquipment, createEquipment, updateEquipment } from '../../api/equipment.js'
import { listLaboratories } from '../../api/laboratory.js'
import { TOKEN_KEY, CURRENT_USER_KEY, BASE_URL, fullUrl } from '../../common/config.js'

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      labs: [],
      labIndex: -1,
      pendingLabId: null,
      statusOptions: [
        { label: '可预约', value: 'AVAILABLE' },
        { label: '维护中', value: 'MAINTENANCE' },
        { label: '已报废', value: 'RETIRED' }
      ],
      statusIndex: 0,
      form: {
        name: '',
        code: '',
        status: 'AVAILABLE',
        description: '',
        imagePath: ''
      },
      uploading: false,
      submitting: false,
      error: ''
    }
  },
  computed: {
    statusLabels() {
      return this.statusOptions.map((item) => item.label)
    },
    labNames() {
      return this.labs.map((lab) => lab.name)
    },
    imageUrl() {
      return fullUrl(this.form.imagePath)
    }
  },
  onLoad(options) {
    const user = uni.getStorageSync(CURRENT_USER_KEY) || {}
    if (user.role !== 'ADMIN') {
      uni.showToast({ title: '仅管理员可维护设备', icon: 'none' })
      setTimeout(() => uni.navigateBack({ delta: 1 }), 800)
      return
    }
    if (options.id) {
      this.id = options.id
      this.isEdit = true
      uni.setNavigationBarTitle({ title: '编辑设备' })
      this.loadDetail()
    } else {
      uni.setNavigationBarTitle({ title: '新增设备' })
    }
    this.loadLabs()
  },
  methods: {
    async loadLabs() {
      try {
        const body = await listLaboratories()
        if (body.code === 0) {
          this.labs = body.data
          if (!this.isEdit && this.labs.length > 0) {
            this.labIndex = 0
          }
          // 编辑态下设备详情可能先返回，实验室列表到齐后再定位索引
          this.syncLabIndex()
        }
      } catch (e) {
        this.error = '实验室列表加载失败'
      }
    },
    async loadDetail() {
      try {
        const body = await getEquipment(this.id)
        if (body.code === 0) {
          const data = body.data
          this.form.name = data.name
          this.form.code = data.code
          this.form.status = data.status
          this.form.description = data.description || ''
          this.form.imagePath = data.imagePath || ''
          this.statusIndex = Math.max(0, this.statusOptions.findIndex((item) => item.value === data.status))
          if (data.lab) {
            // 等实验室列表加载完成后再定位索引
            this.pendingLabId = data.lab.id
            this.syncLabIndex()
          }
        } else {
          this.error = body.message
        }
      } catch (e) {
        this.error = '连不上后端'
      }
    },
    syncLabIndex() {
      if (this.pendingLabId && this.labs.length > 0) {
        const index = this.labs.findIndex((lab) => lab.id === this.pendingLabId)
        if (index >= 0) {
          this.labIndex = index
        }
      }
    },
    onStatusChange(e) {
      this.statusIndex = Number(e.detail.value)
      this.form.status = this.statusOptions[this.statusIndex].value
    },
    onLabChange(e) {
      this.labIndex = Number(e.detail.value)
    },
    // 设备能力：图片选择 / 拍照，选完立即上传到后端
    chooseImage() {
      if (this.uploading) {
        return
      }
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['camera', 'album'],
        success: (chooseRes) => {
          const tempPath = chooseRes.tempFilePaths[0]
          this.uploadImage(tempPath)
        }
      })
    },
    uploadImage(tempPath) {
      this.uploading = true
      const token = uni.getStorageSync(TOKEN_KEY)
      uni.uploadFile({
        url: BASE_URL + '/api/upload',
        filePath: tempPath,
        // name 必须和后端 @RequestParam("file") 一致
        name: 'file',
        header: { Authorization: 'Bearer ' + token },
        success: (res) => {
          this.uploading = false
          // uni.uploadFile 的 res.data 是字符串，必须自己 JSON.parse
          let body = null
          try {
            body = JSON.parse(res.data)
          } catch (e) {
            this.error = '上传返回内容无法解析'
            return
          }
          if (body.code === 0) {
            // 只存相对路径，显示时再拼 BASE_URL
            this.form.imagePath = body.data
          } else {
            this.error = body.message
          }
        },
        fail: () => {
          this.uploading = false
          this.error = '图片上传失败'
        }
      })
    },
    validate() {
      if (this.form.name.trim() === '') {
        this.error = '请输入设备名称'
        return false
      }
      if (this.form.code.trim() === '') {
        this.error = '请输入设备编号'
        return false
      }
      if (this.labIndex < 0) {
        this.error = '请选择所属实验室'
        return false
      }
      if (this.form.description.length > 500) {
        this.error = '设备说明不能超过 500 字'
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
        name: this.form.name.trim(),
        code: this.form.code.trim(),
        status: this.form.status,
        description: this.form.description,
        imagePath: this.form.imagePath,
        labId: this.labs[this.labIndex].id
      }
      try {
        const body = this.isEdit
          ? await updateEquipment(this.id, payload)
          : await createEquipment(payload)
        this.submitting = false
        if (body.code === 0) {
          uni.showToast({ title: this.isEdit ? '已保存' : '已新增', icon: 'success' })
          setTimeout(() => uni.navigateBack({ delta: 1 }), 600)
        } else {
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

.intro {
  position: relative;
  padding: 32rpx 28rpx;
  margin-bottom: 24rpx;
  border-radius: 26rpx;
  background: linear-gradient(140deg, #EAF0FE 0%, #F2F6FD 100%);
  overflow: hidden;
}
.intro-deco {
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
  width: 160rpx;
  height: 160rpx;
  right: 60rpx;
  bottom: -80rpx;
  background: radial-gradient(circle at 50% 50%, rgba(127, 200, 169, 0.25), rgba(127, 200, 169, 0));
}
.intro-title {
  position: relative;
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #2E3440;
}
.intro-sub {
  position: relative;
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #8A94A6;
  line-height: 34rpx;
}
.intro-tags {
  position: relative;
  display: flex;
  margin-top: 20rpx;
}
.intro-tag {
  display: flex;
  align-items: center;
  margin-right: 14rpx;
  padding: 6rpx 18rpx;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 20rpx;
}
.tag-dot {
  width: 10rpx;
  height: 10rpx;
  margin-right: 8rpx;
  border-radius: 50%;
}
.dot-blue {
  background: #7C9BF5;
}
.dot-green {
  background: #7FC8A9;
}
.tag-text {
  font-size: 20rpx;
  color: #5C6678;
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
.label {
  display: block;
  font-size: 26rpx;
  color: #5C6678;
  margin-bottom: 12rpx;
}
.required {
  color: #EB9A9A;
}
.input {
  height: 84rpx;
  padding: 0 22rpx;
  background: #F4F6FC;
  border: 1rpx solid #EDF1FA;
  border-radius: 16rpx;
  font-size: 26rpx;
  color: #2E3440;
  box-sizing: border-box;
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
  height: 170rpx;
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
.image-row {
  display: flex;
  align-items: center;
}
.preview {
  width: 190rpx;
  height: 190rpx;
  border-radius: 18rpx;
  background: #F4F6FC;
}
.preview-empty {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #F8FAFE 0%, #EFF4FD 100%);
  border: 2rpx dashed #DCE4F6;
  box-sizing: border-box;
}
.plus-h {
  width: 40rpx;
  height: 4rpx;
  border-radius: 2rpx;
  background: #B9C9EE;
}
.plus-v {
  width: 4rpx;
  height: 40rpx;
  margin-top: -22rpx;
  border-radius: 2rpx;
  background: #B9C9EE;
}
.preview-text {
  margin-top: 18rpx;
  font-size: 22rpx;
  color: #8A94A6;
}
.image-tip {
  flex: 1;
  margin-left: 22rpx;
  font-size: 22rpx;
  color: #A9B0BD;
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
