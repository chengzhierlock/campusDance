// API 请求封装
const BASE_URL = 'http://localhost:8080'

// 请求拦截器
const request = (options) => {
  return new Promise((resolve, reject) => {
    // 获取 token
    const token = uni.getStorageSync('token')
    
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': 'Bearer ' + token } : {}),
        ...options.header
      },
      success: (res) => {
        // 请求成功但业务可能失败
        if (res.statusCode === 200) {
          const data = res.data
          if (data.code === 200) {
            resolve(data)
          } else if (data.code === 401) {
            // Token 过期或未登录
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            uni.showToast({
              title: '登录已过期，请重新登录',
              icon: 'none'
            })
            setTimeout(() => {
              uni.reLaunch({
                url: '/pages/login/login'
              })
            }, 1500)
            reject(new Error(data.msg || '未登录'))
          } else {
            uni.showToast({
              title: data.msg || '请求失败',
              icon: 'none'
            })
            reject(new Error(data.msg))
          }
        } else if (res.statusCode === 401) {
          // Token 过期
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none'
          })
          setTimeout(() => {
            uni.reLaunch({
              url: '/pages/login/login'
            })
          }, 1500)
          reject(new Error('未登录'))
        } else {
          uni.showToast({
            title: '服务器错误',
            icon: 'none'
          })
          reject(new Error('服务器错误'))
        }
      },
      fail: (err) => {
        uni.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

// API 接口定义
export const api = {
  // 认证相关
  auth: {
    // 账号密码登录（管理员）
    login: (data) => request({
      url: '/api/auth/login',
      method: 'POST',
      data
    }),
    // 微信登录（普通用户）
    wxLogin: (data) => request({
      url: '/api/auth/wx-login',
      method: 'POST',
      data
    })
  },

  // 课程相关
  course: {
    // 获取课程列表
    list: (params) => request({
      url: '/api/courses',
      method: 'GET',
      data: params
    }),
    
    // 获取课程详情
    detail: (id) => request({
      url: `/api/courses/${id}`,
      method: 'GET'
    }),
    
    // 创建课程（管理员）
    create: (data) => request({
      url: '/api/courses',
      method: 'POST',
      data
    }),
    
    // 更新课程（管理员）
    update: (id, data) => request({
      url: `/api/courses/${id}`,
      method: 'PUT',
      data
    }),
    
    // 删除课程（管理员）
    delete: (id) => request({
      url: `/api/courses/${id}`,
      method: 'DELETE'
    })
  },

  // 预约相关
  booking: {
    // 获取我的预约列表
    list: () => request({
      url: '/api/bookings',
      method: 'GET'
    }),
    
    // 创建预约
    create: (data) => request({
      url: '/api/bookings',
      method: 'POST',
      data
    }),
    
    // 取消预约
    cancel: (id) => request({
      url: `/api/bookings/${id}`,
      method: 'DELETE'
    })
  },

  // 用户相关
  user: {
    // 获取用户信息
    getProfile: () => request({
      url: '/api/users/profile',
      method: 'GET'
    }),
    
    // 更新用户信息
    updateProfile: (data) => request({
      url: '/api/users/profile',
      method: 'PUT',
      data
    }),
    
    // 上传头像
    uploadAvatar: (filePath) => {
      return new Promise((resolve, reject) => {
        const token = uni.getStorageSync('token')
        uni.uploadFile({
          url: BASE_URL + '/api/users/avatar',
          filePath: filePath,
          name: 'file',
          header: {
            'Authorization': 'Bearer ' + token
          },
          success: (res) => {
            const data = JSON.parse(res.data)
            if (data.code === 200) {
              resolve(data)
            } else {
              reject(new Error(data.msg))
            }
          },
          fail: (err) => {
            reject(err)
          }
        })
      })
    }
  }
}

export default api
