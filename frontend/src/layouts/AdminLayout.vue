<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-aside">
      <div class="brand" @click="$router.push('/admin')">
        <span class="mark">管</span>
        <div>
          <strong>志趣管理端</strong>
          <p>内容与用户治理</p>
        </div>
      </div>
      <el-menu :default-active="route.path" router>
        <el-menu-item index="/admin">概览</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/posts">帖子管理</el-menu-item>
        <el-menu-item index="/admin/activities">活动审核</el-menu-item>
      </el-menu>
      <div class="aside-foot">
        <el-button text type="primary" @click="$router.push('/home')">返回前台</el-button>
      </div>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <h2>{{ title }}</h2>
        <div class="header-right">
          <span>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
          <el-button size="small" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const titleMap = {
  '/admin': '数据概览',
  '/admin/users': '用户管理',
  '/admin/posts': '帖子管理',
  '/admin/activities': '活动审核'
}

const title = computed(() => titleMap[route.path] || '管理端')

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  background: #f3f4f6;
}

.admin-aside {
  background: #0f766e;
  color: #ecfdf5;
  display: flex;
  flex-direction: column;
}

.brand {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 22px 18px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}

.mark {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: #fb923c;
  color: #fff;
  font-weight: 700;
}

.brand strong {
  display: block;
  font-size: 16px;
}

.brand p {
  margin: 2px 0 0;
  font-size: 12px;
  opacity: 0.75;
}

.admin-aside :deep(.el-menu) {
  border-right: none;
  background: transparent;
  flex: 1;
  padding: 12px 8px;
}

.admin-aside :deep(.el-menu-item) {
  color: rgba(236, 253, 245, 0.88);
  border-radius: 10px;
  margin-bottom: 4px;
}

.admin-aside :deep(.el-menu-item:hover),
.admin-aside :deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.14);
  color: #fff;
}

.aside-foot {
  padding: 16px;
}

.aside-foot :deep(.el-button) {
  color: #ecfdf5;
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  height: 64px;
}

.admin-header h2 {
  margin: 0;
  font-size: 20px;
  color: #111827;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #4b5563;
}

.admin-main {
  padding: 20px;
}
</style>
