# Cdwy 统一权限管理系统（完整结项归档）

面向对象分析与设计（OOAD / JavaEE）课程项目完整归档仓库。系统围绕企业统一权限治理构建了一套可配置、可追溯、可多应用接入的统一权限管理系统，把用户、部门、应用、角色、菜单、按钮、API 资源、角色继承（RBAC1）与职责约束（RBAC2）组织成完整授权链，并在同一套契约下实现了**结构化（Structured）**、**领域驱动设计（DDD）** 以及 **WebFlux + R2DBC 响应式满血模型**多范式后端与 **Vue 3 权限台账控制台**。

**小组：Cdwy**
**成员：温家正、姚景云、杜奕含、陈浩贤**

> GitHub 页面仅展示文档、交付报告和静态截图，不会运行 Spring Boot 服务。如需体验可登录、可交互的完整系统，请参考下方「本地构建与启动」在本地启动服务。

---

## 结项交付件与核心成果总览

### 1. 正式交付报告与答辩文档（[`docs/deliverables/`](docs/deliverables/README.md)）

| 阶段 | 交付件 | 说明 |
|---|---|---|
| 第三轮研发过程 | [`Cdwy-统一权限管理系统-CodeArts项目执行情况报告.pdf`](docs/deliverables/third-review/Cdwy-统一权限管理系统-CodeArts项目执行情况报告.pdf) | 华为云码道 CodeArts 全链路执行报告（10 页）：Scrum 65 项工作项 100% 闭环、83 次提交、CodeArts Check 门禁通过（37,711 行，致命 0 / 严重 0）、Build `#20261222.1` SUCCESS、3 个 JAR 制品归档 |
| 第三轮答辩文档 | [`Cdwy-统一权限管理系统-第三轮答辩清单与详尽题库.pdf`](docs/deliverables/third-review/Cdwy-统一权限管理系统-第三轮答辩清单与详尽题库.pdf) | 对应第三轮 7 大检查清单的完整答辩题库（42 页），覆盖架构、四种设计范式对比、七大原则、测试矩阵、Swarm/Redis/MongoDB 现场核验 |
| 第三轮答辩工具 | [`Cdwy-统一权限管理系统-第三轮答辩全攻略与实战工作台.html`](docs/deliverables/third-review/Cdwy-统一权限管理系统-第三轮答辩全攻略与实战工作台.html) | 独立单文件离线 HTML 答辩工作台（支持检索、命令复制与清单勾选，克隆后浏览器打开） |
| 第一轮需求归档 | [`Cdwy统一权限管理系统需求规格说明书.pdf`](docs/deliverables/first-review/Cdwy统一权限管理系统需求规格说明书.pdf) | 第一轮正式需求规格说明书（105 页） |
| 第一轮设计归档 | [`Cdwy_统一权限管理系统_概要设计说明书.pdf`](docs/deliverables/first-review/Cdwy_统一权限管理系统_概要设计说明书.pdf) | 第一轮正式概要设计说明书（52 页） |

### 2. 三轮检查与质量验收数据

| 验收维度 | 最终结果 | 证据入口 |
|---|---|---|
| 主工程自动化测试（MySQL 8.4 + MongoDB + Redis） | **587 项全部通过**（0 失败 / 0 错误 / 0 跳过）；FR-01～FR-51 每条需求独立测试类，结构化与 DDD 双路线执行同一组测试，统一身份接口另开 MongoDB + Redis 读缓存重跑 | [`docs/third-review/04-test-traceability.adoc`](docs/third-review/04-test-traceability.adoc) |
| 响应式服务测试（WebFlux + R2DBC） | **23 项全部通过**（0 失败 / 0 跳过） | [`reactive-identity-service/`](reactive-identity-service) |
| 权限台账前端浏览器 E2E | 结构化与 DDD 路线各 26 项，共 **52 项全部通过** | [`frontend-access-registry/`](frontend-access-registry) |
| 主工程 JaCoCo 代码覆盖率 | 行覆盖率 **98.21%**（4,016 / 4,089），分支覆盖率 **89.62%**（1,494 / 1,667） | [`docs/third-review/evidence/jacoco/index.html`](docs/third-review/evidence/jacoco/index.html) |
| 华为云 CodeArts 静态检查与云端构建 | Check **37,711 行通过门禁（致命 0 / 严重 0）**；Build `#20261222.1` **SUCCESS**（JDK 21 / 3m5s） | [`CodeArts项目执行情况报告.pdf`](docs/deliverables/third-review/Cdwy-统一权限管理系统-CodeArts项目执行情况报告.pdf) |
| Docker Swarm 线上联调与读缓存性能 | 与课程项目管理系统公网联调 **50/50 通过**，本轮改动核对 **12/12 通过**；`/auth/me` 平均耗时 **200.6 ms → 2.6 ms** | [`docs/third-review/evidence/deployment/README.md`](docs/third-review/evidence/deployment/README.md) |

