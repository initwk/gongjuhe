<template>
  <view class="login-page">
    <image src="/static/logo.png" class="logo" mode="aspectFit" />
    <text class="app-name">万能工具盒</text>
    <view class="form">
      <input v-model="form.username" class="input" placeholder="请输入账号" maxlength="20" />
      <input v-model="form.password" class="input" placeholder="请输入密码" password maxlength="20" />
      <button class="btn-login" :loading="loading" @click="handleLogin">登 录</button>
      <view class="link-row">
        <text class="link" @click="uni.navigateTo({ url: '/pages/register/register' })">没有账号？去注册</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useUserStore } from '@/store/useUser.js'
import { required, validate } from '@/utils/validator.js'

const userStore = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

async function handleLogin() {
  const err = validate([
    () => required(form.username, '账号'),
    () => required(form.password, '密码')
  ])
  if (err) return
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    uni.reLaunch({ url: '/pages/index/index' })
  } catch (e) { /* request.js已提示 */ }
  loading.value = false
}
</script>

<style scoped>
.login-page { min-height: 100vh; background: #fff; display: flex; flex-direction: column; align-items: center; padding-top: 160rpx; }
.logo { width: 160rpx; height: 160rpx; margin-bottom: 30rpx; }
.app-name { font-size: 40rpx; font-weight: bold; color: #1677FF; margin-bottom: 80rpx; }
.form { width: 100%; padding: 0 60rpx; }
.input { height: 88rpx; border: 1rpx solid #ddd; border-radius: 12rpx; padding: 0 24rpx; margin-bottom: 30rpx; font-size: 30rpx; }
.btn-login { background: #1677FF; color: #fff; border: none; border-radius: 12rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx; margin-top: 20rpx; }
.btn-login::after { border: none; }
.link-row { text-align: center; margin-top: 30rpx; }
.link { color: #1677FF; font-size: 28rpx; }
</style>
