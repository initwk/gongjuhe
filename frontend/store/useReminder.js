import { defineStore } from 'pinia'
import { ref } from 'vue'
import { selectSQL } from '@/utils/sqlite.js'

export const useReminderStore = defineStore('reminder', () => {
  const reminders = ref([])

  async function loadReminders() {
    reminders.value = await selectSQL(
      `SELECT * FROM remind WHERE is_done = 0 ORDER BY remind_time ASC`
    )
  }

  async function getUpcoming(count = 10) {
    const now = new Date().toISOString().slice(0, 10)
    return await selectSQL(
      `SELECT * FROM remind WHERE is_done = 0 AND remind_time >= '${now}' ORDER BY remind_time ASC LIMIT ${count}`
    )
  }

  return { reminders, loadReminders, getUpcoming }
})
