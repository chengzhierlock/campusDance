"use strict";
const common_vendor = require("../../common/vendor.js");
const stores_user = require("../../stores/user.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "bookings",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const filterTabs = common_vendor.ref([
      { label: "全部", value: "all", count: 0 },
      { label: "待上课", value: "upcoming", count: 0 },
      { label: "已完成", value: "completed", count: 0 },
      { label: "已取消", value: "cancelled", count: 0 }
    ]);
    const currentTab = common_vendor.ref("all");
    const bookings = common_vendor.ref([]);
    const isRefreshing = common_vendor.ref(false);
    const statusMap = {
      upcoming: "待上课",
      completed: "已完成",
      cancelled: "已取消"
    };
    const styleMap = {
      hiphop: "Hip-hop",
      jazz: "Jazz",
      breaking: "Breaking",
      popping: "Popping",
      locking: "Locking",
      urban: "Urban"
    };
    const filteredBookings = common_vendor.computed(() => {
      if (currentTab.value === "all") {
        return bookings.value;
      }
      return bookings.value.filter((b) => b.status === currentTab.value);
    });
    const emptyDesc = common_vendor.computed(() => {
      const descMap = {
        all: "还没有预约任何课程，快去预约吧",
        upcoming: "没有待上课的预约",
        completed: "还没有已完成的课程",
        cancelled: "没有已取消的预约"
      };
      return descMap[currentTab.value];
    });
    const getStatusLabel = (status) => statusMap[status] || status;
    const getStyleLabel = (style) => styleMap[style] || style;
    const selectTab = (tab) => {
      currentTab.value = tab;
    };
    const goBack = () => {
      common_vendor.index.navigateBack();
    };
    const goToCourses = () => {
      common_vendor.index.switchTab({
        url: "/pages/courses/courses"
      });
    };
    const loadBookings = async () => {
      try {
        const res = await utils_api.api.booking.list();
        bookings.value = res.data.map((booking) => ({
          id: booking.id,
          bookingNo: booking.bookingNo,
          courseId: booking.courseId,
          courseName: booking.courseName,
          danceStyle: booking.danceStyle,
          date: booking.courseDate,
          weekDay: getWeekDay(booking.courseDate),
          startTime: booking.startTime,
          endTime: booking.endTime,
          location: booking.location,
          instructor: booking.instructor,
          status: booking.status,
          bookingTime: booking.bookedAt,
          hasReviewed: !!booking.reviewContent
        }));
        filterTabs.value[1].count = bookings.value.filter((b) => b.status === "upcoming").length;
        filterTabs.value[2].count = bookings.value.filter((b) => b.status === "completed").length;
        filterTabs.value[3].count = bookings.value.filter((b) => b.status === "cancelled").length;
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/bookings/bookings.vue:229", "加载预约失败:", error);
      }
    };
    const getWeekDay = (dateStr) => {
      const weekDays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
      const date = new Date(dateStr);
      return weekDays[date.getDay()];
    };
    const onRefresh = async () => {
      isRefreshing.value = true;
      await loadBookings();
      isRefreshing.value = false;
    };
    const cancelBooking = async (booking) => {
      common_vendor.index.showModal({
        title: "取消预约",
        content: `确定要取消 ${booking.courseName} 的预约吗？`,
        confirmColor: "#FF6B35",
        success: async (res) => {
          if (res.confirm) {
            try {
              await utils_api.api.booking.cancel(booking.id);
              common_vendor.index.showToast({ title: "取消成功", icon: "success" });
              await loadBookings();
            } catch (error) {
              common_vendor.index.__f__("error", "at pages/bookings/bookings.vue:260", "取消预约失败:", error);
            }
          }
        }
      });
    };
    const goToReview = (booking) => {
      common_vendor.index.navigateTo({
        url: `/pages/review/review?bookingId=${booking.id}`
      });
    };
    const viewReview = (booking) => {
      common_vendor.index.showToast({
        title: "查看评价功能开发中",
        icon: "none"
      });
    };
    const rebookCourse = (booking) => {
      common_vendor.index.switchTab({
        url: "/pages/courses/courses"
      });
    };
    common_vendor.onMounted(() => {
      if (!userStore.checkLogin("/pages/bookings/bookings")) {
        return;
      }
      loadBookings();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(goBack),
        b: common_vendor.f(filterTabs.value, (tab, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(tab.label),
            b: tab.count > 0
          }, tab.count > 0 ? {
            c: common_vendor.t(tab.count)
          } : {}, {
            d: tab.value,
            e: currentTab.value === tab.value ? 1 : "",
            f: common_vendor.o(($event) => selectTab(tab.value), tab.value)
          });
        }),
        c: filteredBookings.value.length === 0
      }, filteredBookings.value.length === 0 ? {
        d: common_vendor.t(emptyDesc.value),
        e: common_vendor.o(goToCourses)
      } : {}, {
        f: common_vendor.f(filteredBookings.value, (booking, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(getStatusLabel(booking.status)),
            b: common_vendor.n(`status-${booking.status}`),
            c: common_vendor.t(booking.courseName),
            d: common_vendor.t(getStyleLabel(booking.danceStyle)),
            e: common_vendor.n(`tag-${booking.danceStyle}`),
            f: common_vendor.t(booking.date),
            g: common_vendor.t(booking.weekDay),
            h: common_vendor.t(booking.startTime),
            i: common_vendor.t(booking.endTime),
            j: common_vendor.t(booking.location),
            k: common_vendor.t(booking.instructor),
            l: booking.status === "upcoming"
          }, booking.status === "upcoming" ? {
            m: common_vendor.o(($event) => cancelBooking(booking), booking.id)
          } : {}, {
            n: booking.status === "completed" && !booking.hasReviewed
          }, booking.status === "completed" && !booking.hasReviewed ? {
            o: common_vendor.o(($event) => goToReview(booking), booking.id)
          } : {}, {
            p: booking.status === "completed" && booking.hasReviewed
          }, booking.status === "completed" && booking.hasReviewed ? {
            q: common_vendor.o(($event) => viewReview(), booking.id)
          } : {}, {
            r: booking.status === "cancelled"
          }, booking.status === "cancelled" ? {
            s: common_vendor.o(($event) => rebookCourse(), booking.id)
          } : {}, {
            t: common_vendor.t(booking.bookingTime),
            v: common_vendor.t(booking.bookingNo),
            w: booking.id,
            x: common_vendor.n(`status-${booking.status}`)
          });
        }),
        g: common_vendor.o(onRefresh)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-8e81932b"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/bookings/bookings.js.map
