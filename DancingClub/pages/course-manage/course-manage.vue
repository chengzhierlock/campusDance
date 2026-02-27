<template>
  <view class="container">
    <!-- 页面标题 -->
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">←</text>
      </view>
      <text class="heading-1">课程管理</text>
      <view class="header-right">
        <text class="add-btn" @click="showAddModal">+</text>
      </view>
    </view>

    <!-- 统计卡片 -->
    <view class="stats-row">
      <view class="stat-card">
        <text class="stat-number">{{ courses.length }}</text>
        <text class="stat-label">总课程</text>
      </view>
      <view class="stat-card">
        <text class="stat-number">{{ todayCourses }}</text>
        <text class="stat-label">今日课程</text>
      </view>
      <view class="stat-card">
        <text class="stat-number">{{ upcomingCourses }}</text>
        <text class="stat-label">待开课</text>
      </view>
    </view>

    <!-- 筛选栏 -->
    <view class="filter-bar">
      <scroll-view class="filter-scroll" scroll-x show-scrollbar="false">
        <view 
          v-for="filter in filters" 
          :key="filter.value"
          class="filter-item"
          :class="{ 'filter-active': currentFilter === filter.value }"
          @click="selectFilter(filter.value)"
        >
          <text class="filter-text">{{ filter.label }}</text>
        </view>
      </scroll-view>
    </view>

    <!-- 课程列表 -->
    <scroll-view class="course-list" scroll-y refresher-enabled @refresherrefresh="onRefresh">
      <view v-if="filteredCourses.length === 0" class="empty-state">
        <text class="empty-icon">📚</text>
        <text class="empty-title">暂无课程</text>
        <text class="empty-desc">点击右上角 + 添加新课程</text>
      </view>

      <view 
        v-for="course in filteredCourses" 
        :key="course.id"
        class="course-card"
      >
        <!-- 课程信息 -->
        <view class="course-main">
          <view class="course-header">
            <text class="course-name">{{ course.name }}</text>
            <view class="tag" :class="`tag-${course.danceStyle}`">
              {{ getStyleLabel(course.danceStyle) }}
            </view>
          </view>

          <view class="course-info">
            <view class="info-row">
              <text class="info-icon">📅</text>
              <text class="info-text">{{ course.date }} {{ course.weekDay }}</text>
            </view>
            <view class="info-row">
              <text class="info-icon">⏰</text>
              <text class="info-text">{{ course.startTime }} - {{ course.endTime }}</text>
            </view>
            <view class="info-row">
              <text class="info-icon">👤</text>
              <text class="info-text">{{ course.instructor }}</text>
            </view>
            <view class="info-row">
              <text class="info-icon">📍</text>
              <text class="info-text">{{ course.location }}</text>
            </view>
            <view class="info-row">
              <text class="info-icon">👥</text>
              <text class="info-text">{{ course.booked }}/{{ course.capacity }}人</text>
            </view>
          </view>

          <!-- 状态标签 -->
          <view class="course-status">
            <view class="status-badge" :class="`status-${course.status}`">
              {{ getStatusLabel(course.status) }}
            </view>
          </view>
        </view>

        <!-- 操作按钮 -->
        <view class="course-actions">
          <button class="btn-action btn-edit" @click="editCourse(course)">
            <text>编辑</text>
          </button>
          <button class="btn-action btn-delete" @click="deleteCourse(course)">
            <text>删除</text>
          </button>
        </view>
      </view>

      <!-- 底部安全区域 -->
      <view class="safe-area-bottom" style="height: 40rpx;"></view>
    </scroll-view>

    <!-- 添加/编辑课程弹窗 -->
    <view v-if="showModal" class="modal-mask" @click="closeModal">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">{{ isEditing ? '编辑课程' : '添加课程' }}</text>
          <text class="modal-close" @click="closeModal">×</text>
        </view>

        <scroll-view class="modal-body" scroll-y>
          <!-- 课程名称 -->
          <view class="form-item">
            <text class="form-label">课程名称</text>
            <input 
              class="form-input"
              v-model="courseForm.name"
              placeholder="请输入课程名称"
            />
          </view>

          <!-- 舞种 -->
          <view class="form-item">
            <text class="form-label">舞种</text>
            <view class="style-options">
              <view 
                v-for="style in danceStyles" 
                :key="style.value"
                class="style-option"
                :class="{ 'style-active': courseForm.danceStyle === style.value }"
                @click="courseForm.danceStyle = style.value"
              >
                <text>{{ style.label }}</text>
              </view>
            </view>
          </view>

          <!-- 日期 -->
          <view class="form-item">
            <text class="form-label">日期</text>
            <picker mode="date" :value="courseForm.date" @change="onDateChange">
              <view class="form-picker">
                <text>{{ courseForm.date || '请选择日期' }}</text>
              </view>
            </picker>
          </view>

          <!-- 时间 -->
          <view class="form-row">
            <view class="form-item flex-1">
              <text class="form-label">开始时间</text>
              <picker mode="time" :value="courseForm.startTime" @change="onStartTimeChange">
                <view class="form-picker">
                  <text>{{ courseForm.startTime || '请选择' }}</text>
                </view>
              </picker>
            </view>
            <view class="form-item flex-1">
              <text class="form-label">结束时间</text>
              <picker mode="time" :value="courseForm.endTime" @change="onEndTimeChange">
                <view class="form-picker">
                  <text>{{ courseForm.endTime || '请选择' }}</text>
                </view>
              </picker>
            </view>
          </view>

          <!-- 教练 -->
          <view class="form-item">
            <text class="form-label">教练</text>
            <input 
              class="form-input"
              v-model="courseForm.instructor"
              placeholder="请输入教练姓名"
            />
          </view>

          <!-- 地点 -->
          <view class="form-item">
            <text class="form-label">地点</text>
            <input 
              class="form-input"
              v-model="courseForm.location"
              placeholder="请输入上课地点"
            />
          </view>

          <!-- 容量 -->
          <view class="form-item">
            <text class="form-label">容量</text>
            <input 
              class="form-input"
              type="number"
              v-model="courseForm.capacity"
              placeholder="请输入课程容量"
            />
          </view>
        </scroll-view>

        <view class="modal-footer">
          <button class="btn-cancel" @click="closeModal">取消</button>
          <button class="btn-confirm" @click="saveCourse">保存</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { api } from '@/utils/api'

