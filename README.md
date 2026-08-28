# 志趣同城（zhiqu-city）

同城兴趣社交系统：发帖、评论点赞、同城活动报名，支持图片上传与城市筛选。

## 技术栈

| 端 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vite、Element Plus、Pinia、Axios |
| 后端 | Spring Boot 3.2、Spring Security、JWT、MyBatis-Plus |
| 存储 | MySQL 8、Redis（点赞热数据） |
| 对象存储 | 阿里云 OSS（帖子图 / 活动封面 / 头像） |

## 项目结构

```
system/
├── frontend/                 # Vue 前端（开发端口 3000）
└── backend/                  # Maven 多模块父工程
    ├── zhiqusocial-common    # 通用：Result、JWT
    ├── zhiqusocial-pojo      # 实体与 DTO
    ├── zhiqusocial-mapper    # Mapper / MyBatis-Plus
    ├── zhiqusocial-service   # 业务逻辑、Redis、OSS
    └── zhiqusocial-web       # Controller、启动入口（8080）
```

依赖方向：`web → service → mapper → pojo → common`

## 功能概览

- 用户注册 / 登录（JWT）
- 帖子：发布、图片、浏览、点赞（Redis + MySQL）、评论、城市与关键词搜索
- 活动：创建、封面、报名 / 取消报名、防重复报名、搜索筛选
- 个人中心：昵称、手机号、城市、头像上传

## 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8（默认库名 `zhiqusocial`，端口 `3306`）
- Redis（默认 `127.0.0.1:6379`）
- （可选）阿里云 OSS，用于图片上传

## 快速开始

### 1. 初始化数据库

```bash
# 在 MySQL 中执行建表脚本
mysql -uroot -p < backend/zhiqusocial-web/src/main/resources/db/schema.sql
```

可选：使用 `db/seed_demo.py` 或 `seed_demo.sql` 写入演示数据（注意脚本里的端口与账号）。

### 2. 配置后端

编辑 `backend/zhiqusocial-web/src/main/resources/application.yml`：

- MySQL：`url` / `username` / `password`
- Redis：`spring.data.redis.*`（可用环境变量 `REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`）
- OSS 密钥建议用环境变量，不要写进仓库：

```bash
# Windows PowerShell 示例
$env:OSS_ACCESS_KEY_ID="你的KeyId"
$env:OSS_ACCESS_KEY_SECRET="你的KeySecret"
```

### 3. 启动后端

```bash
cd backend
mvn -pl zhiqusocial-web -am -DskipTests install
mvn -pl zhiqusocial-web spring-boot:run
```

启动成功后访问：`http://localhost:8080`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开：`http://localhost:3000`（已代理 `/api` → `8080`）

## 主要接口前缀

| 模块 | 路径 |
| --- | --- |
| 认证 | `/api/auth/login`、`/api/auth/register` |
| 用户 | `/api/user/**` |
| 帖子 | `/api/posts/**`（含点赞） |
| 评论 | `/api/comments/**` |
| 活动 | `/api/activities/**` |
| 上传 | `/api/files/upload` |

## 说明

- 点赞：Redis 缓存用户集合与计数，并回写 MySQL 保证持久化。
- OSS 未配置时，除上传外其他功能仍可本地演示。
- `application.yml` 中的本地账号密码仅为开发默认值，部署前请自行修改。

## License

仅供学习与实习作品展示使用。
