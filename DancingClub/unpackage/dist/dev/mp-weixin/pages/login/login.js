"use strict";
const common_vendor = require("../../common/vendor.js");
const stores_user = require("../../stores/user.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "login",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const form = common_vendor.ref({
      username: "",
      password: ""
    });
    const isLoading = common_vendor.ref(false);
    const redirect = common_vendor.ref("");
    const canSubmit = common_vendor.computed(() => {
      return form.value.username.trim() && form.value.password.trim();
    });
    const handleWxLogin = async () => {
      if (isLoading.value)
        return;
      isLoading.value = true;
      try {
        const loginRes = await common_vendor.index.login({
          provider: "weixin"
        });
        if (!loginRes.code) {
          common_vendor.index.showToast({
            title: "微信登录失败",
            icon: "none"
          });
          return;
        }
        const code = loginRes.code;
        let nickname = "";
        let avatarUrl = "";
        try {
          const profileRes = await common_vendor.index.getUserProfile({
            desc: "用于完善用户资料"
          });
          if (profileRes.userInfo) {
            nickname = profileRes.userInfo.nickName;
            avatarUrl = profileRes.userInfo.avatarUrl;
          }
        } catch (e) {
          common_vendor.index.__f__("log", "at pages/login/login.vue:138", "获取用户信息失败，使用静默登录");
        }
        const res = await utils_api.api.auth.wxLogin({
          code,
          nickname,
          avatarUrl
        });
        const { token, userInfo } = res.data;
        userStore.setLogin(token, {
          id: userInfo.id,
          username: userInfo.username || userInfo.openid,
          nickname: userInfo.nickname,
          avatar: userInfo.avatarUrl,
          role: userInfo.role
        });
        common_vendor.index.showToast({
          title: "登录成功",
          icon: "success"
        });
        setTimeout(() => {
          navigateToHome();
        }, 1500);
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/login/login.vue:170", "微信登录失败:", error);
        common_vendor.index.showToast({
          title: "登录失败，请重试",
          icon: "none"
        });
      } finally {
        isLoading.value = false;
      }
    };
    const handleAdminLogin = async () => {
      if (!canSubmit.value || isLoading.value)
        return;
      isLoading.value = true;
      try {
        const res = await utils_api.api.auth.login({
          username: form.value.username,
          password: form.value.password
        });
        const { token, userInfo } = res.data;
        userStore.setLogin(token, {
          id: userInfo.id,
          username: userInfo.username,
          nickname: userInfo.nickname,
          avatar: userInfo.avatarUrl,
          role: userInfo.role
        });
        common_vendor.index.showToast({
          title: "登录成功",
          icon: "success"
        });
        setTimeout(() => {
          navigateToHome();
        }, 1500);
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/login/login.vue:214", "登录失败:", error);
      } finally {
        isLoading.value = false;
      }
    };
    const navigateToHome = () => {
      if (redirect.value) {
        common_vendor.index.reLaunch({
          url: decodeURIComponent(redirect.value)
        });
      } else {
        common_vendor.index.switchTab({
          url: "/pages/index/index"
        });
      }
    };
    common_vendor.onMounted(() => {
      var _a;
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      const options = currentPage.options || ((_a = currentPage.$route) == null ? void 0 : _a.query) || {};
      if (options.redirect) {
        redirect.value = options.redirect;
      }
      if (userStore.isLoggedIn) {
        common_vendor.index.switchTab({
          url: "/pages/index/index"
        });
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: !isLoading.value
      }, !isLoading.value ? {} : {}, {
        b: isLoading.value,
        c: common_vendor.o(handleWxLogin),
        d: form.value.username,
        e: common_vendor.o(($event) => form.value.username = $event.detail.value),
        f: form.value.password,
        g: common_vendor.o(($event) => form.value.password = $event.detail.value),
        h: !isLoading.value
      }, !isLoading.value ? {} : {}, {
        i: !canSubmit.value || isLoading.value ? 1 : "",
        j: !canSubmit.value || isLoading.value,
        k: common_vendor.o(handleAdminLogin)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-e4e4508d"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/login/login.js.map