---

## 第三次检查（2026-12-14 至 12-22）：安全、缓存、响应式与控制台重构

完整交付索引见 [`docs/third-review/README.adoc`](docs/third-review/README.adoc)。

### 1. 后端核心技术特性（结构化 & DDD 双实现同步落地）

| 检查要求 | 本轮实现 |
|---|---|
| **RBAC2 职责约束（满足开闭原则）** | 在结构化（`DutyService` 事务脚本）与 DDD（`DddDutyService` + `ConstraintRule` 聚合 + `ConstraintPolicy` 领域服务 + `AssignmentConstraint` 策略接口）两条 MVC 路线上同步实现 **基数（Cardinality）**、**静态职责分离（SeparationOfDuty，支持最多同时持有上限 `maximum` 及按用户合并权限检查）** 与 **先决（Prerequisite）** 三种约束，并拦截重复规则（`409 RULE_EXISTS`）；DDD 领域层零 Spring 依赖，新增约束类型只需扩展策略实现并装配。 |
| **密码加密、敏感字段加解密与防篡改签名** | 用户密码采用 **BCrypt**；用户姓名、电话号码采用 **AES-GCM** 加解密；用户信息、用户-角色关系、角色-权限关系使用 **HMAC-SHA256** 签名防篡改，并在校验异常时提供可控检测与修复入口。 |
| **MongoDB 审计日志** | 接入 **Spring Data MongoDB** 实现操作与请求日志落库及分页检索，记录菜单维度（`X-Client-Menu`）与接入应用审计事件。 |
| **Redis 读缓存** | 通过 `ReadCacheAspect` + `ReadSnapshot` 接入 **Spring Cache / Redis**，对高频身份与权限查询（`/auth/me`、`/auth/permissions/*`、`/auth/api-permissions/*`、`/auth/departments`、`menu`）提供读缓存；缓存键包含由触发器维护的数据版本表（`sys_data_version`），读写事务提交后清空缓存，保证强一致性失效。 |
| **WebFlux + R2DBC 响应式高频接口** | 在独立模块 [`reactive-identity-service/`](reactive-identity-service) 中基于 **Spring WebFlux + Spring Data R2DBC**（满血模型 `RichApplication` / `RichRoleGraph` / `RichAccount`）实现高频只读鉴权与身份查询接口。 |
| **完整测试与四范式设计文档** | 补齐 FR-01～FR-51 正常空间/异常空间等价类与边界值独立用例、结构化/DDD/满血/函数式设计对比文档与 UML 图、Docker Swarm 第三轮编排（[`deploy/stack.yml`](deploy/stack.yml)）。 |

### 2. 前端控制台重构与用户工作台整合

- **全新企业级界面体系**：基于 [`frontend-access-registry/`](frontend-access-registry)（Vue 3 + TypeScript + Vite）重构视觉设计，采用深岩灰侧栏 + 翠青主色、清晰表格排版与响应式布局。
- **「用户」中心三合一整合**：移除左侧栏中冗余的「用户授权」和「权限来源」独立菜单，将其与人员档案统一整合到「用户」页：
  - 点击任意人员的 **账号** 或 **姓名**，弹出宽版详情弹窗，默认展示 **详细信息**（工号、姓名、状态、人员类型、所属部门、分公司/单位、来源部门、岗位、电话号码、有效期至、已分配角色及编辑/重置密码快捷入口）。
  - 弹窗内可直接切换至 **用户授权** 页签，支持按应用视角筛选角色、勾选暂存变更（标注 `已分配` / `待授予` / `待收回` / `未分配`），并通过 **确认授权 / 重置** 按钮批量提交生效。
  - 弹窗内可直接切换至 **权限来源** 页签，按应用筛选并展开该用户的有效权限列表及每条直接/继承授权链。
