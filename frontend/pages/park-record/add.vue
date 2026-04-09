<template>
  <view class="page">
    <view class="form">
      <view class="form-item"><text class="label">位置描述</text><input v-model="form.location" class="input" placeholder="请输入或自动获取" maxlength="100" /></view>
      <button class="btn-loc" @click="getLocation">获取当前位置</button>
      <view class="form-item"><text class="label">停车时间</text><picker mode="date" :value="form.park_time.slice(0,10)" @change="e=>form.park_time=e.detail.value"><text class="picker-val">{{form.park_time || '请选择'}}</text></picker></view>
      <view class="form-item"><text class="label">停车费</text><input v-model="form.fee" class="input" type="digit" placeholder="选填" /></view>
      <view class="form-item"><text class="label">现场照片</text>
        <view class="photo-row">
          <image v-if="form.photo_path" :src="form.photo_path" class="photo" mode="aspectFill" @click="previewPhoto" />
          <view v-else class="photo-add" @click="choosePhoto">+</view>
        </view>
      </view>
      <view class="form-item"><text class="label">备注</text><textarea v-model="form.remark" class="textarea" placeholder="选填" maxlength="200" /></view>
    </view>
    <button class="btn-save" @click="handleSave">保存</button>
    <button v-if="editId" class="btn-delete" @click="handleDelete">删除</button>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { selectSQL, execSQL } from '@/utils/sqlite.js'
import { checkVipLimit } from '@/utils/auth.js'
import { required, validate } from '@/utils/validator.js'
import { formatDateTime } from '@/utils/date.js'

const editId = ref(null)
const form = reactive({ location:'', longitude:null, latitude:null, park_time: formatDateTime(new Date()), fee:'', photo_path:'', remark:'' })

onLoad(async (options) => {
  if (options.id) {
    editId.value = options.id
    const rows = await selectSQL(`SELECT * FROM park_record WHERE id=${options.id}`)
    if (rows.length) Object.assign(form, rows[0])
  } else {
    const ok = await checkVipLimit('park_record')
    if (!ok) uni.navigateBack()
  }
})

function getLocation() {
  uni.getLocation({ type:'gcj02', success: (res) => {
    form.latitude = res.latitude; form.longitude = res.longitude
    form.location = `经度${res.longitude.toFixed(4)} 纬度${res.latitude.toFixed(4)}`
  }, fail: () => uni.showToast({ title:'获取位置失败', icon:'none' }) })
}

function choosePhoto() {
  uni.chooseImage({ count:1, sourceType:['camera','album'], success: (res) => { form.photo_path = res.tempFilePaths[0] } })
}
function previewPhoto() { uni.previewImage({ urls:[form.photo_path] }) }

async function handleSave() {
  const err = validate([() => required(form.location, '位置描述')])
  if (err) return
  const lon = form.longitude || 'NULL'
  const lat = form.latitude || 'NULL'
  if (editId.value) {
    await execSQL(`UPDATE park_record SET location='${form.location}',longitude=${lon},latitude=${lat},park_time='${form.park_time}',fee=${form.fee||0},photo_path='${form.photo_path}',remark='${form.remark}' WHERE id=${editId.value}`)
  } else {
    await execSQL(`INSERT INTO park_record (location,longitude,latitude,park_time,fee,photo_path,remark) VALUES ('${form.location}',${lon},${lat},'${form.park_time}',${form.fee||0},'${form.photo_path}','${form.remark}')`)
  }
  uni.showToast({ title:'保存成功', icon:'success' })
  setTimeout(() => uni.navigateBack(), 1000)
}

function handleDelete() {
  uni.showModal({ title:'确认删除', content:'删除后无法恢复', success: async (r) => {
    if (r.confirm) { await execSQL(`DELETE FROM park_record WHERE id=${editId.value}`); uni.navigateBack() }
  }})
}
</script>

<style scoped>
.page { padding:30rpx; background:#F5F5F5; min-height:100vh; }
.form { background:#fff; border-radius:16rpx; padding:20rpx 30rpx; }
.form-item { padding:20rpx 0; border-bottom:1rpx solid #f5f5f5; }
.label { font-size:28rpx; color:#333; font-weight:500; display:block; margin-bottom:12rpx; }
.input { height:72rpx; border:1rpx solid #eee; border-radius:8rpx; padding:0 20rpx; font-size:28rpx; }
.picker-val { font-size:28rpx; color:#333; }
.btn-loc { background:#f0f7ff; color:#1677FF; font-size:26rpx; border:none; border-radius:8rpx; height:64rpx; line-height:64rpx; margin:10rpx 0 20rpx; }
.btn-loc::after { border:none; }
.photo-row { margin-top:10rpx; }
.photo { width:200rpx; height:200rpx; border-radius:8rpx; }
.photo-add { width:200rpx; height:200rpx; border:2rpx dashed #ddd; border-radius:8rpx; display:flex; align-items:center; justify-content:center; font-size:64rpx; color:#ccc; }
.textarea { width:100%; height:160rpx; border:1rpx solid #eee; border-radius:8rpx; padding:16rpx; font-size:28rpx; box-sizing:border-box; }
.btn-save { background:#1677FF; color:#fff; border:none; border-radius:12rpx; height:88rpx; line-height:88rpx; font-size:32rpx; margin-top:40rpx; }
.btn-save::after { border:none; }
.btn-delete { background:#fff; color:#ff4d4f; border:1rpx solid #ff4d4f; border-radius:12rpx; height:88rpx; line-height:88rpx; font-size:32rpx; margin-top:20rpx; }
.btn-delete::after { border:none; }
</style>
