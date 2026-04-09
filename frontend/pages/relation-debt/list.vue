<template>
  <view class="page">
    <view class="tabs">
      <text v-for="(t,i) in tabs" :key="i" :class="['tab',{active:current===i}]" @click="switchTab(i)">{{t}}</text>
    </view>
    <input class="search" v-model="keyword" placeholder="搜索姓名" @confirm="loadData" />
    <scroll-view scroll-y class="list" @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">
      <view v-for="item in filteredList" :key="item.id" class="item" @click="goEdit(item)">
        <view class="item-left">
          <text class="item-name">{{item.name}}</text>
          <text :class="['item-amount', item.type===1?'red':'green']">{{item.type===1?'-':'+'}}{{item.amount}}</text>
        </view>
        <view class="item-right">
          <text class="item-date">{{item.happen_time}}</text>
          <text :class="['item-status', item.status===1?'done':'pending']">{{item.status===1?'已还':'未还'}}</text>
        </view>
      </view>
      <view v-if="filteredList.length===0" class="empty"><text class="empty-text">暂无记录，点击右下角添加</text></view>
    </scroll-view>
    <view class="fab" @click="goAdd">+</view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { selectSQL, execSQL } from '@/utils/sqlite.js'

const tabs = ['全部','我欠别人','别人欠我','已结清']
const current = ref(0)
const keyword = ref('')
const list = ref([])
const refreshing = ref(false)

const filteredList = computed(() => {
  let data = list.value
  if (current.value === 1) data = data.filter(r => r.type === 1)
  else if (current.value === 2) data = data.filter(r => r.type === 2)
  else if (current.value === 3) data = data.filter(r => r.status === 1)
  if (keyword.value) data = data.filter(r => r.name.includes(keyword.value))
  return data
})

async function loadData() {
  list.value = await selectSQL('SELECT * FROM relation_debt ORDER BY create_time DESC')
}

function switchTab(i) { current.value = i }

function goAdd() { uni.navigateTo({ url: '/pages/relation-debt/add' }) }
function goEdit(item) { uni.navigateTo({ url: `/pages/relation-debt/add?id=${item.id}` }) }

async function onRefresh() { refreshing.value = true; await loadData(); refreshing.value = false }

onShow(() => loadData())
</script>

<style scoped>
.page { height:100vh; display:flex; flex-direction:column; background:#F5F5F5; }
.tabs { display:flex; background:#fff; border-bottom:1rpx solid #eee; }
.tab { flex:1; text-align:center; padding:24rpx 0; font-size:26rpx; color:#666; }
.tab.active { color:#1677FF; font-weight:bold; border-bottom:4rpx solid #1677FF; }
.search { height:72rpx; margin:20rpx 30rpx; background:#fff; border-radius:36rpx; padding:0 30rpx; font-size:26rpx; }
.list { flex:1; padding:0 30rpx; }
.item { display:flex; justify-content:space-between; align-items:center; background:#fff; border-radius:12rpx; padding:24rpx; margin-bottom:16rpx; }
.item-left { flex:1; }
.item-name { font-size:28rpx; font-weight:500; color:#333; display:block; }
.item-amount { font-size:32rpx; font-weight:bold; margin-top:8rpx; display:block; }
.red { color:#ff4d4f; }
.green { color:#52c41a; }
.item-right { text-align:right; }
.item-date { font-size:24rpx; color:#999; display:block; }
.item-status { font-size:22rpx; padding:4rpx 12rpx; border-radius:8rpx; margin-top:8rpx; display:inline-block; }
.pending { background:#fff7e6; color:#fa8c16; }
.done { background:#f6ffed; color:#52c41a; }
.empty { text-align:center; padding-top:200rpx; }
.empty-text { color:#ccc; font-size:28rpx; }
.fab { position:fixed; right:40rpx; bottom:120rpx; width:100rpx; height:100rpx; border-radius:50%; background:#1677FF; color:#fff; font-size:56rpx; text-align:center; line-height:100rpx; box-shadow:0 4rpx 16rpx rgba(22,119,255,0.4); }
</style>
