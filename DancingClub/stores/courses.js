import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCoursesStore = defineStore('courses', () => {
  const courses = ref([])
  const bookings = ref([])
  
  const allCourses = computed(() => courses.value)
  const myBookings = computed(() => bookings.value)
  
  return {
    courses,
    bookings,
    allCourses,
    myBookings
  }
})
