# 实验室设备分时预约系统 · App

uni-app（Vue 3 + Options API + JavaScript）工程，打包为 Android App。

## 一、运行方式

1. HBuilderX 导入本目录（`app`）。
2. 修改 `common/config.js` 里的 `BASE_URL`：
   - 模拟器（含 MuMu）：`http://10.0.2.2:8080`
   - 真机：`http://电脑局域网IP:8080`，并在 Windows 防火墙放行 8080
3. HBuilderX → 运行到手机或模拟器。**不要用浏览器预览**，H5 预览会引出一堆跨域问题。
4. `manifest.json` 里的 `appid` 需要在 HBuilderX 里重新获取（云打包前必须填）。

## 二、演示账号

| 账号 | 密码 | 角色 | 能做什么 |
|---|---|---|---|
| demo | 123456 | 学生 | 浏览设备、提交预约、取消预约、改头像、看实验推荐 |
| admin | 123456 | 管理员 | 另外可以新增 / 编辑 / 删除设备、审核预约 |

## 三、目录结构

```
app/
├── pages.json                          页面与 TabBar 配置（登录页必须放第一位）
├── manifest.json                       应用名称、Android 权限
├── App.vue / main.js
├── common/
│   ├── config.js                       BASE_URL、storage key、fullUrl
│   └── request.js                      请求封装：注入 token、处理 401
├── api/
│   ├── auth.js                         登录、退出、当前用户、改头像
│   ├── equipment.js                    设备分页查询、详情、增删改
│   ├── reservation.js                  提交、我的预约、详情、取消、审核
│   ├── laboratory.js                   实验室列表
│   └── recommend.js                    按年级获取实验推荐（API20）
├── utils/
│   └── dict.js                         状态文案映射、日期格式化
├── components/
│   ├── equipment-card/equipment-card.vue   props + $emit('tap')
│   └── state-view/state-view.vue           三态占位，$emit('retry')
└── pages/
    ├── login/login.vue                 登录（入口页）
    ├── equipment/list.vue              Tab① 设备列表（条件查询 + 分页 + 三态）
    ├── equipment/detail.vue            设备详情
    ├── equipment/edit.vue              新增 / 编辑设备（含选图上传）
    ├── reservation/mine.vue            Tab② 我的预约
    ├── reservation/create.vue          提交预约（前端校验）
    ├── reservation/detail.vue          预约详情（可取消）
    ├── reservation/audit.vue           预约审核（管理员专属，非 TabBar）
    ├── recommend/recommend.vue         实验推荐（按年级 + 本地规则降级，非 TabBar）
    └── mine/mine.vue                   Tab③ 我的（头像上传、退出登录）
```

## 四、实现要点

- **登录态**：token 只存字符串，storage key 为 `token`；昵称与角色另存 `currentUser`。请求头统一 `Authorization: Bearer <token>`。
- **三态**：设备列表与我的预约都用 `state-view`，`loading` / `error` / `empty` 三选一，Error 态可点「重试」。
- **自定义组件**：`equipment-card` 通过 props 接收设备对象、点击 `$emit('tap')`；`state-view` 通过 `$emit('retry')` 通知页面重新请求。
- **图片上传**：`uni.chooseImage` 选图后 `uni.uploadFile`（字段名必须是 `file`），返回的相对路径拼 `BASE_URL` 才显示。
- **刷新机制**：列表用 `onShow` 重新请求（第 17 课），没有做下拉刷新。
- **本地存储**：`uni.setStorageSync('token', ...)`、`uni.setStorageSync('currentUser', ...)`。

## 五、打包 APK

1. 打包前确认 `common/config.js` 的 `BASE_URL` 和电脑当前 IP 一致（换热点后 IP 会变，改了必须重新打包）。
2. HBuilderX → 发行 → 原生 App 云打包 → Android。
3. 证书使用 DCloud 云端证书（已申请，包名固定 `com.nxu.lab.reserve`，`appid` 为 `__UNI__73039A7`）。
4. 版本号在 `manifest.json`：当前 `versionName 1.1.0`、`versionCode 101`；再发版时两个都要加。
5. 云打包排队时间较长（实测 37–67 分钟），提前操作。

## 六、页面清单（共 10 个，3 个 TabBar）

| 页面 | 说明 |
|---|---|
| pages/login/login | 登录（入口页） |
| pages/equipment/list | Tab① 设备列表，顶部有「实验推荐」入口 |
| pages/reservation/mine | Tab② 我的预约 |
| pages/mine/mine | Tab③ 我的，管理员可见「预约审核」入口 |
| pages/equipment/detail | 设备详情 |
| pages/equipment/edit | 新增 / 编辑设备 |
| pages/reservation/create | 提交预约 |
| pages/reservation/detail | 预约详情（可取消） |
| pages/reservation/audit | 预约审核（管理员专属） |
| pages/recommend/recommend | 实验推荐（按年级） |

## 七、项目地址

Git 仓库：<https://github.com/QinYe569/lab-equipment-reservation>（仓库根目录含 `backend`、`app`、`docs`）
