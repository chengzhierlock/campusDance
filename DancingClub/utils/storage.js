// 本地存储封装
const STORAGE_KEYS = {
  USER_TOKEN: 'campus_dance_token',
  USER_INFO: 'campus_dance_user'
}

export const storage = {
  setToken(token) {
    uni.setStorageSync(STORAGE_KEYS.USER_TOKEN, token)
  },
  getToken() {
    return uni.getStorageSync(STORAGE_KEYS.USER_TOKEN)
  }
}
