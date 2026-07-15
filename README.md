# 校园表白墙 - 项目详细文档

## 一、项目概述

**校园表白墙（Campus Wall）** 是一个面向校园场景的社交信息发布平台，采用前后端分离架构。学生可以在平台上匿名发布帖子、浏览校园动态、评论互动、收藏感兴趣的帖子，并管理个人中心。

### 核心功能
- 用户注册与登录（JWT 认证）
- 帖子发布、浏览（最新/最热排序）
- 帖子收藏与取消收藏
- 评论互动
- 个人中心（修改昵称、查看我的帖子/我的收藏）
- 帖子删除（仅限发布者本人）

---

## 二、技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **前端框架** | Vue 3 (Composition API) | 3.4.x |
| **前端路由** | Vue Router (Hash 模式) | 4.3.x |
| **HTTP 客户端** | Axios | 1.7.x |
| **构建工具** | Vite | 5.2.x |
| **后端框架** | Spring Boot | 3.2.0 |
| **ORM 框架** | MyBatis-Plus | 3.5.5 |
| **数据库** | MySQL | 8.x |
| **认证方案** | JJWT (JSON Web Token) | 0.11.5 |
| **参数校验** | Spring Validation | - |
| **Java 版本** | JDK 17 | - |

---

## 三、项目目录结构

```
campus-wall/
├── campus-wall-frontend/          # 前端项目（Vue 3 + Vite）
│   ├── dist/                      # 前端构建产物（部署到后端 static 目录）
│   ├── src/
│   │   ├── api/                   # API 接口层
│   │   │   ├── request.js         # Axios 实例（拦截器、统一配置）
│   │   │   ├── auth.js            # 认证接口（登录/注册）
│   │   │   ├── post.js            # 帖子接口
│   │   │   ├── comment.js         # 评论接口
│   │   │   └── user.js            # 用户接口
│   │   ├── components/
│   │   │   └── Navbar.vue         # 顶部导航栏组件
│   │   ├── views/
│   │   │   ├── Login.vue          # 登录/注册页面
│   │   │   ├── Home.vue           # 首页（帖子列表 + 详情弹窗）
│   │   │   ├── Publish.vue        # 发布帖子页面
│   │   │   └── Profile.vue        # 个人中心页面
│   │   ├── router/
│   │   │   └── index.js           # 路由配置 + 导航守卫
│   │   ├── App.vue                # 根组件
│   │   └── main.js                # 入口文件
│   ├── index.html                 # HTML 入口
│   ├── vite.config.js             # Vite 配置（代理、端口）
│   └── package.json               # 依赖配置
│
├── campus-wall-backend/           # 后端项目（Spring Boot）
│   └── campuswall/
│       ├── src/main/java/com/campuswall/
│       │   ├── CampusWallApplication.java   # 启动类
│       │   ├── config/
│       │   │   ├── WebConfig.java           # CORS、拦截器、静态资源配置
│       │   │   └── SPAConfig.java           # SPA 前端路由回退配置
│       │   ├── controller/
│       │   │   ├── AuthController.java      # 认证接口
│       │   │   ├── PostController.java      # 帖子接口
│       │   │   ├── CommentController.java   # 评论接口
│       │   │   └── UserController.java      # 用户接口
│       │   ├── service/
│       │   │   ├── AuthService.java         # 认证业务逻辑
│       │   │   ├── PostService.java         # 帖子业务逻辑
│       │   │   ├── CommentService.java      # 评论业务逻辑
│       │   │   └── UserService.java         # 用户业务逻辑
│       │   ├── mapper/
│       │   │   ├── UserMapper.java          # 用户数据访问
│       │   │   ├── PostMapper.java          # 帖子数据访问（含自定义 SQL）
│       │   │   ├── CommentMapper.java       # 评论数据访问（含自定义 SQL）
│       │   │   └── UserFavoriteMapper.java  # 收藏数据访问
│       │   ├── entity/
│       │   │   ├── User.java                # 用户实体
│       │   │   ├── Post.java                # 帖子实体
│       │   │   ├── Comment.java             # 评论实体
│       │   │   └── UserFavorite.java        # 收藏实体
│       │   ├── dto/
│       │   │   ├── Result.java              # 统一响应结果封装
│       │   │   ├── LoginReq.java            # 登录请求体
│       │   │   ├── RegisterReq.java         # 注册请求体
│       │   │   └── CommentDTO.java          # 评论展示 DTO（含用户昵称）
│       │   ├── interceptor/
│       │   │   └── JwtInterceptor.java      # JWT 认证拦截器
│       │   └── util/
│       │       └── JwtUtil.java             # JWT 工具类
│       ├── src/main/resources/
│       │   ├── application.yml              # 应用配置
│       │   └── static/                      # 前端构建产物（打包后部署在此）
│       └── pom.xml                          # Maven 依赖配置
│
├── database.sql                    # 数据库初始化脚本
├── API文档.md                      # API 接口文档
└── 校园表白墙项目文档.md             # 本文档
```

