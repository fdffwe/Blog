# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

前后端分离的博客管理系统，前后端代码**在同一仓库**：

- **后端**：Spring Boot 3.2 + Java 17 + MyBatis-Plus 3.5.5 + MySQL 8 + JWT (jjwt 0.11.5)，Maven 构建
- **前端**：Vue 3（Composition API + `<script setup>`）+ Vite 5 + TypeScript + Element Plus + Pinia + Vue Router + Axios

> ⚠️ 目录结构特殊：前端源码直接在顶层 `src/`（`src/main.ts`、`src/App.vue` 等），后端在 `src/main/java/com/blog/`。改后端文件不要被顶层 `src/api/`、`src/views/` 等前端目录误导。

## 常用命令

```bash
# 后端：启动（端口 8080，需 JDK 17，见下方「后端服务管理」）
mvn spring-boot:run

# 后端：作为 systemd 用户服务运行（推荐，持久运行、改码后一键重启）
systemctl --user restart blog-backend

# 后端：打包
mvn clean package -DskipTests

# 前端：安装依赖
npm install

# 前端：开发模式（端口 3000）
npm run dev

# 前端：生产构建（先跑 vue-tsc 类型检查）
npm run build

# 一键启动脚本（检查 Node/Java、装依赖、提示启动后端、起前端）
./start.sh
```

- 数据库初始化：在 MySQL 中执行 `sql/schema.sql`（测试数据见 `sql/test-data.sql`）。
- 测试账号：`admin` / `123456`。
- **仓库内没有单元测试，也没有 lint 脚本** —— 前端"测试"就是 `npm run build` 里的 `vue-tsc` 类型检查；后端靠 `mvn spring-boot:run` 启动联调。

## 后端服务管理（systemd 用户服务）

后端默认可作为 systemd **用户服务**运行，持久托管、不依赖终端窗口，改代码后一键重启：

```bash
systemctl --user restart blog-backend   # 重启（改完后端代码执行此命令生效）
systemctl --user stop blog-backend      # 停止
systemctl --user start blog-backend     # 启动
systemctl --user status blog-backend    # 查看状态
tail -f /tmp/blog-backend.log           # 实时日志（服务输出重定向到此文件）
```

- 首次注册：`systemd-run --user --unit=blog-backend --working-directory=/home/yaner/demo/Blog --setenv=JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 bash -lc 'mvn spring-boot:run > /tmp/blog-backend.log 2>&1'`
- 已执行 `loginctl enable-linger yaner`，服务跨 WSL 会话/注销持久存活；`wsl --shutdown` 或系统重启后需重新注册。
- **JDK 17 是硬要求**：WSL 默认 java 是 21，直接 `mvn` 会报 `release version 17 not supported`，需 `export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`（`start.sh` 已自动检测）。

## 架构

### 后端分层（`src/main/java/com/blog/`）

`controller/ → service/ + service/impl/ → mapper/ → entity/`，DTO 在 `model/dto/`，通用组件在 `common/`。

- Service 均为「接口 + Impl 实现」模式；`*ServiceImpl` 继承 MyBatis-Plus 的 `ServiceImpl<Mapper, Entity>`，因此直接具备 `save`/`getOne`/`removeById` 等 CRUD 能力，无需手写 SQL。Mapper 接口继承 `BaseMapper<T>`。
- **所有接口返回 `Result<T>`**（`common/Result.java`）：`code=200` 成功、`code=500` 失败，成功时 data 为实际数据。
- **异常靠抛 `RuntimeException`** 交给 `GlobalExceptionHandler` 统一转成 `Result.error`。注意：`buildMessage()` 优先返回 `cause` 的真实报错（便于排查 SQL/数据库问题），所以业务抛异常时若只想显示业务文案，别把另一个异常包进 cause。

### 认证与当前用户（JWT）

