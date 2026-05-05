<template>
  <div class="home-page">
    <!-- 统计卡片 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="32"><Grid /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.plantCount || 0 }}</span>
              <span class="stat-label">药用植物</span>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="32"><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.categoryCount || 0 }}</span>
              <span class="stat-label">分类数量</span>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="32"><Reading /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.cultureCount || 0 }}</span>
              <span class="stat-label">文化故事</span>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
              <el-icon :size="32"><ChatDotRound /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.questionCount || 0 }}</span>
              <span class="stat-label">问答总数</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 植物 -->
    <div class="recommend-section">
      <div class="section-header">
        <h2 class="section-title">药用植物</h2>
        <el-button type="primary" link @click="$router.push('/plant')">查看更多</el-button>
      </div>
      <div class="card-grid">
        <el-card
          v-for="plant in recommendPlants"
          :key="plant.id"
          class="plant-card"
          :body-style="{ padding: '0px' }"
          shadow="hover"
          @click="goToPlantDetail(plant.id)"
        >
          <div class="plant-image">
            <el-image
              :src="plant.image || defaultImage"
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
          <div class="plant-info">
            <h3>{{ plant.name }}</h3>
            <p class="latin-name">{{ plant.latinName }}</p>
            <div class="plant-tags">
              <el-tag size="small" type="info">{{ plant.medicinalParts || '待补充' }}</el-tag>
              <span class="view-count"><el-icon><View /></el-icon> {{ plant.viewCount || 0 }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 药用文化 -->
    <div class="culture-section">
      <div class="section-header">
        <h2 class="section-title">药用文化</h2>
        <el-button type="primary" link @click="$router.push('/culture')">查看更多</el-button>
      </div>
      <div class="culture-grid">
        <el-card
          v-for="story in cultureStories"
          :key="story.id"
          class="culture-card"
          :body-style="{ padding: '0px' }"
          shadow="hover"
          @click="goToCultureDetail(story.id)"
        >
          <div class="culture-cover">
            <el-image
              :src="story.coverImage || defaultImage"
              fit="cover"
              style="width: 100%; height: 140px"
            >
              <template #error>
                <div class="image-error">
                  <el-icon :size="40"><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div class="culture-info">
            <h3 class="culture-title">{{ story.title }}</h3>
            <p class="culture-summary">{{ story.summary }}</p>
            <div class="culture-meta">
              <el-tag v-if="story.plantName" size="small" type="success">{{ story.plantName }}</el-tag>
              <span class="culture-source" v-if="story.source">{{ story.source }}</span>
            </div>
          </div>
        </el-card>
        <el-empty v-if="!loadingCulture && cultureStories.length === 0" description="暂无文化故事" />
      </div>
    </div>

    <!-- 分类导航 -->
    <div class="category-section">
      <div class="section-header">
        <h2 class="section-title">植物分类</h2>
        <el-button type="primary" link @click="$router.push('/category')">查看更多</el-button>
      </div>
      <div class="category-grid">
        <div
          v-for="category in categories"
          :key="category.id"
          class="category-card"
          @click="goToCategory(category.id)"
        >
          <el-icon :size="32" :color="'#667eea'">
            <component :is="getCategoryIcon(category.name)" />
          </el-icon>
          <span class="category-name">{{ category.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture, View, Grid, FolderOpened, Reading, ChatDotRound, Collection, Tickets, Grape } from '@element-plus/icons-vue'
import { categoryAPI, plantAPI, cultureAPI, questionAPI } from '@/api'

const router = useRouter()
const categories = ref([])
const recommendPlants = ref([])
const cultureStories = ref([])
const defaultImage = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
const stats = ref({})
const loadingCulture = ref(false)

const getCategoryIcon = (name) => {
  if (name.includes('清热')) return 'Sunny'
  if (name.includes('补益')) return 'Sunny'
  if (name.includes('活血')) return 'MagicStick'
  if (name.includes('止咳')) return 'Tickets'
  return 'Grape'
}

const goToCategory = (categoryId) => {
  router.push({ path: '/plant', query: { categoryId } })
}

const goToPlantDetail = (id) => {
  router.push({ path: `/plant/${id}` })
}

const goToCultureDetail = (id) => {
  router.push({ path: `/culture/${id}` })
}

const loadData = async () => {
  try {
    const [categoriesRes, plantsRes, culturesRes, questionsRes] = await Promise.all([
      categoryAPI.getAllCategories(),
      plantAPI.getRecommendPlants(),
      cultureAPI.getStoryPage({ pageNum: 1, pageSize: 1 }),
      questionAPI.getQuestionPage({ pageNum: 1, pageSize: 1 })
    ])
    categories.value = categoriesRes.data || []
    recommendPlants.value = plantsRes.data?.records || []
    stats.value = {
      plantCount: plantsRes.data?.total || recommendPlants.value.length,
      categoryCount: categories.value.length,
      cultureCount: culturesRes.data?.total || 0,
      questionCount: questionsRes.data?.total || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
  await loadCultureStories()
}

const loadCultureStories = async () => {
  loadingCulture.value = true
  try {
    const res = await cultureAPI.getHomeRecommend()
    const stories = res.data || []
    cultureStories.value = stories.slice(0, 8)
  } catch (error) {
    console.error('加载文化故事失败:', error)
  } finally {
    loadingCulture.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* 统计卡片 */
.stats-section {
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

/* 热门植物 */
.recommend-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.plant-card {
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.plant-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.plant-image {
  background: #f5f7fa;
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

.plant-info {
  padding: 15px;
}

.plant-info h3 {
  font-size: 16px;
  margin: 0 0 8px 0;
  color: #333;
}

.latin-name {
  color: #999;
  font-style: italic;
  font-size: 12px;
  margin: 0 0 10px 0;
}

.plant-tags {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #999;
  font-size: 12px;
}

/* 药用文化 */
.culture-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.culture-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.culture-card {
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.culture-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.culture-cover {
  background: #f5f7fa;
}

.culture-info {
  padding: 12px;
}

.culture-title {
  font-size: 16px;
  margin: 0 0 8px 0;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.culture-summary {
  color: #666;
  font-size: 13px;
  margin: 0 0 10px 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.culture-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.culture-source {
  color: #999;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

/* 分类导航 */
.category-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.category-card {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.category-card:hover {
  background: #667eea;
  color: white;
}

.category-card:hover .category-name {
  color: white;
}

.category-name {
  font-size: 13px;
  color: #333;
  font-weight: 500;
  text-align: center;
}
</style>
