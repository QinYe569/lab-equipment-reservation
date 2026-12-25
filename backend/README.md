# 实验室设备分时预约系统 · 后端

Spring Boot 4.0.8 + MySQL 8.0 + JPA，提供 REST API 与 1 个 Thymeleaf 数据看板页。

## 一、环境

| 项 | 版本 |
|---|---|
| JDK | 17 及以上（工程按 17 编译，`pom.xml` 里 `java.version=17`） |
| Maven | 3.9.x |
| MySQL | 8.0 及以上，字符集 utf8mb4 |
| 端口 | 8080（不要改） |

## 二、启动步骤

1. 建库（库名固定为 `train_<学号>`）：

```sql
CREATE DATABASE train_12024242370 DEFAULT CHARACTER SET utf8mb4;
```

2. 复制配置模板：把 `src/main/resources/application-example.properties` 复制成 `application.properties`，把连接串里的库名改成自己的。

3. 用环境变量传数据库密码（**不要把真实密码写进仓库**）：

```powershell
# Windows PowerShell
$env:DB_PASSWORD="你的MySQL密码"; mvn spring-boot:run
```

```bash
# Git Bash
DB_PASSWORD='你的MySQL密码' mvn spring-boot:run
```

4. 启动后先访问连通性接口：<http://localhost:8080/health>，返回 `{"code":0,"message":"ok","data":"ok"}` 即正常。
5. 数据看板页：<http://localhost:8080/dashboard>。

启动时 `schema.sql` 会重建 4 张表，`data.sql` 会写入种子数据，因此**每次重启都会把数据恢复到初始状态**，演示前重启一次即可拿到干净数据。

## 三、演示账号

| 账号 | 密码 | 角色 |
|---|---|---|
| demo | 123456 | 学生 |
| alice | 123456 | 学生 |
| admin | 123456 | 管理员 |

登录接口：`POST /api/auth/login`，请求体 `{"username":"demo","password":"123456"}`，返回的 `data.token` 用于后续请求头 `Authorization: Bearer <token>`。

## 四、目录结构

```
src/main/java/edu/nxu/lab/
├── LabReserveApplication.java
├── common/         Result、BusinessException、GlobalExceptionHandler
├── config/         WebConfig（拦截器注册、/uploads/** 静态资源映射）
├── auth/           TokenStore（内存 Map）、AuthInterceptor
├── controller/     Auth / Laboratory / Equipment / Reservation / Upload / Dashboard / Recommend
├── service/        Auth / User / Laboratory / Equipment / Reservation / Recommend
├── repository/     User / Laboratory / Equipment / Reservation
├── entity/         User / Laboratory / Equipment / Reservation
└── dto/            LoginRequest、EquipmentRequest、ReservationRequest、AuditRequest、RecommendResponse
src/main/resources/
├── application-example.properties   配置模板（提交这个）
├── schema.sql                       建表脚本，与 ER 图逐字段一致
├── data.sql                         种子数据
└── templates/dashboard.html         Thymeleaf 数据看板页
```

## 五、App 端 baseURL 填法

App 的地址集中在 `app/common/config.js` 的 `BASE_URL`：

| 运行环境 | BASE_URL |
|---|---|
| MuMu / Android 模拟器 | `http://10.0.2.2:8080` |
| 真机（同一局域网） | `http://电脑局域网IP:8080`，并在 Windows 防火墙放行 8080 |
| 校园网 AP 隔离导致不通 | 改用手机热点 |

## 六、接口与文档

19 个 JSON 接口 + 1 个看板页，明细见交付物《05-接口清单》。统一响应体：

```json
{"code": 0, "message": "ok", "data": ...}
```

业务码：0 成功 / 400 校验或业务失败 / 401 未登录 / 403 无权限 / 404 不存在 / 500 服务器错误；鉴权失败返回 HTTP 200 + `code 401`。

## 七、大模型配置（F17 实验推荐，可选）

`application.properties` 里的 `llm.*` 决定是否真的调用大模型，三项都在才会调用：

```properties
llm.base-url=https://open.bigmodel.cn/api/paas/v4/chat/completions
llm.api-key=你的 Key
llm.model=glm-4-flash
```

- 任一为空、地址写错、Key 失效或超过 10 秒未返回，接口自动降级为本地规则，响应里 `source` 为 `RULE`，**不会返回 500，页面不白屏**。
- 推荐结果只在内存按「用户 + 年级」缓存 10 分钟，**不落库**，不新增数据表，ER 图与 `schema.sql` 不受影响。
- 免费档实测：智谱 `glm-4-flash` 可用；`glm-5.x` 系列未购资源包时返回 429「余额不足或无可用资源包」。
- 演示降级：把 `llm.base-url` 改成任意错误地址后重启，页面「数据来源」会显示「本地规则」；改回来再重启即恢复。
- Key 只写在本文件（已被 `.gitignore` 排除），接口既不返回 Key 也不返回提示词。

## 八、项目地址

Git 仓库：<https://github.com/QinYe569/lab-equipment-reservation>（仓库根目录同时包含 `backend`、`app`、`docs` 三部分）

## 九、常见问题

| 现象 | 处理 |
|---|---|
| 启动报 `Schema validation: missing column` | 实体与 `schema.sql` 不一致，按报错补字段，不要改成 `ddl-auto=update` |
| 启动报 `Public Key Retrieval is not allowed` | 连接串缺少 `allowPublicKeyRetrieval=true` |
| 中文写入数据库变成乱码 | 连接串缺少 `characterEncoding=utf8`，或 `spring.sql.init.encoding` 未设为 UTF-8 |
| 上传成功但图片打不开 | 检查 `WebConfig` 的 `/uploads/**` 映射与 `app.upload-dir` |
| 接口返回 `code 500` 且日志是 `StreamConstraintsException` | 反向关联漏了 `@JsonIgnore` |
