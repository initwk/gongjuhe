import { useUserStore } from '@/store/useUser.js'

const BASE_URL = 'https://你的域名/api'

export function request({ url, method = 'GET', data, header = {} }) {
  const userStore = useUserStore()
  if (userStore.token) {
    header['Authorization'] = `Bearer ${userStore.token}`
  }
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url,
      method,
      data,
      header,
      success(res) {
        if (res.statusCode === 401) {
          userStore.logout()
          uni.reLaunch({ url: '/pages/login/login' })
          reject(new Error('登录已过期'))
          return
        }
        const body = res.data
        if (body.code === 0) {
          resolve(body.data)
        } else {
          uni.showToast({ title: body.msg || '请求失败', icon: 'none' })
          reject(new Error(body.msg))
        }
      },
      fail(err) {
        uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
        reject(err)
      }
    })
  })
}

export const get = (url, params) => request({ url, method: 'GET', data: params })
export const post = (url, data) => request({ url, method: 'POST', data })
export const put = (url, data) => request({ url, method: 'PUT', data })
export const del = (url, data) => request({ url, method: 'DELETE', data })