---

## 四、数据库设计

数据库名：`campus_wall`，字符集：`utf8mb4`。

### 4.1 表结构

#### user（用户表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 用户ID |
| account | VARCHAR(50) UNIQUE NOT NULL | 账号（纯数字） |
| password | VARCHAR(100) NOT NULL | 密码（明文存储，建议生产环境加密） |
| nickname | VARCHAR(50) NOT NULL | 昵称，注册时默认 "用户{账号}" |
| avatar | VARCHAR(255) DEFAULT '/default-avatar.png' | 头像 URL |
| create_time | DATETIME DEFAULT NOW() | 注册时间 |

#### post（帖子表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 帖子ID |
| user_id | BIGINT FK → user.id | 发布者ID |
| title | VARCHAR(200) NOT NULL | 标题 |
| content | TEXT NOT NULL | 内容 |
| view_count | INT DEFAULT 0 | 浏览次数 |
| collect_count | INT DEFAULT 0 | 被收藏次数 |
| create_time | DATETIME DEFAULT NOW() | 发布时间 |

#### comment（评论表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 评论ID |
| post_id | BIGINT FK → post.id | 所属帖子ID |
| user_id | BIGINT FK → user.id | 评论者ID |
| content | TEXT NOT NULL | 评论内容 |
| create_time | DATETIME DEFAULT NOW() | 评论时间 |

#### user_favorite（用户收藏表）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 记录ID |
| user_id | BIGINT FK → user.id | 收藏者ID |
| post_id | BIGINT FK → post.id | 被收藏帖子ID |
| create_time | DATETIME DEFAULT NOW() | 收藏时间 |

- 唯一约束：`UNIQUE (user_id, post_id)`，防止重复收藏

### 4.2 ER 关系

```
user (1) ────< (N) post          # 一个用户可发布多个帖子
user (1) ────< (N) comment       # 一个用户可发表多条评论
user (1) ────< (N) user_favorite # 一个用户可收藏多个帖子
post (1) ────< (N) comment       # 一个帖子可有多条评论
post (1) ────< (N) user_favorite # 一个帖子可被多人收藏
```

所有外键均设置 `ON DELETE CASCADE`，级联删除保证数据一致性。

---

## 五、后端架构详解

### 5.1 分层架构

```
Controller 层 (接收请求、参数校验、调用 Service)
    │
    ▼
Service 层 (业务逻辑处理)
    │
    ▼
Mapper 层 (MyBatis-Plus BaseMapper + 自定义 SQL)
    │
    ▼
MySQL 数据库
```

### 5.2 统一响应格式

所有接口返回 JSON，格式如下：

```json
{
  "code": 200,       // 200 成功, 400 业务错误, 401 未登录
  "message": "操作成功",
  "data": { ... }    // 具体数据
}
```

由 `Result<T>` 泛型类封装，提供 `Result.success(data)` 和 `Result.error(message)` 两个静态工厂方法。

### 5.3 认证与鉴权流程

```
用户请求 → JwtInterceptor 拦截
    ├── 路径为 /api/auth/** → 放行（登录/注册不需要认证）
    ├── Header 中没有 Authorization → 返回 401
    ├── Token 格式不正确（非 Bearer 开头）→ 返回 401
    ├── Token 过期或无效 → 返回 401
    └── Token 有效 → 解析 userId 存入 request.setAttribute("userId")，放行
```

- 拦截路径：`/api/**`，排除 `/api/auth/**`
- Token 有效期：24 小时（86400000ms）
- 签名算法：HMAC-SHA256
- 密钥：硬编码在 `JwtUtil` 中（生产环境应移至配置文件）

### 5.4 CORS 配置

```java
registry.addMapping("/**")
    .allowedOrigins("*")        // 允许所有来源
    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
    .allowedHeaders("*")
    .maxAge(3600);
```

### 5.5 静态资源与 SPA 路由

- 上传文件映射：`/uploads/**` → `file:./uploads/`
- SPA 回退：非 API 和非静态资源路径 → `forward:/index.html`（支持 Vue Router Hash 模式的前端路由）

