<template>
  <view class="container">
    <!-- Logo区域 -->
    <view class="logo-section">
      <view class="logo-icon">🎵</view>
      <text class="logo-title">CampusDance</text>
      <text class="logo-subtitle">校园街舞社</text>
    </view>

    <!-- 微信登录按钮（主要登录方式） -->
    <view class="wx-login-section">
      <button 
        class="btn-wx-login"
        :disabled="isLoading"
        @click="handleWxLogin"
      >
        <text class="wx-icon">💬</text>
        <text v-if="!isLoading">微信一键登录</text>
        <text v-else>登录中...</text>
      </button>
      <text class="wx-login-tips">无需注册，快速登录</text>
    </view>

    <!-- 分隔线 -->
    <view class="divider">
      <view class="divider-line"></view>
      <text class="divider-text">或</text>
      <view class="divider-line"></view>
    </view>

    <!-- 管理员登录表单 -->
    <view class="form-section">
      <text class="section-title">管理员登录</text>
      
      <!-- 账号输入 -->
      <view class="input-group">
        <text class="input-label">账号</text>
        <input 
          class="input-field"
          type="text"
          v-model="form.username"
          placeholder="请输入管理员账号"
          maxlength="20"
        />
      </view>

      <!-- 密码输入 -->
      <view class="input-group">
        <text class="input-label">密码</text>
        <input 
          class="input-field"
          type="password"
          v-model="form.password"
          placeholder="请输入密码"
          maxlength="20"
        />
      </view>

      <!-- 登录按钮 -->
      <button 
        class="btn-login"
        :class="{ 'btn-disabled': !canSubmit || isLoading }"
        :disabled="!canSubmit || isLoading"
        @click="handleAdminLogin"
      >
        <text v-if="!isLoading">管理员登录</text>
        <text v-else>登录中...</text>
      </button>
    </view>

    <!-- 底部信息 -->
    <view class="footer">
      <text class="footer-text">登录即表示同意</text>
      <text class="footer-link">用户协议</text>
      <text class="footer-text">和</text>
      <text class="footer-link">隐私政策</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { api } from '@/utils/api'

const userStore = useUserStore()

// 响应式数据
const form = ref({
  username: '',
  password: ''
})
const isLoading = ref(false)
const redirect = ref('')

// 是否可以提交
const canSubmit = computed(() => {
  return form.value.username.trim() && form.value.password.trim()
})

