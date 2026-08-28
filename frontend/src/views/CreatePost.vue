<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" class="back-header">
      <template #content>
        <span class="back-title">发布帖子</span>
      </template>
    </el-page-header>

    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        size="large"
        @submit.prevent="handleSubmit"
      >
        <el-form-item prop="title">
          <el-input v-model="form.title" placeholder="请输入帖子标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item prop="city">
          <CitySelect v-model="form.city" placeholder="选择所在城市" />
        </el-form-item>

        <el-form-item prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="分享你的想法..."
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-upload
            v-model:file-list="fileList"
            action="#"
            list-type="picture-card"
            :auto-upload="true"
            :limit="9"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :http-request="handleUpload"
            :on-remove="handleRemove"
            :on-exceed="() => ElMessage.warning('最多上传9张图片')"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg/png/gif/webp，单张不超过 10MB，最多 9 张</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" class="submit-btn">
            发布帖子
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createPost } from '@/api/post'
import { uploadFile } from '@/api/file'
import CitySelect from '@/components/CitySelect.vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const formRef = ref(null)
const fileList = ref([])
const imageUrls = ref([])

const form = reactive({
  title: '',
  city: '',
  content: ''
})

const rules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度2-100位', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字', trigger: 'blur' }
  ]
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

async function handleUpload(options) {
  try {
    const res = await uploadFile(options.file, 'posts')
    const url = res.data.url
    imageUrls.value.push(url)
    options.onSuccess(res)
  } catch (e) {
    options.onError(e)
  }
}

function handleRemove(file) {
  const url = file.response?.data?.url || file.url
  if (url) {
    imageUrls.value = imageUrls.value.filter((u) => u !== url)
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await createPost({
      title: form.title,
      content: form.content,
      city: form.city || undefined,
      images: imageUrls.value.length ? imageUrls.value.join(',') : undefined
    })
    ElMessage.success('发布成功')
    router.push(`/post/${res.data.id}`)
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.back-header {
  margin-bottom: 20px;
}

.back-title {
  font-size: 18px;
  color: var(--zq-ink);
  font-family: var(--zq-font-display);
}

.submit-btn {
  width: 100%;
  height: 44px;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: var(--zq-muted);
}
</style>
