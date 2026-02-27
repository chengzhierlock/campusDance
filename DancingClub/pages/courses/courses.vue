<template>
  <view class="container">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="heading-1">课程预约</text>
      <text class="text-caption">选择你喜欢的街舞课程</text>
    </view>

    <!-- 日期选择器 -->
    <view class="date-section">
      <scroll-view class="date-scroll" scroll-x show-scrollbar="false">
        <view 
          v-for="(date, index) in weekDates" 
          :key="index"
          class="date-item"
          :class="{ 'date-active': selectedDate === date.fullDate }"
          @click="selectDate(date.fullDate)"
        >
          <text class="date-week">{{ date.weekDay }}</text>
          <text class="date-day">{{ date.day }}</text>
        </view>
      </scroll-view>
    </view>

    <!-- 舞种筛选 -->
    <view class="filter-section">
      <scroll-view class="filter-scroll" scroll-x show-scrollbar="false">
        <view 
          v-for="style in danceStyles" 
          :key="style.value"
          class="filter-item"
          :class="{ 'filter-active': selectedStyle === style.value }"
          @click="selectStyle(style.value)"
        >
          <text class="filter-text">{{ style.label }}</text>
        </view>
      </scroll-view>
    </view>

    <!-- 课程列表 -->
    <scroll-view class="course-list" scroll-y refresher-enabled @refresherrefresh="onRefresh">
      <view v-if="filteredCourses.length === 0" class="empty-state">
        <text class="empty-icon">📅</text>
        <text class="empty-title">暂无课程</text>
        <text class="empty-desc">该日期或舞种暂无课程安排</text>
      </view>

      <view 
        v-for="course in filteredCourses" 
        :key="course.id"
        class="course-card"
        :class="{ 'course-full': course.status === 'full' }"
      >
        <!-- 课程时间 -->
        <view class="course-time">
          <text class="time-start">{{ course.startTime }}</text>
          <text class="time-duration">{{ course.duration }}分钟</text>
          <text class="time-end">{{ course.endTime }}</text>
        </view>

        <!-- 课程信息 -->
        <view class="course-info">
          <view class="course-header">
            <text class="course-name">{{ course.name }}</text>
            <view class="tag" :class="`tag-${course.danceStyle}`">
              {{ getStyleLabel(course.danceStyle) }}
            </view>
          </view>

          <view class="course-detail">
            <view class="detail-item">
              <text class="detail-icon">👤</text>
              <text class="detail-text">{{ course.instructor }}</text>
            </view>
            <view class="detail-item">
              <text class="detail-icon">📍</text>
              <text class="detail-text">{{ course.location }}</text>
            </view>
            <view class="detail-item">
              <text class="detail-icon">👥</text>
              <text class="detail-text">{{ course.booked }}/{{ course.capacity }}人</text>
            </view>
          </view>

          <!-- 进度条 -->
          <view class="progress-bar">
            <view 
              class="progress-fill" 
              :style="{ width: (course.booked / course.capacity * 100) + '%' }"
              :class="{ 'progress-high': course.booked / course.capacity > 0.8 }"
            ></view>
          </view>
        </view>

        <!-- 预约按钮 -->
        <view class="course-action">
          <button 
            v-if="course.status === 'available'"
            class="btn-book"
            @click="bookCourse(course)"
          >
            预约
          </button>
          <button 
            v-else-if="course.status === 'full'"
            class="btn-book btn-full"
            disabled
          >
            已满
          </button>
          <button 
            v-else-if="course.status === 'booked'"
            class="btn-book btn-booked"
            @click="cancelBook(course)"
          >
            已预约
          </button>
        </view>
      </view>

      <!-- 底部安全区域 -->
      <view class="safe-area-bottom" style="height: 40rpx;"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { api } from '@/utils/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 舞种选项
const danceStyles = [
  { label: '全部', value: 'all' },
  { label: 'Hip-hop', value: 'hiphop' },
  { label: 'Jazz', value: 'jazz' },
  { label: 'Breaking', value: 'breaking' },
  { label: 'Popping', value: 'popping' },
  { label: 'Locking', value: 'locking' },
  { label: 'Urban', value: 'urban' }
]

