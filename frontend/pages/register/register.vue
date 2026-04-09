<template>
  <view class="register-page">
    <text class="title">注册账号</text>
    <view class="form">
      <input v-model="form.username" class="input" placeholder="请输入账号（2-20字符）" maxlength="20" />
      <input v-model="form.password" class="input" placeholder="请输入密码（6-20字符）" password maxlength="20" />
      <input v-model="form.confirmPwd" class="input" placeholder="请确认密码" password maxlength="20" />
      <input v-model="form.nickname" class="input" placeholder="请输入昵称" maxlength="20" />
      <button class="btn-register" :loading="loading" @click="handleRegister">注 册</button>
      <view class="link-row">
        <text class="link" @click="uni.navigateBack()">已有账号？去登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { post } from '@/utils/request.js'
import { required, maxLength, validate } from '@/utils/validator.js'

const loading = ref(false)
const form = reactive({ username: '', password: '', confirmPwd: '', nickname: '' })

async function handleRegister() {
  const err = validate([
    () => required(form.username, '账号'),
    () => maxLength(form.username, 20, '账号'),
    () => form.username.length < 2 ? '账号至少2个字符' : null,
    () => required(form.password, '密码'),
    () => form.password.length < 6 ? '密码至少6个字符' : null,
    () => required(form.confirmPwd, '确认密码'),
    () => form.password !== form.confirmPwd ? '两次密码不一致' : null,
    () => required(form.nickname, '昵称')
  ])
  if (err) return
  loading.value = true
  try {
    await post('/user/register', { username: form.username, password: form.password, nickname: form.nickname })
    uni.showToast({ title: '注册成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 1500)
  } catch (e) { /* request.js已提示 */ }
  loading.value = false
}
</script>

<style scoped>
.register-page { min-height: 100vh; background: #fff; padding: 120rpx 60rpx 0; }
.title { font-size: 44rpx; font-weight: bold; color: #333; margin-bottom: 60rpx; }
.input { height: 88rpx; border: 1rpx solid #ddd; border-radius: 12rpx; padding: 0 24rpx; margin-bottom: 30rpx; font-size: 30rpx; }
.btn-register { background: #1677FF; color: #fff; border: none; border-radius: 12rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx; margin-top: 20rpx; }
.btn-register::after { border: none; }
.link-row { text-align: center; margin-top: 30rpx; }
.link { color: #1677FF; font-size: 28rpx; }
</style>
