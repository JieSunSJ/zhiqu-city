<template>
  <el-container class="layout">
    <el-header class="layout-header">
      <div class="header-inner">
        <div class="header-left" @click="$router.push('/home')">
          <span class="logo-mark">趣</span>
          <div class="logo-text">
            <strong>志趣同城</strong>
            <span>同城兴趣社交</span>
          </div>
        </div>

        <nav class="header-nav">
          <button
            v-for="item in navItems"
            :key="item.path"
            class="nav-link"
            :class="{ active: isActive(item.path) }"
            @click="$router.push(item.path)"
          >
            {{ item.label }}
          </button>
        </nav>

        <div class="header-right">
          <el-dropdown v-if="userStore.userInfo" trigger="click">
            <span class="user-dropdown">
              <el-avatar :size="34" :src="userStore.userInfo.avatar">
                {{ (userStore.userInfo.nickname || userStore.userInfo.username || '?')[0] }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item
                  v-if="userStore.userInfo?.role === 1"
                  @click="$router.push('/admin')"
                >
                  管理后台
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button v-else type="primary" round @click="$router.push('/login')">
            登录 / 注册
          </el-button>
        </div>
      </div>
    </el-header>

    <el-main class="layout-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const navItems = [
  { path: '/home', label: '帖子' },
  { path: '/activities', label: '同城活动' },
  { path: '/post/create', label: '发布帖子' },
  { path: '/activity/create', label: '发布活动' }
]

const currentPath = computed(() => route.path)

function isActive(path) {
  if (path === '/home') return currentPath.value === '/home' || currentPath.value.startsWith('/post/')
  if (path === '/activities') {
    return currentPath.value === '/activities' || currentPath.value.startsWith('/activity/')
  }
  return currentPath.value === path
}

onMounted(() => {
  if (userStore.token && !userStore.userInfo) {
    userStore.fetchUserInfo()
  }
})

function handleLogout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: transparent;
}

.layout-header {
  height: 68px;
  padding: 0;
  background: rgba(255, 255, 255, 0.92);
  border-bottom: 1px solid var(--zq-line);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1120px;
  height: 100%;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-mark {
  width: 40px;
  height: 40px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-family: var(--zq-font-display);
  font-weight: 700;
  color: #fff;
  background: linear-gradient(145deg, #14b8a6, #0f766e 55%, #ea580c);
  box-shadow: 0 8px 18px rgba(15, 118, 110, 0.28);
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.logo-text strong {
  font-family: var(--zq-font-display);
  font-size: 18px;
  color: var(--zq-ink);
}

.logo-text span {
  font-size: 11px;
  color: var(--zq-muted);
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-left: 12px;
  flex: 1;
  min-width: 0;
  overflow-x: auto;
}

.nav-link {
  border: none;
  background: transparent;
  color: var(--zq-ink-soft);
  font-size: 14px;
  font-weight: 500;
  padding: 8px 12px;
  border-radius: 999px;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.2s, color 0.2s;
}

.nav-link:hover {
  color: var(--zq-brand-deep);
  background: rgba(15, 118, 110, 0.08);
}

.nav-link.active {
  color: var(--zq-brand-deep);
  background: var(--zq-brand-soft);
  font-weight: 600;
}

.header-right {
  margin-left: auto;
  flex-shrink: 0;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--zq-line);
  background: rgba(255, 255, 255, 0.8);
  transition: border-color 0.2s, background 0.2s;
}

.user-dropdown:hover {
  border-color: rgba(15, 118, 110, 0.3);
  background: #fff;
}

.username {
  font-size: 14px;
  color: var(--zq-ink);
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.layout-main {
  min-height: calc(100vh - 68px);
  padding: 0;
  background: transparent;
}

@media (max-width: 860px) {
  .logo-text span {
    display: none;
  }

  .username {
    display: none;
  }
}
</style>
