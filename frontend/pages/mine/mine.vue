<template>
  <view class="page">
    <view class="user-card">
      <view class="avatar">{{ (userStore.nickname || '用')[0] }}</view>
      <view class="user-info">
        <text class="nickname">{{ userStore.nickname || '用户' }}</text>
        <view v-if="vipStore.isVip" class="vip-tag">
          <text class="vip-text">VIP会员 · 到期 {{ vipStore.vipExpireTime }}</text>
        </view>
        <text v-else class="normal-text">普通用户</text>
      </view>
    </view>
    <view class="menu">
      <view class="menu-item" @click="uni.navigateTo({ url: '/pages/vip/vip' })">
        <text>{{ vipStore.isVip ? '续费会员' : '开通会员' }}</text><text class="arrow">></text>
      </view>
      <view class="menu-item" @click="uni.navigateTo({ url: '/pages/privacy/privacy' })">
        <text>隐私政策</text><text class="arrow">></text>
      </view>
      <view class="menu-item" @click="uni.navigateTo({ url: '/pages/agreement/agreement' })">
        <text>用户协议</text><text class="arrow">></text>
      </view>
      <view class="menu-item" @click="checkUpdate">
        <text>检查更新</text><text class="arrow">></text>
      </view>
      <view class="menu-item logout" @click="handleLogout">
        <text>退出登录</text>
      </view>
    </view>
    <text class="version">V1.0.0</text>
  </view>
</template>

<script setup>
import { useUserStore } from '@/store/useUser.js'
import { useVipStore } from '@/store/useVip.js'
import { get } from '@/utils/request.js'

const userStore = useUserStore()
const vipStore = useVipStore()

function handleLogout() {
  uni.showModal({ title: '提示', content: '确定退出登录？', success: (res) => { if (res.confirm) userStore.logout() } })
}

async function checkUpdate() {
  try {
    const data = await get('/version/check', { platform: 'android', versionCode: 100 })
    if (data && data.latestCode > 100) {
      uni.showModal({ title: '发现新版本', content: data.updateLog, confirmText: '去下载', success: (r) => { if (r.confirm) plus.runtime.openURL(data.downloadUrl) } })
    } else {
      uni.showToast({ title: '已是最新版本', icon: 'none' })
    }
  } catch (e) { /* request.js已提示 */ }
}
</script>

<style scoped>
.page { padding: 30rpx; }
.user-card { display: flex; align-items: center; background: #fff; border-radius: 16rpx; padding: 40rpx; margin-bottom: 30rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.avatar { width: 96rpx; height: 96rpx; border-radius: 50%; background: #1677FF; color: #fff; font-size: 40rpx; display: flex; align-items: center; justify-content: center; margin-right: 24rpx; }
.user-info { flex: 1; }
.nickname { font-size: 32rpx; font-weight: bold; color: #333; display: block; }
.vip-tag { margin-top: 8rpx; }
.vip-text { font-size: 24rpx; color: #FFA500; }
.normal-text { font-size: 24rpx; color: #999; margin-top: 8rpx; display: block; }
.menu { background: #fff; border-radius: 16rpx; overflow: hidden; }
.menu-item { display: flex; justify-content: space-between; align-items: center; padding: 30rpx; border-bottom: 1rpx solid #f5f5f5; font-size: 28rpx; color: #333; }
.menu-item:active { background: #f9f9f9; }
.menu-item.logout { justify-content: center; color: #ff4d4f; border-bottom: none; }
.arrow { color: #ccc; font-size: 28rpx; }
.version { display: block; text-align: center; color: #ccc; font-size: 24rpx; margin-top: 60rpx; }
</style>
