import { BASE_URL, TOKEN_KEY, CURRENT_USER_KEY } from './config.js'

// 登录过期统一回到登录页。登录页是 pages.json 的第一页，
// 但登录成功后用的是 switchTab 进列表，登录页已被移出页面栈，
// 所以这里用 reLaunch 重建页面栈，navigateBack 会没有上一页可回。
function backToLogin() {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(CURRENT_USER_KEY)
  uni.reLaunch({ url: '/pages/login/login' })
}

/**
 * 统一请求封装：自动带上 token，遇到登录过期就清掉本地 token 并回到登录页。
 * 页面里用 async/await 调它，不用每个接口都自己拼 header。
 *
 * 用法：
 *   const body = await request({ url: '/api/equipments', method: 'GET', data: { page: 0 } })
 *   if (body.code === 0) { this.items = body.data.content }
 */
export function request(options) {
  const token = uni.getStorageSync(TOKEN_KEY)
  const header = Object.assign({}, options.header || {})
  if (token) {
    header.Authorization = 'Bearer ' + token
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      header,
      success: (res) => {
        const body = res.data
        // 只有带过 token 的请求才把 401 当成登录过期。
        // 登录接口自己也会返回 401（密码错），那时不能跳页面，要让登录页显示错误。
        if (body.code === 401 && token) {
          backToLogin()
          reject(body)
          return
        }
        resolve(body)
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}
