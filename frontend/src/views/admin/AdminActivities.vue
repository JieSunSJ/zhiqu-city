<template>
  <div class="panel">
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索标题/城市/地址"
        clearable
        style="width: 240px"
        @keyup.enter="load"
        @clear="load"
      />
      <el-select v-model="status" clearable placeholder="状态" style="width: 140px" @change="onFilter">
        <el-option label="待审核" :value="0" />
        <el-option label="进行中" :value="1" />
        <el-option label="已结束" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
      <el-table-column prop="organizerName" label="发起人" width="110" />
      <el-table-column prop="city" label="城市" width="90" />
      <el-table-column label="人数" width="100">
        <template #default="{ row }">
          {{ row.currentParticipants || 0 }}{{ row.maxParticipants ? ` / ${row.maxParticipants}` : '' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160" />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="success" @click="setStatus(row, 1)">通过</el-button>
          <el-button v-if="row.status === 0" link type="warning" @click="setStatus(row, 3)">拒绝</el-button>
          <el-button v-if="row.status === 1" link type="info" @click="setStatus(row, 2)">结束</el-button>
          <el-button v-if="row.status === 1" link type="warning" @click="setStatus(row, 3)">取消</el-button>
          <el-button link type="primary" @click="$router.push(`/activity/${row.id}`)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAdminActivities, updateActivityStatus } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const keyword = ref('')
const status = ref()
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

function statusText(s) {
  return { 0: '待审核', 1: '进行中', 2: '已结束', 3: '已取消' }[s] || '未知'
}

function statusType(s) {
  return { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminActivities({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: status.value === undefined || status.value === null || status.value === '' ? undefined : status.value,
      keyword: keyword.value.trim() || undefined
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function onFilter() {
  pageNum.value = 1
  load()
}

async function setStatus(row, next) {
  const action = { 1: '通过并上架', 2: '结束', 3: '取消/拒绝' }[next] || '更新'
  await ElMessageBox.confirm(`确定「${action}」活动「${row.title}」？`, '提示', { type: 'warning' })
  await updateActivityStatus(row.id, next)
  ElMessage.success('已更新')
  load()
}

onMounted(load)
</script>

<style scoped>
.panel {
  background: #fff;
  border-radius: 14px;
  padding: 16px;
  border: 1px solid #e5e7eb;
}

.toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
