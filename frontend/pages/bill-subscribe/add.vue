<template>
  <view class="page">
    <view class="form">
      <view class="form-item"><text class="label">服务名称</text><input v-model="form.name" class="input" placeholder="如：爱奇艺会员" maxlength="50" /></view>
      <view class="form-item"><text class="label">类型</text><picker :range="typeArr" :value="form.type-1" @change="e=>form.type=e.detail.value+1"><text class="picker-val">{{typeArr[form.type-1]}}</text></picker></view>
      <view class="form-item"><text class="label">计费周期</text><picker :range="cycleArr" :value="form.cycle_type-1" @change="e=>{form.cycle_type=e.detail.value+1;calcNext()}"><text class="picker-val">{{cycleArr[form.cycle_type-1]}}</text></picker></view>
      <view class="form-item"><text class="label">金额</text><input v-model="form.amount" class="input" type="digit" placeholder="请输入金额" /></view>
      <view class="form-item"><text class="label">首次扣费日</text><picker mode="date" :value="form.start_date" @change="e=>{form.start_date=e.detail.value;calcNext()}"><text class="picker-val">{{form.start_date || '请选择'}}</text></picker></view>
      <view class="form-item"><text class="label">下次扣费日</text><picker mode="date" :value="form.next_bill_date" @change="e=>form.next_bill_date=e.detail.value"><text class="picker-val">{{form.next_bill_date || '自动计算'}}</text></picker></view>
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
import { required, gtZero, isNumber, validate } from '@/utils/validator.js'
import { formatDate, addDays } from '@/utils/date.js'

const typeArr = ['视频','音乐','云存储','游戏','其他']
const cycleArr = ['月','季','年']
const remindArr = ['提前1天','提前3天','提前5天','提前7天']
const remindDays = [1,3,5,7]
const editId = ref(null)
const remindIdx = ref(1)
const form = reactive({ name:'', type:5, cycle_type:1, amount:'', start_date:formatDate(new Date()), next_bill_date:'', remind_day:3, remark:'' })

function calcNext() {
  if (!form.start_date) return
  const d = new Date(form.start_date)
  if (form.cycle_type === 1) d.setMonth(d.getMonth() + 1)
  else if (form.cycle_type === 2) d.setMonth(d.getMonth() + 3)
  else d.setFullYear(d.getFullYear() + 1)
  form.next_bill_date = formatDate(d)
}

onLoad(async (options) => {
  if (options.id) {
    editId.value = options.id
    const rows = await selectSQL(`SELECT * FROM bill_subscribe WHERE id=${options.id}`)
    if (rows.length) { Object.assign(form, rows[0]); remindIdx.value = remindDays.indexOf(form.remind_day) }
  } else {
    calcNext()
    const ok = await checkVipLimit('bill_subscribe')
    if (!ok) uni.navigateBack()
  }
})

async function handleSave() {
  const err = validate([() => required(form.name,'服务名称'), () => required(form.amount,'金额'), () => isNumber(form.amount,'金额'), () => gtZero(form.amount,'金额'), () => required(form.next_bill_date,'下次扣费日')])
  if (err) return
  let newId = editId.value
  if (editId.value) {
    await execSQL(`UPDATE bill_subscribe SET name='${form.name}',type=${form.type},cycle_type=${form.cycle_type},amount=${form.amount},start_date='${form.start_date}',next_bill_date='${form.next_bill_date}',remind_day=${form.remind_day},remark='${form.remark}' WHERE id=${editId.value}`)
  } else {
    await execSQL(`INSERT INTO bill_subscribe (name,type,cycle_type,amount,start_date,next_bill_date,remind_day,remark) VALUES ('${form.name}',${form.type},${form.cycle_type},${form.amount},'${form.start_date}','${form.next_bill_date}',${form.remind_day},'${form.remark}')`)
    const r = await selectSQL('SELECT last_insert_rowid() as id')
    newId = r[0].id
  }
  const remindTime = addDays(form.next_bill_date, -form.remind_day)
  await execSQL(`DELETE FROM remind WHERE biz_type='bill_subscribe' AND biz_id=${newId}`)
  await execSQL(`INSERT INTO remind (biz_type,biz_id,title,content,remind_time) VALUES ('bill_subscribe',${newId},'${form.name}即将扣费','金额${form.amount}元，还有${form.remind_day}天','${remindTime}')`)
  uni.showToast({ title:'保存成功', icon:'success' })
  setTimeout(() => uni.navigateBack(), 1000)
}

function handleDelete() {
  uni.showModal({ title:'确认删除', content:'删除后无法恢复', success: async (r) => {
    if (r.confirm) { await execSQL(`DELETE FROM remind WHERE biz_type='bill_subscribe' AND biz_id=${editId.value}`); await execSQL(`DELETE FROM bill_subscribe WHERE id=${editId.value}`); uni.navigateBack() }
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
