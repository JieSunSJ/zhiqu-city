<template>
  <div class="page-container">
    <el-page-header @back="$router.back()" class="back-header">
      <template #content>
        <span class="back-title">发布活动</span>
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
          <el-input v-model="form.title" placeholder="活动标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item prop="city">
          <CitySelect v-model="form.city" placeholder="选择活动城市" />
        </el-form-item>

        <el-form-item prop="address">
          <el-input v-model="form.address" placeholder="详细地址" :prefix-icon="Location" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="开始时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="结束时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item prop="maxParticipants">
          <el-input-number
            v-model="form.maxParticipants"
            :min="1"
            :max="99999"
            placeholder="最大参与人数（留空不限）"
            style="width: 100%"
            controls-position="right"
          />
        </el-form-item>

        <el-form-item prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="活动描述..."
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="" prop="coverImage">
          <div class="cover-label">活动封面</div>
          <el-upload
            v-model:file-list="fileList"
            action="#"
            list-type="picture-card"
            :auto-upload="true"
            :limit="1"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :http-request="handleUpload"
            :on-remove="handleRemove"
            :on-exceed="() => ElMessage.warning('只能上传1张封面图')"
            :before-upload="beforeUpload"
            :class="{ 'hide-upload': fileList.length >= 1 }"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持 jpg/png/gif/webp，不超过 10MB</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" class="submit-btn">
            发布活动
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createActivity } from '@/api/activity'
import { uploadFile } from '@/api/file'
import CitySelect from '@/components/CitySelect.vue'
import { ElMessage } from 'element-plus'
import { Location, Plus } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const formRef = ref(null)
const fileList = ref([])

const form = reactive({
  title: '',
  description: '',
  city: '',
  address: '',
  startTime: '',
  endTime: '',
  maxParticipants: undefined,
  coverImage: ''
})

const rules = {
  title: [
    { required: true, message: '请输入活动标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度2-100位', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入活动描述', trigger: 'blur' },
    { min: 10, message: '描述至少10个字', trigger: 'blur' }
  ],
  city: [
    { required: true, message: '请输入活动城市', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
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
    const res = await uploadFile(options.file, 'activities')
    form.coverImage = res.data.url
    options.onSuccess(res)
  } catch (e) {
    options.onError(e)
  }
}

function handleRemove() {
  form.coverImage = ''
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (new Date(form.startTime) >= new Date(form.endTime)) {
    ElMessage.error('结束时间必须晚于开始时间')
    return
  }

  loading.value = true
  try {
    const res = await createActivity({
      title: form.title,
      description: form.description,
      city: form.city,
      address: form.address,
      // 兼容后端 LocalDateTime：空格或 T 均可，这里统一转成空格格式
      startTime: form.startTime,
      endTime: form.endTime,
      maxParticipants: form.maxParticipants || null,
      coverImage: form.coverImage || undefined
    })
    ElMessage.success('活动发布成功')
    router.push(`/activity/${res.data.id}`)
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

.cover-label {
  width: 100%;
  margin-bottom: 8px;
  font-size: 14px;
  color: var(--zq-ink-soft);
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: var(--zq-muted);
}

.submit-btn {
  width: 100%;
  height: 44px;
}

.hide-upload :deep(.el-upload--picture-card) {
  display: none;
}
</style>
