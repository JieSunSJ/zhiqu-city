<template>
  <div class="page-container">
    <h2 class="page-title">个人中心</h2>

    <el-card v-if="userStore.userInfo" class="profile-card">
      <div class="profile-header">
        <div class="avatar-wrap">
          <el-avatar :size="80" :src="form.avatar || userStore.userInfo.avatar">
            {{ (userStore.userInfo.nickname || userStore.userInfo.username || '?')[0] }}
          </el-avatar>
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :http-request="handleAvatarUpload"
            :before-upload="beforeUpload"
          >
            <el-button size="small" :loading="uploading">上传头像</el-button>
          </el-upload>
        </div>
        <div class="profile-basic">
          <h3>{{ userStore.userInfo.nickname || userStore.userInfo.username }}</h3>
          <p class="text-muted">@{{ userStore.userInfo.username }}</p>
          <p class="upload-tip">支持 jpg/png/gif/webp，不超过 10MB</p>
        </div>
      </div>

      <el-divider />

      <el-form
        ref="formRef"
        :model="form"
        label-width="80px"
        size="large"
        @submit.prevent="handleSave"
      >
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="设置昵称" maxlength="50" />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="绑定手机号" maxlength="20" />
        </el-form-item>

        <el-form-item label="城市">
          <CitySelect v-model="form.city" placeholder="选择所在城市" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="saving">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div v-else-if="!userStore.token" class="login-prompt">
      <el-empty description="请先登录">
        <el-button type="primary" @click="$router.push('/login')">去登录</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo } from '@/api/user'
import { uploadFile } from '@/api/file'
import CitySelect from '@/components/CitySelect.vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const saving = ref(false)
const uploading = ref(false)
const formRef = ref(null)

const form = reactive({
  nickname: '',
  phone: '',
  city: '',
  avatar: ''
})

onMounted(async () => {
  if (userStore.token && !userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  fillForm()
})

function fillForm() {
  if (!userStore.userInfo) return
  form.nickname = userStore.userInfo.nickname || ''
  form.phone = userStore.userInfo.phone || ''
  form.city = userStore.userInfo.city || ''
  form.avatar = userStore.userInfo.avatar || ''
}

function beforeUpload(file) {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  if (!isImage) {
    ElMessage.error('仅支持 jpg/png/gif/webp 图片')
    return false
  }
  if (file.size / 1024 / 1024 > 10) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

async function handleAvatarUpload(options) {
  uploading.value = true
  try {
    const res = await uploadFile(options.file, 'avatars')
    form.avatar = res.data.url
    // 上传后立即保存头像，顶部导航也能马上更新
    await updateUserInfo({ avatar: form.avatar })
    await userStore.fetchUserInfo()
    ElMessage.success('头像已更新')
    options.onSuccess(res)
  } catch (e) {
    options.onError(e)
  } finally {
    uploading.value = false
  }
}

async function handleSave() {
  saving.value = true
  try {
    await updateUserInfo({
      nickname: form.nickname || undefined,
      phone: form.phone || undefined,
      city: form.city || undefined,
      avatar: form.avatar || undefined
    })
    await userStore.fetchUserInfo()
    ElMessage.success('保存成功')
  } catch {
    // handled
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.page-title {
  font-family: var(--zq-font-display);
  font-size: 28px;
  margin-bottom: 20px;
  color: var(--zq-ink);
}

.profile-card {
  padding: 8px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 8px 0;
}

.avatar-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.profile-basic h3 {
  font-family: var(--zq-font-display);
  font-size: 22px;
  color: var(--zq-ink);
  margin-bottom: 4px;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: var(--zq-muted);
}

.login-prompt {
  padding: 60px 0;
}
</style>
