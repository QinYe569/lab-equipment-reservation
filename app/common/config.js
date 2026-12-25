/**
 * 后端地址和本地存储的 key 集中写在这里，不要散落到各个页面。
 *
 * 模拟器（含 MuMu）用 10.0.2.2 指向宿主机；真机用电脑的局域网 IP，
 * 并在 Windows 防火墙里放行 8080。校园网 AP 隔离导致互相 ping 不通时改用手机热点。
 * 当前演示用手机热点：电脑在热点里的地址是 172.20.10.2，换热点后要重新查 IP 再打包。
 */
export const BASE_URL = 'http://172.20.10.2:8080'

// 全班统一约定：鉴权只认这个 key，且只存 token 字符串
export const TOKEN_KEY = 'token'

// 显示用的用户信息，存昵称与角色即可；鉴权不读它
export const CURRENT_USER_KEY = 'currentUser'

// 分页每页条数，App 端自己定
export const PAGE_SIZE = 5

/**
 * 后端返回的图片是相对路径 /uploads/xxx.png，
 * <image> 的 src 必须是完整 URL，只写相对路径不会报错但图片不显示。
 */
export function fullUrl(path) {
  if (!path) {
    return ''
  }
  if (path.indexOf('http') === 0) {
    return path
  }
  return BASE_URL + path
}
