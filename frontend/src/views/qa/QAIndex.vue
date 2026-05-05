<template>
  <div class="qa-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>互动问答</h2>
          <el-button type="primary" :icon="Plus" @click="showPublishDialog = true">
            发布问题
          </el-button>
        </div>
      </template>

      <div v-loading="loading" class="question-list">
        <div
          v-for="question in questions"
          :key="question.id"
          class="question-card"
          @click="goToDetail(question.id)"
        >
          <el-card shadow="hover">
            <div class="question-content">
              <h3>{{ question.title }}</h3>
              <p class="question-summary">{{ question.content }}</p>
              <div class="question-meta">
                <el-tag :type="question.status === 'open' ? 'success' : 'info'" size="small">
                  {{ question.status === 'open' ? '待回答' : '已解决' }}
                </el-tag>
                <span class="create-time">{{ formatTime(question.createTime) }}</span>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <el-empty v-if="!loading && questions.length === 0" description="暂无问答内容" />

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="questions.length > 0">
        <div class="pagination">
          <el-button @click="goFirstPage" :disabled="pageNum === 1">首页</el-button>
          <span class="page-info">第{{ pageNum }}页 / 共{{ totalPages }}页</span>
          <span class="jump-wrapper">
            跳转到 <el-input-number
              v-model="jumpPage"
              :min="1"
              :max="totalPages"
              :step="1"
              controls-position="right"
              size="small"
              style="width: 80px;"
            /> 页
            <el-button type="primary" size="small" @click="handleJump">跳转</el-button>
          </span>
        </div>
      </div>
    </el-card>

    <!-- 发布问题对话框 -->
    <el-dialog v-model="showPublishDialog" title="发布问题" width="600px">
      <el-form :model="questionForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="问题标题" prop="title">
          <el-input v-model="questionForm.title" placeholder="请输入问题标题" />
        </el-form-item>
        <el-form-item label="问题详情" prop="content">
          <el-input
            v-model="questionForm.content"
            type="textarea"
            :rows="5"
            placeholder="请详细描述您的问题"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPublishDialog = false">取消</el-button>
        <el-button type="primary" @click="handlePublish" :loading="publishLoading">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { questionAPI } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const questions = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const showPublishDialog = ref(false)
const publishLoading = ref(false)
const formRef = ref()
const jumpPage = ref(1)

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const questionForm = ref({
  title: '',
  content: '',
  userId: 2
})

const rules = {
  title: [{ required: true, message: '请输入问题标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入问题详情', trigger: 'blur' }]
}

const loadQuestions = async () => {
  loading.value = true
  try {
    const res = await questionAPI.getQuestionPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    questions.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载问题列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  jumpPage.value = 1
  loadQuestions()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  jumpPage.value = val
  loadQuestions()
  window.scrollTo(0, 0)
}

const goFirstPage = () => {
  pageNum.value = 1
  jumpPage.value = 1
  loadQuestions()
}

const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    pageNum.value = jumpPage.value
    loadQuestions()
    window.scrollTo(0, 0)
  }
}

const handlePublish = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      publishLoading.value = true
      try {
        await questionAPI.publishQuestion(questionForm.value)
        ElMessage.success('发布成功')
        showPublishDialog.value = false
        questionForm.value = { title: '', content: '', userId: JSON.parse(localStorage.getItem('user') || '{}').id || null }
        loadQuestions()
      } catch (error) {
        console.error('发布问题失败:', error)
      } finally {
        publishLoading.value = false
      }
    }
  })
}

const goToDetail = (id) => {
  router.push({ path: `/qa/${id}` })
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  loadQuestions()
})
</script>

<style scoped>
.qa-page {
  min-height: calc(100vh - 200px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.question-card {
  cursor: pointer;
}

.question-card :deep(.el-card) {
  transition: transform 0.3s;
}

.question-card:hover :deep(.el-card) {
  transform: translateX(10px);
}

.question-content h3 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #333;
}

.question-summary {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.question-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.create-time {
  color: #999;
  font-size: 13px;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.page-info {
  color: #666;
  font-size: 14px;
  margin: 0 10px;
}

.jump-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
  font-size: 14px;
}
</style>
