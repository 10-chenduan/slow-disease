# 居家康复和远程随访管理平台

基于 Spring Boot 3.x 与 Vue 2 的前后端分离应用，聚焦**居家康复管理**与**远程随访管理**（医生端 `/admin`、患者端 `/patient`、认证 `/auth`）。

## 端口说明

| 服务 | 端口 | 说明 |
|------|------|------|
| 后端 API / Swagger（`/doc.html`） | **8090** | `application.yml` 中 `server.port: 8090` |
| 前端开发（Vue，`frontend` 目录） | **5173** | `npm run serve`，代理到 `http://localhost:8090` |

**启动后端**：在 IDE 中直接运行 `com.hospital.SlowDiseaseApplication`。  
**若报「端口 8090 已被占用」**：请先停止已运行的后端实例，避免重复启动。

## 环境与数据库

- **详细说明（连接串、SQL 执行顺序、测试账号、Redis 可选）见：[docs/数据库与运行说明.md](docs/数据库与运行说明.md)**

### 快速要点

1. **MySQL 8**：创建库 `slow_disease`，优先执行 **`database/init.sql`**（仅需结构+基础数据时用 **`database/init_core.sql`**，详见 `database/README.md`）。
2. 修改 `src/main/resources/application.yml` 中 `spring.datasource.username` / `password` 与本机一致。
3. **Redis**：默认已在配置中**排除 Redis 自动装配**，未安装 Redis 也可启动后端；需要 Redis 时请删除 `spring.autoconfigure.exclude` 中 Redis 两项。
4. **测试登录**  
   - 医生端：`admin` / `123456` 或 `doctor1` / `123456`  
   - 患者：`P2024001` / 密码为**身份证号后 6 位**（演示数据以库表 `patient.id_card` 为准，见 `docs/数据库与运行说明.md`）

## 技术栈

### 后端
- JDK 17、Spring Boot 3.1.5、MyBatis-Plus（部分 API 仍返回 Spring `Page` 作为分页载体）、MySQL、JWT、SpringDoc（`/doc.html`）

**数据范围说明**：医生账号在 JWT 中绑定 `doctorId`（医生表主键），工作台统计、报表与带 `doctorId` 条件的查询会**自动按当前医生收缩**；`/patient/**` 接口**仅允许患者令牌**调用，且仅能访问本人 `patientId` 对应资源（业务码 403 表示无资源权限）。

### 前端
- Vue 2 + Element UI + Vue Router + Vuex + Axios + ECharts（目录：`frontend`）

## 项目结构（摘要）

```
slow-disease/
├── src/main/java/com/hospital/    # 后端
├── src/main/resources/application.yml
├── frontend/                       # 统一前端（医生端 + 患者路由）
├── database/                       # 统一 SQL 入口与增量脚本（推荐）
├── docs/                           # 数据库说明、文档索引
└── README.md
```

## 启动步骤

```bash
# 1. 初始化数据库（MySQL 客户端）
#    source database/init.sql;

# 2. 后端（IDE 运行）
#    运行 com.hospital.SlowDiseaseApplication
# 接口与文档：http://localhost:8090  ，文档 http://localhost:8090/doc.html

# 3. 前端
cd frontend
npm install
npm run serve
# 浏览器访问开发服务器提示的地址（默认 http://localhost:5173）
```

### 前后端分离启动（推荐）

- **后端（SpringApplication）**：在 IDE 中直接运行 `com.hospital.SlowDiseaseApplication` 主类（固定端口 `8090`）。
- **前端（npm）**：在独立终端执行：

```bash
cd frontend
npm run serve
```

请保持**IDE + 独立终端**的分离启动方式：后端用 SpringApplication，前端用 npm。

## API 路径约定

- 管理端：`/admin/**`
- 患者端：`/patient/**`
- 认证：`/auth/**`（如 `/auth/admin/login`、`/auth/patient/login`）

前端开发环境通过 `vue.config.js` 将上述路径代理到 `http://localhost:8090`。  
若你在 IDEA 中把后端改成了其他端口（如 8080），请同步修改 `frontend/.env.development` 的 `VUE_APP_API_BASE`，并保持 `FRONTEND_PORT` 与后端端口不同。

## 文档索引

- **[docs/文档索引.md](docs/文档索引.md)**：项目内 Markdown 与 SQL 清单  
- **[docs/数据库与运行说明.md](docs/数据库与运行说明.md)**：库表初始化与登录账号（**推荐开发与部署时对照**）  
- **[文档整合说明.md](文档整合说明.md)**：历史整合说明与多脚本执行顺序  

## 许可证

MIT License
