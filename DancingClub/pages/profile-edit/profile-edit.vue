<template>
  <view class="container">
    <!-- 页面标题 -->
    <view class="header">
      <text class="title">完善个人信息</text>
      <text class="subtitle">请设置您的头像和昵称</text>
    </view>

    <!-- 头像选择 -->
    <view class="avatar-section">
      <text class="label">头像</text>
      <view class="avatar-wrapper">
        <image 
          class="avatar" 
          :src="avatarUrl || '/static/logo.png'" 
          mode="aspectFill"
        />
        <button 
          class="avatar-btn" 
          open-type="chooseAvatar" 
          @chooseavatar="onChooseAvatar"
        >
          <text class="btn-text">更换头像</text>
        </button>
      </view>
    </view>

    <!-- 昵称输入 -->
    <view class="nickname-section">
      <text class="label">昵称</text>
      <input 
        class="nickname-input"
        type="nickname"
        v-model="nickname"
        placeholder="请输入昵称"
        @blur="onGetNickname"
      />
    </view>

    <!-- 保存按钮 -->
    <button 
      class="btn-save"
      :class="{ 'btn-disabled': !canSave || isLoading }"
      :disabled="!canSave || isLoading"
      @click="handleSave"
    >
      <text v-if="!isLoading">保存修改</text>
      <text v-else>保存中...</text>
    </button>

    <!-- 跳过按钮 -->
    <button class="btn-skip" @click="handleSkip">
      <text>暂不设置</text>
    </button>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { api } from '@/utils/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 响应式数据
const nickname = ref('')
const avatarUrl = ref('')
const tempAvatarPath = ref('')
const isLoading = ref(false)

// 是否可以保存
const canSave = computed(() => {
  return nickname.value.trim() || avatarUrl.value
})

// 选择头像
const onChooseAvatar = (e) => {
  const { avatarUrl: url } = e.detail
  tempAvatarPath.value = url
  avatarUrl.value = url
  console.log('选择头像:', url)
}

// 获取昵称
const onGetNickname = (e) => {
  const { value } = e.detail
  nickname.value = value
  console.log('获取昵称:', value)
}

// 上传头像到服务器
const uploadAvatar = async () => {
  if (!tempAvatarPath.value || tempAvatarPath.value.startsWith('http')) {
    // 如果没有临时路径或已经是网络地址，直接返回
    return avatarUrl.value
  }

  try {
    uni.showLoading({ title: '上传头像中...' })
    
    // 使用 uni.uploadFile 上传头像
    const token = uni.getStorageSync('token')
    const uploadRes = await new Promise((resolve, reject) => {
      uni.uploadFile({
        url: 'http://localhost:8080/api/users/avatar',
        filePath: tempAvatarPath.value,
        name: 'file',
        header: {
          'Authorization': 'Bearer ' + token
        },
        success: (res) => {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            resolve(data.data)
          } else {
            reject(new Error(data.msg))
          }
        },
        fail: (err) => {
          reject(err)
        }
      })
    })
    
    uni.hideLoading()
    return uploadRes
  } catch (error) {
    uni.hideLoading()
    console.error('上传头像失败:', error)
    uni.showToast({
      title: '头像上传失败',
      icon: 'none'
    })
    throw error
  }
}

// 保存修改
const handleSave = async () => {
  if (!canSave.value || isLoading.value) return
  
  isLoading.value = true
  
  try {
    // 1. 上传头像（如果有临时路径）
    let finalAvatarUrl = avatarUrl.value
    if (tempAvatarPath.value && tempAvatarPath.value.startsWith('http://tmp')) {
      finalAvatarUrl = await uploadAvatar()
    }
    
    // 2. 更新用户信息
    await api.user.updateProfile({
      nickname: nickname.value.trim(),
      avatarUrl: finalAvatarUrl
    })
    
    // 3. 更新本地用户信息
    userStore.updateUserInfo({
      nickname: nickname.value.trim(),
      avatar: finalAvatarUrl
    })
    
    uni.showToast({
      title: '保存成功',
      icon: 'success'
    })
    
    // 4. 返回上一页或首页
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
    
  } catch (error) {
    console.error('保存失败:', error)
    uni.showToast({
      title: '保存失败，请重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

// 跳过设置
const handleSkip = () => {
  uni.navigateBack()
}

// 页面加载时获取当前用户信息
onMounted(async () => {
  try {
    const res = await api.user.getProfile()
    if (res.data) {
      nickname.value = res.data.nickname || ''
      avatarUrl.value = res.data.avatarUrl || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8F9FA 0%, #FFFFFF 100%);
  padding: 48rpx 48rpx calc(48rpx + env(safe-area-inset-bottom));
}

/* 页面标题 */
.header {
  text-align: center;
  padding: 60rpx 0 48rpx;
}

.title {
  display: block;
  font-size: 48rpx;
  font-weight: 800;
  color: #333333;
  margin-bottom: 16rpx;
}

.subtitle {
  display: block;
  font-size: 28rpx;
  color: #999999;
}

/* 头像选择 */
.avatar-section {
  margin-bottom: 48rpx;
}

.label {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 24rpx;
}

.avatar-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24rpx;
}

.avatar {
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  background: #F5F5F5;
  border: 4rpx solid #FFFFFF;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
}

.avatar-btn {
  height: 64rpx;
  padding: 0 32rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
}

.btn-text {
  font-size: 26rpx;
  font-weight: 600;
  color: #FFFFFF;
}

/* 昵称输入 */
.nickname-section {
  margin-bottom: 48rpx;
}

.nickname-input {
  height: 96rpx;
  background: #FFFFFF;
  border: 2rpx solid #E8E8E8;
  border-radius: 16rpx;
  padding: 0 28rpx;
  font-size: 30rpx;
  color: #333333;
}

.nickname-input:focus {
  border-color: #FF6B35;
  box-shadow: 0 0 0 4rpx rgba(255, 107, 53, 0.1);
}

/* 保存按钮 */
.btn-save {
  height: 96rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  font-weight: 700;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 8rpx 32rpx rgba(255, 107, 53, 0.3);
  margin-bottom: 24rpx;
}

.btn-save:active {
  transform: scale(0.98);
}

.btn-disabled {
  background: #CCCCCC;
  box-shadow: none;
}

/* 跳过按钮 */
.btn-skip {
  height: 80rpx;
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #999999;
  border: none;
}

.btn-skip:active {
  color: #666666;
}
</style>