- `JwtInterceptor` 拦截所有 `/**`，仅排除 `/user/login` 和 `/user/register`。拦截器校验 `Authorization: Bearer <token>`，把 `userId`、`username`、`role` 写进 `request` attribute。
- 在 Controller 中取当前用户：`request.getAttribute("userId")` 等。登录时用户信息由 `UserServiceImpl.login()` 查询后放进 token claims 和返回的 `userInfo`。
- `JwtUtil` 用 HS256，`jwt.secret` / `jwt.expiration`（默认 24h）可在配置中覆盖（当前未在 application.yml 配置，走代码默认值）。
- 密码用 `DigestUtils.md5DigestAsHex` 做 MD5 存储（非加盐，历史遗留，勿复制到新系统）。
- `role`：0 = 普通用户，1 = 管理员。目前拦截器不强制角色，角色判断留待业务层自己做。

### 数据层约定

- application.yml 中 MyBatis-Plus：主键自增、下划线转驼峰、**逻辑删除字段 `is_deleted`**（删除值 1 / 未删 0）。`Post`/`Category`/`Tag` 实体均含 `isDeleted` 字段，所有查询自动过滤已删记录，Service 层无需手动追加过滤条件。
- 分页：`config/MybatisPlusConfig.java` 注册了分页插件（`PaginationInnerInterceptor`）；`PostService.getPostList` 返回 `IPage<PostDTO>`（含 total），前端据此渲染分页。
- **评论数 / 浏览量约定**：
  - 详情与列表返回的 `commentCount` **实时统计**自 `comment` 表（`status=1`，`CommentMapper.countByArticleIds` 批量查），**不依赖** `article.comment_count` 冗余字段 —— 该字段仅随增删评论维护，历史数据可能与其漂移，展示值一律以实时统计为准。
  - `viewCount` 由 `PostService.recordView` 维护：**仅已发布文章**计数、**同一会话内同一文章只计一次**（防刷新虚增，`HttpSession` 去重）；作者/管理员也计数，保证单人开发时数字会正常增长。种子数据 `view_count` 已归 0，从真实浏览量开始累计。
- 数据库连接 `jdbc:mysql://localhost:3306/blog_system`，账号 `root` / 密码 `12345678`，连的是 **WSL 内部的 MySQL**（`127.0.0.1:3306`，WSL 里跑着 mysqld）。⚠️ 另有一个 Windows 宿主 MySQL（`172.25.240.1:3306`）是旧配置遗留的**孤儿库**，运行中的后端不用它 —— 排查数据库问题时别改错库。
- 数据库脚本在 `sql/`：`schema.sql`（建库建表）、`test-data.sql`（测试数据）、`alter-schema-v2.sql`（已有库结构修复迁移）、`alter-sys_user-add-role.sql`（给 sys_user 加 role 字段的历史迁移）。

### 前端（顶层 `src/`）

- `utils/request.ts`：axios 封装，`baseURL='/api'`。请求拦截器自动注入 Bearer token；响应拦截器约定 `code===200` 时**直接 resolve `data`**（调用方拿到的就是业务数据，不是整个 Result），否则 `ElMessage` 报错；`401` 清 localStorage 并跳 `/login`。
- 跨域：后端在 `config/CorsConfig.java` 配置了全局 `CorsFilter`；开发模式同时靠 `vite.config.ts` 把 `/api` 代理到 `http://localhost:8080` 并剥掉 `/api` 前缀。所以后端路由 `@RequestMapping("/post")` 对应前端请求 `/api/post/...`。
- 认证状态在 `stores/auth.ts`（Pinia），token 和 userInfo 持久化到 `localStorage`；`router/index.ts` 用 `requiresAuth` / `guestOnly` meta 做路由守卫。
- 页面组织：`views/` 下按模块分目录（`posts/`、`categories/`、`tags/`），API 调用按模块放 `api/`，请求/响应类型在 `types/api.ts`。

## 数据库表

`sys_user`（用户）、`category`（分类）、`tag`（标签）、`article`（文章）、`article_tag`（文章-标签关联）、`comment`（评论）。文章状态：0 草稿 / 1 已发布。
