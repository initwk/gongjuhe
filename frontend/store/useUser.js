import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { post } from '@/utils/request.js'

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const userId = ref(uni.getStorageSync('userId') || '')
  const nickname = ref(uni.getStorageSync('nickname') || '')
  const isLoggedIn = computed(() => !!token.value)

  function checkAuth() {
    token.value = uni.getStorageSync('token') || ''
    userId.value = uni.getStorageSync('userId') || ''
    nickname.value = uni.getStorageSync('nickname') || ''
  }

  async function login(username, password) {
    const data = await post('/user/login', { username, password })
    token.value = data.token
    userId.value = data.userId
    nickname.value = data.nickname
    uni.setStorageSync('token', data.token)
    uni.setStorageSync('userId', data.userId)
    uni.setStorageSync('nickname', data.nickname)
  }

  function logout() {
    token.value = ''
    userId.value = ''
    nickname.value = ''
    uni.removeStorageSync('token')
    uni.removeStorageSync('userId')
    uni.removeStorageSync('nickname')
    uni.reLaunch({ url: '/pages/login/login' })
  }

  return { token, userId, nickname, isLoggedIn, checkAuth, login, logout }
})
