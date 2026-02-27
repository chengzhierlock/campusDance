"use strict";
const common_vendor = require("../common/vendor.js");
const BASE_URL = "http://localhost:8080";
const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = common_vendor.index.getStorageSync("token");
    common_vendor.index.request({
      url: BASE_URL + options.url,
      method: options.method || "GET",
      data: options.data || {},
      header: {
        "Content-Type": "application/json",
        ...token ? { "Authorization": "Bearer " + token } : {},
        ...options.header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const data = res.data;
          if (data.code === 200) {
            resolve(data);
          } else if (data.code === 401) {
            common_vendor.index.removeStorageSync("token");
            common_vendor.index.removeStorageSync("userInfo");
            common_vendor.index.showToast({
              title: "登录已过期，请重新登录",
              icon: "none"
            });
            setTimeout(() => {
              common_vendor.index.reLaunch({
                url: "/pages/login/login"
              });
            }, 1500);
            reject(new Error(data.msg || "未登录"));
          } else {
            common_vendor.index.showToast({
              title: data.msg || "请求失败",
              icon: "none"
            });
            reject(new Error(data.msg));
          }
        } else if (res.statusCode === 401) {
          common_vendor.index.removeStorageSync("token");
          common_vendor.index.removeStorageSync("userInfo");
          common_vendor.index.showToast({
            title: "登录已过期，请重新登录",
            icon: "none"
          });
          setTimeout(() => {
            common_vendor.index.reLaunch({
              url: "/pages/login/login"
            });
          }, 1500);
          reject(new Error("未登录"));
        } else {
          common_vendor.index.showToast({
            title: "服务器错误",
            icon: "none"
          });
          reject(new Error("服务器错误"));
        }
      },
      fail: (err) => {
        common_vendor.index.showToast({
          title: "网络请求失败",
          icon: "none"
        });
        reject(err);
      }
    });
  });
};
const api = {
  // 认证相关
  auth: {
    // 账号密码登录（管理员）
    login: (data) => request({
      url: "/api/auth/login",
      method: "POST",
      data
    }),
    // 微信登录（普通用户）
    wxLogin: (data) => request({
      url: "/api/auth/wx-login",
      method: "POST",
      data
    })
  },
  // 课程相关
  course: {
    // 获取课程列表
    list: (params) => request({
      url: "/api/courses",
      method: "GET",
      data: params
    }),
    // 获取课程详情
    detail: (id) => request({
      url: `/api/courses/${id}`,
      method: "GET"
    }),
    // 创建课程（管理员）
    create: (data) => request({
      url: "/api/courses",
      method: "POST",
      data
    }),
    // 更新课程（管理员）
    update: (id, data) => request({
      url: `/api/courses/${id}`,
      method: "PUT",
      data
    }),
    // 删除课程（管理员）
    delete: (id) => request({
      url: `/api/courses/${id}`,
      method: "DELETE"
    })
  },
  // 预约相关
  booking: {
    // 获取我的预约列表
    list: () => request({
      url: "/api/bookings",
      method: "GET"
    }),
    // 创建预约
    create: (data) => request({
      url: "/api/bookings",
      method: "POST",
      data
    }),
    // 取消预约
    cancel: (id) => request({
      url: `/api/bookings/${id}`,
      method: "DELETE"
    })
  },
  // 用户相关
  user: {
    // 获取用户信息
    getProfile: () => request({
      url: "/api/users/profile",
      method: "GET"
    }),
    // 更新用户信息
    updateProfile: (data) => request({
      url: "/api/users/profile",
      method: "PUT",
      data
    }),
    // 上传头像
    uploadAvatar: (filePath) => {
      return new Promise((resolve, reject) => {
        const token = common_vendor.index.getStorageSync("token");
        common_vendor.index.uploadFile({
          url: BASE_URL + "/api/users/avatar",
          filePath,
          name: "file",
          header: {
            "Authorization": "Bearer " + token
          },
          success: (res) => {
            const data = JSON.parse(res.data);
            if (data.code === 200) {
              resolve(data);
            } else {
              reject(new Error(data.msg));
            }
          },
          fail: (err) => {
            reject(err);
          }
        });
      });
    }
  }
};
exports.api = api;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/api.js.map
