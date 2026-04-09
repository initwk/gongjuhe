<template>
  <view class="page">
    <view class="header">
      <text class="greeting">你好，{{ userStore.nickname || '用户' }}</text>
      <view v-if="vipStore.isVip" class="vip-badge">VIP</view>
    </view>
    <view class="grid">
      <view v-for="tool in tools" :key="tool.path" class="grid-item" @click="goTool(tool.path)">
        <text class="tool-icon">{{ tool.icon }}</text>
        <text class="tool-name">{{ tool.name }}</text>
        <text class="tool-count" v-if="tool.count !== undefined">{{ tool.count }}条</text>
      </view>
    </view>
    <view v-if="!vipStore.isVip" class="vip-banner" @click="uni.navigateTo({ url: '/pages/vip/vip' })">
      <text class="vip-banner-text">开通会员，解锁无限记录</text>
      <text class="vip-banner-arrow">></text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/store/useUser.js'
import { useVipStore } from '@/store/useVip.js'
import { selectSQL } from '@/utils/sqlite.js'

const userStore = useUserStore()
const vipStore = useVipStore()

const tools = ref([
  { name: '人情记账', icon: '💰', path: '/pages/relation-debt/list', table: 'relation_debt', count: 0 },
  { name: '食材过期', icon: '🍎', path: '/pages/food-expire/list', table: 'food_expire', count: 0 },
  { name: '停车找车', icon: '🅿️', path: '/pages/park-record/list', table: 'park_record', count: 0 },
  { name: '订阅账单', icon: '📋', path: '/pages/bill-subscribe/list', table: 'bill_subscribe', count: 0 },
  { name: '生日纪念日', icon: '🎂', path: '/pages/birthday-anniversary/list', table: 'birthday_anniversary', count: 0 },
  { name: '通用记账', icon: '📝', path: '/pages/common-account/list', table: 'common_account', count: 0 }
])

onMounted(async () => {
  for (const tool of tools.value) {
    try {
      const rows = await selectSQL(`SELECT COUNT(*) as cnt FROM ${tool.table}`)
      tool.count = rows[0].cnt
    } catch (e) { tool.count = 0 }
  }
})

function goTool(path) { uni.navigateTo({ url: path }) }
</script>

<style scoped>
.page { padding: 30rpx; }
.header { display: flex; align-items: center; margin-bottom: 40rpx; padding-top: 20rpx; }
.greeting { font-size: 36rpx; font-weight: bold; color: #333; }
.vip-badge { background: linear-gradient(135deg, #FFD700, #FFA500); color: #fff; font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx; margin-left: 16rpx; font-weight: bold; }
.grid { display: flex; flex-wrap: wrap; gap: 20rpx; }
.grid-item { width: calc(50% - 10rpx); background: #fff; border-radius: 16rpx; padding: 40rpx 30rpx; display: flex; flex-direction: column; align-items: center; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.grid-item:active { opacity: 0.8; }
.tool-icon { font-size: 64rpx; margin-bottom: 16rpx; }
.tool-name { font-size: 28rpx; color: #333; font-weight: 500; }
.tool-count { font-size: 22rpx; color: #999; margin-top: 8rpx; }
.vip-banner { margin-top: 40rpx; background: linear-gradient(135deg, #1677FF, #0958D9); border-radius: 16rpx; padding: 30rpx; display: flex; justify-content: space-between; align-items: center; }
.vip-banner-text { color: #fff; font-size: 28rpx; }
.vip-banner-arrow { color: #fff; font-size: 32rpx; }
</style>
