<template>
  <view class="page">
    <view class="tabs">
      <text v-for="(t,i) in tabs" :key="i" :class="['tab',{active:current===i}]" @click="switchTab(i)">{{t}}</text>
    </view>
    <scroll-view scroll-y class="list" @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">
      <view v-for="item in filteredList" :key="item.id" class="item" @click="goEdit(item)">
        <view class="item-left">
          <text class="item-name">{{item.name}}</text>
          <text class="item-cat">{{item.category}} · {{item.count}}</text>
        </view>
        <view class="item-right">
          <text :class="['item-expire', expireClass(item)]">{{item.expire_time}}</text>
          <text class="item-days">{{expireText(item)}}</text>
        </view>
      </view>
      <view v-if="filteredList.length===0" class="empty"><text class="empty-text">暂无食材记录</text></view>
    </scroll-view>
    <view class="fab" @click="goAdd">+</view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { selectSQL, execSQL } from '@/utils/sqlite.js'
import { daysBetween, formatDate } from '@/utils/date.js'

const tabs = ['全部','新鲜','临期','已过期']
const current = ref(0)
const list = ref([])
const refreshing = ref(false)

const filteredList = computed(() => {
  const now = formatDate(new Date())
  if (current.value === 0) return list.value
  if (current.value === 1) return list.value.filter(r => daysBetween(r.expire_time) > 7)
  if (current.value === 2) return list.value.filter(r => { const d = daysBetween(r.expire_time); return d > 0 && d <= 7 })
  return list.value.filter(r => daysBetween(r.expire_time) <= 0 || r.is_expire === 1)
})

function expireClass(item) { const d = daysBetween(item.expire_time); return d <= 0 ? 'expired' : d <= 3 ? 'expiring' : 'fresh' }
function expireText(item) { const d = daysBetween(item.expire_time); return d <= 0 ? `已过期${Math.abs(d)}天` : `剩${d}天` }

async function loadData() {
  await execSQL(`UPDATE food_expire SET is_expire=1 WHERE expire_time < date('now','localtime')`)
  list.value = await selectSQL('SELECT * FROM food_expire ORDER BY expire_time ASC')
}

function switchTab(i) { current.value = i }
function goAdd() { uni.navigateTo({ url: '/pages/food-expire/add' }) }
function goEdit(item) { uni.navigateTo({ url: `/pages/food-expire/add?id=${item.id}` }) }
async function onRefresh() { refreshing.value = true; await loadData(); refreshing.value = false }
onShow(() => loadData())
</script>

<style scoped>
.page { height:100vh; display:flex; flex-direction:column; background:#F5F5F5; }
.tabs { display:flex; background:#fff; border-bottom:1rpx solid #eee; }
.tab { flex:1; text-align:center; padding:24rpx 0; font-size:26rpx; color:#666; }
.tab.active { color:#1677FF; font-weight:bold; border-bottom:4rpx solid #1677FF; }
.list { flex:1; padding:20rpx 30rpx; }
.item { display:flex; justify-content:space-between; align-items:center; background:#fff; border-radius:12rpx; padding:24rpx; margin-bottom:16rpx; }
.item-left { flex:1; }
.item-name { font-size:28rpx; font-weight:500; color:#333; display:block; }
.item-cat { font-size:24rpx; color:#999; margin-top:6rpx; display:block; }
.item-right { text-align:right; }
.item-expire { font-size:26rpx; display:block; }
.fresh { color:#52c41a; }
.expiring { color:#fa8c16; }
.expired { color:#ff4d4f; }
.item-days { font-size:22rpx; color:#999; margin-top:4rpx; display:block; }
.empty { text-align:center; padding-top:200rpx; }
.empty-text { color:#ccc; font-size:28rpx; }
.fab { position:fixed; right:40rpx; bottom:120rpx; width:100rpx; height:100rpx; border-radius:50%; background:#1677FF; color:#fff; font-size:56rpx; text-align:center; line-height:100rpx; box-shadow:0 4rpx 16rpx rgba(22,119,255,0.4); }
</style>
