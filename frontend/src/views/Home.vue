<template>
  <div class="page-container">
    <div class="home-header">
      <div>
        <p class="eyebrow">City Feed</p>
        <h2>帖子</h2>
        <p class="header-desc">看看同城正在发生什么</p>
      </div>
      <el-button type="primary" round @click="$router.push('/post/create')">去发帖</el-button>
    </div>

    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索帖子标题、内容..."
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

    <div v-loading="loading" class="post-list">
      <div v-if="posts.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无帖子，快来发布第一条吧" />
      </div>

      <el-card
        v-for="post in posts"
        :key="post.id"
        class="card-item post-card"
        shadow="hover"
        @click="$router.push(`/post/${post.id}`)"
      >
        <div class="post-card-header">
          <div class="post-author">
            <el-avatar :size="40" :src="post.avatar">
              {{ (post.nickname || '?')[0] }}
            </el-avatar>
            <div class="author-info">
              <div class="author-name">{{ post.nickname || '匿名用户' }}</div>
              <div class="text-muted">{{ formatTime(post.createTime) }}</div>
            </div>
          </div>
          <el-tag v-if="post.city" size="small" type="info">{{ post.city }}</el-tag>
        </div>

        <h3 class="post-title">{{ post.title }}</h3>
        <p class="post-content ellipsis-2">{{ post.content }}</p>

        <div v-if="getImages(post).length" class="post-images" @click.stop>
          <el-image
            v-for="(img, idx) in getImages(post).slice(0, 3)"
            :key="idx"
            :src="img"
            :preview-src-list="getImages(post)"
            :initial-index="idx"
            fit="cover"
            class="post-image"
            preview-teleported
            lazy
          />
        </div>

        <div class="post-meta">
          <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
          <span class="like-meta">
            <el-icon><HeartIcon /></el-icon>
            {{ post.likeCount || 0 }}
          </span>
          <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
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
        @current-change="loadPosts"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPostList } from '@/api/post'
import CitySelect from '@/components/CitySelect.vue'
import HeartIcon from '@/components/HeartIcon.vue'
import { View, ChatDotRound, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const posts = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const cityFilter = ref('')
const keyword = ref('')

onMounted(() => {
  loadPosts()
})

async function loadPosts() {
  loading.value = true
  try {
    const res = await getPostList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      city: cityFilter.value || undefined,
      keyword: keyword.value.trim() || undefined
    })
    posts.value = (res.data.records || []).map((p) => ({
      ...p,
      _images: parseImages(p.images)
    }))
    total.value = res.data.total
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadPosts()
}

function handleReset() {
  keyword.value = ''
  cityFilter.value = ''
  pageNum.value = 1
  loadPosts()
}

function parseImages(images) {
  if (!images) return []
  return images.split(',').map((s) => s.trim()).filter(Boolean)
}

function getImages(post) {
  return post._images || []
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  return d.toLocaleDateString('zh-CN')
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

.post-card {
  padding: 4px;
}

.post-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.post-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--zq-ink);
}

.post-title {
  font-family: var(--zq-font-display);
  font-size: 18px;
  margin-bottom: 8px;
  color: var(--zq-ink);
  line-height: 1.4;
}

.post-content {
  color: var(--zq-ink-soft);
  font-size: 14px;
  line-height: 1.7;
  margin-bottom: 12px;
}

.post-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.post-image {
  width: 96px;
  height: 96px;
  border-radius: 12px;
  overflow: hidden;
}

.post-meta {
  display: flex;
  gap: 22px;
  color: var(--zq-muted);
  font-size: 13px;
}

.post-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.like-meta {
  color: #e11d48;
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
</style>