// 响应式数据
const selectedDate = ref('')
const selectedStyle = ref('all')
const courses = ref([])
const isRefreshing = ref(false)
const myBookingCourseIds = ref([])

// 生成未来7天的日期
const weekDates = computed(() => {
  const dates = []
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const today = new Date()
  
  for (let i = 0; i < 7; i++) {
    const date = new Date(today)
    date.setDate(today.getDate() + i)
    
    const month = date.getMonth() + 1
    const day = date.getDate()
    const weekDay = i === 0 ? '今天' : weekDays[date.getDay()]
    
    dates.push({
      fullDate: `${date.getFullYear()}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`,
      weekDay: weekDay,
      day: `${month}/${day}`
    })
  }
  
  return dates
})

// 筛选后的课程
const filteredCourses = computed(() => {
  let result = courses.value
  
  // 按舞种筛选
  if (selectedStyle.value !== 'all') {
    result = result.filter(c => c.danceStyle === selectedStyle.value)
  }
  
  // 按时间排序
  return result.sort((a, b) => a.startTime.localeCompare(b.startTime))
})

// 获取舞种标签
const getStyleLabel = (style) => {
  const found = danceStyles.find(s => s.value === style)
  return found ? found.label : style
}

// 选择日期
const selectDate = (date) => {
  selectedDate.value = date
  // 重新加载课程列表
  loadCourses()
}

// 选择舞种
const selectStyle = (style) => {
  selectedStyle.value = style
  // 重新加载课程列表
  loadCourses()
}

// 加载课程数据
const loadCourses = async () => {
  try {
    const params = {
      page: 1,
      size: 100
    }
    
    // 如果选择了日期，添加到查询参数
    if (selectedDate.value) {
      params.date = selectedDate.value
    }
    
    // 如果选择了舞种，添加到查询参数
    if (selectedStyle.value !== 'all') {
      params.style = selectedStyle.value
    }
    
    const res = await api.course.list(params)
    
    // 转换后端数据格式为前端格式
    courses.value = res.data.list.map(course => ({
      id: course.id,
      name: course.name,
      danceStyle: course.danceStyle,
      instructor: course.instructor,
      location: course.location,
      date: course.courseDate,
      startTime: course.startTime,
      endTime: course.endTime,
      duration: course.duration,
      capacity: course.capacity,
      booked: course.bookedCount,
      status: getCourseStatus(course)
    }))
    
    // 如果已登录，获取我的预约列表
    if (userStore.isLoggedIn) {
      await loadMyBookings()
    }
  } catch (error) {
    console.error('加载课程失败:', error)
  }
}

// 获取课程状态
const getCourseStatus = (course) => {
  // 检查是否已预约
  if (myBookingCourseIds.value.includes(course.id)) {
    return 'booked'
  }
  // 检查是否已满
  if (course.bookedCount >= course.capacity) {
    return 'full'
  }
  return 'available'
}

// 加载我的预约
const loadMyBookings = async () => {
  try {
    const res = await api.booking.list()
    myBookingCourseIds.value = res.data
      .filter(b => b.status === 'upcoming')
      .map(b => b.courseId)
    
    // 更新课程状态
    courses.value.forEach(course => {
      if (myBookingCourseIds.value.includes(course.id)) {
        course.status = 'booked'
      }
    })
  } catch (error) {
    console.error('加载预约失败:', error)
  }
}

// 下拉刷新
const onRefresh = async () => {
  isRefreshing.value = true
  await loadCourses()
  isRefreshing.value = false
}

