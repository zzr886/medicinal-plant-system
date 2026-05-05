<template>
  <div class="culture-detail-page page-container">
    <el-card v-loading="loading">
      <template v-if="story">
        <el-button :icon="Back" @click="$router.back()" class="back-btn">返回</el-button>

        <div class="story-header">
          <h1>{{ story.title }}</h1>
          <div class="story-meta">
            <span v-if="story.source">来源：{{ story.source }}</span>
          </div>
        </div>

        <div class="story-cover">
          <el-image
            :src="story.coverImage || defaultImage"
            fit="cover"
            style="width: 100%; max-height: 400px; border-radius: 10px"
          >
            <template #error>
              <div class="image-error">
                <el-icon :size="60"><Picture /></el-icon>
                <span>图片加载失败</span>
              </div>
            </template>
          </el-image>
        </div>

        <div class="story-body">
          <p v-for="(paragraph, index) in paragraphs" :key="index" class="story-paragraph">
            {{ paragraph }}
          </p>
        </div>

        <div class="story-footer">
          <el-button type="primary" @click="$router.push('/culture')">
            返回文化故事列表
          </el-button>
        </div>
      </template>

      <el-empty v-else description="未找到该故事内容" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { Back, Picture } from '@element-plus/icons-vue'
import { cultureAPI } from '@/api'

const route = useRoute()
const loading = ref(false)
const story = ref(null)
const defaultImage = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'

const paragraphs = computed(() => {
  if (!story.value?.content) return []
  return story.value.content.split('\n').filter(p => p.trim())
})

const loadStoryDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await cultureAPI.getStoryDetail(id)
    story.value = res.data
  } catch (error) {
    console.error('加载故事详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStoryDetail()
})
</script>

<style scoped>
.culture-detail-page {
  min-height: calc(100vh - 200px);
}

.back-btn {
  margin-bottom: 20px;
}

.story-header {
  text-align: center;
  margin-bottom: 30px;
}

.story-header h1 {
  font-size: 28px;
  margin-bottom: 15px;
}

.story-meta {
  color: #999;
  font-size: 14px;
}

.story-cover {
  margin-bottom: 30px;
}

.image-error {
  width: 100%;
  height: 300px;
  background: #f5f7fa;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #999;
}

.story-body {
  line-height: 2;
  font-size: 16px;
  color: #333;
}

.story-paragraph {
  text-indent: 2em;
  margin-bottom: 15px;
}

.story-footer {
  margin-top: 40px;
  text-align: center;
}
</style>
