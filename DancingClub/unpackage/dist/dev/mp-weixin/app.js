"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
const stores_user = require("./stores/user.js");
if (!Math) {
  "./pages/index/index.js";
  "./pages/courses/courses.js";
  "./pages/user/user.js";
  "./pages/bookings/bookings.js";
  "./pages/login/login.js";
  "./pages/course-manage/course-manage.js";
  "./pages/profile-edit/profile-edit.js";
}
const _sfc_main = {
  __name: "App",
  setup(__props) {
    common_vendor.onLaunch(() => {
      const userStore = stores_user.useUserStore();
      userStore.initUser();
      common_vendor.index.__f__("log", "at App.vue:8", "CampusDance App Launch");
    });
    return () => {
    };
  }
};
function createApp() {
  const app = common_vendor.createSSRApp(_sfc_main);
  const pinia = common_vendor.createPinia();
  app.use(pinia);
  return {
    app
  };
}
createApp().app.mount("#app");
exports.createApp = createApp;
//# sourceMappingURL=../.sourcemap/mp-weixin/app.js.map