// 微信登录
const handleWxLogin = async () => {
  if (isLoading.value) return
  
  isLoading.value = true
  
  try {
    // 1. 调用微信登录获取 code
    const loginRes = await uni.login({
      provider: 'weixin'
    })
    
    if (!loginRes.code) {
      uni.showToast({
        title: '微信登录失败',
        icon: 'none'
      })
      return
    }
    
    const code = loginRes.code
    
    // 2. 获取用户信息（可选，需要用户授权）
    let nickname = ''
    let avatarUrl = ''
    
    try {
      const profileRes = await uni.getUserProfile({
        desc: '用于完善用户资料'
      })
      
      if (profileRes.userInfo) {
        nickname = profileRes.userInfo.nickName
        avatarUrl = profileRes.userInfo.avatarUrl
      }
    } catch (e) {
      // 用户拒绝授权，继续使用静默登录
      console.log('获取用户信息失败，使用静默登录')
    }
    
    // 3. 调用后端微信登录接口
    const res = await api.auth.wxLogin({
      code,
      nickname,
      avatarUrl
    })
    
    const { token, userInfo } = res.data
    
    // 4. 保存登录状态
    userStore.setLogin(token, {
      id: userInfo.id,
      username: userInfo.username || userInfo.openid,
      nickname: userInfo.nickname,
      avatar: userInfo.avatarUrl,
      role: userInfo.role
    })
    
    uni.showToast({
      title: '登录成功',
      icon: 'success'
    })
    
    // 5. 延迟跳转
    setTimeout(() => {
      navigateToHome()
    }, 1500)
    
  } catch (error) {
    console.error('微信登录失败:', error)
    uni.showToast({
      title: '登录失败，请重试',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

// 管理员登录
const handleAdminLogin = async () => {
  if (!canSubmit.value || isLoading.value) return
  
  isLoading.value = true
  
  try {
    const res = await api.auth.login({
      username: form.value.username,
      password: form.value.password
    })
    
    const { token, userInfo } = res.data
    
    // 保存登录状态
    userStore.setLogin(token, {
      id: userInfo.id,
      username: userInfo.username,
      nickname: userInfo.nickname,
      avatar: userInfo.avatarUrl,
      role: userInfo.role
    })
    
    uni.showToast({
      title: '登录成功',
      icon: 'success'
    })
    
    // 延迟跳转
    setTimeout(() => {
      navigateToHome()
    }, 1500)
    
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    isLoading.value = false
  }
}

// 跳转到首页
const navigateToHome = () => {
  if (redirect.value) {
    uni.reLaunch({
      url: decodeURIComponent(redirect.value)
    })
  } else {
    uni.switchTab({
      url: '/pages/index/index'
    })
  }
}

// 页面加载
onMounted(() => {
  // 获取页面参数
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || currentPage.$route?.query || {}
  
  if (options.redirect) {
    redirect.value = options.redirect
  }
  
  // 如果已登录，直接跳转
  if (userStore.isLoggedIn) {
    uni.switchTab({
      url: '/pages/index/index'
    })
  }
})
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(180deg, #F8F9FA 0%, #FFFFFF 100%);
  display: flex;
  flex-direction: column;
  padding: 48rpx 48rpx calc(48rpx + env(safe-area-inset-bottom));
}

/* Logo区域 */
.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0 48rpx;
}

.logo-icon {
  width: 144rpx;
  height: 144rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 72rpx;
  box-shadow: 0 12rpx 40rpx rgba(255, 107, 53, 0.3);
  margin-bottom: 32rpx;
}

.logo-title {
  font-size: 48rpx;
  font-weight: 800;
  color: #333333;
  margin-bottom: 12rpx;
}

.logo-subtitle {
  font-size: 28rpx;
  color: #999999;
}

/* 微信登录区域 */
.wx-login-section {
  padding: 0 32rpx;
}

.btn-wx-login {
  height: 96rpx;
  background: linear-gradient(135deg, #07C160 0%, #10B981 100%);
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  font-size: 32rpx;
  font-weight: 700;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 8rpx 32rpx rgba(7, 193, 96, 0.3);
  transition: all 0.3s ease;
}

.btn-wx-login:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 16rpx rgba(7, 193, 96, 0.2);
}

.wx-icon {
  font-size: 40rpx;
}

.wx-login-tips {
  display: block;
  text-align: center;
  font-size: 24rpx;
  color: #999999;
  margin-top: 16rpx;
}

/* 分隔线 */
.divider {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 48rpx 32rpx;
}

.divider-line {
  flex: 1;
  height: 2rpx;
  background: #E8E8E8;
}

.divider-text {
  font-size: 26rpx;
  color: #999999;
}

/* 表单区域 */
.form-section {
  padding: 0 32rpx;
}

.section-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #666666;
  margin-bottom: 24rpx;
  text-align: center;
}

.input-group {
  margin-bottom: 24rpx;
}

.input-label {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: #333333;
  margin-bottom: 12rpx;
}

.input-field {
  height: 88rpx;
  background: #FFFFFF;
  border: 2rpx solid #E8E8E8;
  border-radius: 16rpx;
  padding: 0 28rpx;
  font-size: 28rpx;
  color: #333333;
  transition: all 0.3s ease;
}

.input-field:focus {
  border-color: #FF6B35;
  box-shadow: 0 0 0 4rpx rgba(255, 107, 53, 0.1);
}

/* 登录按钮 */
.btn-login {
  height: 88rpx;
  background: linear-gradient(135deg, #FF6B35 0%, #FF8C42 100%);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 700;
  color: #FFFFFF;
  border: none;
  box-shadow: 0 8rpx 32rpx rgba(255, 107, 53, 0.3);
  transition: all 0.3s ease;
  margin-top: 16rpx;
}

.btn-login:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 53, 0.2);
}

.btn-disabled {
  background: #CCCCCC;
  box-shadow: none;
}

/* 底部 */
.footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding-top: 48rpx;
  margin-top: auto;
}

.footer-text {
  font-size: 24rpx;
  color: #999999;
}

.footer-link {
  font-size: 24rpx;
  color: #FF6B35;
  font-weight: 600;
}
</style>
