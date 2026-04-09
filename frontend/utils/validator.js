export function required(val, name) {
  if (!val && val !== 0) return `${name}不能为空`
  if (typeof val === 'string' && !val.trim()) return `${name}不能为空`
  return null
}

export function maxLength(val, max, name) {
  if (val && val.length > max) return `${name}不能超过${max}个字符`
  return null
}

export function isNumber(val, name) {
  if (isNaN(val) || val === '') return `${name}必须是数字`
  return null
}

export function gtZero(val, name) {
  if (Number(val) <= 0) return `${name}必须大于0`
  return null
}

export function validate(rules) {
  for (const rule of rules) {
    const err = rule()
    if (err) {
      uni.showToast({ title: err, icon: 'none' })
      return err
    }
  }
  return null
}
