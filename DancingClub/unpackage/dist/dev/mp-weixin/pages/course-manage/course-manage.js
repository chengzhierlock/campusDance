"use strict";
const common_vendor = require("../../common/vendor.js");
const stores_user = require("../../stores/user.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "course-manage",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const danceStyles = [
      { label: "Hip-hop", value: "hiphop" },
      { label: "Jazz", value: "jazz" },
      { label: "Breaking", value: "breaking" },
      { label: "Popping", value: "popping" },
      { label: "Locking", value: "locking" },
      { label: "Urban", value: "urban" }
    ];
    const filters = [
      { label: "全部", value: "all" },
      { label: "待开课", value: "upcoming" },
      { label: "进行中", value: "ongoing" },
      { label: "已结束", value: "ended" }
    ];
    const courses = common_vendor.ref([]);
    const currentFilter = common_vendor.ref("all");
    const showModal = common_vendor.ref(false);
    const isEditing = common_vendor.ref(false);
    const editingId = common_vendor.ref(null);
    const courseForm = common_vendor.ref({
      name: "",
      danceStyle: "hiphop",
      date: "",
      startTime: "",
      endTime: "",
      instructor: "",
      location: "",
      capacity: 20
    });
    const todayCourses = common_vendor.computed(() => {
      const today = (/* @__PURE__ */ new Date()).toISOString().split("T")[0];
      return courses.value.filter((c) => c.courseDate === today).length;
    });
    const upcomingCourses = common_vendor.computed(() => {
      const now = /* @__PURE__ */ new Date();
      return courses.value.filter((c) => /* @__PURE__ */ new Date(c.courseDate + " " + c.startTime) > now).length;
    });
    const filteredCourses = common_vendor.computed(() => {
      if (currentFilter.value === "all") {
        return courses.value;
      }
      return courses.value.filter((c) => c.status === currentFilter.value);
    });
    const getStyleLabel = (style) => {
      const found = danceStyles.find((s) => s.value === style);
      return found ? found.label : style;
    };
    const getStatusLabel = (status) => {
      const map = {
        upcoming: "待开课",
        ongoing: "进行中",
        ended: "已结束"
      };
      return map[status] || status;
    };
    const goBack = () => {
      common_vendor.index.navigateBack();
    };
    const selectFilter = (filter) => {
      currentFilter.value = filter;
    };
    const loadCourses = async () => {
      try {
        const res = await utils_api.api.course.list({ page: 1, size: 100 });
        courses.value = res.data.list.map((course) => ({
          ...course,
          weekDay: getWeekDay(course.courseDate)
        }));
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/course-manage/course-manage.vue:317", "加载课程失败:", error);
      }
    };
    const getWeekDay = (dateStr) => {
      const weekDays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
      const date = new Date(dateStr);
      return weekDays[date.getDay()];
    };
    const showAddModal = () => {
      isEditing.value = false;
      editingId.value = null;
      courseForm.value = {
        name: "",
        danceStyle: "hiphop",
        date: "",
        startTime: "",
        endTime: "",
        instructor: "",
        location: "",
        capacity: 20
      };
      showModal.value = true;
    };
    const editCourse = (course) => {
      isEditing.value = true;
      editingId.value = course.id;
      courseForm.value = {
        name: course.name,
        danceStyle: course.danceStyle,
        date: course.courseDate,
        startTime: course.startTime,
        endTime: course.endTime,
        instructor: course.instructor,
        location: course.location,
        capacity: course.capacity
      };
      showModal.value = true;
    };
    const deleteCourse = async (course) => {
      common_vendor.index.showModal({
        title: "确认删除",
        content: `确定要删除 "${course.name}" 吗？`,
        confirmColor: "#FF6B35",
        success: async (res) => {
          if (res.confirm) {
            try {
              await utils_api.api.course.delete(course.id);
              common_vendor.index.showToast({
                title: "删除成功",
                icon: "success"
              });
              await loadCourses();
            } catch (error) {
              common_vendor.index.__f__("error", "at pages/course-manage/course-manage.vue:378", "删除课程失败:", error);
            }
          }
        }
      });
    };
    const closeModal = () => {
      showModal.value = false;
    };
    const onDateChange = (e) => {
      courseForm.value.date = e.detail.value;
    };
    const onStartTimeChange = (e) => {
      courseForm.value.startTime = e.detail.value;
    };
    const onEndTimeChange = (e) => {
      courseForm.value.endTime = e.detail.value;
    };
    const saveCourse = async () => {
      if (!courseForm.value.name.trim()) {
        common_vendor.index.showToast({ title: "请输入课程名称", icon: "none" });
        return;
      }
      if (!courseForm.value.date) {
        common_vendor.index.showToast({ title: "请选择日期", icon: "none" });
        return;
      }
      if (!courseForm.value.startTime || !courseForm.value.endTime) {
        common_vendor.index.showToast({ title: "请选择时间", icon: "none" });
        return;
      }
      if (!courseForm.value.instructor.trim()) {
        common_vendor.index.showToast({ title: "请输入教练姓名", icon: "none" });
        return;
      }
      if (!courseForm.value.location.trim()) {
        common_vendor.index.showToast({ title: "请输入上课地点", icon: "none" });
        return;
      }
      try {
        const courseData = {
          name: courseForm.value.name,
          danceStyle: courseForm.value.danceStyle,
          courseDate: courseForm.value.date,
          startTime: courseForm.value.startTime,
          endTime: courseForm.value.endTime,
          instructor: courseForm.value.instructor,
          location: courseForm.value.location,
          capacity: parseInt(courseForm.value.capacity) || 20,
          duration: 90
        };
        if (isEditing.value) {
          await utils_api.api.course.update(editingId.value, courseData);
          common_vendor.index.showToast({ title: "更新成功", icon: "success" });
        } else {
          await utils_api.api.course.create(courseData);
          common_vendor.index.showToast({ title: "添加成功", icon: "success" });
        }
        await loadCourses();
        closeModal();
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/course-manage/course-manage.vue:455", "保存课程失败:", error);
      }
    };
    const onRefresh = async () => {
      await loadCourses();
      common_vendor.index.stopPullDownRefresh();
    };
    common_vendor.onMounted(() => {
      if (!userStore.checkAdmin()) {
        return;
      }
      loadCourses();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(goBack),
        b: common_vendor.o(showAddModal),
        c: common_vendor.t(courses.value.length),
        d: common_vendor.t(todayCourses.value),
        e: common_vendor.t(upcomingCourses.value),
        f: common_vendor.f(filters, (filter, k0, i0) => {
          return {
            a: common_vendor.t(filter.label),
            b: filter.value,
            c: currentFilter.value === filter.value ? 1 : "",
            d: common_vendor.o(($event) => selectFilter(filter.value), filter.value)
          };
        }),
        g: filteredCourses.value.length === 0
      }, filteredCourses.value.length === 0 ? {} : {}, {
        h: common_vendor.f(filteredCourses.value, (course, k0, i0) => {
          return {
            a: common_vendor.t(course.name),
            b: common_vendor.t(getStyleLabel(course.danceStyle)),
            c: common_vendor.n(`tag-${course.danceStyle}`),
            d: common_vendor.t(course.date),
            e: common_vendor.t(course.weekDay),
            f: common_vendor.t(course.startTime),
            g: common_vendor.t(course.endTime),
            h: common_vendor.t(course.instructor),
            i: common_vendor.t(course.location),
            j: common_vendor.t(course.booked),
            k: common_vendor.t(course.capacity),
            l: common_vendor.t(getStatusLabel(course.status)),
            m: common_vendor.n(`status-${course.status}`),
            n: common_vendor.o(($event) => editCourse(course), course.id),
            o: common_vendor.o(($event) => deleteCourse(course), course.id),
            p: course.id
          };
        }),
        i: common_vendor.o(onRefresh),
        j: showModal.value
      }, showModal.value ? {
        k: common_vendor.t(isEditing.value ? "编辑课程" : "添加课程"),
        l: common_vendor.o(closeModal),
        m: courseForm.value.name,
        n: common_vendor.o(($event) => courseForm.value.name = $event.detail.value),
        o: common_vendor.f(danceStyles, (style, k0, i0) => {
          return {
            a: common_vendor.t(style.label),
            b: style.value,
            c: courseForm.value.danceStyle === style.value ? 1 : "",
            d: common_vendor.o(($event) => courseForm.value.danceStyle = style.value, style.value)
          };
        }),
        p: common_vendor.t(courseForm.value.date || "请选择日期"),
        q: courseForm.value.date,
        r: common_vendor.o(onDateChange),
        s: common_vendor.t(courseForm.value.startTime || "请选择"),
        t: courseForm.value.startTime,
        v: common_vendor.o(onStartTimeChange),
        w: common_vendor.t(courseForm.value.endTime || "请选择"),
        x: courseForm.value.endTime,
        y: common_vendor.o(onEndTimeChange),
        z: courseForm.value.instructor,
        A: common_vendor.o(($event) => courseForm.value.instructor = $event.detail.value),
        B: courseForm.value.location,
        C: common_vendor.o(($event) => courseForm.value.location = $event.detail.value),
        D: courseForm.value.capacity,
        E: common_vendor.o(($event) => courseForm.value.capacity = $event.detail.value),
        F: common_vendor.o(closeModal),
        G: common_vendor.o(saveCourse),
        H: common_vendor.o(() => {
        }),
        I: common_vendor.o(closeModal)
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-480f3300"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/course-manage/course-manage.js.map
