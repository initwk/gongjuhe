export function formatDate(date) {
  const d = date ? new Date(date) : new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

export function formatDateTime(date) {
  const d = date ? new Date(date) : new Date()
  return `${formatDate(d)} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

export function daysBetween(date1, date2) {
  const d1 = new Date(date1)
  const d2 = date2 ? new Date(date2) : new Date()
  return Math.ceil((d1 - d2) / (1000 * 60 * 60 * 24))
}

export function addDays(date, days) {
  const d = new Date(date)
  d.setDate(d.getDate() + days)
  return formatDate(d)
}
