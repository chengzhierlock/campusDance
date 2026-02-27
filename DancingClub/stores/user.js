import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// 用户角色枚举
export const UserRole = {
  USER: 'user',
  ADMIN: 'admin'
}

export const useUserStore = defineStore('user', () => {
  // ============ State ============
  const token = ref('')
  const userInfo = ref(null)
  
  // ============ Getters ============
  const isLoggedIn = computed(() => !!token.value)
  
  // 是否是管理员
  const isAdmin = computed(() => {
    return userInfo.value?.role === UserRole.ADMIN
  })
  
  // 获取用户角色
  const userRole = computed(() => {
    return userInfo.value?.role || UserRole.USER
  })
  
  // ============ Actions ============
  
  /**
   * 初始化用户状态（从本地存储读取）
   */
  const initUser = () => {
    try {
      // 从本地存储读取 token
      const storedToken = uni.getStorageSync('token')
      const storedUserInfo = uni.getStorageSync('userInfo')
      
      if (storedToken) {
        token.value = storedToken
      }
      
      if (storedUserInfo) {
        userInfo.value = JSON.parse(storedUserInfo)
      }
      
      console.log('User store initialized', { isLoggedIn: isLoggedIn.value, role: userRole.value })
    } catch (error) {
      console.error('Init user error:', error)
    }
  }
  
  /**
   * 设置登录状态
   * @param {string} newToken - JWT token
   * @param {object} info - 用户信息
   */
  const setLogin = (newToken, info) => {
    token.value = newToken
    userInfo.value = info
    
    // 持久化到本地存储
    uni.setStorageSync('token', newToken)
    uni.setStorageSync('userInfo', JSON.stringify(info))
    
    console.log('User logged in:', { role: info?.role })
  }
  
  /**
   * 退出登录
   */
  const logout = () => {
    token.value = ''
    userInfo.value = null
    
    // 清除本地存储
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    
    console.log('User logged out')
    
    // 跳转到登录页
    uni.reLaunch({
      url: '/pages/login/login'
    })
  }
  
  /**
   * 更新用户信息
   * @param {object} info - 新的用户信息
   */
  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    uni.setStorageSync('userInfo', JSON.stringify(userInfo.value))
  }
  
  /**
   * 检查登录状态，未登录则跳转
   * @param {string} redirect - 登录成功后重定向地址
   * @returns {boolean} 是否已登录
   */
  const checkLogin = (redirect = '') => {
    if (!isLoggedIn.value) {
      const url = redirect ? `/pages/login/login?redirect=${encodeURIComponent(redirect)}` : '/pages/login/login'
      uni.navigateTo({ url })
      return false
    }
    return true
  }
  
  /**
   * 检查管理员权限
   * @returns {boolean} 是否是管理员
   */
  const checkAdmin = () => {
    if (!isLoggedIn.value) {
      uni.navigateTo({
        url: '/pages/login/login'
      })
      return false
    }
    
    if (!isAdmin.value) {
      uni.showToast({
        title: '无权访问',
        icon: 'none'
      })
      return false
    }
    
    return true
  }
  
  return {
    // State
    token,
    userInfo,
    
    // Getters
    isLoggedIn,
    isAdmin,
    userRole,
    
    // Actions
    initUser,
    setLogin,
    logout,
    updateUserInfo,
    checkLogin,
    checkAdmin
  }
})
