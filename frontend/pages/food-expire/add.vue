<template>
  <view class="page">
    <view class="form">
      <view class="form-item"><text class="label">食材名称</text><input v-model="form.name" class="input" placeholder="请输入名称" maxlength="30" /></view>
      <view class="form-item"><text class="label">分类</text><picker :range="catArr" :value="catIdx" @change="e=>{catIdx=e.detail.value;form.category=catArr[e.detail.value]}"><text class="picker-val">{{form.category}}</text></picker></view>
      <view class="form-item"><text class="label">数量</text><input v-model="form.count" class="input" placeholder="选填" maxlength="20" /></view>
      <view class="form-item"><text class="label">过期日期</text><picker mode="date" :value="form.expire_time" @change="e=>form.expire_time=e.detail.value"><text class="picker-val">{{form.expire_time || '请选择'}}</text></picker></view>
      <view class="form-item"><text class="label">提前提醒</text><picker :range="remindArr" :value="remindIdx" @change="e=>{remindIdx=e.detail.value;form.remind_day=remindDays[e.detail.value]}"><text class="picker-val">{{remindArr[remindIdx]}}</text></picker></view>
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
import { formatDate, addDays } from '@/utils/date.js'

const catArr = ['乳制品','肉类','蔬菜','水果','零食','其他']
const remindArr = ['提前1天','提前3天','提前5天','提前7天']
const remindDays = [1, 3, 5, 7]
const editId = ref(null)
const catIdx = ref(5)
const remindIdx = ref(1)
const form = reactive({ name:'', category:'其他', count:'1', expire_time: formatDate(addDays(new Date(), 7)), remind_day: 3, remark:'' })

onLoad(async (options) => {
  if (options.id) {
    editId.value = options.id
    const rows = await selectSQL(`SELECT * FROM food_expire WHERE id=${options.id}`)
    if (rows.length) { Object.assign(form, rows[0]); catIdx.value = catArr.indexOf(form.category); remindIdx.value = remindDays.indexOf(form.remind_day) }
  } else {
    const ok = await checkVipLimit('food_expire')
    if (!ok) uni.navigateBack()
  }
})

async function handleSave() {
  const err = validate([() => required(form.name, '食材名称'), () => required(form.expire_time, '过期日期')])
  if (err) return
  let newId = editId.value
  if (editId.value) {
    await execSQL(`UPDATE food_expire SET name='${form.name}',category='${form.category}',count='${form.count}',expire_time='${form.expire_time}',remind_day=${form.remind_day} WHERE id=${editId.value}`)
  } else {
    await execSQL(`INSERT INTO food_expire (name,category,count,expire_time,remind_day) VALUES ('${form.name}','${form.category}','${form.count}','${form.expire_time}',${form.remind_day})`)
    const r = await selectSQL('SELECT last_insert_rowid() as id')
    newId = r[0].id
  }
  const remindTime = addDays(form.expire_time, -form.remind_day)
  await execSQL(`DELETE FROM remind WHERE biz_type='food_expire' AND biz_id=${newId}`)
  await execSQL(`INSERT INTO remind (biz_type,biz_id,title,content,remind_time) VALUES ('food_expire',${newId},'${form.name}即将过期','还有${form.remind_day}天过期','${remindTime}')`)
  uni.showToast({ title:'保存成功', icon:'success' })
  setTimeout(() => uni.navigateBack(), 1000)
}

function handleDelete() {
  uni.showModal({ title:'确认删除', content:'删除后无法恢复', success: async (r) => {
    if (r.confirm) { await execSQL(`DELETE FROM remind WHERE biz_type='food_expire' AND biz_id=${editId.value}`); await execSQL(`DELETE FROM food_expire WHERE id=${editId.value}`); uni.navigateBack() }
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
.textarea { width:100%; height:160rpx; border:1rpx solid #eee; border-radius:8rpx; padding:16rpx; font-size:28rpx; box-sizing:border-box; }
.btn-save { background:#1677FF; color:#fff; border:none; border-radius:12rpx; height:88rpx; line-height:88rpx; font-size:32rpx; margin-top:40rpx; }
.btn-save::after { border:none; }
.btn-delete { background:#fff; color:#ff4d4f; border:1rpx solid #ff4d4f; border-radius:12rpx; height:88rpx; line-height:88rpx; font-size:32rpx; margin-top:20rpx; }
.btn-delete::after { border:none; }
</style>
