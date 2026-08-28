<template>
  <div class="page-container">
    <div v-loading="loading">
      <template v-if="activity">
        <el-page-header @back="$router.back()" class="back-header">
          <template #content>
            <span class="back-title">活动详情</span>
          </template>
        </el-page-header>

        <el-card class="detail-card">
          <div class="activity-header">
            <h1 class="activity-title">{{ activity.title }}</h1>
            <el-tag :type="statusType(activity.status)" size="large">
              {{ statusText(activity.status) }}
            </el-tag>
          </div>

          <el-image
            v-if="activity.coverImage"
            :src="activity.coverImage"
            :preview-src-list="[activity.coverImage]"
            fit="cover"
            class="cover-image"
            preview-teleported
          />

          <p class="activity-desc">{{ activity.description }}</p>

          <div class="info-grid">
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <div>
                <div class="info-label">活动地点</div>
                <div class="info-value">{{ activity.city }} · {{ activity.address }}</div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><Clock /></el-icon>
              <div>
                <div class="info-label">活动时间</div>
                <div class="info-value">
                  {{ formatTime(activity.startTime) }}
                  <br />至 {{ formatTime(activity.endTime) }}
                </div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><User /></el-icon>
              <div>
                <div class="info-label">参与人数</div>
                <div class="info-value">
                  {{ activity.currentParticipants }}人
                  <template v-if="activity.maxParticipants">/ {{ activity.maxParticipants }}人</template>
                </div>
              </div>
            </div>
            <div class="info-item">
              <el-icon><Avatar /></el-icon>
              <div>
                <div class="info-label">组织者</div>
                <div class="info-value">{{ activity.organizerName || '未知' }}</div>
              </div>
            </div>
          </div>

          <div class="join-section">
            <template v-if="activity.status === 1">
              <el-button
                v-if="!activity.joined"
                type="primary"
                size="large"
                :loading="joining"
                :disabled="joining || isFull"
                @click="handleJoin"
              >
                {{ isFull ? '活动已满员' : '立即报名参加' }}
              </el-button>
              <el-button
                v-else
                type="warning"
                plain
                size="large"
                :loading="joining"
                @click="handleCancel"
              >
                取消报名
              </el-button>
            </template>
            <el-button v-else type="info" size="large" disabled>
              活动已结束
            </el-button>
          </div>
        </el-card>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getActivityDetail, joinActivity, cancelJoinActivity } from '@/api/activity'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Clock, User, Avatar } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const joining = ref(false)
const activity = ref(null)

const isFull = computed(() => {
  if (!activity.value?.maxParticipants) return false
  return activity.value.currentParticipants >= activity.value.maxParticipants
})

onMounted(loadDetail)

async function loadDetail() {
  loading.value = true
  try {
    const res = await getActivityDetail(route.params.id)
    activity.value = res.data
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleJoin() {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (joining.value) return
  joining.value = true
  try {
    await joinActivity(activity.value.id)
    ElMessage.success('报名成功')
    activity.value.joined = true
    activity.value.currentParticipants = (activity.value.currentParticipants || 0) + 1
  } catch {
    // handled by interceptor
  } finally {
    joining.value = false
  }
}

async function handleCancel() {
  if (joining.value) return
  try {
    await ElMessageBox.confirm('确定取消报名吗？', '提示', { type: 'warning' })
  } catch {
    return
  }
  joining.value = true
  try {
    await cancelJoinActivity(activity.value.id)
    ElMessage.success('已取消报名')
    activity.value.joined = false
    activity.value.currentParticipants = Math.max((activity.value.currentParticipants || 1) - 1, 0)
  } catch {
    // handled
  } finally {
    joining.value = false
  }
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
.back-header {
  margin-bottom: 20px;
}

.back-title {
  font-size: 16px;
  color: var(--zq-ink);
  font-family: var(--zq-font-display);
}

.detail-card {
  padding: 8px;
}

.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.activity-title {
  font-family: var(--zq-font-display);
  font-size: 28px;
  color: var(--zq-ink);
  line-height: 1.3;
}

.cover-image {
  width: 100%;
  max-height: 380px;
  border-radius: 16px;
  margin-bottom: 20px;
  overflow: hidden;
}

.activity-desc {
  font-size: 15px;
  line-height: 1.85;
  color: var(--zq-ink-soft);
  white-space: pre-wrap;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--zq-line);
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-bottom: 24px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px;
  background: linear-gradient(135deg, rgba(204, 251, 241, 0.55), rgba(255, 237, 213, 0.35));
  border-radius: 14px;
}

.info-item .el-icon {
  margin-top: 2px;
  font-size: 18px;
  color: var(--zq-brand);
}

.info-label {
  font-size: 12px;
  color: var(--zq-muted);
  margin-bottom: 4px;
}

.info-value {
  font-size: 14px;
  color: var(--zq-ink);
  line-height: 1.5;
  font-weight: 500;
}

.join-section {
  text-align: center;
  padding-top: 8px;
}

.join-section .el-button {
  width: 240px;
}

@media (max-width: 640px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
