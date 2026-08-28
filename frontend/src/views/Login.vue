<template>
  <div class="login-page">
    <div class="login-stage">
      <section class="brand-panel">
        <div class="brand-badge">志趣同城</div>
        <h1>在同城，找到<br />真正合拍的人</h1>
        <p>徒步、摄影、球局、读书会……按兴趣发帖，约一场说走就走的活动。</p>
        <ul>
          <li>同城兴趣帖子</li>
          <li>线下活动报名</li>
          <li>一键上传影像</li>
        </ul>
      </section>

      <section class="login-card">
        <h2>{{ activeTab === 'login' ? '欢迎回来' : '创建账号' }}</h2>
        <p class="login-subtitle">发现同城精彩，遇见志同道合</p>

        <el-tabs v-model="activeTab" class="login-tabs">
          <el-tab-pane label="登录" name="login" />
          <el-tab-pane label="注册" name="register" />
        </el-tabs>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="0"
          size="large"
          @submit.prevent="handleSubmit"
        >
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <template v-if="activeTab === 'register'">
            <el-form-item prop="nickname">
              <el-input v-model="form.nickname" placeholder="昵称（选填）" :prefix-icon="UserFilled" />
            </el-form-item>
            <el-form-item prop="city">
              <CitySelect v-model="form.city" placeholder="所在城市（选填）" />
            </el-form-item>
          </template>

          <el-form-item>
            <el-button type="primary" native-type="submit" :loading="loading" class="submit-btn" round>
              {{ activeTab === 'login' ? '登录' : '注册' }}
            </el-button>
          </el-form-item>
        </el-form>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login, register } from '@/api/auth'
import CitySelect from '@/components/CitySelect.vue'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('login')
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  city: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ]
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const api = activeTab.value === 'login' ? login : register
    const res = await api({
      username: form.username,
      password: form.password,
      nickname: activeTab.value === 'register' ? form.nickname : undefined,
      city: activeTab.value === 'register' ? form.city : undefined
    })
    userStore.setToken(res.data.token)
    await userStore.fetchUserInfo()
    ElMessage.success(activeTab.value === 'login' ? '登录成功' : '注册成功')
    router.push('/home')
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 28px 16px;
  background:
    radial-gradient(900px 420px at 12% 18%, rgba(20, 184, 166, 0.35), transparent 55%),
    radial-gradient(700px 380px at 88% 82%, rgba(234, 88, 12, 0.22), transparent 50%),
    linear-gradient(145deg, #042f2e 0%, #0f766e 48%, #115e59 100%);
}

.login-stage {
  width: min(980px, 100%);
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 0;
  overflow: hidden;
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.1);
  box-shadow: 0 30px 80px rgba(2, 44, 34, 0.35);
}

.brand-panel {
  padding: 48px 40px;
  color: #ecfeff;
  background:
    linear-gradient(160deg, rgba(15, 118, 110, 0.35), rgba(4, 47, 46, 0.2));
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  font-family: var(--zq-font-display);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
  margin-bottom: 22px;
}

.brand-panel h1 {
  font-family: var(--zq-font-display);
  font-size: clamp(28px, 4vw, 40px);
  line-height: 1.2;
  margin-bottom: 14px;
  font-weight: 700;
}

.brand-panel p {
  color: rgba(236, 254, 255, 0.82);
  line-height: 1.7;
  margin-bottom: 28px;
  max-width: 34ch;
}

.brand-panel ul {
  list-style: none;
  display: grid;
  gap: 10px;
}

.brand-panel li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: rgba(236, 254, 255, 0.9);
}

.brand-panel li::before {
  content: '';
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #fb923c;
  box-shadow: 0 0 0 4px rgba(251, 146, 60, 0.2);
}

.login-card {
  padding: 40px 36px;
  background: rgba(255, 255, 255, 0.96);
}

.login-card h2 {
  font-family: var(--zq-font-display);
  font-size: 28px;
  color: var(--zq-ink);
  margin-bottom: 6px;
}

.login-subtitle {
  color: var(--zq-muted);
  font-size: 14px;
  margin-bottom: 20px;
}

.login-tabs {
  margin-bottom: 8px;
}

.login-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.login-tabs :deep(.el-tabs__nav) {
  width: 100%;
  display: flex;
}

.login-tabs :deep(.el-tabs__item) {
  flex: 1;
  text-align: center;
  font-size: 15px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
}

@media (max-width: 860px) {
  .login-stage {
    grid-template-columns: 1fr;
  }

  .brand-panel {
    padding: 28px 24px 20px;
  }

  .brand-panel h1 {
    font-size: 28px;
  }

  .brand-panel ul {
    display: none;
  }

  .login-card {
    padding: 28px 22px 30px;
  }
}
</style>