- **工作台每人自带**：工作台不再是可授予的菜单权限，每个登录用户登录后默认进入工作台，展示本人账号、有效权限概况与运行模式；有管理菜单权限时同时展示全局纳管统计。
- **全库批量启停**：在「用户」页顶部新增 **全部启用 / 全部停用** 按钮，对接后端全局批量接口 `PUT /api/users/status`（`UserService` 与 `DddUserService` 双实现同步支持，已在 `ConsoleCatalog` 登记接口权限），在单事务内批量更新全库非管理员、非本人账号状态并递增凭证版本。

---

## 前端界面展示

以下截图均来自最新版 Vue 3 权限台账控制台（`frontend-access-registry`）：

### 工作台（含本人权限概况与全局纳管统计）
![工作台](docs/screenshots/overview.png)

### 用户管理列表（含全库「全部启用 / 全部停用」与可点击人员详情）
![用户管理列表](docs/screenshots/users-list.png)

### 人员详细信息弹窗（整合档案、岗位、部门与角色）
![人员详细信息弹窗](docs/screenshots/users-detail-modal.png)

### 用户授权弹窗（暂存勾选与「确认授权」按钮）
![用户授权弹窗](docs/screenshots/users-grants-modal.png)

### 权限来源弹窗（直接与继承授权链溯源）
![权限来源弹窗](docs/screenshots/users-effective-modal.png)

---

## 第二次检查（2026-11-24 至 11-26）与第一轮基线回顾

第二轮完整材料入口：[`docs/second-review/README.adoc`](docs/second-review/README.adoc)；第一轮材料入口：[`docs/first-review/README.md`](docs/first-review/README.md)。

| 阶段特性 | 核心实现 |
|---|---|
| **统一身份鉴权与课程系统联调** | 实现 Apifox「统一身份鉴权」9 个核心接口（`/api/apps/{应用编码}/auth/login`、`logout`、`me`、`permissions/{permission}`、`api-permissions`、`api-permissions/{operationId}`、`departments`、`departments/{departmentId}/users`、`users/{userId}`）及审计接口 `/auth/audit-logs`，直接对接课程项目管理系统（`IDENTITY_BASE_URL=http://rbac-backend:18081/api/apps/course-project-management`，未修改课程系统代码）。 |
| **Docker Swarm 双栈部署** | 使用 [`deploy/stack.yml`](deploy/stack.yml) 与 [`deploy/course/stack.yml`](deploy/course/stack.yml) 部署权限系统与课程系统，敏感凭据由 Docker Secret 注入，健康检查基于 Spring Boot Actuator（演示服务器归档地址：`http://120.46.213.158:8080/` 与 `http://124.70.102.248/`，课程结束后可能停机）。 |
| **全链路菜单日志** | 前端统一携带 `X-Client-Menu`，后端通过 `logback-spring.xml` + `RequestLoggingFilter` + `LayerLoggingAspect` 输出分层脱敏日志，并在第三轮同步落入 MongoDB。 |
| **RBAC0 / RBAC1 与员工同步** | 完成账号/JWT 认证、部门/应用/角色/菜单/按钮/API 资源全生命周期管理、RBAC1 多级与多继承（禁止自继承与成环）、权限来源溯源、Excel 员工导入预览与确认同步、权限台账自治理保护。 |
| **课程代码规范落地** | 严格区分 DTO/VO 与 Command/Result，优先采用 CloneFactory 0.0.2 拷贝、Lombok 去样板、禁用 `var`、中文 Javadoc、API 层校验与稳定业务错误码契约。 |