// 预约课程
const bookCourse = async (course) => {
  // 检查登录状态
  if (!userStore.checkLogin()) return
  
  uni.showModal({
    title: '确认预约',
    content: `确定要预约 ${course.name} 吗？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          await api.booking.create({ courseId: course.id })
          uni.showToast({ title: '预约成功', icon: 'success' })
          await loadCourses()
        } catch (error) {
          console.error('预约失败:', error)
        }
      }
    }
  })
}

// 取消预约
const cancelBook = async (course) => {
  uni.showModal({
    title: '取消预约',
    content: '确定要取消预约吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          // 先找到对应的预约ID
          const bookingRes = await api.booking.list()
          const booking = bookingRes.data.find(b => b.courseId === course.id && b.status === 'upcoming')
          
          if (booking) {
            await api.booking.cancel(booking.id)
            uni.showToast({ title: '已取消', icon: 'success' })
            await loadCourses()
          }
        } catch (error) {
          console.error('取消预约失败:', error)
        }
      }
    }
  })
}

// 页面加载
onMounted(() => {
  // 默认选中今天
  selectedDate.value = weekDates.value[0].fullDate
  loadCourses()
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
  padding: 48rpx 32rpx 24rpx;
}

.page-header .heading-1 {
  display: block;
  margin-bottom: 8rpx;
}

/* 日期选择器 */
.date-section {
  padding: 0 32rpx 24rpx;
}

.date-scroll {
  white-space: nowrap;
}

.date-item {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 32rpx;
  margin-right: 16rpx;
  background: #FFFFFF;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.date-item:active {
  transform: scale(0.95);
}

.date-active {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 53, 0.3);
}

.date-active .date-week,
.date-active .date-day {
  color: #FFFFFF;
}

.date-week {
  font-size: 24rpx;
  color: #999999;
  margin-bottom: 4rpx;
}

.date-day {
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
}

/* 舞种筛选 */
.filter-section {
  padding: 0 32rpx 24rpx;
}

.filter-scroll {
  white-space: nowrap;
}

.filter-item {
  display: inline-block;
  padding: 16rpx 32rpx;
  margin-right: 16rpx;
  background: #F0F2F5;
  border-radius: 32rpx;
  transition: all 0.3s ease;
}

.filter-active {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  box-shadow: 0 4rpx 12rpx rgba(255, 107, 53, 0.2);
}

.filter-active .filter-text {
  color: #FFFFFF;
}

.filter-text {
  font-size: 26rpx;
  font-weight: 500;
  color: #666666;
}

/* 课程列表 */
.course-list {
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
}

/* 课程卡片 */
.course-card {
  display: flex;
  align-items: stretch;
  background: #FFFFFF;
  border-radius: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.course-full {
  opacity: 0.7;
}

/* 课程时间 */
.course-time {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32rpx 24rpx;
  background: linear-gradient(180deg, #FFF5F2 0%, #FFFFFF 100%);
  border-right: 2rpx solid #F0F2F5;
  min-width: 120rpx;
}

.time-start {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF6B35;
}

.time-duration {
  font-size: 20rpx;
  color: #999999;
  margin: 8rpx 0;
}

.time-end {
  font-size: 24rpx;
  color: #666666;
}

/* 课程信息 */
.course-info {
  flex: 1;
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.course-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.course-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333333;
}

/* 课程详情 */
.course-detail {
  margin-bottom: 16rpx;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.detail-icon {
  font-size: 24rpx;
}

.detail-text {
  font-size: 24rpx;
  color: #666666;
}

/* 进度条 */
.progress-bar {
  height: 8rpx;
  background: #F0F2F5;
  border-radius: 4rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #50C878 0%, #50C878 100%);
  border-radius: 4rpx;
  transition: width 0.3s ease;
}

.progress-high {
  background: linear-gradient(90deg, #FFB800 0%, #FF6B35 100%);
}

/* 预约按钮 */
.course-action {
  display: flex;
  align-items: center;
  padding: 24rpx;
}

.btn-book {
  min-width: 120rpx;
  padding: 20rpx 32rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 32rpx;
  font-size: 26rpx;
  font-weight: 600;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 53, 0.3);
}

.btn-book:active {
  transform: scale(0.95);
}

.btn-full {
  background: #CCCCCC;
  box-shadow: none;
}

.btn-booked {
  background: #50C878;
  box-shadow: 0 4rpx 16rpx rgba(80, 200, 120, 0.3);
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
