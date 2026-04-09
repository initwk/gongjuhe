<template>
  <view class="guide-page">
    <swiper class="swiper" :current="current" @change="onSwiperChange">
      <swiper-item>
        <view class="slide">
          <image src="/static/guide1.png" class="slide-img" mode="aspectFit" />
          <text class="slide-title">生活工具，一手掌握</text>
          <text class="slide-desc">多合一生活必备工具箱</text>
        </view>
      </swiper-item>
      <swiper-item>
        <view class="slide">
          <image src="/static/guide2.png" class="slide-img" mode="aspectFit" />
          <text class="slide-title">人情记账 / 食材提醒</text>
          <text class="slide-desc">停车找车 / 订阅账单 / 生日纪念 / 通用记账</text>
        </view>
      </swiper-item>
      <swiper-item>
        <view class="slide">
          <image src="/static/guide3.png" class="slide-img" mode="aspectFit" />
          <text class="slide-title">开始使用吧</text>
          <text class="slide-desc">记录生活，从此轻松</text>
        </view>
      </swiper-item>
    </swiper>
    <view class="dots">
      <view v-for="i in 3" :key="i" :class="['dot', { active: i - 1 === current }]" />
    </view>
    <view class="actions">
      <view v-if="current < 2" class="btn-skip" @click="skip">跳过</view>
      <view v-if="current < 2" class="btn-next" @click="current++">下一步</view>
      <view v-if="current === 2" class="btn-start" @click="skip">立即体验</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
const current = ref(0)

function onSwiperChange(e) { current.value = e.detail.current }

function skip() {
  uni.setStorageSync('guideShown', true)
  uni.reLaunch({ url: '/pages/login/login' })
}
</script>

<style scoped>
.guide-page { height: 100vh; background: #fff; display: flex; flex-direction: column; }
.swiper { flex: 1; }
.slide { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; padding: 60rpx; }
.slide-img { width: 400rpx; height: 400rpx; margin-bottom: 60rpx; }
.slide-title { font-size: 40rpx; font-weight: bold; color: #333; margin-bottom: 20rpx; }
.slide-desc { font-size: 28rpx; color: #999; text-align: center; }
.dots { display: flex; justify-content: center; padding: 20rpx; }
.dot { width: 16rpx; height: 16rpx; border-radius: 50%; background: #ddd; margin: 0 10rpx; }
.dot.active { background: #1677FF; width: 32rpx; border-radius: 8rpx; }
.actions { display: flex; justify-content: center; padding: 40rpx 60rpx 80rpx; gap: 30rpx; }
.btn-skip { color: #999; font-size: 30rpx; line-height: 80rpx; }
.btn-next { background: #1677FF; color: #fff; font-size: 30rpx; padding: 0 60rpx; line-height: 80rpx; border-radius: 40rpx; }
.btn-start { background: #1677FF; color: #fff; font-size: 34rpx; padding: 0 100rpx; line-height: 88rpx; border-radius: 44rpx; }
</style>
