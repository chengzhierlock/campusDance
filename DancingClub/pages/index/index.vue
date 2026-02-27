<template>
  <view class="container">
    <!-- 头部区域 -->
    <view class="header">
      <view class="logo-section">
        <view class="logo-icon">🎵</view>
        <view class="logo-text">
          <text class="heading-1 text-gradient">CampusDance</text>
          <text class="text-caption">校园街舞社</text>
        </view>
      </view>
      <text class="slogan">年轻 · 潮流 · 街头</text>
    </view>

    <!-- 功能卡片 -->
    <view class="feature-cards">
      <view class="card feature-card" @click="goToCourses">
        <view class="feature-icon">📅</view>
        <view class="feature-content">
          <text class="heading-4">课程预约</text>
          <text class="text-caption">查看本周街舞课程</text>
        </view>
        <view class="feature-arrow">→</view>
      </view>

      <view class="card feature-card" @click="goToUser">
        <view class="feature-icon">👤</view>
        <view class="feature-content">
          <text class="heading-4">个人中心</text>
          <text class="text-caption">管理我的预约</text>
        </view>
        <view class="feature-arrow">→</view>
      </view>
    </view>

    <!-- 舞种展示 -->
    <view class="dance-styles">
      <text class="heading-3 section-title">热门舞种</text>
      <view class="style-tags">
        <view class="tag tag-hiphop">Hip-hop</view>
        <view class="tag tag-jazz">Jazz</view>
        <view class="tag tag-breaking">Breaking</view>
        <view class="tag tag-popping">Popping</view>
        <view class="tag tag-locking">Locking</view>
        <view class="tag tag-urban">Urban</view>
      </view>
    </view>

    <!-- 底部按钮 -->
    <view class="bottom-section">
      <button class="btn-primary w-full" @click="goToCourses">
        <text>立即探索课程</text>
      </button>
    </view>
  </view>
</template>

<script setup>
const goToCourses = () => {
  uni.switchTab({
    url: '/pages/courses/courses'
  })
}

const goToUser = () => {
  uni.switchTab({
    url: '/pages/user/user'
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

/* 头部区域 */
.header {
  margin-bottom: 64rpx;
  padding-top: 40rpx;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.logo-icon {
  width: 96rpx;
  height: 96rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 53, 0.3);
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.slogan {
  font-size: 28rpx;
  color: #999999;
  letter-spacing: 8rpx;
  text-transform: uppercase;
}

/* 功能卡片 */
.feature-cards {
  margin-bottom: 64rpx;
}

.feature-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
  transition: all 0.3s ease;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.feature-card:active {
  transform: scale(0.98);
  background: linear-gradient(135deg, #FFF5F2 0%, #FFFFFF 100%);
}

.feature-icon {
  width: 80rpx;
  height: 80rpx;
  background: rgba(255, 107, 53, 0.15);
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}

.feature-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.feature-arrow {
  font-size: 32rpx;
  color: #FF6B35;
  font-weight: 700;
}

/* 舞种展示 */
.dance-styles {
  margin-bottom: 64rpx;
}

.section-title {
  margin-bottom: 32rpx;
}

.style-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

/* 底部按钮 */
.bottom-section {
  margin-top: auto;
  padding-top: 32rpx;
}
</style>
