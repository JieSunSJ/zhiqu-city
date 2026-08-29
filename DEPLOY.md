# 部署补充说明

主流程请直接看根目录 [README.md](./README.md) 中的「从 GitHub 拉取并部署」。

## 常见问题

### GitHub clone 失败

可改用镜像，例如：

```bash
git clone https://gitclone.com/github.com/JieSunSJ/zhiqu-city.git
```

### Docker Hub 拉镜像失败

配置 `/etc/docker/daemon.json` 的 `registry-mirrors` 后执行：

```bash
sudo systemctl daemon-reload
sudo systemctl restart docker
```

也可在阿里云「容器镜像服务」控制台获取个人镜像加速器地址。

### 改了 `.env` 但 OSS 不生效

```bash
cd ~/zhiqu-city
docker compose up -d --force-recreate backend
# 检查变量是否注入（只看长度，不要打印完整密钥）
docker compose exec backend sh -c 'echo ID_LEN=${#OSS_ACCESS_KEY_ID}; echo SECRET_LEN=${#OSS_ACCESS_KEY_SECRET}'
```

### 清空数据重新初始化（会丢库）

```bash
docker compose down -v
docker compose up -d --build
```

## 安全提醒

- 切勿将 AccessKey、数据库密码提交到 Git 或发到公开聊天。  
- `.env` 仅保留在服务器本地；轮换密钥后同步更新 `.env` 并重建 backend 容器。
