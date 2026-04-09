import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useVipStore = defineStore('vip', () => {
  const isVip = ref(uni.getStorageSync('isVip') === 1)
  const vipExpireTime = ref(uni.getStorageSync('vipExpireTime') || '')

  function checkExpiry() {
    if (isVip.value && vipExpireTime.value) {
      if (new Date(vipExpireTime.value) < new Date()) {
        isVip.value = false
        vipExpireTime.value = ''
        uni.setStorageSync('isVip', 0)
        uni.removeStorageSync('vipExpireTime')
      }
    }
  }

  function setVip(expireTime) {
    isVip.value = true
    vipExpireTime.value = expireTime
    uni.setStorageSync('isVip', 1)
    uni.setStorageSync('vipExpireTime', expireTime)
  }

  return { isVip, vipExpireTime, checkExpiry, setVip }
})