const userStore = useUserStore()

// 舞种选项
const danceStyles = [
  { label: 'Hip-hop', value: 'hiphop' },
  { label: 'Jazz', value: 'jazz' },
  { label: 'Breaking', value: 'breaking' },
  { label: 'Popping', value: 'popping' },
  { label: 'Locking', value: 'locking' },
  { label: 'Urban', value: 'urban' }
]

// 筛选选项
const filters = [
  { label: '全部', value: 'all' },
  { label: '待开课', value: 'upcoming' },
  { label: '进行中', value: 'ongoing' },
  { label: '已结束', value: 'ended' }
]

// 响应式数据
const courses = ref([])
const currentFilter = ref('all')
const showModal = ref(false)
const isEditing = ref(false)
const editingId = ref(null)

// 课程表单
const courseForm = ref({
  name: '',
  danceStyle: 'hiphop',
  date: '',
  startTime: '',
  endTime: '',
  instructor: '',
  location: '',
  capacity: 20
})

// 统计数据
const todayCourses = computed(() => {
  const today = new Date().toISOString().split('T')[0]
  return courses.value.filter(c => c.courseDate === today).length
})

const upcomingCourses = computed(() => {
  const now = new Date()
  return courses.value.filter(c => new Date(c.courseDate + ' ' + c.startTime) > now).length
})

// 筛选后的课程
const filteredCourses = computed(() => {
  if (currentFilter.value === 'all') {
    return courses.value
  }
  return courses.value.filter(c => c.status === currentFilter.value)
})

