import { defineStore } from 'pinia'
import { ref, computed, onUnmounted } from 'vue'

export const useTimeStore = defineStore('time', () => {
  const startTime = ref<number>(0)
  const endTime = ref<number>(0)
  const running = ref<boolean>(false)
  const tick = ref<number>(0)
  let timerId: number | null = null

  const duration = computed(() => {
    tick.value
    if (!startTime.value) return 0
    if (!running.value) return endTime.value ? endTime.value - startTime.value : 0
    return Date.now() - startTime.value
  })

  const formattedDuration = computed(() => {
    const ms = duration.value
    const seconds = Math.floor(ms / 1000)
    const minutes = Math.floor(seconds / 60)
    const hours = Math.floor(minutes / 60)
    
    const h = hours.toString().padStart(2, '0')
    const m = (minutes % 60).toString().padStart(2, '0')
    const s = (seconds % 60).toString().padStart(2, '0')
    
    return `${h}:${m}:${s}`
  })

  function setStart(t = Date.now()) {
    startTime.value = t
    endTime.value = 0
    running.value = true
    if (!timerId) {
      timerId = window.setInterval(() => {
        tick.value++
      }, 1000)
    }
  }

  function setEnd(t = Date.now()) {
    endTime.value = t
    running.value = false
    if (timerId) {
      clearInterval(timerId)
      timerId = null
    }
  }

  function reset() {
    startTime.value = 0
    endTime.value = 0
    running.value = false
    tick.value = 0
    if (timerId) {
      clearInterval(timerId)
      timerId = null
    }
  }


  return { 
    startTime, 
    endTime, 
    running,
    duration,
    formattedDuration,
    setStart, 
    setEnd, 
    reset 
  }
})
