<template>
  <view class="page">
    <view class="tabs">
      <text :class="['tab',{active:current===0}]" @click="current=0">找车中</text>
      <text :class="['tab',{active:current===1}]" @click="current=1">已找车</text>
    </view>
    <scroll-view scroll-y class="list" @refresherrefresh="onRefresh" :refresher-enabled="true" :refresher-triggered="refreshing">
      <view v-for="item in filteredList" :key="item.id" :class="['item', item.is_found?'found':'']">
        <view class="item-main" @click="goEdit(item)">
          <text class="item-location">{{item.location}}</text>
          <text class="item-time">{{item.park_time}}</text>
          <text class="item-fee" v-if="item.fee">费用：¥{{item.fee}}</text>
        </view>
        <view class="item-actions">
          <button v-if="!item.is_found && item.latitude" class="btn-nav" @click.stop="navigate(item)">导航找车</button>
          <button v-if="!item.is_found" class="btn-found" @click.stop="markFound(item)">已找到</button>
        </view>
      </view>
      <view v-if="filteredList.length===0" class="empty"><text class="empty-text">暂无停车记录</text></view>
    </scroll-view>
    <view class="fab" @click="goAdd">+</view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { selectSQL, execSQL } from '@/utils/sqlite.js'

const current = ref(0)
const list = ref([])
const refreshing = ref(false)
const filteredList = computed(() => current.value === 0 ? list.value.filter(r => !r.is_found) : list.value.filter(r => r.is_found))

async function loadData() { list.value = await selectSQL('SELECT * FROM park_record ORDER BY park_time DESC') }
function goAdd() { uni.navigateTo({ url: '/pages/park-record/add' }) }
function goEdit(item) { uni.navigateTo({ url: `/pages/park-record/add?id=${item.id}` }) }

function navigate(item) { uni.openLocation({ latitude: item.latitude, longitude: item.longitude, name: item.location, address: item.location }) }

async function markFound(item) { await execSQL(`UPDATE park_record SET is_found=1 WHERE id=${item.id}`); loadData() }
async function onRefresh() { refreshing.value = true; await loadData(); refreshing.value = false }
onShow(() => loadData())
</script>

<style scoped>
.page { height:100vh; display:flex; flex-direction:column; background:#F5F5F5; }
.tabs { display:flex; background:#fff; border-bottom:1rpx solid #eee; }
.tab { flex:1; text-align:center; padding:24rpx 0; font-size:26rpx; color:#666; }
.tab.active { color:#1677FF; font-weight:bold; border-bottom:4rpx solid #1677FF; }
.list { flex:1; padding:20rpx 30rpx; }
.item { background:#fff; border-radius:12rpx; padding:24rpx; margin-bottom:16rpx; border-left:6rpx solid #1677FF; }
.item.found { border-left-color:#ccc; opacity:0.7; }
.item-location { font-size:28rpx; font-weight:500; color:#333; display:block; }
.item-time { font-size:24rpx; color:#999; margin-top:6rpx; display:block; }
.item-fee { font-size:24rpx; color:#fa8c16; margin-top:4rpx; display:block; }
.item-main { margin-bottom:16rpx; }
.item-actions { display:flex; gap:16rpx; }
.btn-nav { background:#1677FF; color:#fff; font-size:24rpx; padding:12rpx 24rpx; border-radius:8rpx; border:none; }
.btn-found { background:#52c41a; color:#fff; font-size:24rpx; padding:12rpx 24rpx; border-radius:8rpx; border:none; }
.empty { text-align:center; padding-top:200rpx; }
.empty-text { color:#ccc; }
.fab { position:fixed; right:40rpx; bottom:120rpx; width:100rpx; height:100rpx; border-radius:50%; background:#1677FF; color:#fff; font-size:56rpx; text-align:center; line-height:100rpx; box-shadow:0 4rpx 16rpx rgba(22,119,255,0.4); }
</style>
