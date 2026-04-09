<template>
  <view class="page">
    <view class="tabs">
      <text v-for="(tab, i) in tabs" :key="i" :class="['tab', { active: current === i }]" @click="switchTab(i)">{{ tab }}</text>
    </view>
    <scroll-view scroll-y class="list" @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">
      <view v-for="item in filteredList" :key="item.id" class="item" @click="goDetail(item)">
        <view class="item-main">
          <text class="item-title">{{ item.title }}</text>
          <text class="item-content">{{ item.content }}</text>
        </view>
        <text class="item-time">{{ item.remind_time }}</text>
      </view>
      <view v-if="filteredList.length === 0" class="empty">
        <text class="empty-text">暂无提醒</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { selectSQL, execSQL } from '@/utils/sqlite.js'

const tabs = ['即将到来', '已完成']
const current = ref(0)
const list = ref([])
const refreshing = ref(false)

const filteredList = computed(() => {
  if (current.value === 0) return list.value.filter(r => r.is_done === 0)
  return list.value.filter(r => r.is_done === 1)
})

async function loadData() {
  list.value = await selectSQL('SELECT * FROM remind ORDER BY remind_time ASC')
}

function switchTab(i) { current.value = i }

function goDetail(item) {
  const map = { food_expire: '/pages/food-expire/add', bill_subscribe: '/pages/bill-subscribe/add', birthday_anniversary: '/pages/birthday-anniversary/add' }
  const url = map[item.biz_type]
  if (url) uni.navigateTo({ url: `${url}?id=${item.biz_id}` })
}

async function onRefresh() {
  refreshing.value = true
  await loadData()
  refreshing.value = false
}

onShow(() => loadData())
</script>

<style scoped>
.page { height: 100vh; display: flex; flex-direction: column; background: #F5F5F5; }
.tabs { display: flex; background: #fff; padding: 0 30rpx; border-bottom: 1rpx solid #eee; }
.tab { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; position: relative; }
.tab.active { color: #1677FF; font-weight: bold; }
.tab.active::after { content: ''; position: absolute; bottom: 0; left: 30%; width: 40%; height: 4rpx; background: #1677FF; border-radius: 2rpx; }
.list { flex: 1; padding: 20rpx 30rpx; }
.item { display: flex; justify-content: space-between; align-items: center; background: #fff; border-radius: 12rpx; padding: 24rpx; margin-bottom: 16rpx; }
.item-main { flex: 1; }
.item-title { font-size: 28rpx; color: #333; font-weight: 500; display: block; }
.item-content { font-size: 24rpx; color: #999; margin-top: 6rpx; display: block; }
.item-time { font-size: 24rpx; color: #999; margin-left: 20rpx; }
.empty { text-align: center; padding-top: 200rpx; }
.empty-text { color: #ccc; font-size: 28rpx; }
</style>
