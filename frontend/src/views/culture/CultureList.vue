<template>
  <div class="culture-list-page page-container">
    <el-card>
      <template #header>
        <h2>文化故事</h2>
      </template>

      <div v-loading="loading" class="culture-grid">
        <div
          v-for="story in stories"
          :key="story.id"
          class="story-card"
          @click="goToDetail(story.id)"
        >
          <el-card shadow="hover" :body-style="{ padding: '0px' }">
            <div class="story-cover">
              <el-image
                :src="story.coverImage || defaultImage"
                fit="cover"
                style="width: 100%; height: 180px"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon :size="40"><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="story-content">
              <h3>{{ story.title }}</h3>
              <p class="summary">{{ story.summary }}</p>
              <div class="story-footer">
                <span class="source" v-if="story.source">{{ story.source }}</span>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <el-empty v-if="!loading && stories.length === 0" description="暂无文化故事" />

      <div class="pagination-wrapper" v-if="stories.length > 0">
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
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { cultureAPI } from '@/api'

const router = useRouter()
const loading = ref(false)
const stories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(9)
const jumpPage = ref(1)
const defaultImage = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const loadStories = async () => {
  loading.value = true
  try {
    const res = await cultureAPI.getStoryPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    stories.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载文化故事失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  loadStories()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  jumpPage.value = val
  loadStories()
  window.scrollTo(0, 0)
}

const goFirstPage = () => {
  pageNum.value = 1
  jumpPage.value = 1
  loadStories()
}

const goLastPage = () => {
  pageNum.value = totalPages.value
  jumpPage.value = totalPages.value
  loadStories()
}

const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    pageNum.value = jumpPage.value
    loadStories()
    window.scrollTo(0, 0)
  }
}

const goToDetail = (id) => {
  router.push({ path: `/culture/${id}` })
}

onMounted(() => {
  loadStories()
})
</script>

<style scoped>
.culture-list-page {
  min-height: calc(100vh - 200px);
}

.culture-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.story-card {
  cursor: pointer;
}

.story-card :deep(.el-card) {
  transition: transform 0.3s;
}

.story-card:hover :deep(.el-card) {
  transform: translateY(-5px);
}

.story-cover {
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 15px;
}

.story-content h3 {
  font-size: 18px;
  margin-bottom: 10px;
}

.summary {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 15px;
}

.story-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.source {
  color: #999;
  font-size: 13px;
}

.image-error {
  width: 100%;
  height: 180px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f7fa;
  color: #ccc;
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
