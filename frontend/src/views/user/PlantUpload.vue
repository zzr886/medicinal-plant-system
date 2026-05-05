<template>
  <div class="upload-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>上传植物</h2>
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="upload-tabs">
        <el-tab-pane label="植物信息" name="plant">
          <el-form ref="plantFormRef" :model="plantForm" :rules="plantRules" label-width="120px" class="upload-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="植物名称" prop="name">
                  <el-input v-model="plantForm.name" placeholder="请输入植物名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="学名" prop="latinName">
                  <el-input v-model="plantForm.latinName" placeholder="请输入学名" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="别名" prop="alias">
                  <el-input v-model="plantForm.alias" placeholder="请输入别名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="分类" prop="categoryId">
                  <el-select v-model="plantForm.categoryId" placeholder="请选择分类" style="width: 100%">
                    <el-option
                      v-for="cat in categories"
                      :key="cat.id"
                      :label="cat.name"
                      :value="cat.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="植物图片" prop="image">
              <div class="image-upload">
                <el-upload
                  :show-file-list="false"
                  :http-request="handleImageUpload"
                  :before-upload="beforeImageUpload"
                  class="image-uploader"
                >
                  <el-image v-if="plantForm.image" :src="plantForm.image" class="uploaded-image" fit="cover" />
                  <div v-else class="upload-placeholder">
                    <el-icon :size="40"><Plus /></el-icon>
                    <span>点击上传图片</span>
                  </div>
                </el-upload>
                <div v-if="uploading" class="upload-loading">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  <span>上传中...</span>
                </div>
              </div>
            </el-form-item>

            <el-form-item label="形态特征" prop="morphology">
              <el-input v-model="plantForm.morphology" type="textarea" :rows="4" placeholder="请描述植物的形态特征" />
            </el-form-item>

            <el-form-item label="药用部位" prop="medicinalParts">
              <el-input v-model="plantForm.medicinalParts" type="textarea" :rows="3" placeholder="请描述药用部位" />
            </el-form-item>

            <el-form-item label="功效" prop="efficacy">
              <el-input v-model="plantForm.efficacy" type="textarea" :rows="3" placeholder="请描述植物的功效" />
            </el-form-item>

            <el-form-item label="使用方法" prop="usageMethod">
              <el-input v-model="plantForm.usageMethod" type="textarea" :rows="3" placeholder="请描述使用方法" />
            </el-form-item>

            <el-form-item label="注意事项" prop="attention">
              <el-input v-model="plantForm.attention" type="textarea" :rows="3" placeholder="请描述注意事项" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="plantSubmitting" @click="handlePlantSubmit">提交植物</el-button>
              <el-button @click="handlePlantReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="文化故事" name="story">
          <el-form ref="storyFormRef" :model="storyForm" :rules="storyRules" label-width="120px" class="upload-form">
            <el-form-item label="故事标题" prop="title">
              <el-input v-model="storyForm.title" placeholder="请输入故事标题" />
            </el-form-item>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="关联植物" prop="plantId">
                  <el-select
                    v-model="storyForm.plantId"
                    placeholder="输入植物名称搜索选择"
                    filterable
                    remote
                    :remote-method="searchPlants"
                    :loading="plantLoading"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="plant in plantOptions"
                      :key="plant.id"
                      :label="plant.name"
                      :value="plant.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="来源" prop="source">
                  <el-input v-model="storyForm.source" placeholder="请输入来源" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="封面图片" prop="coverImage">
              <div class="image-upload">
                <el-upload
                  :show-file-list="false"
                  :http-request="handleCoverUpload"
                  :before-upload="beforeImageUpload"
                  class="image-uploader"
                >
                  <el-image v-if="storyForm.coverImage" :src="storyForm.coverImage" class="uploaded-image" fit="cover" />
                  <div v-else class="upload-placeholder">
                    <el-icon :size="40"><Plus /></el-icon>
                    <span>点击上传封面</span>
                  </div>
                </el-upload>
                <div v-if="coverUploading" class="upload-loading">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  <span>上传中...</span>
                </div>
              </div>
            </el-form-item>

            <el-form-item label="故事简介" prop="summary">
              <el-input v-model="storyForm.summary" type="textarea" :rows="3" placeholder="请输入故事简介" />
            </el-form-item>

            <el-form-item label="故事内容" prop="content">
              <el-input v-model="storyForm.content" type="textarea" :rows="8" placeholder="请输入完整的文化故事内容" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="storySubmitting" @click="handleStorySubmit">提交故事</el-button>
              <el-button @click="handleStoryReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus, Loading } from '@element-plus/icons-vue'
