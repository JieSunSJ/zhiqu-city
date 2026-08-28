<template>
  <div class="page-container">
    <div v-loading="loading">
      <template v-if="post">
        <el-page-header @back="$router.back()" class="back-header">
          <template #content>
            <span class="back-title">帖子详情</span>
          </template>
        </el-page-header>

        <el-card class="detail-card">
          <div class="detail-header">
            <div class="detail-author">
              <el-avatar :size="48" :src="post.avatar">
                {{ (post.nickname || '?')[0] }}
              </el-avatar>
              <div class="author-detail">
                <div class="author-name">{{ post.nickname || '匿名用户' }}</div>
                <div class="text-muted">
                  {{ post.city || '未知城市' }} · {{ formatTime(post.createTime) }}
                </div>
              </div>
            </div>
          </div>

          <h1 class="detail-title">{{ post.title }}</h1>
          <div class="detail-content">{{ post.content }}</div>

          <div v-if="images.length" class="detail-images">
            <el-image
              v-for="(img, idx) in images"
              :key="idx"
              :src="img"
              :preview-src-list="images"
              :initial-index="idx"
              fit="cover"
              class="detail-image"
              preview-teleported
            />
          </div>

          <div class="detail-meta">
            <span><el-icon><View /></el-icon> {{ post.viewCount }} 浏览</span>
            <span
              class="action-btn"
              :class="{ active: post.liked }"
              @click="handleLike"
            >
              <el-icon><HeartIcon :filled="!!post.liked" /></el-icon>
              {{ post.likeCount }} 点赞
            </span>
            <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }} 评论</span>
          </div>
        </el-card>

        <el-card class="comment-card">
          <div class="comment-title">评论 {{ post.commentCount || 0 }}</div>

          <div class="comment-editor">
            <el-input
              v-model="commentText"
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="说点什么吧..."
            />
            <el-button
              type="primary"
              class="comment-submit"
              :loading="submitting"
              :disabled="!commentText.trim()"
              @click="handleComment"
            >
              发表评论
            </el-button>
          </div>

          <div v-loading="commentLoading" class="comment-list">
            <el-empty v-if="!comments.length && !commentLoading" description="暂无评论，来抢沙发" />
            <div v-for="item in comments" :key="item.id" class="comment-item">
              <el-avatar :size="36" :src="item.avatar">
                {{ (item.nickname || '?')[0] }}
              </el-avatar>
              <div class="comment-body">
                <div class="comment-meta-row">
                  <span class="comment-name">{{ item.nickname || '匿名用户' }}</span>
                  <span class="text-muted">{{ formatTime(item.createTime) }}</span>
                </div>
                <div class="comment-content">{{ item.content }}</div>
                <el-button
                  v-if="canDelete(item)"
                  link
                  type="danger"
                  size="small"
                  @click="handleDeleteComment(item.id)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>

          <div v-if="commentTotal > comments.length" class="more-wrap">
            <el-button text type="primary" :loading="commentLoading" @click="loadMoreComments">
              加载更多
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
import { getPostDetail, toggleLike, getComments, addComment, deleteComment } from '@/api/post'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View, ChatDotRound } from '@element-plus/icons-vue'
import HeartIcon from '@/components/HeartIcon.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const post = ref(null)
const commentText = ref('')
const submitting = ref(false)
const comments = ref([])
const commentLoading = ref(false)
const commentPage = ref(1)
const commentTotal = ref(0)
const liking = ref(false)

const images = computed(() => {
  if (!post.value?.images) return []
  return post.value.images.split(',').map((s) => s.trim()).filter(Boolean)
})

onMounted(async () => {
  loading.value = true
  try {
    const res = await getPostDetail(route.params.id)
    post.value = res.data
    await loadComments(true)
  } catch {
    // handled
  } finally {
    loading.value = false
  }
})

async function loadComments(reset = false) {
  if (reset) {
    commentPage.value = 1
    comments.value = []
  }
  commentLoading.value = true
  try {
    const res = await getComments(route.params.id, {
      pageNum: commentPage.value,
      pageSize: 20
    })
    const records = res.data.records || []
    comments.value = reset ? records : [...comments.value, ...records]
    commentTotal.value = res.data.total || 0
  } catch {
    // handled
  } finally {
    commentLoading.value = false
  }
}

function loadMoreComments() {
  commentPage.value += 1
  loadComments(false)
}

async function handleLike() {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (liking.value) return
  liking.value = true
  try {
    const res = await toggleLike(route.params.id)
    post.value.liked = res.data.liked
    post.value.likeCount = res.data.likeCount
  } catch {
    // handled
  } finally {
    liking.value = false
  }
}

async function handleComment() {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const content = commentText.value.trim()
  if (!content) return

  submitting.value = true
  try {
    const res = await addComment(route.params.id, content)
    commentText.value = ''
    comments.value.unshift(res.data)
    commentTotal.value += 1
    post.value.commentCount = (post.value.commentCount || 0) + 1
    ElMessage.success('评论成功')
  } catch {
    // handled
  } finally {
    submitting.value = false
  }
}

function canDelete(item) {
  return userStore.userInfo && item.userId === userStore.userInfo.id
}

async function handleDeleteComment(id) {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '提示', { type: 'warning' })
    await deleteComment(id)
    comments.value = comments.value.filter((c) => c.id !== id)
    commentTotal.value = Math.max(commentTotal.value - 1, 0)
    post.value.commentCount = Math.max((post.value.commentCount || 1) - 1, 0)
    ElMessage.success('已删除')
  } catch {
    // cancel or handled
  }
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
  margin-bottom: 16px;
}

.detail-header {
  margin-bottom: 20px;
}

.detail-author {
  display: flex;
  align-items: center;
  gap: 14px;
}

.author-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--zq-ink);
}

.detail-title {
  font-family: var(--zq-font-display);
  font-size: 28px;
  margin-bottom: 16px;
  color: var(--zq-ink);
  line-height: 1.35;
}

.detail-content {
  font-size: 15px;
  line-height: 1.85;
  color: var(--zq-ink-soft);
  white-space: pre-wrap;
  word-break: break-all;
  margin-bottom: 16px;
}

.detail-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
}

.detail-image {
  width: 160px;
  height: 160px;
  border-radius: 14px;
  overflow: hidden;
}

.detail-meta {
  display: flex;
  gap: 28px;
  color: var(--zq-muted);
  font-size: 14px;
  padding-top: 20px;
  border-top: 1px solid var(--zq-line);
}

.detail-meta span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.action-btn {
  cursor: pointer;
  user-select: none;
  transition: color 0.2s, transform 0.2s;
}

.action-btn:hover,
.action-btn.active {
  color: #e11d48;
}

.action-btn:active {
  transform: scale(0.96);
}

.comment-card {
  padding: 8px;
}

.comment-title {
  font-family: var(--zq-font-display);
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  color: var(--zq-ink);
}

.comment-editor {
  margin-bottom: 20px;
}

.comment-submit {
  margin-top: 10px;
}

.comment-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid var(--zq-line);
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-meta-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.comment-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--zq-ink);
}

.comment-content {
  font-size: 14px;
  line-height: 1.65;
  color: var(--zq-ink-soft);
  white-space: pre-wrap;
  word-break: break-word;
  margin-bottom: 4px;
}

.more-wrap {
  display: flex;
  justify-content: center;
  padding-top: 12px;
}
</style>
