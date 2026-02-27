"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const stores_user = require("../../stores/user.js");
const _sfc_main = {
  __name: "profile-edit",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const nickname = common_vendor.ref("");
    const avatarUrl = common_vendor.ref("");
    const tempAvatarPath = common_vendor.ref("");
    const isLoading = common_vendor.ref(false);
    const canSave = common_vendor.computed(() => {
      return nickname.value.trim() || avatarUrl.value;
    });
    const onChooseAvatar = (e) => {
      const { avatarUrl: url } = e.detail;
      tempAvatarPath.value = url;
      avatarUrl.value = url;
      common_vendor.index.__f__("log", "at pages/profile-edit/profile-edit.vue:81", "选择头像:", url);
    };
    const onGetNickname = (e) => {
      const { value } = e.detail;
      nickname.value = value;
      common_vendor.index.__f__("log", "at pages/profile-edit/profile-edit.vue:88", "获取昵称:", value);
    };
    const uploadAvatar = async () => {
      if (!tempAvatarPath.value || tempAvatarPath.value.startsWith("http")) {
        return avatarUrl.value;
      }
      try {
        common_vendor.index.showLoading({ title: "上传头像中..." });
        const token = common_vendor.index.getStorageSync("token");
        const uploadRes = await new Promise((resolve, reject) => {
          common_vendor.index.uploadFile({
            url: "http://localhost:8080/api/users/avatar",
            filePath: tempAvatarPath.value,
            name: "file",
            header: {
              "Authorization": "Bearer " + token
            },
            success: (res) => {
              const data = JSON.parse(res.data);
              if (data.code === 200) {
                resolve(data.data);
              } else {
                reject(new Error(data.msg));
              }
            },
            fail: (err) => {
              reject(err);
            }
          });
        });
        common_vendor.index.hideLoading();
        return uploadRes;
      } catch (error) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/profile-edit/profile-edit.vue:129", "上传头像失败:", error);
        common_vendor.index.showToast({
          title: "头像上传失败",
          icon: "none"
        });
        throw error;
      }
    };
    const handleSave = async () => {
      if (!canSave.value || isLoading.value)
        return;
      isLoading.value = true;
      try {
        let finalAvatarUrl = avatarUrl.value;
        if (tempAvatarPath.value && tempAvatarPath.value.startsWith("http://tmp")) {
          finalAvatarUrl = await uploadAvatar();
        }
        await utils_api.api.user.updateProfile({
          nickname: nickname.value.trim(),
          avatarUrl: finalAvatarUrl
        });
        userStore.updateUserInfo({
          nickname: nickname.value.trim(),
          avatar: finalAvatarUrl
        });
        common_vendor.index.showToast({
          title: "保存成功",
          icon: "success"
        });
        setTimeout(() => {
          common_vendor.index.navigateBack();
        }, 1500);
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/profile-edit/profile-edit.vue:174", "保存失败:", error);
        common_vendor.index.showToast({
          title: "保存失败，请重试",
          icon: "none"
        });
      } finally {
        isLoading.value = false;
      }
    };
    const handleSkip = () => {
      common_vendor.index.navigateBack();
    };
    common_vendor.onMounted(async () => {
      try {
        const res = await utils_api.api.user.getProfile();
        if (res.data) {
          nickname.value = res.data.nickname || "";
          avatarUrl.value = res.data.avatarUrl || "";
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/profile-edit/profile-edit.vue:198", "获取用户信息失败:", error);
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: avatarUrl.value || "/static/logo.png",
        b: common_vendor.o(onChooseAvatar),
        c: common_vendor.o(onGetNickname),
        d: nickname.value,
        e: common_vendor.o(($event) => nickname.value = $event.detail.value),
        f: !isLoading.value
      }, !isLoading.value ? {} : {}, {
        g: !canSave.value || isLoading.value ? 1 : "",
        h: !canSave.value || isLoading.value,
        i: common_vendor.o(handleSave),
        j: common_vendor.o(handleSkip)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-b59caf64"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/profile-edit/profile-edit.js.map
