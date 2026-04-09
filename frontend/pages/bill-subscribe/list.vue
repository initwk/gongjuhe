<template>
  <view class="page">
    <view class="tabs">
      <text :class="['tab',{active:current===0}]" @click="current=0">有效</text>
      <text :class="['tab',{active:current===1}]" @click="current=1">已取消</text>
    </view>
    <view class="summary" v-if="activeList.length">本月待扣：<text class="summary-amount">¥{{monthTotal.toFixed(2)}}</text></view>
    <scroll-view scroll-y class="list" @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">
      <view v-for="item in filteredList" :key="item.id" class="item" @click="goEdit(item)">
        <view class="item-left">
          <text class="item-name">{{item.name}}</text>
          <text class="item-meta">{{typeMap[item.type]}} · {{cycleMap[item.cycle_type]}}</text>
        </view>
        <view class="item-right">
          <text class="item-amount">¥{{item.amount}}</text>
          <text class="item-next">{{item.next_bill_date}}</text>
        </view>
      </view>
      <view v-if="filteredList.length===0" class="empty"><text class="empty-text">暂无订阅记录</text></view>
    </scroll-view>
    <view class="fab" @click="goAdd">+</view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { selectSQL } from '@/utils/sqlite.js'
import { formatDate } from '@/utils/date.js'

const typeMap = {1:'视频',2:'音乐',3:'云存储',4:'游戏',5:'其他'}
const cycleMap = {1:'月',2:'季',3:'年'}
const current = ref(0)
const list = ref([])
const refreshing = ref(false)

const filteredList = computed(() => current.value === 0 ? list.value.filter(r => r.status === 1) : list.value.filter(r => r.status === 0))
const activeList = computed(() => list.value.filter(r => r.status === 1))
const monthTotal = computed(() => { return activeList.value.reduce((s, r) => s + r.amount, 0) })

async function loadData() { list.value = await selectSQL('SELECT * FROM bill_subscribe ORDER BY next_bill_date ASC') }
function goAdd() { uni.navigateTo({ url: '/pages/bill-subscribe/add' }) }
function goEdit(item) { uni.navigateTo({ url: `/pages/bill-subscribe/add?id=${item.id}` }) }
async function onRefresh() { refreshing.value = true; await loadData(); refreshing.value = false }
onShow(() => loadData())
</script>

<style scoped>
.page { height:100vh; display:flex; flex-direction:column; background:#F5F5F5; }
.tabs { display:flex; background:#fff; border-bottom:1rpx solid #eee; }
.tab { flex:1; text-align:center; padding:24rpx 0; font-size:26rpx; color:#666; }
.tab.active { color:#1677FF; font-weight:bold; border-bottom:4rpx solid #1677FF; }
.summary { background:#fff; padding:20rpx 30rpx; font-size:26rpx; color:#666; }
.summary-amount { color:#ff4d4f; font-weight:bold; font-size:30rpx; }
.list { flex:1; padding:20rpx 30rpx; }
.item { display:flex; justify-content:space-between; align-items:center; background:#fff; border-radius:12rpx; padding:24rpx; margin-bottom:16rpx; }
.item-name { font-size:28rpx; font-weight:500; color:#333; display:block; }
.item-meta { font-size:24rpx; color:#999; margin-top:6rpx; display:block; }
.item-right { text-align:right; }
.item-amount { font-size:30rpx; color:#ff4d4f; font-weight:bold; display:block; }
.item-next { font-size:22rpx; color:#999; margin-top:6rpx; display:block; }
.empty { text-align:center; padding-top:200rpx; }
.empty-text { color:#ccc; }
.fab { position:fixed; right:40rpx; bottom:120rpx; width:100rpx; height:100rpx; border-radius:50%; background:#1677FF; color:#fff; font-size:56rpx; text-align:center; line-height:100rpx; box-shadow:0 4rpx 16rpx rgba(22,119,255,0.4); }
</style>
