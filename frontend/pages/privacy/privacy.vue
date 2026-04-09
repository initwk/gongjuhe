<template>
  <scroll-view scroll-y class="page">
    <view class="content">
      <text class="title">隐私政策</text>
      <text class="p">更新日期：2026年4月9日</text>
      <text class="h2">一、信息收集</text>
      <text class="p">我们收集以下信息：注册时提供的账号、密码、昵称；使用工具时产生的本地数据（如记账、提醒等）。</text>
      <text class="h2">二、信息存储</text>
      <text class="p">您的工具数据存储在手机本地SQLite数据库中，不会上传至服务器。仅支付订单信息和VIP状态存储在服务器端。</text>
      <text class="h2">三、信息使用</text>
      <text class="p">收集的信息仅用于提供和改善服务，不会出售给第三方。</text>
      <text class="h2">四、权限说明</text>
      <text class="p">相机权限：用于停车拍照记录。位置权限：用于停车定位和导航。存储权限：用于保存图片。通知权限：用于消息提醒。</text>
      <text class="h2">五、第三方服务</text>
      <text class="p">本应用使用微信支付和支付宝支付服务，相关支付信息由第三方处理，我们仅保留订单状态。</text>
      <text class="h2">六、联系我们</text>
      <text class="p">如有疑问，请通过应用内反馈功能联系我们。</text>
    </view>
  </scroll-view>
</template>

<script setup>
</script>

<style scoped>
.page { height: 100vh; background: #fff; }
.content { padding: 30rpx; }
.title { font-size: 36rpx; font-weight: bold; color: #333; display: block; margin-bottom: 20rpx; }
.h2 { font-size: 30rpx; font-weight: bold; color: #333; display: block; margin: 30rpx 0 16rpx; }
.p { font-size: 26rpx; color: #666; line-height: 1.8; display: block; margin-bottom: 12rpx; }
</style>
