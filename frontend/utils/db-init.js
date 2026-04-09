import { selectSQL, execSQL } from './sqlite.js'

const DB_VERSION = 1

const CREATE_TABLES = [
  `CREATE TABLE IF NOT EXISTS db_version (version INTEGER PRIMARY KEY)`,
  `CREATE TABLE IF NOT EXISTS user (id INTEGER PRIMARY KEY AUTOINCREMENT,server_user_id INTEGER,nickname TEXT NOT NULL DEFAULT '',is_vip INTEGER DEFAULT 0,vip_expire_time TEXT DEFAULT '',create_time TEXT DEFAULT (datetime('now','localtime')),update_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE TABLE IF NOT EXISTS remind (id INTEGER PRIMARY KEY AUTOINCREMENT,biz_type TEXT NOT NULL,biz_id INTEGER,title TEXT NOT NULL,content TEXT DEFAULT '',remind_time TEXT NOT NULL,is_done INTEGER DEFAULT 0,create_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_remind_time ON remind(remind_time)`,
  `CREATE INDEX IF NOT EXISTS idx_remind_done ON remind(is_done)`,
  `CREATE INDEX IF NOT EXISTS idx_remind_biz ON remind(biz_type, biz_id)`,
  `CREATE TABLE IF NOT EXISTS relation_debt (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,type INTEGER NOT NULL,amount REAL NOT NULL,status INTEGER DEFAULT 0,happen_time TEXT NOT NULL,remark TEXT DEFAULT '',create_time TEXT DEFAULT (datetime('now','localtime')),update_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_rd_name ON relation_debt(name)`,
  `CREATE INDEX IF NOT EXISTS idx_rd_status ON relation_debt(status)`,
  `CREATE TABLE IF NOT EXISTS food_expire (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,category TEXT NOT NULL DEFAULT '其他',count TEXT DEFAULT '1',expire_time TEXT NOT NULL,remind_day INTEGER DEFAULT 3,is_expire INTEGER DEFAULT 0,create_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_fe_expire ON food_expire(expire_time)`,
  `CREATE INDEX IF NOT EXISTS idx_fe_category ON food_expire(category)`,
  `CREATE TABLE IF NOT EXISTS park_record (id INTEGER PRIMARY KEY AUTOINCREMENT,location TEXT NOT NULL DEFAULT '',longitude REAL,latitude REAL,park_time TEXT NOT NULL,fee REAL DEFAULT 0,remark TEXT DEFAULT '',photo_path TEXT DEFAULT '',is_found INTEGER DEFAULT 0,create_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_pr_time ON park_record(park_time)`,
  `CREATE TABLE IF NOT EXISTS bill_subscribe (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,type INTEGER NOT NULL,cycle_type INTEGER NOT NULL,amount REAL NOT NULL,start_date TEXT NOT NULL,next_bill_date TEXT NOT NULL,remind_day INTEGER DEFAULT 3,status INTEGER DEFAULT 1,remark TEXT DEFAULT '',create_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_bs_next ON bill_subscribe(next_bill_date)`,
  `CREATE INDEX IF NOT EXISTS idx_bs_status ON bill_subscribe(status)`,
  `CREATE TABLE IF NOT EXISTS birthday_anniversary (id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,date TEXT NOT NULL,type INTEGER NOT NULL,remind_day INTEGER DEFAULT 3,remark TEXT DEFAULT '',create_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_ba_date ON birthday_anniversary(date)`,
  `CREATE INDEX IF NOT EXISTS idx_ba_type ON birthday_anniversary(type)`,
  `CREATE TABLE IF NOT EXISTS common_account (id INTEGER PRIMARY KEY AUTOINCREMENT,type INTEGER NOT NULL,category TEXT NOT NULL DEFAULT '其他',amount REAL NOT NULL,remark TEXT DEFAULT '',happen_time TEXT NOT NULL,tag TEXT DEFAULT '',create_time TEXT DEFAULT (datetime('now','localtime')))`,
  `CREATE INDEX IF NOT EXISTS idx_ca_type ON common_account(type)`,
  `CREATE INDEX IF NOT EXISTS idx_ca_time ON common_account(happen_time)`,
  `CREATE INDEX IF NOT EXISTS idx_ca_category ON common_account(category)`
]

export async function initDB() {
  try {
    const rows = await selectSQL('SELECT version FROM db_version LIMIT 1')
    if (rows && rows.length > 0) return
  } catch (e) { /* db_version表不存在，需要初始化 */ }
  for (const sql of CREATE_TABLES) {
    await execSQL(sql)
  }
  await execSQL(`INSERT INTO db_version (version) VALUES (${DB_VERSION})`)
}
