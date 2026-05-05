<template>
  <div class="edit-plant-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>{{ isEdit ? '编辑植物' : '添加植物' }}</h2>
          <el-button :icon="Back" @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="edit-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="植物名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入植物名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学名" prop="latinName">
              <el-input v-model="form.latinName" placeholder="请输入拉丁学名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="别名" prop="alias">
              <el-input v-model="form.alias" placeholder="请输入别名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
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
              <el-image v-if="form.image" :src="form.image" class="uploaded-image" fit="cover" />
              <div v-else class="upload-placeholder">
                <el-icon :size="40"><Plus /></el-icon>
                <span>点击上传图片</span>
              </div>
            </el-upload>
            <div v-if="uploading" class="upload-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>上传中...</span>
            </div>
            <div v-if="form.image" class="image-tip">点击图片可更换</div>
          </div>
        </el-form-item>

        <el-form-item label="药用部位" prop="medicinalParts">
          <el-input v-model="form.medicinalParts" placeholder="请输入药用部位" />
        </el-form-item>

        <el-form-item label="形态特征" prop="morphology">
          <el-input v-model="form.morphology" type="textarea" :rows="4" placeholder="请描述植物的形态特征" />
        </el-form-item>

        <el-form-item label="功效作用" prop="efficacy">
          <el-input v-model="form.efficacy" type="textarea" :rows="4" placeholder="请描述植物的功效作用" />
        </el-form-item>

        <el-form-item label="使用方法" prop="usageMethod">
          <el-input v-model="form.usageMethod" type="textarea" :rows="3" placeholder="请描述使用方法" />
        </el-form-item>

        <el-form-item label="注意事项" prop="attention">
          <el-input v-model="form.attention" type="textarea" :rows="3" placeholder="请描述注意事项" />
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
import { plantAPI, categoryAPI, uploadAPI } from '@/api'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const uploading = ref(false)
const categories = ref([])

const isEdit = computed(() => !!route.params.id)

const form = reactive({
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

const rules = {
  name: [{ required: true, message: '请输入植物名称', trigger: 'blur' }],
  medicinalParts: [{ required: true, message: '请输入药用部位', trigger: 'blur' }]
}

const loadCategories = async () => {
  try {
    const res = await categoryAPI.getAllCategories()
    categories.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadPlantData = async (id) => {
  try {
    const res = await plantAPI.getPlantDetail(id)
    const data = res.data
    form.name = data.name || ''
    form.latinName = data.latinName || ''
    form.alias = data.alias || ''
    form.categoryId = data.categoryId || null
    form.image = data.image || ''
    form.morphology = data.morphology || ''
    form.medicinalParts = data.medicinalParts || ''
    form.efficacy = data.efficacy || ''
    form.usageMethod = data.usageMethod || ''
    form.attention = data.attention || ''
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
    form.image = res.data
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

  submitting.value = true
  try {
    if (isEdit.value) {
      await plantAPI.updatePlant(route.params.id, form)
      ElMessage.success('修改成功')
    } else {
      await plantAPI.addPlant(form)
      ElMessage.success('添加成功')
    }
    router.push('/plant')
  } catch (e) {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCategories()
  if (isEdit.value) {
    loadPlantData(route.params.id)
  }
})
</script>

<style scoped>
.edit-plant-page {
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
