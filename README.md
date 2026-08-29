# 志趣同城（zhiqu-city）

基于兴趣匹配的同城社交 Web 应用。用户可以在同城范围内发帖交流、点赞评论，也可以发起或报名线下活动，把「线上聊得来」落到「线下见一面」。

**后端地址：** `http://localhost:8080`  
**接口前缀：** `http://localhost:8080/api`  
**前端访问：** `http://localhost:3000`（开发环境通过代理转发 `/api` 到后端）  
**服务器 Docker 部署：** 见仓库根目录 [`DEPLOY.md`](./DEPLOY.md)（推荐 Ubuntu + `docker compose up -d --build`）

---

## 项目背景

找搭子、约活动往往依赖微信群或零散平台，信息分散、城市边界不清。本系统围绕「城市 + 兴趣」做轻量社交：

- 以**帖子**沉淀同城话题与影像
- 以**活动**承接线下报名与人数管理
- 以**城市筛选 / 关键词搜索**降低噪音
- 以**登录态 + 个人资料**形成基础身份

适合作为实习 / 课程设计中的全栈作品：覆盖用户体系、内容社区、活动业务、文件上传与缓存优化等常见后端场景。

---

## 技术栈

| 层级 | 选型 | 作用 |
| --- | --- | --- |
| 前端 | Vue 3、Vite、Element Plus、Pinia、Axios、Vue Router | SPA 界面、状态与路由、请求封装 |
| 后端 | Spring Boot 3.2、Spring Security、JWT | REST API、鉴权、无状态会话 |
| ORM | MyBatis-Plus | 分页、条件构造、逻辑删除 |
| 数据库 | MySQL 8 | 用户、帖子、评论、活动、报名、点赞关系等持久化 |
| 缓存 | Redis | 帖子点赞集合与点赞数热数据，降低高并发点赞对 MySQL 的压力 |
| 对象存储 | 阿里云 OSS | 帖子图片、活动封面、用户头像 |

---

## 后端模块划分（Maven 多模块）

父工程统一版本与依赖管理，子模块按职责分层，依赖方向单向、便于维护与面试讲解：

```
backend/
├── zhiqusocial          # 父 POM（packaging=pom）
├── zhiqusocial-common   # 统一返回 Result、JWT 工具与配置
├── zhiqusocial-pojo     # Entity、请求/响应 DTO
├── zhiqusocial-mapper   # Mapper 接口、MyBatis-Plus 分页与自动填充
├── zhiqusocial-service  # 业务实现、Redis 点赞、OSS 上传
└── zhiqusocial-web      # Controller、Security、全局异常、启动类
```

**依赖关系：** `web → service → mapper → pojo → common`

---

## 功能说明

### 1. 用户与鉴权

- 注册、登录，密码 BCrypt 加密存储
- 登录成功签发 JWT，后续请求携带 `Authorization: Bearer <token>`
- 公开可读接口（帖子列表/详情、活动列表/详情的 GET）可匿名访问；发帖、点赞、评论、报名、改资料等需登录
- 个人中心可维护昵称、手机号、所在城市、头像等资料

### 2. 同城帖子

- 发布帖子：标题、正文、城市、多图上传（OSS）
- 列表与详情：展示作者昵称头像、浏览量、点赞数、评论数
- 浏览详情时累计浏览次数
- 支持按**城市**下拉筛选、按标题/内容/城市**关键词模糊搜索**
- 评论：发表、列表分页、作者可删除自己的评论；帖子评论数联动更新

### 3. 点赞（Redis + MySQL）

- 点赞关系表 `post_like` 与帖子字段 `like_count` 持久化到 MySQL
- 热路径使用 Redis：
  - `zq:post:like:users:{postId}`：已点赞用户集合
  - `zq:post:like:count:{postId}`：点赞计数
- 首次访问冷启动时从数据库回填缓存；点赞/取消后同步写库，避免只靠缓存丢数据
- 详情页可返回当前用户是否已赞

### 4. 同城活动

- 创建活动：标题、描述、城市、地址、起止时间、人数上限、封面图
- 列表/详情展示状态、地点、时间、报名人数、发起人信息
- **报名 / 取消报名**：`activity_participant` 记录参与关系，同一用户对同一活动不可重复报名
- 支持城市筛选与标题/描述/地址等模糊搜索
- 人数与活动状态做基本约束（如满员、已结束等场景下的提示）

### 5. 文件上传

- 统一上传接口，按业务目录区分：`posts` / `activities` / `avatars`
- 上传至阿里云 OSS 后返回可访问 URL，前端直接展示
- OSS AccessKey 建议通过环境变量注入，避免密钥进仓库

### 6. 前端体验

- 登录注册页品牌化布局；主导航含帖子、活动、发布入口与个人中心
- 城市选择组件复用于发帖、活动、资料等表单
- 列表图片懒加载等基础性能处理；整体视觉以青绿主色 + 橙色点缀

---

## 主要 API（均在后端地址下）

基址：`http://localhost:8080/api`

| 模块 | 方法与路径 | 说明 |
| --- | --- | --- |
| 认证 | `POST /auth/register`、`POST /auth/login` | 注册 / 登录，返回 token |
| 用户 | `GET /user/info`、`PUT /user/info` | 当前用户资料查询与更新 |
| 帖子 | `GET/POST /posts`、`GET /posts/{id}` | 列表（分页/城市/关键词）、发布、详情 |
| 点赞 | `POST /posts/{id}/like` | 切换点赞，返回是否已赞与最新数量 |
| 评论 | `GET/POST /comments` 等 | 评论列表、发表、删除 |
| 活动 | `GET/POST /activities`、`GET /activities/{id}` | 活动列表、创建、详情 |
| 报名 | `POST /activities/{id}/join`、`POST /activities/{id}/cancel` | 报名 / 取消 |
| 文件 | `POST /files/upload?folder=` | 上传图片到 OSS |

具体请求体字段可对照 `zhiqusocial-pojo` 中的 DTO 与前端 `src/api` 封装。

---

## 数据与脚本

建表与演示数据位于：

`backend/zhiqusocial-web/src/main/resources/db/`

- `schema.sql`：库表结构（用户、帖子、评论、点赞、活动、报名等）
- `seed_demo.sql`：可选演示数据

默认开发库名：`zhiqusocial`（MySQL `3306`）。Redis 用于点赞缓存，需与 `application.yml` 中配置一致。

---

## 设计上的取舍（说明）

1. **分层多模块**：把 Controller / Service / Mapper / 模型拆开，符合常见企业项目结构，也方便单独替换某一层实现。
2. **JWT 无状态**：后端不存 Session，适合前后端分离；Token 过期时间在配置中可调。
3. **点赞双写**：Redis 扛读多写多，MySQL 保底；缓存 TTL 与回填逻辑避免长期脏读与空窗。
4. **活动防刷报名**：不只改计数器，而是落参与表 + 唯一约束，取消报名走明确删除，避免「点一下加一」类脏数据。
5. **搜索偏实用**：列表侧城市精确/模糊 + 关键词 `LIKE`，满足同城作品演示；未引入全文检索引擎，降低部署成本。
6. **OSS 与本地可拆**：没有密钥时核心读写仍可跑；有密钥后上传链路完整，更贴近真实业务。

---

## 仓库说明

本仓库包含完整前后端源码，远程地址：

[https://github.com/JieSunSJ/zhiqu-city](https://github.com/JieSunSJ/zhiqu-city)

仅供学习与实习作品展示。