### 5.6 API 接口一览

#### 认证模块 `/api/auth`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/auth/register | 注册 | 否 |
| POST | /api/auth/login | 登录 | 否 |

#### 帖子模块 `/api/posts`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/posts/latest | 最新帖子列表 | 是 |
| GET | /api/posts/hottest | 最热帖子列表（按浏览量） | 是 |
| GET | /api/posts/{id} | 帖子详情（浏览量+1） | 是 |
| POST | /api/posts/publish | 发布帖子 | 是 |
| POST | /api/posts/{postId}/favorite | 收藏/取消收藏（toggle） | 是 |
| GET | /api/posts/{postId}/favorite | 查询是否已收藏 | 是 |
| GET | /api/posts/my-posts | 我的帖子 | 是 |
| GET | /api/posts/my-favorites | 我的收藏 | 是 |
| DELETE | /api/posts/{id} | 删除帖子（仅本人） | 是 |

#### 评论模块 `/api/comments`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/comments/add | 添加评论 | 是 |
| GET | /api/comments/post/{postId} | 获取帖子评论列表（含用户昵称） | 是 |

#### 用户模块 `/api/user`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/user/info | 获取当前用户信息 | 是 |
| POST | /api/user/update | 修改昵称 | 是 |

---

## 六、前端架构详解

### 6.1 路由设计（Hash 模式）

| 路径 | 组件 | 说明 | 需要认证 |
|------|------|------|----------|
| /login | Login.vue | 登录/注册页面 | 否 |
| / | Home.vue | 首页（帖子列表） | 是 |
| /publish | Publish.vue | 发布帖子 | 是 |
| /profile | Profile.vue | 个人中心 | 是 |

- 路由守卫：`router.beforeEach` 检查 `localStorage` 中是否存在 token，未登录重定向到 `/login`

### 6.2 Axios 封装

- 请求拦截器：自动从 `localStorage` 读取 token 并添加到 `Authorization` 头
- 响应拦截器：遇到 401 状态码自动清除登录状态并跳转登录页
- 开发环境：Vite 代理 `/api` 和 `/uploads` 到 `http://localhost:8080`

### 6.3 页面组件说明

| 组件 | 功能 |
|------|------|
| **Login.vue** | 登录/注册切换，前端表单校验（账号纯数字、密码字母+数字≥6位），成功后存储 token 和 user 到 localStorage |
| **Home.vue** | 帖子列表（最新/最热排序切换），点击帖子弹出详情弹窗（含评论列表、发送评论、收藏/取消收藏） |
| **Publish.vue** | 发布帖子表单（标题+内容） |
| **Profile.vue** | 个人信息展示、修改昵称、我的帖子/我的收藏 Tab 切换、帖子详情弹窗（含删除功能） |
| **Navbar.vue** | 顶部导航栏：首页链接、发布按钮、用户下拉菜单（个人中心/退出登录） |

### 6.4 状态管理

项目未使用 Pinia/Vuex，所有状态通过以下方式管理：
- 用户信息：`localStorage` 存储 `token` 和 `user` JSON 对象
- 组件内状态：Vue 3 Composition API 的 `ref` / `reactive`

---

## 七、开发环境配置

### 7.1 前端开发

```bash
cd campus-wall-frontend
npm install
npm run dev        # 启动开发服务器，默认 http://localhost:3000
```

Vite 开发服务器配置了代理：
- `/api` → `http://localhost:8080`
- `/uploads` → `http://localhost:8080`

### 7.2 后端开发

1. 确保 MySQL 运行，执行 `database.sql` 初始化数据库
2. 修改 `application.yml` 中的数据库连接信息（用户名、密码）
3. 在 IDE 中运行 `CampusWallApplication.main()`

---

## 八、部署指南

### 8.1 构建前端

```bash
cd campus-wall-frontend
npm install
npm run build
```

构建产物将输出到 `campus-wall-frontend/dist/` 目录。

### 8.2 复制前端产物到后端

前端构建产物需要复制到后端的静态资源目录：

```
campus-wall-frontend/dist/  →  campuswall/src/main/resources/static/
```

项目当前已包含此步骤的产物，部署时需重新构建并覆盖。

### 8.3 打包后端

```bash
cd campus-wall-backend/campuswall
mvn clean package -DskipTests
```

生成的 JAR 包位于 `target/campus-wall-backend-1.0.0.jar`。

### 8.4 部署运行

