<template>
  <view class="page">
    <view class="form">
      <view class="form-item"><text class="label">姓名/名称</text><input v-model="form.name" class="input" placeholder="请输入" maxlength="30" /></view>
      <view class="form-item"><text class="label">日期</text><picker mode="date" :value="form.date" @change="e=>form.date=e.detail.value"><text class="picker-val">{{form.date || '请选择'}}</text></picker></view>
      <view class="form-item"><text class="label">类型</text><picker :range="typeArr" :value="typeIdx" @change="e=>{typeIdx=e.detail.value;form.type=typeVals[e.detail.value]}"><text class="picker-val">{{typeArr[typeIdx]}}</text></picker></view>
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

const typeArr = ['生日','纪念日']
const typeVals = [1, 3]
const remindArr = ['当天','提前1天','提前3天','提前7天']
const remindDays = [0, 1, 3, 7]
const editId = ref(null)
const typeIdx = ref(0)
const remindIdx = ref(2)
const form = reactive({ name:'', date:formatDate(new Date()), type:1, remind_day:3, remark:'' })

onLoad(async (options) => {
  if (options.id) {
    editId.value = options.id
    const rows = await selectSQL(`SELECT * FROM birthday_anniversary WHERE id=${options.id}`)
    if (rows.length) { Object.assign(form, rows[0]); typeIdx.value = typeVals.indexOf(form.type); remindIdx.value = remindDays.indexOf(form.remind_day) }
  } else {
    const ok = await checkVipLimit('birthday_anniversary')
    if (!ok) uni.navigateBack()
  }
})

async function handleSave() {
  const err = validate([() => required(form.name,'姓名'), () => required(form.date,'日期')])
  if (err) return
  let newId = editId.value
  if (editId.value) {
    await execSQL(`UPDATE birthday_anniversary SET name='${form.name}',date='${form.date}',type=${form.type},remind_day=${form.remind_day},remark='${form.remark}' WHERE id=${editId.value}`)
  } else {
    await execSQL(`INSERT INTO birthday_anniversary (name,date,type,remind_day,remark) VALUES ('${form.name}','${form.date}',${form.type},${form.remind_day},'${form.remark}')`)
    const r = await selectSQL('SELECT last_insert_rowid() as id')
    newId = r[0].id
  }
  const remindTime = addDays(form.date, -form.remind_day)
  await execSQL(`DELETE FROM remind WHERE biz_type='birthday_anniversary' AND biz_id=${newId}`)
  const typeLabel = form.type === 1 ? '生日' : '纪念日'
  await execSQL(`INSERT INTO remind (biz_type,biz_id,title,content,remind_time) VALUES ('birthday_anniversary',${newId},'${form.name}的${typeLabel}快到了','还有${form.remind_day}天','${remindTime}')`)
  uni.showToast({ title:'保存成功', icon:'success' })
  setTimeout(() => uni.navigateBack(), 1000)
}

function handleDelete() {
  uni.showModal({ title:'确认删除', content:'删除后无法恢复', success: async (r) => {
    if (r.confirm) { await execSQL(`DELETE FROM remind WHERE biz_type='birthday_anniversary' AND biz_id=${editId.value}`); await execSQL(`DELETE FROM birthday_anniversary WHERE id=${editId.value}`); uni.navigateBack() }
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
