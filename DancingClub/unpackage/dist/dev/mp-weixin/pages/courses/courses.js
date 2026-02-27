"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const stores_user = require("../../stores/user.js");
const _sfc_main = {
  __name: "courses",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const danceStyles = [
      { label: "全部", value: "all" },
      { label: "Hip-hop", value: "hiphop" },
      { label: "Jazz", value: "jazz" },
      { label: "Breaking", value: "breaking" },
      { label: "Popping", value: "popping" },
      { label: "Locking", value: "locking" },
      { label: "Urban", value: "urban" }
    ];
    const selectedDate = common_vendor.ref("");
    const selectedStyle = common_vendor.ref("all");
    const courses = common_vendor.ref([]);
    const isRefreshing = common_vendor.ref(false);
    const myBookingCourseIds = common_vendor.ref([]);
    const weekDates = common_vendor.computed(() => {
      const dates = [];
      const weekDays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
      const today = /* @__PURE__ */ new Date();
      for (let i = 0; i < 7; i++) {
        const date = new Date(today);
        date.setDate(today.getDate() + i);
        const month = date.getMonth() + 1;
        const day = date.getDate();
        const weekDay = i === 0 ? "今天" : weekDays[date.getDay()];
        dates.push({
          fullDate: `${date.getFullYear()}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`,
          weekDay,
          day: `${month}/${day}`
        });
      }
      return dates;
    });
    const filteredCourses = common_vendor.computed(() => {
      let result = courses.value;
      if (selectedStyle.value !== "all") {
        result = result.filter((c) => c.danceStyle === selectedStyle.value);
      }
      return result.sort((a, b) => a.startTime.localeCompare(b.startTime));
    });
    const getStyleLabel = (style) => {
      const found = danceStyles.find((s) => s.value === style);
      return found ? found.label : style;
    };
    const selectDate = (date) => {
      selectedDate.value = date;
      loadCourses();
    };
    const selectStyle = (style) => {
      selectedStyle.value = style;
      loadCourses();
    };
    const loadCourses = async () => {
      try {
        const params = {
          page: 1,
          size: 100
        };
        if (selectedDate.value) {
          params.date = selectedDate.value;
        }
        if (selectedStyle.value !== "all") {
          params.style = selectedStyle.value;
        }
        const res = await utils_api.api.course.list(params);
        courses.value = res.data.list.map((course) => ({
          id: course.id,
          name: course.name,
          danceStyle: course.danceStyle,
          instructor: course.instructor,
          location: course.location,
          date: course.courseDate,
          startTime: course.startTime,
          endTime: course.endTime,
          duration: course.duration,
          capacity: course.capacity,
          booked: course.bookedCount,
          status: getCourseStatus(course)
        }));
        if (userStore.isLoggedIn) {
          await loadMyBookings();
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/courses/courses.vue:250", "加载课程失败:", error);
      }
    };
    const getCourseStatus = (course) => {
      if (myBookingCourseIds.value.includes(course.id)) {
        return "booked";
      }
      if (course.bookedCount >= course.capacity) {
        return "full";
      }
      return "available";
    };
    const loadMyBookings = async () => {
      try {
        const res = await utils_api.api.booking.list();
        myBookingCourseIds.value = res.data.filter((b) => b.status === "upcoming").map((b) => b.courseId);
        courses.value.forEach((course) => {
          if (myBookingCourseIds.value.includes(course.id)) {
            course.status = "booked";
          }
        });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/courses/courses.vue:282", "加载预约失败:", error);
      }
    };
    const onRefresh = async () => {
      isRefreshing.value = true;
      await loadCourses();
      isRefreshing.value = false;
    };
    const bookCourse = async (course) => {
      if (!userStore.checkLogin())
        return;
      common_vendor.index.showModal({
        title: "确认预约",
        content: `确定要预约 ${course.name} 吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await utils_api.api.booking.create({ courseId: course.id });
              common_vendor.index.showToast({ title: "预约成功", icon: "success" });
              await loadCourses();
            } catch (error) {
              common_vendor.index.__f__("error", "at pages/courses/courses.vue:308", "预约失败:", error);
            }
          }
        }
      });
    };
    const cancelBook = async (course) => {
      common_vendor.index.showModal({
        title: "取消预约",
        content: "确定要取消预约吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              const bookingRes = await utils_api.api.booking.list();
              const booking = bookingRes.data.find((b) => b.courseId === course.id && b.status === "upcoming");
              if (booking) {
                await utils_api.api.booking.cancel(booking.id);
                common_vendor.index.showToast({ title: "已取消", icon: "success" });
                await loadCourses();
              }
            } catch (error) {
              common_vendor.index.__f__("error", "at pages/courses/courses.vue:333", "取消预约失败:", error);
            }
          }
        }
      });
    };
    common_vendor.onMounted(() => {
      selectedDate.value = weekDates.value[0].fullDate;
      loadCourses();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(weekDates.value, (date, index, i0) => {
          return {
            a: common_vendor.t(date.weekDay),
            b: common_vendor.t(date.day),
            c: index,
            d: selectedDate.value === date.fullDate ? 1 : "",
            e: common_vendor.o(($event) => selectDate(date.fullDate), index)
          };
        }),
        b: common_vendor.f(danceStyles, (style, k0, i0) => {
          return {
            a: common_vendor.t(style.label),
            b: style.value,
            c: selectedStyle.value === style.value ? 1 : "",
            d: common_vendor.o(($event) => selectStyle(style.value), style.value)
          };
        }),
        c: filteredCourses.value.length === 0
      }, filteredCourses.value.length === 0 ? {} : {}, {
        d: common_vendor.f(filteredCourses.value, (course, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(course.startTime),
            b: common_vendor.t(course.duration),
            c: common_vendor.t(course.endTime),
            d: common_vendor.t(course.name),
            e: common_vendor.t(getStyleLabel(course.danceStyle)),
            f: common_vendor.n(`tag-${course.danceStyle}`),
            g: common_vendor.t(course.instructor),
            h: common_vendor.t(course.location),
            i: common_vendor.t(course.booked),
            j: common_vendor.t(course.capacity),
            k: course.booked / course.capacity * 100 + "%",
            l: course.booked / course.capacity > 0.8 ? 1 : "",
            m: course.status === "available"
          }, course.status === "available" ? {
            n: common_vendor.o(($event) => bookCourse(course), course.id)
          } : course.status === "full" ? {} : course.status === "booked" ? {
            q: common_vendor.o(($event) => cancelBook(course), course.id)
          } : {}, {
            o: course.status === "full",
            p: course.status === "booked",
            r: course.id,
            s: course.status === "full" ? 1 : ""
          });
        }),
        e: common_vendor.o(onRefresh)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-5043c84e"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/courses/courses.js.map
