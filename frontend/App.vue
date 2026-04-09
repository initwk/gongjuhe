<script setup>
import { initDB } from './utils/db-init.js'
import { useUserStore } from './store/useUser.js'
import { useVipStore } from './store/useVip.js'

onLaunch(async () => {
  try {
    await initDB()
  } catch (e) {
    console.error('数据库初始化失败:', e)
  }

  const userStore = useUserStore()
  const vipStore = useVipStore()

  userStore.checkAuth()
  vipStore.checkExpiry()

  const guideShown = uni.getStorageSync('guideShown')
  if (!guideShown) {
    uni.reLaunch({ url: '/pages/guide/guide' })
  } else if (!userStore.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/login' })
  }
})
</script>

<style>
page {
  background-color: #F5F5F5;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-size: 28rpx;
  color: #333333;
}

.container {
  padding: 20rpx 30rpx;
}

.btn-primary {
  background-color: #1677FF;
  color: #ffffff;
  border: none;
  border-radius: 12rpx;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 32rpx;
  text-align: center;
}

.btn-primary::after {
  border: none;
}
</style>
