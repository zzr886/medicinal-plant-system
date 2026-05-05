<template>
  <div class="plant-list-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>药用植物百科</h2>
          <div class="search-row">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索植物名称..."
              style="width: 300px"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
            <div class="ai-trigger-wrapper">
              <el-tooltip content="点击与 AI 助手对话，了解药用植物知识" placement="bottom" :show-after="300">
                <el-button :icon="MagicStick" type="primary" plain @click="aiPanelRef.toggle()">
                  AI 助手
                </el-button>
              </el-tooltip>
              <AiChatPanel ref="aiPanelRef" />
            </div>
          </div>
        </div>
      </template>

      <!-- 分类筛选 -->
      <div class="filter-section">
        <span class="filter-label">分类筛选：</span>
        <el-radio-group v-model="selectedCategory" @change="handleCategoryChange">
          <el-radio-button :label="null">全部</el-radio-button>
          <el-radio-button
            v-for="category in categories"
            :key="category.id"
            :label="category.id"
          >
            {{ category.name }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 植物列表 -->
      <div v-loading="loading" class="plant-grid">
        <div
          v-for="plant in plants"
          :key="plant.id"
          class="plant-card"
          @click="goToDetail(plant.id)"
        >
          <el-card shadow="hover" :body-style="{ padding: '0px' }">
            <div class="plant-image">
              <el-image
                :src="plant.image || defaultImage"
                fit="cover"
                style="width: 100%; height: 200px"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon :size="40"><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="plant-info">
              <h3>{{ plant.name }}</h3>
              <p class="latin-name">{{ plant.latinName }}</p>
              <p class="alias" v-if="plant.alias">别名：{{ plant.alias }}</p>
              <div class="plant-tags">
                <el-tag size="small" type="success">{{ plant.medicinalParts }}</el-tag>
                <span class="view-count">
                  <el-icon><View /></el-icon>
                  {{ plant.viewCount || 0 }}
                </span>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="!loading && plants.length === 0" description="暂无数据" />

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="plants.length > 0">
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
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, Picture, View, MagicStick } from '@element-plus/icons-vue'
import { plantAPI, categoryAPI } from '@/api'
import AiChatPanel from '@/components/ai/AiChatPanel.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const plants = ref([])
const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const searchKeyword = ref('')
const selectedCategory = ref(null)
const jumpPage = ref(1)
const defaultImage = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
const aiPanelRef = ref(null)

const totalPages = computed(() => {
  return Math.ceil(total.value / 12) || 1
})

const loadCategories = async () => {
  try {
    const res = await categoryAPI.getAllCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadPlants = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: 12,
      keyword: searchKeyword.value || null,
      categoryId: selectedCategory.value
    }
    const res = await plantAPI.getPlantPage(params)
    plants.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载植物列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadPlants()
}

const handleCategoryChange = () => {
  pageNum.value = 1
  loadPlants()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  jumpPage.value = val
  loadPlants()
  window.scrollTo(0, 0)
}

const goFirstPage = () => {
  pageNum.value = 1
  jumpPage.value = 1
  loadPlants()
}

const goLastPage = () => {
  pageNum.value = totalPages.value
  jumpPage.value = totalPages.value
  loadPlants()
}

const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    pageNum.value = jumpPage.value
    loadPlants()
    window.scrollTo(0, 0)
  }
}

const goToDetail = (id) => {
  router.push({ path: `/plant/${id}` })
}

watch(() => route.query, (query) => {
  if (query.keyword) {
    searchKeyword.value = query.keyword
  }
  if (query.categoryId) {
    selectedCategory.value = Number(query.categoryId)
  }
  loadPlants()
}, { immediate: true })

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.plant-list-page {
  min-height: calc(100vh - 200px);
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

.search-row {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
}

.ai-trigger-wrapper {
  position: relative;
}

.filter-section {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.filter-label {
  font-weight: 500;
  margin-right: 10px;
}

.plant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.plant-card {
  cursor: pointer;
}

.plant-card :deep(.el-card) {
  transition: transform 0.3s, box-shadow 0.3s;
}

.plant-card:hover :deep(.el-card) {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.plant-image {
  background: #f5f7fa;
}

.plant-info {
  padding: 15px;
}

.plant-info h3 {
  font-size: 18px;
  margin-bottom: 5px;
}

.latin-name {
  color: #999;
  font-style: italic;
  font-size: 13px;
  margin-bottom: 5px;
}

.alias {
  color: #666;
  font-size: 13px;
  margin-bottom: 10px;
}

.plant-tags {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #999;
  font-size: 13px;
}

.image-error {
  width: 100%;
  height: 200px;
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
