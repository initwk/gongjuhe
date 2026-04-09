import { selectSQL } from './sqlite.js'
import { useVipStore } from '@/store/useVip.js'

const FREE_LIMIT = 50

export async function checkVipLimit(tableName) {
  const vipStore = useVipStore()
  if (vipStore.isVip) return true
  const rows = await selectSQL(`SELECT COUNT(*) as cnt FROM ${tableName}`)
  if (rows[0].cnt >= FREE_LIMIT) {
    uni.showModal({
      title: '免费额度已用完',
      content: `每个工具免费记录${FREE_LIMIT}条，开通会员解锁无限记录`,
      confirmText: '开通会员',
      success(res) {
        if (res.confirm) uni.navigateTo({ url: '/pages/vip/vip' })
      }
    })
    return false
  }
  return true
}
