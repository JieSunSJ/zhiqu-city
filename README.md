# 志趣同城（zhiqu-city）

同城兴趣社交系统：发帖、评论点赞、同城活动报名，支持图片上传（阿里云 OSS）与城市筛选。

仓库地址：[https://github.com/JieSunSJ/zhiqu-city](https://github.com/JieSunSJ/zhiqu-city)

---

## 技术栈

- **前端：** Vue 3、Vite、Element Plus、Pinia、Axios  
- **后端：** Spring Boot 3.2、Spring Security、JWT、MyBatis-Plus（Maven 多模块）  
- **中间件：** MySQL 8、Redis  
- **对象存储：** 阿里云 OSS（密钥仅通过环境变量配置，**不会**提交到 Git）

---

## 从 GitHub 拉取并部署（推荐 Docker）

适用于一台 **Ubuntu 22.04** 云服务器（阿里云 ECS 等）。部署后通过服务器公网 IP 的 **80** 端口访问。

### 1. 服务器准备

- 系统：Ubuntu 22.04（推荐）  
- 安全组放行：  
  - `22`（SSH，建议只允许你自己的公网 IP）  
  - `80`（HTTP 网站）  
- 安装 Docker（国内若 `get.docker.com` 失败，用 apt）：

```bash
sudo apt update
sudo apt install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
docker --version
docker compose version
```

若只有旧版 compose：

```bash
sudo apt install -y docker-compose
docker-compose --version
```

国内拉取 Docker Hub 镜像较慢时，可配置镜像加速（`/etc/docker/daemon.json` 的 `registry-mirrors`），然后 `sudo systemctl restart docker`。

### 2. 克隆仓库

```bash
git clone https://github.com/JieSunSJ/zhiqu-city.git
cd zhiqu-city
```

若直连 GitHub 失败，可用镜像，例如：

```bash
git clone https://gitclone.com/github.com/JieSunSJ/zhiqu-city.git
cd zhiqu-city
```

### 3. 配置环境变量（不要提交真实密钥）

```bash
cp .env.example .env
nano .env
```

按需修改：

| 变量 | 说明 |
| --- | --- |
| `MYSQL_ROOT_PASSWORD` | 容器内 MySQL root 密码 |
| `REDIS_PASSWORD` | Redis 密码 |
| `OSS_ACCESS_KEY_ID` | 阿里云 AccessKey ID（可选；不配则无法上传图片） |
| `OSS_ACCESS_KEY_SECRET` | 阿里云 AccessKey Secret（可选） |
| `OSS_BUCKET` | Bucket 名称 |
| `OSS_URL_PREFIX` | Bucket 公网访问前缀 |

**注意：**

- 真实 Key 只写在服务器上的 `.env`，**不要**写进代码、不要 `git add .env`、不要发到聊天或 Issue。  
- 仓库已忽略 `.env`；示例文件 `.env.example` 中密钥为空。

### 4. 一键启动

```bash
docker compose up -d --build
```

（若命令不存在，改为 `docker-compose up -d --build`。）

首次构建较久（下载基础镜像、Maven 编译后端），请耐心等待。

查看状态：

```bash
docker compose ps
docker compose logs -f backend
```

正常时应看到四个服务：`zhiqu-mysql`、`zhiqu-redis`、`zhiqu-backend`、`zhiqu-frontend`（前端容器内含 Nginx，对外映射 80 端口）。

浏览器访问：

```text
http://你的服务器公网IP
```

### 5. 更新已部署的项目

本机改完代码并推送到 GitHub 后，在服务器上：

```bash
cd ~/zhiqu-city   # 以实际目录为准
git pull
docker compose up -d --build
```

只改 `.env`（例如 OSS）时：

```bash
docker compose up -d --force-recreate backend
```

---

## 服务说明

| 容器 | 作用 |
| --- | --- |
| `zhiqu-frontend` | Nginx：静态前端 + 将 `/api` 反代到后端 |
| `zhiqu-backend` | Spring Boot（容器内 8080，不对公网暴露） |
| `zhiqu-mysql` | MySQL，首次启动执行 `docker/mysql/init.sql` 建表 |
| `zhiqu-redis` | 点赞等缓存 |

对外只需开放 **80**；数据库与 Redis 仅 Docker 内网互通。

---

## 项目结构（简要）

```
zhiqu-city/
├── frontend/              # Vue 前端
├── backend/               # Maven 多模块后端
│   ├── zhiqusocial-common
│   ├── zhiqusocial-pojo
│   ├── zhiqusocial-mapper
│   ├── zhiqusocial-service
│   └── zhiqusocial-web
├── docker/mysql/init.sql  # Docker 首次初始化表结构
├── docker-compose.yml
├── .env.example           # 环境变量模板（无真实密钥）
└── DEPLOY.md              # 补充说明
```

---

## 本地开发（可选）

不经过 Docker、在本机跑时：

- 后端：配置本地 MySQL / Redis，启动 `zhiqusocial-web`（默认 `http://localhost:8080`）  
- 前端：`cd frontend && npm install && npm run dev`（默认 `http://localhost:3000`，代理 `/api`）  
- OSS：通过系统环境变量 `OSS_ACCESS_KEY_ID`、`OSS_ACCESS_KEY_SECRET` 注入，勿写入仓库  

---

## 功能概览

- 用户注册 / 登录（JWT）  
- 帖子：发布、图片、搜索、点赞（Redis + MySQL）、评论  
- 活动：创建、封面、报名 / 取消（防重复）  
- 个人中心：资料与头像  
- **管理端**（`/admin`）：数据概览、用户启用/禁用、帖子删除、活动审核（默认账号见下方）

### 管理端账号

服务首次启动会自动创建（若不存在）：

- 用户名：`admin`
- 密码：`123456`
- 登录前台后，头像菜单进入「管理后台」，或直接访问 `/admin`

> 生产环境请尽快修改默认密码。勿将 AccessKey 等密钥写入仓库。
