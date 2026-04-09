<template>
  <view class="page">
    <view v-for="tool in tools" :key="tool.path" class="tool-card" @click="uni.navigateTo({ url: tool.path })">
      <text class="tool-icon">{{ tool.icon }}</text>
      <view class="tool-info">
        <text class="tool-name">{{ tool.name }}</text>
        <text class="tool-desc">{{ tool.desc }}</text>
      </view>
      <text class="tool-arrow">></text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
const tools = ref([
  { name: '人情记账', desc: '记录谁欠谁，人情往来不遗忘', icon: '💰', path: '/pages/relation-debt/list' },
  { name: '食材过期', desc: '冰箱食材管理，过期提醒', icon: '🍎', path: '/pages/food-expire/list' },
  { name: '停车找车', desc: '记录停车位置，一键导航', icon: '🅿️', path: '/pages/park-record/list' },
  { name: '订阅账单', desc: '管理各类订阅，扣费提醒', icon: '📋', path: '/pages/bill-subscribe/list' },
  { name: '生日纪念日', desc: '重要日期不忘记', icon: '🎂', path: '/pages/birthday-anniversary/list' },
  { name: '通用记账', desc: '日常收支记录，分类统计', icon: '📝', path: '/pages/common-account/list' }
])
</script>

<style scoped>
.page { padding: 20rpx 30rpx; }
.tool-card { display: flex; align-items: center; background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 20rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04); }
.tool-card:active { opacity: 0.8; }
.tool-icon { font-size: 56rpx; margin-right: 24rpx; }
.tool-info { flex: 1; }
.tool-name { font-size: 30rpx; font-weight: 500; color: #333; display: block; }
.tool-desc { font-size: 24rpx; color: #999; margin-top: 6rpx; display: block; }
.tool-arrow { color: #ccc; font-size: 32rpx; }
</style>
