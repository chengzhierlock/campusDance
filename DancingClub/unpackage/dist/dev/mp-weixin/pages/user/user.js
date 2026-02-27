"use strict";
const common_vendor = require("../../common/vendor.js");
const stores_user = require("../../stores/user.js");
const _sfc_main = {
  __name: "user",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const userInfo = common_vendor.computed(() => userStore.userInfo);
    const isLoggedIn = common_vendor.computed(() => userStore.isLoggedIn);
    const isAdmin = common_vendor.computed(() => userStore.isAdmin);
    const displayNickname = common_vendor.computed(() => {
      var _a, _b;
      if (!isLoggedIn.value)
        return "未登录";
      return ((_a = userInfo.value) == null ? void 0 : _a.nickname) || ((_b = userInfo.value) == null ? void 0 : _b.username) || "街舞爱好者";
    });
    const goToLogin = () => {
      common_vendor.index.navigateTo({
        url: "/pages/login/login"
      });
    };
    const handleLogout = () => {
      common_vendor.index.showModal({
        title: "确认退出",
        content: "确定要退出登录吗？",
        success: (res) => {
          if (res.confirm) {
            userStore.logout();
          }
        }
      });
    };
    const goToEditProfile = () => {
      if (!userStore.checkLogin("/pages/profile-edit/profile-edit"))
        return;
      common_vendor.index.navigateTo({
        url: "/pages/profile-edit/profile-edit"
      });
    };
    const goToBookings = () => {
      if (!userStore.checkLogin("/pages/bookings/bookings"))
        return;
      common_vendor.index.navigateTo({
        url: "/pages/bookings/bookings"
      });
    };
    const goToCourseManage = () => {
      common_vendor.index.navigateTo({
        url: "/pages/course-manage/course-manage"
      });
    };
    const goToSettings = () => {
      common_vendor.index.showToast({
        title: "功能开发中",
        icon: "none"
      });
    };
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: ((_a = userInfo.value) == null ? void 0 : _a.avatar) || "/static/logo.png",
        b: common_vendor.t(displayNickname.value),
        c: isAdmin.value
      }, isAdmin.value ? {} : isLoggedIn.value ? {} : {}, {
        d: isLoggedIn.value,
        e: isLoggedIn.value
      }, isLoggedIn.value ? {
        f: common_vendor.o(goToEditProfile)
      } : {}, {
        g: isLoggedIn.value
      }, isLoggedIn.value ? {} : {}, {
        h: common_vendor.o(goToBookings),
        i: isAdmin.value
      }, isAdmin.value ? {
        j: common_vendor.o(goToCourseManage)
      } : {}, {
        k: isAdmin.value
      }, isAdmin.value ? {} : {}, {
        l: common_vendor.o(goToSettings),
        m: !isLoggedIn.value
      }, !isLoggedIn.value ? {
        n: common_vendor.o(goToLogin)
      } : {
        o: common_vendor.o(handleLogout)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-0f7520f0"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/user/user.js.map
