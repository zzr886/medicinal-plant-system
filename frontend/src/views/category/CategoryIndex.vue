<template>
  <div class="category-page page-container">
    <el-card>
      <template #header>
        <h2>植物分类浏览</h2>
      </template>

      <div v-loading="loading" class="category-content">
        <el-card
          v-for="category in categories"
          :key="category.id"
          class="category-card"
          shadow="hover"
        >
          <template #header>
            <div class="category-header">
              <h3>{{ category.name }}</h3>
              <el-tag type="info">{{ getCategoryPlantCount(category.id) }} 种植物</el-tag>
            </div>
          </template>
          <p class="category-desc">{{ category.description }}</p>
          <el-button type="primary" @click="goToPlantList(category.id)">
            浏览该分类植物
          </el-button>
        </el-card>
      </div>

      <el-empty v-if="!loading && categories.length === 0" description="暂无分类数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { categoryAPI, plantAPI } from '@/api'

const router = useRouter()
const loading = ref(false)
const categories = ref([])
const plantCounts = ref({})

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await categoryAPI.getAllCategories()
    categories.value = res.data || []

    // 加载每个分类的植物数量
    for (const category of categories.value) {
      const plantRes = await plantAPI.getPlantPage({ pageNum: 1, pageSize: 1, categoryId: category.id })
      plantCounts.value[category.id] = plantRes.data?.total || 0
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  } finally {
    loading.value = false
  }
}

const getCategoryPlantCount = (categoryId) => {
  return plantCounts.value[categoryId] || 0
}

const goToPlantList = (categoryId) => {
  router.push({ path: '/plant', query: { categoryId } })
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-page {
  min-height: calc(100vh - 200px);
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-header h3 {
  margin: 0;
}

.category-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.category-card {
  cursor: default;
}

.category-desc {
  color: #666;
  margin-bottom: 15px;
  line-height: 1.6;
}
</style>
