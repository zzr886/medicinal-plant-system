<template>
  <div class="edit-culture-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>{{ isEdit ? '编辑故事' : '添加故事' }}</h2>
          <el-button :icon="Back" @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="edit-form">
        <el-form-item label="故事标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入故事标题" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="来源" prop="source">
              <el-input v-model="form.source" placeholder="请输入故事来源" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联植物ID" prop="plantId">
              <el-input
                v-model="form.plantId"
                placeholder="输入关联植物ID（数字）"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="封面图片" prop="coverImage">
          <div class="image-upload">
            <el-upload
              :show-file-list="false"
              :http-request="handleImageUpload"
              :before-upload="beforeImageUpload"
              class="image-uploader"
            >
              <el-image v-if="form.coverImage" :src="form.coverImage" class="uploaded-image" fit="cover" />
              <div v-else class="upload-placeholder">
                <el-icon :size="40"><Plus /></el-icon>
                <span>点击上传封面</span>
              </div>
            </el-upload>
            <div v-if="uploading" class="upload-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>上传中...</span>
            </div>
            <div v-if="form.coverImage" class="image-tip">点击图片可更换</div>
          </div>
        </el-form-item>

        <el-form-item label="简介" prop="summary">
          <el-input
            v-model="form.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入故事简介"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="正文内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="10"
            placeholder="请输入故事正文内容，支持HTML格式"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '确认添加' }}
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Plus, Loading } from '@element-plus/icons-vue'
import { cultureAPI, uploadAPI } from '@/api'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const uploading = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  coverImage: '',
  summary: '',
  content: '',
  plantId: '',
  source: ''
})

const rules = ref({
  title: [{ required: true, message: '请输入故事标题', trigger: 'blur' }],
  plantId: [
    { required: true, message: '请输入关联植物ID', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!value || String(value).trim() === '') {
          callback(new Error('请输入关联植物ID'))
        } else if (isNaN(Number(value))) {
          callback(new Error('请输入有效的数字'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  summary: [{ required: true, message: '请输入故事简介', trigger: 'blur' }],
  content: [{ required: true, message: '请输入故事正文内容', trigger: 'blur' }]
})

const loadStoryData = async (id) => {
  try {
    const res = await cultureAPI.getStoryDetail(id)
    const data = res.data
    form.title = data.title || ''
    form.coverImage = data.coverImage || ''
    form.summary = data.summary || ''
    form.content = data.content || ''
    form.plantId = data.plantId != null ? String(data.plantId) : ''
    form.source = data.source || ''
  } catch (e) {
    console.error(e)
  }
}

const beforeImageUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG/GIF/WEBP 格式的图片')
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
  }
  return isImage && isLt10M
}

const handleImageUpload = async ({ file }) => {
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await uploadAPI.uploadImage(formData)
    form.coverImage = res.data
    ElMessage.success('图片上传成功')
  } catch (e) {
    console.error(e)
  } finally {
    uploading.value = false
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (!form.plantId || String(form.plantId).trim() === '') {
    ElMessage.error('请输入关联植物ID')
    return
  }

  submitting.value = true
  try {
    const submitData = {
      title: form.title,
      coverImage: form.coverImage,
      summary: form.summary,
      content: form.content,
      plantId: Number(form.plantId),
      source: form.source
    }
    if (isEdit.value) {
      await cultureAPI.updateStory(route.params.id, submitData)
      ElMessage.success('修改成功')
    } else {
      await cultureAPI.addStory(submitData)
      ElMessage.success('添加成功')
    }
    router.push('/admin/culture-manage')
  } catch (e) {
    console.error('提交失败', e)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (isEdit.value) {
    loadStoryData(route.params.id)
  }
})
</script>

<style scoped>
.edit-culture-page {
  min-height: calc(100vh - 200px);
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.edit-form {
  max-width: 800px;
}

.image-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.image-uploader {
  width: 200px;
  height: 150px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.3s;
}

.image-uploader:hover {
  border-color: #667eea;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #999;
  gap: 8px;
}

.upload-placeholder span {
  font-size: 14px;
}

.uploaded-image {
  width: 200px;
  height: 150px;
  display: block;
}

.upload-loading {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #667eea;
}

.image-tip {
  font-size: 12px;
  color: #999;
}
</style>
