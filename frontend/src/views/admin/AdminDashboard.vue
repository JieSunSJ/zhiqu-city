<template>
  <div v-loading="loading" class="dashboard">
    <el-row :gutter="16">
      <el-col :xs="12" :sm="8" :md="4" v-for="item in cards" :key="item.label">
        <div class="stat-card">
          <p>{{ item.label }}</p>
          <strong>{{ item.value }}</strong>
        </div>
      </el-col>
    </el-row>
    <el-alert
      class="tip"
      type="info"
      :closable="false"
      title="新创建的活动默认为「待审核」，请在「活动审核」中通过后才会在前台展示。"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAdminDashboard } from '@/api/admin'

const loading = ref(false)
const data = ref({
  userCount: 0,
  postCount: 0,
  activityCount: 0,
  commentCount: 0,
  pendingActivityCount: 0
})

const cards = computed(() => [
  { label: '用户数', value: data.value.userCount },
  { label: '帖子数', value: data.value.postCount },
  { label: '活动数', value: data.value.activityCount },
  { label: '评论数', value: data.value.commentCount },
  { label: '待审核活动', value: data.value.pendingActivityCount }
])

onMounted(async () => {
  loading.value = true
  try {
    const res = await getAdminDashboard()
    data.value = res.data || data.value
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 14px;
  padding: 18px 16px;
  margin-bottom: 16px;
  border: 1px solid #e5e7eb;
}

.stat-card p {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
}

.stat-card strong {
  display: block;
  margin-top: 8px;
  font-size: 28px;
  color: #0f766e;
}

.tip {
  margin-top: 8px;
}
</style>
