<template>
  <view class="page">
    <view class="tabs">
      <text v-for="(t,i) in tabs" :key="i" :class="['tab',{active:current===i}]" @click="current=i">{{t}}</text>
    </view>
    <view class="summary">
      <view class="sum-item"><text class="sum-label">支出</text><text class="sum-expense">¥{{totalExpense.toFixed(2)}}</text></view>
      <view class="sum-item"><text class="sum-label">收入</text><text class="sum-income">¥{{totalIncome.toFixed(2)}}</text></view>
      <view class="sum-item"><text class="sum-label">结余</text><text class="sum-balance">¥{{(totalIncome-totalExpense).toFixed(2)}}</text></view>
    </view>
    <scroll-view scroll-y class="list" @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">
      <view v-for="item in filteredList" :key="item.id" class="item" @click="goEdit(item)">
        <view class="item-left">
          <text class="item-cat">{{item.category}}</text>
          <text class="item-remark" v-if="item.remark">{{item.remark.slice(0,20)}}</text>
        </view>
        <view class="item-right">
          <text :class="['item-amount', item.type===1?'red':'green']">{{item.type===1?'-':'+'}}¥{{item.amount}}</text>
          <text class="item-date">{{item.happen_time.slice(0,10)}}</text>
        </view>
      </view>
      <view v-if="filteredList.length===0" class="empty"><text class="empty-text">暂无记录</text></view>
    </scroll-view>
    <view class="fab" @click="goAdd">+</view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { selectSQL } from '@/utils/sqlite.js'

const tabs = ['全部','支出','收入']
const current = ref(0)
const list = ref([])
const refreshing = ref(false)

const filteredList = computed(() => {
  if (current.value === 1) return list.value.filter(r => r.type === 1)
  if (current.value === 2) return list.value.filter(r => r.type === 2)
  return list.value
})
const totalExpense = computed(() => list.value.filter(r => r.type === 1).reduce((s,r) => s + r.amount, 0))
const totalIncome = computed(() => list.value.filter(r => r.type === 2).reduce((s,r) => s + r.amount, 0))

async function loadData() { list.value = await selectSQL('SELECT * FROM common_account ORDER BY happen_time DESC') }
function goAdd() { uni.navigateTo({ url: '/pages/common-account/add' }) }
function goEdit(item) { uni.navigateTo({ url: `/pages/common-account/add?id=${item.id}` }) }
async function onRefresh() { refreshing.value = true; await loadData(); refreshing.value = false }
onShow(() => loadData())
</script>

<style scoped>
.page { height:100vh; display:flex; flex-direction:column; background:#F5F5F5; }
.tabs { display:flex; background:#fff; border-bottom:1rpx solid #eee; }
.tab { flex:1; text-align:center; padding:24rpx 0; font-size:26rpx; color:#666; }
.tab.active { color:#1677FF; font-weight:bold; border-bottom:4rpx solid #1677FF; }
.summary { display:flex; background:#fff; padding:20rpx 30rpx; }
.sum-item { flex:1; text-align:center; }
.sum-label { font-size:22rpx; color:#999; display:block; }
.sum-expense { font-size:28rpx; color:#ff4d4f; font-weight:bold; display:block; margin-top:4rpx; }
.sum-income { font-size:28rpx; color:#52c41a; font-weight:bold; display:block; margin-top:4rpx; }
.sum-balance { font-size:28rpx; color:#1677FF; font-weight:bold; display:block; margin-top:4rpx; }
.list { flex:1; padding:20rpx 30rpx; }
.item { display:flex; justify-content:space-between; align-items:center; background:#fff; border-radius:12rpx; padding:24rpx; margin-bottom:16rpx; }
.item-cat { font-size:28rpx; font-weight:500; color:#333; display:block; }
.item-remark { font-size:24rpx; color:#999; margin-top:4rpx; display:block; }
.item-right { text-align:right; }
.item-amount { font-size:30rpx; font-weight:bold; display:block; }
.red { color:#ff4d4f; }
.green { color:#52c41a; }
.item-date { font-size:22rpx; color:#999; margin-top:4rpx; display:block; }
.empty { text-align:center; padding-top:200rpx; }
.empty-text { color:#ccc; }
.fab { position:fixed; right:40rpx; bottom:120rpx; width:100rpx; height:100rpx; border-radius:50%; background:#1677FF; color:#fff; font-size:56rpx; text-align:center; line-height:100rpx; box-shadow:0 4rpx 16rpx rgba(22,119,255,0.4); }
</style>
