# Linux + Docker 部署（阿里云 ECS）

## 一、把 Windows 换成 Ubuntu（控制台操作，会清空系统盘）

1. 阿里云 ECS 控制台 → 你的实例 → **停止**实例（等状态变为已停止）
2. 更多 → **磁盘和镜像** → **更换操作系统**（或「更换系统盘 / 重装系统」）
3. 选择镜像：**Ubuntu 22.04 64 位**
4. 设置 **root / 自定义用户密码**（或密钥对），确认更换
5. 再 **启动** 实例
6. 安全组入方向建议：
   - **22**（SSH）：来源写成你的 IP，如 `223.67.105.124/32`
   - **80**（网站）：`0.0.0.0/0`
   - 可删除已无用的 **3389**（Windows 远程桌面）

本机连接（PowerShell / 终端）：

```bash
ssh root@47.99.106.71
```

（IP 以控制台为准；用户也可能是 `ubuntu`，视镜像而定。）

---

## 二、服务器安装 Docker

```bash
# Ubuntu 官方便捷脚本
curl -fsSL https://get.docker.com | sh
systemctl enable --now docker
docker compose version
```

---

## 三、拉取项目并启动

```bash
apt update && apt install -y git
git clone https://github.com/JieSunSJ/zhiqu-city.git
cd zhiqu-city

cp .env.example .env
# 用 nano 编辑 .env，填入 OSS 密钥（可选）和更强的数据库/Redis 密码
nano .env

docker compose up -d --build
```

首次构建后端镜像较慢（要下载 Maven 依赖），耐心等待。

查看状态：

```bash
docker compose ps
docker compose logs -f backend
```

浏览器访问：`http://你的公网IP`

---

## 四、常用命令

```bash
# 看日志
docker compose logs -f

# 改代码后重新部署
git pull
docker compose up -d --build

# 停止
docker compose down
```

---

## 说明

- 对外只暴露 **80**；MySQL / Redis / 8080 仅在 Docker 内网互通。
- 数据在 Docker volume 里，`down` 默认不删 volume；加 `-v` 会清空数据库。
- 上传图片需在 `.env` 配置有效的 `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET`。
