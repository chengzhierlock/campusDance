<template>
  <view class="container">
    <!-- 用户信息卡片 -->
    <view class="card user-card">
      <view class="user-avatar-section">
        <view class="avatar-ring">
          <image 
            class="user-avatar" 
            :src="userInfo?.avatar || '/static/logo.png'" 
            mode="aspectFill"
          />
        </view>
        <view class="user-status">
          <view class="status-dot"></view>
          <text class="text-caption">在线</text>
        </view>
      </view>
      
      <view class="user-info">
        <text class="heading-2">{{ displayNickname }}</text>
        <text class="text-body" v-if="isAdmin">管理员</text>
        <text class="text-body" v-else-if="isLoggedIn">欢迎来到 CampusDance</text>
        <text class="text-body" v-else>点击登录开始使用</text>
      </view>

      <view class="user-stats">
        <view class="stat-item">
          <text class="stat-number">0</text>
          <text class="stat-label">预约课程</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-number">0</text>
          <text class="stat-label">学习时长</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item">
          <text class="stat-number">0</text>
          <text class="stat-label">舞种体验</text>
        </view>
      </view>
    </view>

    <!-- 功能列表 -->
    <view class="card menu-card">
      <!-- 完善个人信息 -->
      <view v-if="isLoggedIn" class="menu-item" @click="goToEditProfile">
        <view class="menu-icon" style="background: rgba(59, 130, 246, 0.12);">👤</view>
        <text class="menu-text">完善个人信息</text>
        <view class="menu-arrow">→</view>
      </view>
      <view v-if="isLoggedIn" class="menu-divider"></view>
      <view class="menu-item" @click="goToBookings">
        <view class="menu-icon">📅</view>
        <text class="menu-text">我的预约</text>
        <view class="menu-arrow">→</view>
      </view>
      <view class="menu-divider"></view>
      <!-- 管理员专属入口 -->
      <view v-if="isAdmin" class="menu-item" @click="goToCourseManage">
        <view class="menu-icon" style="background: rgba(157, 78, 221, 0.12);">⚡</view>
        <text class="menu-text">课程管理</text>
        <view class="menu-arrow">→</view>
      </view>
      <view v-if="isAdmin" class="menu-divider"></view>
      <view class="menu-item" @click="goToSettings">
        <view class="menu-icon">⚙️</view>
        <text class="menu-text">设置</text>
        <view class="menu-arrow">→</view>
      </view>
    </view>

    <!-- 登录/退出按钮 -->
    <button 
      v-if="!isLoggedIn" 
      class="btn-primary w-full" 
      @click="goToLogin"
    >
      <text>登录</text>
    </button>
    <button 
      v-else 
      class="btn-secondary w-full" 
      @click="handleLogout"
    >
      <text>退出登录</text>
    </button>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 用户信息
const userInfo = computed(() => userStore.userInfo)
const isLoggedIn = computed(() => userStore.isLoggedIn)
const isAdmin = computed(() => userStore.isAdmin)

// 用户昵称显示
const displayNickname = computed(() => {
  if (!isLoggedIn.value) return '未登录'
  return userInfo.value?.nickname || userInfo.value?.username || '街舞爱好者'
})

// 返回首页
const goBack = () => {
  uni.switchTab({
    url: '/pages/index/index'
  })
}

// 去登录
const goToLogin = () => {
  uni.navigateTo({
    url: '/pages/login/login'
  })
}

// 退出登录
const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}

// 完善个人信息
const goToEditProfile = () => {
  if (!userStore.checkLogin('/pages/profile-edit/profile-edit')) return
  uni.navigateTo({
    url: '/pages/profile-edit/profile-edit'
  })
}

// 我的预约
const goToBookings = () => {
  if (!userStore.checkLogin('/pages/bookings/bookings')) return
  uni.navigateTo({
    url: '/pages/bookings/bookings'
  })
}

// 课程管理（管理员）
const goToCourseManage = () => {
  uni.navigateTo({
    url: '/pages/course-manage/course-manage'
  })
}

// 设置
const goToSettings = () => {
  uni.showToast({
    title: '功能开发中',
    icon: 'none'
  })
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8F9FA 0%, #FFFFFF 50%, #F8F9FA 100%);
  padding: 48rpx 32rpx;
  padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}

/* 用户卡片 */
.user-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx;
  margin-bottom: 32rpx;
  background: linear-gradient(135deg, #FFF5F2 0%, #FFFFFF 100%);
  border: 2rpx solid rgba(255, 107, 53, 0.15);
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.user-avatar-section {
  position: relative;
  margin-bottom: 32rpx;
}

.avatar-ring {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  padding: 6rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  box-shadow: 0 0 30rpx rgba(255, 107, 53, 0.3);
}

.user-avatar {
  width: 148rpx;
  height: 148rpx;
  border-radius: 50%;
  background: #F0F2F5;
}

.user-status {
  position: absolute;
  bottom: 8rpx;
  right: 8rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: rgba(80, 200, 120, 0.15);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
}

.status-dot {
  width: 16rpx;
  height: 16rpx;
  background: #50C878;
  border-radius: 50%;
  box-shadow: 0 0 8rpx rgba(80, 200, 120, 0.4);
}

.user-info {
  text-align: center;
  margin-bottom: 48rpx;
}

/* 统计数据 */
.user-stats {
  display: flex;
  align-items: center;
  justify-content: space-around;
  width: 100%;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.stat-number {
  font-size: 40rpx;
  font-weight: 800;
  color: #FF6B35;
}

.stat-label {
  font-size: 24rpx;
  color: #999999;
}

.stat-divider {
  width: 2rpx;
  height: 60rpx;
  background: #E8E8E8;
}

/* 菜单卡片 */
.menu-card {
  margin-bottom: 32rpx;
  padding: 16rpx 0;
  background: #FFFFFF;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
  border-radius: 24rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 24rpx 32rpx;
  transition: all 0.3s ease;
}

.menu-item:active {
  background: rgba(255, 107, 53, 0.08);
}

.menu-icon {
  width: 64rpx;
  height: 64rpx;
  background: rgba(255, 107, 53, 0.12);
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  margin-right: 24rpx;
}

.menu-text {
  flex: 1;
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
}

.menu-arrow {
  font-size: 28rpx;
  color: #CCCCCC;
}

.menu-divider {
  height: 2rpx;
  background: #F0F2F5;
  margin: 0 32rpx;
}
</style>
