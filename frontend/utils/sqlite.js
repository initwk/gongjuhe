const dbName = 'toolbox.db'
const dbPath = '_doc/toolbox.db'
let _dbOpen = false

export function openDB() {
  if (_dbOpen) return Promise.resolve()
  return new Promise((resolve, reject) => {
    plus.sqlite.openDatabase({
      name: dbName,
      path: dbPath,
      success() { _dbOpen = true; resolve() },
      error(e) { _dbOpen = false; reject(e) }
    })
  })
}

export function execSQL(sql) {
  return openDB().then(() => new Promise((resolve, reject) => {
    plus.sqlite.execSQL({ name: dbName, sql, success: resolve, error: reject })
  }))
}

export function selectSQL(sql) {
  return openDB().then(() => new Promise((resolve, reject) => {
    plus.sqlite.selectSQL({ name: dbName, sql, success: resolve, error: reject })
  }))
}

export function executeTransaction(sqlArray) {
  return openDB().then(() => new Promise((resolve, reject) => {
    plus.sqlite.executeSql({ name: dbName, sql: sqlArray, success: resolve, error: reject })
  }))
}

export function closeDB() {
  return new Promise((resolve) => {
    plus.sqlite.closeDatabase({ name: dbName, success() { _dbOpen = false; resolve() } })
  })
}