---

## 工程文档导航

| 目标 | 文档入口 |
|---|---|
| 结项交付 PDF 与离线答辩工作台 | [`docs/deliverables/README.md`](docs/deliverables/README.md) |
| 第三轮需求规格（FR-01～FR-51、NFR-01～NFR-12） | [`docs/third-review/01-requirements.adoc`](docs/third-review/01-requirements.adoc) |
| 第三轮数据库设计（MySQL 14 业务表 + 版本表 + MongoDB + Redis） | [`docs/third-review/02-database-design.adoc`](docs/third-review/02-database-design.adoc) |
| 第三轮详细设计（体系结构、领域模型、四范式对比、七大原则） | [`docs/third-review/03-detailed-design.adoc`](docs/third-review/03-detailed-design.adoc) |
| 第三轮需求—测试追踪矩阵与覆盖率 | [`docs/third-review/04-test-traceability.adoc`](docs/third-review/04-test-traceability.adoc) |
| 第三轮 Docker Swarm 部署与密钥升级手册 | [`docs/third-review/05-deployment.adoc`](docs/third-review/05-deployment.adoc) · [`docs/third-review/upgrade.adoc`](docs/third-review/upgrade.adoc) |
| 第二轮归档材料（AsciiDoc） | [`docs/second-review/README.adoc`](docs/second-review/README.adoc) |
| 第一轮 API、OpenAPI 与 ER 图 | [`docs/first-review/api-design.md`](docs/first-review/api-design.md) · [`docs/first-review/openapi.json`](docs/first-review/openapi.json) · [物理 ER 图](docs/design/images/er-physical.png) · [概念 ER 图](docs/design/images/er-core.png) |
| Vue 前端构建说明与团队阅读指南 | [`frontend-access-registry/README.md`](frontend-access-registry/README.md) · [`docs/team-guide.md`](docs/team-guide.md) |

---

## 本地构建与启动

### 环境要求

- JDK 21
- Maven 3.9，或仓库自带的 `mvnw` / `mvnw.cmd`
- Node.js 20.19+ 或 22.12+（仅在重新构建前端时需要）
- Windows PowerShell（或具备同等环境变量的 Bash）

### 1. 构建前配置密钥

构建测试和应用启动需要 `PERMISSION_AES_KEY` 与 `PERMISSION_HMAC_KEY`（两份独立的 32 字节随机数，Base64 编码）。示例生成方式与 MySQL 旧库迁移步骤见 [`docs/third-review/upgrade.adoc`](docs/third-review/upgrade.adoc)。持久化数据库的密钥须跨重启保持一致。

### 2. 克隆与构建后端及权限台账

```powershell
git clone https://github.com/yyyjjjj949/ooad.git
cd ooad
.\scripts\build-first-review.ps1
```

构建脚本会安装仓库内的 `third-party/clonefactory` 依赖、将 `frontend-access-registry/` 打包到 Spring Boot 静态目录并执行 Maven `clean verify`。构建完成后 JaCoCo 报告位于 `target/site/jacoco/index.html`。

### 3. 本地启动并访问权限台账

```powershell
.\scripts\start-first-review.ps1 -AdminUsername admin -Port 18081
```

启动脚本会在终端交互输入演示管理员密码（仓库不硬编码任何固定初始密码）。启动成功后访问：

```text
http://127.0.0.1:18081/access-registry/index.html
```

本地演示默认使用 H2 内存数据库，停止后清空数据。如需切换后端设计实现（默认 `structured`）：

```powershell
$env:PERMISSION_BACKEND_STRATEGY = 'ddd'
.\scripts\start-first-review.ps1 -AdminUsername admin -Port 18081
```

可通过 `GET /api/system-info` 查看当前运行策略。

### 4. 前端单独开发模式

先启动后端，再打开另一个终端：

```powershell
cd frontend-access-registry
npm ci
npm run dev
```

开发服务器运行在 `http://127.0.0.1:5173`，`/api` 请求自动代理至 `http://127.0.0.1:18081`。修改完成后执行 `npm run build:backend` 输出到后端静态目录。

