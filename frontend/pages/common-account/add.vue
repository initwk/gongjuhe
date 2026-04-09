<template>
  <view class="page">
    <view class="form">
      <view class="form-item"><text class="label">类型</text>
        <view class="radio-group">
          <text :class="['radio',{active:form.type===1}]" @click="switchType(1)">支出</text>
          <text :class="['radio',{active:form.type===2}]" @click="switchType(2)">收入</text>
        </view>
      </view>
      <view class="form-item"><text class="label">分类</text><picker :range="currentCats" @change="e=>form.category=currentCats[e.detail.value]"><text class="picker-val">{{form.category}}</text></picker></view>
      <view class="form-item"><text class="label">金额</text><input v-model="form.amount" class="input" type="digit" placeholder="请输入金额" /></view>
      <view class="form-item"><text class="label">日期</text><picker mode="date" :value="form.happen_time.slice(0,10)" @change="e=>form.happen_time=e.detail.value"><text class="picker-val">{{form.happen_time || '请选择'}}</text></picker></view>
      <view class="form-item"><text class="label">备注</text><textarea v-model="form.remark" class="textarea" placeholder="选填" maxlength="200" /></view>
      <view class="form-item"><text class="label">标签</text><input v-model="form.tag" class="input" placeholder="多个标签用逗号分隔" /></view>
    </view>
    <button class="btn-save" @click="handleSave">保存</button>
    <button v-if="editId" class="btn-delete" @click="handleDelete">删除</button>
  </view>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { selectSQL, execSQL } from '@/utils/sqlite.js'
import { checkVipLimit } from '@/utils/auth.js'
import { required, gtZero, isNumber, validate } from '@/utils/validator.js'
import { formatDateTime } from '@/utils/date.js'

const expenseCats = ['餐饮','交通','购物','娱乐','居住','医疗','教育','其他']
const incomeCats = ['工资','兼职','理财','礼金','其他']
const editId = ref(null)
const form = reactive({ type:1, category:'其他', amount:'', happen_time:formatDateTime(new Date()).slice(0,10), remark:'', tag:'' })

const currentCats = computed(() => form.type === 1 ? expenseCats : incomeCats)

function switchType(t) { form.type = t; form.category = form.type === 1 ? '其他' : '其他' }

onLoad(async (options) => {
  if (options.id) {
    editId.value = options.id
    const rows = await selectSQL(`SELECT * FROM common_account WHERE id=${options.id}`)
    if (rows.length) Object.assign(form, rows[0])
  } else {
    const ok = await checkVipLimit('common_account')
    if (!ok) uni.navigateBack()
  }
})

async function handleSave() {
  const err = validate([() => required(form.amount,'金额'), () => isNumber(form.amount,'金额'), () => gtZero(form.amount,'金额')])
  if (err) return
  if (editId.value) {
    await execSQL(`UPDATE common_account SET type=${form.type},category='${form.category}',amount=${form.amount},happen_time='${form.happen_time}',remark='${form.remark}',tag='${form.tag}' WHERE id=${editId.value}`)
  } else {
    await execSQL(`INSERT INTO common_account (type,category,amount,happen_time,remark,tag) VALUES (${form.type},'${form.category}',${form.amount},'${form.happen_time}','${form.remark}','${form.tag}')`)
  }
  uni.showToast({ title:'保存成功', icon:'success' })
  setTimeout(() => uni.navigateBack(), 1000)
}

function handleDelete() {
  uni.showModal({ title:'确认删除', content:'删除后无法恢复', success: async (r) => {
    if (r.confirm) { await execSQL(`DELETE FROM common_account WHERE id=${editId.value}`); uni.navigateBack() }
  }})
}
</script>

<style scoped>
.page { padding:30rpx; background:#F5F5F5; min-height:100vh; }
.form { background:#fff; border-radius:16rpx; padding:20rpx 30rpx; }
.form-item { padding:20rpx 0; border-bottom:1rpx solid #f5f5f5; }
.label { font-size:28rpx; color:#333; font-weight:500; display:block; margin-bottom:12rpx; }
.input { height:72rpx; border:1rpx solid #eee; border-radius:8rpx; padding:0 20rpx; font-size:28rpx; }
.radio-group { display:flex; gap:20rpx; }
.radio { padding:12rpx 40rpx; border:1rpx solid #ddd; border-radius:8rpx; font-size:26rpx; color:#666; }
.radio.active { background:#1677FF; color:#fff; border-color:#1677FF; }
.picker-val { font-size:28rpx; color:#333; }
.textarea { width:100%; height:160rpx; border:1rpx solid #eee; border-radius:8rpx; padding:16rpx; font-size:28rpx; box-sizing:border-box; }
.btn-save { background:#1677FF; color:#fff; border:none; border-radius:12rpx; height:88rpx; line-height:88rpx; font-size:32rpx; margin-top:40rpx; }
.btn-save::after { border:none; }
.btn-delete { background:#fff; color:#ff4d4f; border:1rpx solid #ff4d4f; border-radius:12rpx; height:88rpx; line-height:88rpx; font-size:32rpx; margin-top:20rpx; }
.btn-delete::after { border:none; }
</style>
