"use strict";
const common_vendor = require("../common/vendor.js");
const UserRole = {
  USER: "user",
  ADMIN: "admin"
};
const useUserStore = common_vendor.defineStore("user", () => {
  const token = common_vendor.ref("");
  const userInfo = common_vendor.ref(null);
  const isLoggedIn = common_vendor.computed(() => !!token.value);
  const isAdmin = common_vendor.computed(() => {
    var _a;
    return ((_a = userInfo.value) == null ? void 0 : _a.role) === UserRole.ADMIN;
  });
  const userRole = common_vendor.computed(() => {
    var _a;
    return ((_a = userInfo.value) == null ? void 0 : _a.role) || UserRole.USER;
  });
  const initUser = () => {
    try {
      const storedToken = common_vendor.index.getStorageSync("token");
      const storedUserInfo = common_vendor.index.getStorageSync("userInfo");
      if (storedToken) {
        token.value = storedToken;
      }
      if (storedUserInfo) {
        userInfo.value = JSON.parse(storedUserInfo);
      }
      common_vendor.index.__f__("log", "at stores/user.js:47", "User store initialized", { isLoggedIn: isLoggedIn.value, role: userRole.value });
    } catch (error) {
      common_vendor.index.__f__("error", "at stores/user.js:49", "Init user error:", error);
    }
  };
  const setLogin = (newToken, info) => {
    token.value = newToken;
    userInfo.value = info;
    common_vendor.index.setStorageSync("token", newToken);
    common_vendor.index.setStorageSync("userInfo", JSON.stringify(info));
    common_vendor.index.__f__("log", "at stores/user.js:66", "User logged in:", { role: info == null ? void 0 : info.role });
  };
  const logout = () => {
    token.value = "";
    userInfo.value = null;
    common_vendor.index.removeStorageSync("token");
    common_vendor.index.removeStorageSync("userInfo");
    common_vendor.index.__f__("log", "at stores/user.js:80", "User logged out");
    common_vendor.index.reLaunch({
      url: "/pages/login/login"
    });
  };
  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info };
    common_vendor.index.setStorageSync("userInfo", JSON.stringify(userInfo.value));
  };
  const checkLogin = (redirect = "") => {
    if (!isLoggedIn.value) {
      const url = redirect ? `/pages/login/login?redirect=${encodeURIComponent(redirect)}` : "/pages/login/login";
      common_vendor.index.navigateTo({ url });
      return false;
    }
    return true;
  };
  const checkAdmin = () => {
    if (!isLoggedIn.value) {
      common_vendor.index.navigateTo({
        url: "/pages/login/login"
      });
      return false;
    }
    if (!isAdmin.value) {
      common_vendor.index.showToast({
        title: "无权访问",
        icon: "none"
      });
      return false;
    }
    return true;
  };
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
  };
});
exports.useUserStore = useUserStore;
//# sourceMappingURL=../../.sourcemap/mp-weixin/stores/user.js.map