import { uploadAPI, categoryAPI, plantAPI } from '@/api'

const router = useRouter()
const activeTab = ref('plant')
const plantFormRef = ref()
const storyFormRef = ref()
const plantSubmitting = ref(false)
const storySubmitting = ref(false)
const uploading = ref(false)
const coverUploading = ref(false)
const categories = ref([])
const plants = ref([])
const plantOptions = ref([])
const plantLoading = ref(false)

const plantForm = reactive({
  name: '',
  latinName: '',
  alias: '',
  categoryId: null,
  image: '',
  morphology: '',
  medicinalParts: '',
  efficacy: '',
  usageMethod: '',
  attention: ''
})

const storyForm = reactive({
  title: '',
  coverImage: '',
  summary: '',
  content: '',
  plantId: null,
  source: ''
})

const plantRules = {
  name: [{ required: true, message: '请输入植物名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const storyRules = ref({
  title: [{ required: true, message: '请输入故事标题', trigger: 'blur' }],
  plantId: [
    { required: true, message: '请选择关联植物', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请选择关联植物'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  summary: [{ required: true, message: '请输入故事简介', trigger: 'blur' }],
  content: [{ required: true, message: '请输入故事内容', trigger: 'blur' }]
})

const loadCategories = async () => {
  try {
    const res = await categoryAPI.getAllCategories()
    categories.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadPlants = async (keyword = '') => {
  plantLoading.value = true
  try {
    const res = await plantAPI.searchPlants(keyword)
    plantOptions.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  } finally {
    plantLoading.value = false
  }
}

const searchPlants = (keyword) => {
  loadPlants(keyword)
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
    plantForm.image = res.data
    ElMessage.success('图片上传成功')
  } catch (e) {
    console.error(e)
  } finally {
    uploading.value = false
  }
}

const handleCoverUpload = async ({ file }) => {
  coverUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await uploadAPI.uploadImage(formData)
    storyForm.coverImage = res.data
    ElMessage.success('封面上传成功')
  } catch (e) {
    console.error(e)
  } finally {
    coverUploading.value = false
  }
}

const handlePlantSubmit = async () => {
  const valid = await plantFormRef.value.validate().catch(() => false)
  if (!valid) return

  plantSubmitting.value = true
  try {
    await uploadAPI.submitPlant(plantForm)
    ElMessage.success('植物提交成功，等待管理员审核')
    router.push('/')
  } catch (e) {
    // handled by interceptor
  } finally {
    plantSubmitting.value = false
  }
}

const handlePlantReset = () => {
  plantFormRef.value.resetFields()
  plantForm.image = ''
}

const handleStorySubmit = async () => {
  const valid = await storyFormRef.value.validate().catch(() => false)
  if (!valid) return

  storySubmitting.value = true
  try {
    await uploadAPI.submitStory(storyForm)
    ElMessage.success('文化故事提交成功，等待管理员审核')
    router.push('/')
  } catch (e) {
    // handled by interceptor
  } finally {
    storySubmitting.value = false
  }
}

const handleStoryReset = () => {
  storyFormRef.value.resetFields()
  storyForm.coverImage = ''
}

onMounted(() => {
  loadCategories()
  loadPlants()
})
</script>

<style scoped>
.upload-page {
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

.upload-tabs {
  margin-top: 20px;
}

.upload-form {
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
</style>