// 获取舞种标签
const getStyleLabel = (style) => {
  const found = danceStyles.find(s => s.value === style)
  return found ? found.label : style
}

// 获取状态标签
const getStatusLabel = (status) => {
  const map = {
    upcoming: '待开课',
    ongoing: '进行中',
    ended: '已结束'
  }
  return map[status] || status
}

// 返回上一页
const goBack = () => {
  uni.navigateBack()
}

// 选择筛选
const selectFilter = (filter) => {
  currentFilter.value = filter
}

// 加载课程列表
const loadCourses = async () => {
  try {
    const res = await api.course.list({ page: 1, size: 100 })
    courses.value = res.data.list.map(course => ({
      ...course,
      weekDay: getWeekDay(course.courseDate)
    }))
  } catch (error) {
    console.error('加载课程失败:', error)
  }
}

// 获取星期几
const getWeekDay = (dateStr) => {
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const date = new Date(dateStr)
  return weekDays[date.getDay()]
}

// 显示添加弹窗
const showAddModal = () => {
  isEditing.value = false
  editingId.value = null
  courseForm.value = {
    name: '',
    danceStyle: 'hiphop',
    date: '',
    startTime: '',
    endTime: '',
    instructor: '',
    location: '',
    capacity: 20
  }
  showModal.value = true
}

// 编辑课程
const editCourse = (course) => {
  isEditing.value = true
  editingId.value = course.id
  courseForm.value = {
    name: course.name,
    danceStyle: course.danceStyle,
    date: course.courseDate,
    startTime: course.startTime,
    endTime: course.endTime,
    instructor: course.instructor,
    location: course.location,
    capacity: course.capacity
  }
  showModal.value = true
}

// 删除课程
const deleteCourse = async (course) => {
  uni.showModal({
    title: '确认删除',
    content: `确定要删除 "${course.name}" 吗？`,
    confirmColor: '#FF6B35',
    success: async (res) => {
      if (res.confirm) {
        try {
          await api.course.delete(course.id)
          uni.showToast({
            title: '删除成功',
            icon: 'success'
          })
          await loadCourses()
        } catch (error) {
          console.error('删除课程失败:', error)
        }
      }
    }
  })
}

// 关闭弹窗
const closeModal = () => {
  showModal.value = false
}

// 日期选择
const onDateChange = (e) => {
  courseForm.value.date = e.detail.value
}

// 开始时间选择
const onStartTimeChange = (e) => {
  courseForm.value.startTime = e.detail.value
}

// 结束时间选择
const onEndTimeChange = (e) => {
  courseForm.value.endTime = e.detail.value
}

// 保存课程
const saveCourse = async () => {
  // 表单验证
  if (!courseForm.value.name.trim()) {
    uni.showToast({ title: '请输入课程名称', icon: 'none' })
    return
  }
  if (!courseForm.value.date) {
    uni.showToast({ title: '请选择日期', icon: 'none' })
    return
  }
  if (!courseForm.value.startTime || !courseForm.value.endTime) {
    uni.showToast({ title: '请选择时间', icon: 'none' })
    return
  }
  if (!courseForm.value.instructor.trim()) {
    uni.showToast({ title: '请输入教练姓名', icon: 'none' })
    return
  }
  if (!courseForm.value.location.trim()) {
    uni.showToast({ title: '请输入上课地点', icon: 'none' })
    return
  }

  try {
    const courseData = {
      name: courseForm.value.name,
      danceStyle: courseForm.value.danceStyle,
      courseDate: courseForm.value.date,
      startTime: courseForm.value.startTime,
      endTime: courseForm.value.endTime,
      instructor: courseForm.value.instructor,
      location: courseForm.value.location,
      capacity: parseInt(courseForm.value.capacity) || 20,
      duration: 90
    }

    if (isEditing.value) {
      // 更新课程
      await api.course.update(editingId.value, courseData)
      uni.showToast({ title: '更新成功', icon: 'success' })
    } else {
      // 添加新课程
      await api.course.create(courseData)
      uni.showToast({ title: '添加成功', icon: 'success' })
    }

    await loadCourses()
    closeModal()
  } catch (error) {
    console.error('保存课程失败:', error)
  }
}