---

## 结构化、DDD 与响应式多范式设计

| 实现路线 | 组织方式 | 典型调用链 |
|---|---|---|
| 结构化（`structured`） | Service 按事务脚本组织步骤，直接协调持久化操作 | `Controller → UseCase → Structured Service → Repository → DB` |
| 面向对象（`ddd`） | 应用服务协调领域聚合、领域服务与仓储端口，JPA 适配器负责持久化，领域层零 Spring 依赖 | `Controller → UseCase → DDD Application Service → Domain / Port → JPA Adapter → DB` |
| 响应式满血（`reactive-identity-service`） | WebFlux + R2DBC 非阻塞查询，由满血领域对象封装权限计算与数据装配 | `WebFlux Controller → Reactive Service → Rich Domain Model → R2DBC Repository → DB` |

授权计算链路统一遵循：

```text
用户 → 用户角色关系（含 RBAC2 基数/互斥/先决校验） → 角色 → RBAC1 角色继承图 → 菜单 / 按钮 / API 资源
```

---

## 完整测试复现（真实 MySQL 8.4 + MongoDB + Redis）

后端测试连接真实 MySQL（每个上下文重建测试库，Hibernate 以 `validate` 校验，单测事务回滚）。MySQL 开启 binlog 时需允许触发器创建（`SET PERSIST log_bin_trust_function_creators = 1`）：

```bash
export TEST_DB_HOST=127.0.0.1 TEST_DB_PORT=3306 TEST_DB_NAME=rbac_test TEST_DB_USERNAME=rbac_test
export TEST_DB_PASSWORD=<测试账号密码>
mvn -B -f third-party/clonefactory/pom.xml install -Dmaven.test.skip=true
mvn -B clean verify
```

---

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端框架 | Java 21、Spring Boot 4.0.8、Spring MVC、Spring WebFlux、Spring Security、Bean Validation、Actuator |
| 数据与缓存 | Spring Data JPA、Hibernate、Spring Data R2DBC、MySQL 8.4、Spring Data MongoDB、Spring Cache / Redis、H2（浏览器隔离回归） |
| 安全与加密 | JWT、BCrypt、AES-GCM、HMAC-SHA256 |
| 对象映射与工具 | CloneFactory 0.0.2、Lombok |
| 前端 | Vue 3、TypeScript、Vite、Vue Router |
| 测试与部署 | JUnit 5、Maven Surefire、JaCoCo、Playwright (`playwright-core` + `node:test`)、Docker Swarm |

---

## 仓库结构

```text
src/main/java/                             Spring Boot 主工程后端源码（结构化 + DDD 双实现）
src/main/resources/static/access-registry/ 权限台账前端生产构建产物
src/test/                                  主工程测试（587 项，含 FR-01～FR-51 独立测试类）
reactive-identity-service/                 WebFlux + R2DBC 响应式满血高频鉴权模块（23 项测试）
frontend-access-registry/                  Vue 3 权限台账前端源码与浏览器 E2E 测试（52 项）
docs/
  deliverables/                            结项交付件归档（CodeArts 报告、答辩题库/工作台、SRS、概要设计）
  third-review/                            第三轮需求、数据库、详细设计、测试追踪、部署与 JaCoCo 证据
  second-review/                           第二轮完整工程文档与证据
  first-review/                            第一轮 API、OpenAPI、建表脚本与文档
  design/                                  设计图与校验记录
  screenshots/                             最新版权限台账界面截图
scripts/                                   构建、启动、联调与追踪矩阵生成脚本
deploy/                                    Docker Swarm 双栈部署编排（权限系统 + 课程系统）
third-party/clonefactory/                  CloneFactory 依赖源码与构建配置
PRODUCT.md                                 产品定位与功能概览
```

---

## 数据安全与课程声明

本仓库不含任何生产密钥、真实员工 Excel 表格、数据库密码或个人敏感信息；所有运行时密钥与数据库凭据均通过环境变量或 Docker Secret 注入。本仓库为 Cdwy 小组课程设计完整归档，第三方依赖遵循各自开源许可证。
