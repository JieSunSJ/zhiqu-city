<template>
  <div class="page-container">
    <div class="home-header">
      <div>
        <p class="eyebrow">Local Meetup</p>
        <h2>同城活动</h2>
        <p class="header-desc">约一场说走就走的线下相遇</p>
      </div>
      <el-button type="primary" round @click="$router.push('/activity/create')">
        <el-icon><Plus /></el-icon> 创建活动
      </el-button>
    </div>

    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索活动标题、描述、地址..."
        clearable
        class="keyword-input"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <CitySelect
        v-model="cityFilter"
        placeholder="选择城市"
        width="160px"
        @change="handleSearch"
      />

      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <div v-loading="loading">
      <div v-if="activities.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无活动，快来创建第一个吧" />
      </div>

      <el-card
        v-for="activity in activities"
        :key="activity.id"
        class="card-item activity-card"
        shadow="hover"
        @click="$router.push(`/activity/${activity.id}`)"
      >
        <div class="activity-body">
          <el-image
            v-if="activity.coverImage"
            :src="activity.coverImage"
            fit="cover"
            class="activity-cover"
            lazy
            @click.stop
          />
          <div class="activity-main">
            <div class="activity-top">
              <div class="activity-info">
                <h3 class="activity-title">{{ activity.title }}</h3>
                <p class="activity-desc ellipsis-2">{{ activity.description }}</p>
              </div>
              <el-tag :type="statusType(activity.status)" size="small">
                {{ statusText(activity.status) }}
              </el-tag>
            </div>

            <div class="activity-details">
              <div class="detail-item">
                <el-icon><Location /></el-icon>
                <span>{{ activity.city }} · {{ activity.address }}</span>
              </div>
              <div class="detail-item">
                <el-icon><Clock /></el-icon>
                <span>{{ formatTime(activity.startTime) }} - {{ formatTime(activity.endTime) }}</span>
              </div>
              <div class="detail-item">
                <el-icon><User /></el-icon>
                <span>
                  {{ activity.currentParticipants }}人参加
                  <template v-if="activity.maxParticipants">/ {{ activity.maxParticipants }}人</template>
                </span>
              </div>
            </div>

            <div class="activity-footer">
              <span class="text-muted">{{ activity.organizerName || '匿名' }} 组织</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="loadActivities"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getActivityList } from '@/api/activity'
import CitySelect from '@/components/CitySelect.vue'
import { Location, Clock, User, Plus, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const activities = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const cityFilter = ref('')
const keyword = ref('')

onMounted(() => {
  loadActivities()
})

async function loadActivities() {
  loading.value = true
  try {
    const res = await getActivityList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      city: cityFilter.value || undefined,
      keyword: keyword.value.trim() || undefined
    })
    activities.value = res.data.records
    total.value = res.data.total
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadActivities()
}

function handleReset() {
  keyword.value = ''
  cityFilter.value = ''
  pageNum.value = 1
  loadActivities()
}

function statusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }
  return map[status] || 'info'
}

function statusText(status) {
  const map = { 0: '待审核', 1: '进行中', 2: '已结束', 3: '已取消' }
  return map[status] || '未知'
}

function formatTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.home-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.eyebrow {
  font-family: var(--zq-font-display);
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--zq-accent);
  margin-bottom: 6px;
}

.home-header h2 {
  font-size: 30px;
  color: var(--zq-ink);
  line-height: 1.15;
}

.header-desc {
  margin-top: 6px;
  color: var(--zq-muted);
  font-size: 14px;
}

.activity-card {
  padding: 4px;
}

.activity-body {
  display: flex;
  gap: 14px;
}

.activity-cover {
  width: 128px;
  height: 128px;
  flex-shrink: 0;
  border-radius: 14px;
  overflow: hidden;
}

.activity-main {
  flex: 1;
  min-width: 0;
}

.activity-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;
}

.activity-info {
  flex: 1;
  margin-right: 12px;
}

.activity-title {
  font-family: var(--zq-font-display);
  font-size: 18px;
  margin-bottom: 6px;
  color: var(--zq-ink);
}

.activity-desc {
  color: var(--zq-ink-soft);
  font-size: 14px;
  line-height: 1.65;
}

.activity-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
  padding: 12px;
  background: linear-gradient(135deg, rgba(204, 251, 241, 0.55), rgba(255, 237, 213, 0.4));
  border-radius: 12px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--zq-ink-soft);
}

.activity-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.empty-state {
  padding: 60px 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-bottom: 20px;
}

@media (max-width: 640px) {
  .activity-body {
    flex-direction: column;
  }

  .activity-cover {
    width: 100%;
    height: 180px;
  }
}
</style>
