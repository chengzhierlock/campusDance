<template>
  <view class="container">
    <!-- 页面标题 -->
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">←</text>
      </view>
      <text class="heading-1">我的预约</text>
      <view class="header-right"></view>
    </view>

    <!-- 筛选标签 -->
    <view class="filter-tabs">
      <view 
        v-for="tab in filterTabs" 
        :key="tab.value"
        class="tab-item"
        :class="{ 'tab-active': currentTab === tab.value }"
        @click="selectTab(tab.value)"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <text v-if="tab.count > 0" class="tab-badge">{{ tab.count }}</text>
      </view>
    </view>

    <!-- 预约列表 -->
    <scroll-view class="booking-list" scroll-y refresher-enabled @refresherrefresh="onRefresh">
      <!-- 空状态 -->
      <view v-if="filteredBookings.length === 0" class="empty-state">
        <text class="empty-icon">📅</text>
        <text class="empty-title">暂无预约</text>
        <text class="empty-desc">{{ emptyDesc }}</text>
        <button class="btn-explore" @click="goToCourses">去预约课程</button>
      </view>

      <!-- 预约卡片 -->
      <view 
        v-for="booking in filteredBookings" 
        :key="booking.id"
        class="booking-card"
        :class="`status-${booking.status}`"
      >
        <!-- 状态标签 -->
        <view class="status-tag" :class="`status-${booking.status}`">
          {{ getStatusLabel(booking.status) }}
        </view>

        <!-- 课程信息 -->
        <view class="course-info">
          <view class="info-header">
            <text class="course-name">{{ booking.courseName }}</text>
            <view class="tag" :class="`tag-${booking.danceStyle}`">
              {{ getStyleLabel(booking.danceStyle) }}
            </view>
          </view>

          <view class="info-detail">
            <view class="detail-row">
              <text class="detail-icon">📅</text>
              <text class="detail-text">{{ booking.date }} {{ booking.weekDay }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-icon">⏰</text>
              <text class="detail-text">{{ booking.startTime }} - {{ booking.endTime }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-icon">📍</text>
              <text class="detail-text">{{ booking.location }}</text>
            </view>
            <view class="detail-row">
              <text class="detail-icon">👤</text>
              <text class="detail-text">{{ booking.instructor }}</text>
            </view>
          </view>
        </view>

        <!-- 操作按钮 -->
        <view class="card-actions">
          <button 
            v-if="booking.status === 'upcoming'"
            class="btn-cancel"
            @click="cancelBooking(booking)"
          >
            取消预约
          </button>
          <button 
            v-if="booking.status === 'completed' && !booking.hasReviewed"
            class="btn-review"
            @click="goToReview(booking)"
          >
            去评价
          </button>
          <button 
            v-if="booking.status === 'completed' && booking.hasReviewed"
            class="btn-view"
            @click="viewReview(booking)"
          >
            查看评价
          </button>
          <button 
            v-if="booking.status === 'cancelled'"
            class="btn-rebook"
            @click="rebookCourse(booking)"
          >
            重新预约
          </button>
        </view>

        <!-- 预约信息 -->
        <view class="booking-meta">
          <text class="meta-text">预约时间: {{ booking.bookingTime }}</text>
          <text class="meta-text">预约编号: {{ booking.bookingNo }}</text>
        </view>
      </view>

      <!-- 底部安全区域 -->
      <view class="safe-area-bottom" style="height: 40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { api } from '@/utils/api'

const userStore = useUserStore()

// 筛选标签
const filterTabs = ref([
  { label: '全部', value: 'all', count: 0 },
  { label: '待上课', value: 'upcoming', count: 0 },
  { label: '已完成', value: 'completed', count: 0 },
  { label: '已取消', value: 'cancelled', count: 0 }
])

// 响应式数据
const currentTab = ref('all')
const bookings = ref([])
const isRefreshing = ref(false)

// 状态映射
const statusMap = {
  upcoming: '待上课',
  completed: '已完成',
  cancelled: '已取消'
}

// 舞种映射
const styleMap = {
  hiphop: 'Hip-hop',
  jazz: 'Jazz',
  breaking: 'Breaking',
  popping: 'Popping',
  locking: 'Locking',
  urban: 'Urban'
}

// 筛选后的预约
const filteredBookings = computed(() => {
  if (currentTab.value === 'all') {
    return bookings.value
  }
  return bookings.value.filter(b => b.status === currentTab.value)
})

// 空状态描述
const emptyDesc = computed(() => {
  const descMap = {
    all: '还没有预约任何课程，快去预约吧',
    upcoming: '没有待上课的预约',
    completed: '还没有已完成的课程',
    cancelled: '没有已取消的预约'
  }
  return descMap[currentTab.value]
})

// 获取状态标签
const getStatusLabel = (status) => statusMap[status] || status

// 获取舞种标签
const getStyleLabel = (style) => styleMap[style] || style

// 选择标签
const selectTab = (tab) => {
  currentTab.value = tab
}

// 返回上一页
const goBack = () => {
  uni.navigateBack()
}

// 去课程页面
const goToCourses = () => {
  uni.switchTab({
    url: '/pages/courses/courses'
  })
}

// 加载预约数据
const loadBookings = async () => {
  try {
    const res = await api.booking.list()
    
    // 转换后端数据格式为前端格式
    bookings.value = res.data.map(booking => ({
      id: booking.id,
      bookingNo: booking.bookingNo,
      courseId: booking.courseId,
      courseName: booking.courseName,
      danceStyle: booking.danceStyle,
      date: booking.courseDate,
      weekDay: getWeekDay(booking.courseDate),
      startTime: booking.startTime,
      endTime: booking.endTime,
      location: booking.location,
      instructor: booking.instructor,
      status: booking.status,
      bookingTime: booking.bookedAt,
      hasReviewed: !!booking.reviewContent
    }))
    
    // 更新标签计数
    filterTabs.value[1].count = bookings.value.filter(b => b.status === 'upcoming').length
    filterTabs.value[2].count = bookings.value.filter(b => b.status === 'completed').length
    filterTabs.value[3].count = bookings.value.filter(b => b.status === 'cancelled').length
  } catch (error) {
    console.error('加载预约失败:', error)
  }
}

// 获取星期几
const getWeekDay = (dateStr) => {
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const date = new Date(dateStr)
  return weekDays[date.getDay()]
}

// 下拉刷新
const onRefresh = async () => {
  isRefreshing.value = true
  await loadBookings()
  isRefreshing.value = false
}

// 取消预约
const cancelBooking = async (booking) => {
  uni.showModal({
    title: '取消预约',
    content: `确定要取消 ${booking.courseName} 的预约吗？`,
    confirmColor: '#FF6B35',
    success: async (res) => {
      if (res.confirm) {
        try {
          await api.booking.cancel(booking.id)
          uni.showToast({ title: '取消成功', icon: 'success' })
          await loadBookings()
        } catch (error) {
          console.error('取消预约失败:', error)
        }
      }
    }
  })
}

// 去评价
const goToReview = (booking) => {
  uni.navigateTo({
    url: `/pages/review/review?bookingId=${booking.id}`
  })
}

// 查看评价
const viewReview = (booking) => {
  uni.showToast({
    title: '查看评价功能开发中',
    icon: 'none'
  })
}

// 重新预约
const rebookCourse = (booking) => {
  uni.switchTab({
    url: '/pages/courses/courses'
  })
}

// 页面加载
onMounted(() => {
  // 检查登录状态
  if (!userStore.checkLogin('/pages/bookings/bookings')) {
    return
  }
  loadBookings()
})
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8F9FA 0%, #FFFFFF 100%);
  display: flex;
  flex-direction: column;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 48rpx 32rpx 24rpx;
}

.header-left {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-icon {
  font-size: 40rpx;
  color: #333333;
  font-weight: 600;
}

.header-right {
  width: 80rpx;
}

/* 筛选标签 */
.filter-tabs {
  display: flex;
  padding: 0 32rpx 24rpx;
  gap: 16rpx;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 16rpx 32rpx;
  background: #F0F2F5;
  border-radius: 32rpx;
  transition: all 0.3s ease;
}

.tab-active {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  box-shadow: 0 4rpx 12rpx rgba(255, 107, 53, 0.2);
}

.tab-active .tab-text {
  color: #FFFFFF;
}

.tab-text {
  font-size: 26rpx;
  font-weight: 500;
  color: #666666;
}

.tab-badge {
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  background: #FF6B35;
  border-radius: 16rpx;
  font-size: 20rpx;
  font-weight: 600;
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tab-active .tab-badge {
  background: #FFFFFF;
  color: #FF6B35;
}

/* 预约列表 */
.booking-list {
  flex: 1;
  padding: 0 32rpx;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 32rpx;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #999999;
  margin-bottom: 48rpx;
}

.btn-explore {
  padding: 24rpx 48rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 40rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 53, 0.3);
}

/* 预约卡片 */
.booking-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  margin-bottom: 24rpx;
  padding: 32rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;
}

/* 状态标签 */
.status-tag {
  position: absolute;
  top: 0;
  right: 0;
  padding: 12rpx 24rpx;
  border-radius: 0 24rpx 0 24rpx;
  font-size: 22rpx;
  font-weight: 600;
}

.status-upcoming {
  background: rgba(74, 144, 226, 0.15);
  color: #4A90E2;
}

.status-completed {
  background: rgba(80, 200, 120, 0.15);
  color: #50C878;
}

.status-cancelled {
  background: rgba(153, 153, 153, 0.15);
  color: #999999;
}

/* 课程信息 */
.course-info {
  margin-bottom: 24rpx;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
  padding-right: 120rpx;
}

.course-name {
  font-size: 32rpx;
  font-weight: 700;
  color: #333333;
}

.info-detail {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.detail-icon {
  font-size: 28rpx;
  width: 40rpx;
  text-align: center;
}

.detail-text {
  font-size: 26rpx;
  color: #666666;
}

/* 操作按钮 */
.card-actions {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
  padding-top: 24rpx;
  border-top: 2rpx solid #F0F2F5;
}

.btn-cancel {
  flex: 1;
  padding: 20rpx 32rpx;
  background: #F0F2F5;
  border-radius: 32rpx;
  font-size: 26rpx;
  font-weight: 600;
  color: #666666;
  border: none;
}

.btn-review {
  flex: 1;
  padding: 20rpx 32rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 32rpx;
  font-size: 26rpx;
  font-weight: 600;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 53, 0.3);
}

.btn-view {
  flex: 1;
  padding: 20rpx 32rpx;
  background: #FFFFFF;
  border: 2rpx solid #4A90E2;
  border-radius: 32rpx;
  font-size: 26rpx;
  font-weight: 600;
  color: #4A90E2;
}

.btn-rebook {
  flex: 1;
  padding: 20rpx 32rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 32rpx;
  font-size: 26rpx;
  font-weight: 600;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 53, 0.3);
}

/* 预约信息 */
.booking-meta {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding-top: 24rpx;
  border-top: 2rpx solid #F0F2F5;
}

.meta-text {
  font-size: 22rpx;
  color: #999999;
}

/* 舞种标签 */
.tag {
  display: inline-flex;
  align-items: center;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  font-size: 20rpx;
  font-weight: 600;
}

.tag-hiphop { background: rgba(232, 93, 4, 0.15); color: #E85D04; }
.tag-jazz { background: rgba(232, 62, 140, 0.15); color: #E83E8C; }
.tag-breaking { background: rgba(0, 150, 199, 0.15); color: #0096C7; }
.tag-popping { background: rgba(157, 78, 221, 0.15); color: #9D4EDD; }
.tag-locking { background: rgba(255, 183, 3, 0.15); color: #FFB703; }
.tag-urban { background: rgba(6, 214, 160, 0.15); color: #06D6A0; }
</style>