```bash
java -jar campus-wall-backend-1.0.0.jar
```

应用启动后访问 `http://localhost:8080` 即可。

---

## 九、部署注意事项

### 9.1 数据库配置

- **必须修改** `application.yml` 中的数据库连接信息：
  ```yaml
  spring:
    datasource:
      url: jdbc:mysql://你的数据库地址:3306/campus_wall?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
      username: 你的数据库用户名
      password: 你的数据库密码
  ```
- 部署前务必执行 `database.sql` 初始化数据库和表结构
- 建议生产环境使用独立的数据库用户，仅授予 `campus_wall` 库的 CRUD 权限

### 9.2 密码安全

**当前项目密码以明文存储，存在严重安全隐患**。部署前务必修改：

1. 在 `AuthService.register()` 中引入密码加密（如 BCrypt）：
   ```java
   // 引入 spring-security-crypto 或单独使用 BCrypt
   user.setPassword(new BCryptPasswordEncoder().encode(req.getPassword()));
   ```

2. 在 `AuthService.login()` 中使用密码比对：
   ```java
   if (!new BCryptPasswordEncoder().matches(req.getPassword(), user.getPassword())) {
       return Result.error("密码错误");
   }
   ```

### 9.3 JWT 密钥

- `JwtUtil` 中的密钥 `SECRET` 为硬编码，生产环境**必须修改**为复杂的随机字符串
- 建议将密钥移至 `application.yml` 配置文件中，通过 `@Value` 注入：
  ```yaml
  jwt:
    secret: 你的复杂密钥（至少256位）
    expiration: 86400000
  ```

### 9.4 CORS 配置

当前 `allowedOrigins("*")` 允许所有来源跨域访问。**生产环境应限制为具体域名**：
```java
.allowedOrigins("https://你的域名.com")
```

### 9.5 上传文件

- 上传目录配置为 `./uploads`（相对于应用运行目录），确保该目录有写入权限
- 上传文件大小限制为 1MB（`max-file-size: 1MB`），如需调整，修改 `application.yml` 中的 `spring.servlet.multipart` 配置

### 9.6 前端 base 路径

`vite.config.js` 中配置了 `base: './'`，使用相对路径。这确保了构建产物部署到后端的任意子路径下都能正确加载静态资源。

### 9.7 路由模式

前端使用 **Hash 模式**（`createWebHashHistory`），URL 中带有 `#` 号。优点是无需后端配置 URL 重写规则即可支持 SPA 路由刷新。如果希望使用 History 模式（去掉 `#`），需要：
1. 前端改为 `createWebHistory`
2. 后端 `SPAConfig` 已支持回退，无需额外配置

### 9.8 生产环境日志

`application.yml` 中配置了 MyBatis-Plus 的 SQL 日志输出：
```yaml
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

**生产环境建议关闭**此配置，改为使用 logback 等日志框架，并设置合适的日志级别。

### 9.9 端口配置

默认端口 `8080`，如需修改，在 `application.yml` 中调整：
```yaml
server:
  port: 你的端口号
```

### 9.10 前端代理

`vite.config.js` 中的代理配置仅用于**开发环境**。生产环境前后端部署在同一 JAR 包中，不存在跨域问题，代理配置不生效。

### 9.11 推荐的部署架构

**方案一：单机部署（简单）**
```
nginx (可选) → java -jar campus-wall-backend-1.0.0.jar
```
前端和后端在同一个 JAR 中，直接启动即可。

**方案二：Nginx 反向代理（推荐生产环境）**
```nginx
server {
    listen 80;
    server_name 你的域名;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    # 上传文件直接由 Nginx 提供，减轻后端压力
    location /uploads/ {
        alias /你的应用目录/uploads/;
    }
}
```

### 9.12 检查清单

| 检查项 | 说明 |
|--------|------|
| 数据库连接信息 | 修改为生产环境实际地址、用户名、密码 |
| 执行 database.sql | 初始化数据库和表结构 |
| 密码加密 | 引入 BCrypt 替换明文存储 |
| JWT 密钥 | 修改为复杂随机字符串，放入配置文件 |
| CORS 限制 | 将 `allowedOrigins` 改为具体域名 |
| 关闭 SQL 日志 | 生产环境移除 stdout SQL 日志 |
| 上传目录权限 | 确保 `./uploads` 目录存在且可写 |
| 前端重新构建 | `npm run build` 并复制到 static 目录 |
| 防火墙 | 开放应用端口（默认 8080） |
| 数据库备份 | 部署前备份数据库 |
