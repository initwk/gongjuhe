<template>
  <view class="page">
    <view v-if="vipStore.isVip" class="current-vip">
      <text class="vip-label">当前VIP会员</text>
      <text class="vip-expire">到期时间：{{ vipStore.vipExpireTime }}</text>
    </view>
    <view class="plans">
      <view :class="['plan-card', { selected: planType === 1 }]" @click="planType = 1">
        <text class="plan-name">月卡</text>
        <text class="plan-price">¥9.9</text>
        <text class="plan-unit">/月</text>
      </view>
      <view :class="['plan-card', { selected: planType === 2 }]" @click="planType = 2">
        <text class="plan-save">省49%</text>
        <text class="plan-name">年卡</text>
        <text class="plan-price">¥69.9</text>
        <text class="plan-unit">/年</text>
      </view>
    </view>
    <view class="pay-method">
      <text class="section-title">支付方式</text>
      <view :class="['pay-option', { selected: payType === 1 }]" @click="payType = 1">
        <text>微信支付</text>
        <view :class="['radio', { checked: payType === 1 }]" />
      </view>
      <view :class="['pay-option', { selected: payType === 2 }]" @click="payType = 2">
        <text>支付宝</text>
        <view :class="['radio', { checked: payType === 2 }]" />
      </view>
    </view>
    <button class="btn-pay" :loading="loading" @click="handlePay">立即开通</button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useVipStore } from '@/store/useVip.js'
import { post, get } from '@/utils/request.js'
import { addDays, formatDate } from '@/utils/date.js'

const vipStore = useVipStore()
const planType = ref(1)
const payType = ref(1)
const loading = ref(false)

async function handlePay() {
  loading.value = true
  try {
    const data = await post('/pay/createOrder', { planType: planType.value, payType: payType.value })
    // 实际支付SDK调用（此处为模拟）
    const result = await get(`/pay/queryOrder?orderNo=${data.orderNo}`)
    if (result && result.payStatus === 1) {
      const expire = result.expireTime
      vipStore.setVip(expire)
      uni.showToast({ title: '开通成功', icon: 'success' })
      setTimeout(() => uni.navigateBack(), 1500)
    }
  } catch (e) { /* request.js已提示 */ }
  loading.value = false
}
</script>

<style scoped>
.page { padding: 30rpx; }
.current-vip { background: linear-gradient(135deg, #FFD700, #FFA500); border-radius: 16rpx; padding: 30rpx; margin-bottom: 30rpx; }
.vip-label { font-size: 32rpx; font-weight: bold; color: #fff; display: block; }
.vip-expire { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 8rpx; display: block; }
.plans { display: flex; gap: 20rpx; margin-bottom: 30rpx; }
.plan-card { flex: 1; background: #fff; border-radius: 16rpx; padding: 30rpx; text-align: center; border: 2rpx solid #eee; position: relative; overflow: hidden; }
.plan-card.selected { border-color: #1677FF; }
.plan-save { position: absolute; top: 0; right: 0; background: #ff4d4f; color: #fff; font-size: 20rpx; padding: 4rpx 12rpx; border-radius: 0 0 0 12rpx; }
.plan-name { font-size: 28rpx; color: #333; display: block; margin-top: 10rpx; }
.plan-price { font-size: 48rpx; font-weight: bold; color: #1677FF; display: block; margin: 16rpx 0 4rpx; }
.plan-unit { font-size: 24rpx; color: #999; }
.pay-method { background: #fff; border-radius: 16rpx; padding: 30rpx; margin-bottom: 30rpx; }
.section-title { font-size: 28rpx; font-weight: bold; color: #333; margin-bottom: 20rpx; display: block; }
.pay-option { display: flex; justify-content: space-between; align-items: center; padding: 24rpx 0; border-bottom: 1rpx solid #f5f5f5; font-size: 28rpx; }
.pay-option.selected { color: #1677FF; }
.radio { width: 36rpx; height: 36rpx; border-radius: 50%; border: 2rpx solid #ddd; }
.radio.checked { background: #1677FF; border-color: #1677FF; }
.btn-pay { background: #1677FF; color: #fff; border: none; border-radius: 12rpx; height: 88rpx; line-height: 88rpx; font-size: 32rpx; }
.btn-pay::after { border: none; }
</style>
