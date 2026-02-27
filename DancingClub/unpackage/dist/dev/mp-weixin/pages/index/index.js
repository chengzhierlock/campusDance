"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const goToCourses = () => {
      common_vendor.index.switchTab({
        url: "/pages/courses/courses"
      });
    };
    const goToUser = () => {
      common_vendor.index.switchTab({
        url: "/pages/user/user"
      });
    };
    return (_ctx, _cache) => {
      return {
        a: common_vendor.o(goToCourses),
        b: common_vendor.o(goToUser),
        c: common_vendor.o(goToCourses)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1cf27b2a"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/index/index.js.map