// 下拉刷新
const onRefresh = async () => {
  await loadCourses()
  uni.stopPullDownRefresh()
}

// 页面加载
onMounted(() => {
  // 检查管理员权限
  if (!userStore.checkAdmin()) {
    return
  }
  
  // 加载课程列表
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
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-btn {
  font-size: 48rpx;
  color: #FF6B35;
  font-weight: 300;
}

/* 统计卡片 */
.stats-row {
  display: flex;
  padding: 0 32rpx 24rpx;
  gap: 16rpx;
}

.stat-card {
  flex: 1;
  background: #FFFFFF;
  border-radius: 16rpx;
  padding: 24rpx 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.stat-number {
  font-size: 36rpx;
  font-weight: 800;
  color: #FF6B35;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 22rpx;
  color: #999999;
}

/* 筛选栏 */
.filter-bar {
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
  background: #FFFFFF;
  border-radius: 20rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.course-main {
  padding: 28rpx;
}

.course-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.course-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #333333;
}

.course-info {
  margin-bottom: 20rpx;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.info-icon {
  font-size: 24rpx;
  width: 40rpx;
  text-align: center;
}

.info-text {
  font-size: 26rpx;
  color: #666666;
}

.course-status {
  display: flex;
  justify-content: flex-end;
}

.status-badge {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
  font-weight: 600;
}

.status-upcoming {
  background: rgba(74, 144, 226, 0.15);
  color: #4A90E2;
}

.status-ongoing {
  background: rgba(255, 107, 53, 0.15);
  color: #FF6B35;
}

.status-ended {
  background: rgba(153, 153, 153, 0.15);
  color: #999999;
}

/* 操作按钮 */
.course-actions {
  display: flex;
  border-top: 2rpx solid #F0F2F5;
}

.btn-action {
  flex: 1;
  padding: 24rpx;
  background: transparent;
  border: none;
  font-size: 28rpx;
  font-weight: 600;
}

.btn-edit {
  color: #4A90E2;
  border-right: 2rpx solid #F0F2F5;
}

.btn-delete {
  color: #FF6B35;
}

/* 弹窗 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  width: 100%;
  max-height: 80vh;
  background: #FFFFFF;
  border-radius: 32rpx 32rpx 0 0;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-bottom: 2rpx solid #F0F2F5;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #333333;
}

.modal-close {
  font-size: 40rpx;
  color: #999999;
  padding: 8rpx;
}

.modal-body {
  flex: 1;
  padding: 32rpx;
  max-height: 60vh;
}

.modal-footer {
  display: flex;
  gap: 24rpx;
  padding: 24rpx 32rpx calc(24rpx + env(safe-area-inset-bottom));
  border-top: 2rpx solid #F0F2F5;
}

/* 表单 */
.form-item {
  margin-bottom: 32rpx;
}

.form-row {
  display: flex;
  gap: 24rpx;
}

.flex-1 {
  flex: 1;
}

.form-label {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 16rpx;
}

.form-input {
  height: 88rpx;
  background: #F8F9FA;
  border: 2rpx solid #E8E8E8;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: #333333;
}

.form-picker {
  height: 88rpx;
  background: #F8F9FA;
  border: 2rpx solid #E8E8E8;
  border-radius: 12rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  font-size: 28rpx;
  color: #333333;
}

/* 舞种选项 */
.style-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.style-option {
  padding: 16rpx 32rpx;
  background: #F0F2F5;
  border-radius: 32rpx;
  font-size: 26rpx;
  color: #666666;
  transition: all 0.3s ease;
}

.style-active {
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  color: #FFFFFF;
}

/* 按钮 */
.btn-cancel {
  flex: 1;
  height: 88rpx;
  background: #F0F2F5;
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: #666666;
  border: none;
}

.btn-confirm {
  flex: 1;
  height: 88rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 8rpx 24rpx rgba(255, 107, 53, 0.3);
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
