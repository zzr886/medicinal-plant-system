<template>
  <div class="plant-detail-page">
    <el-card v-loading="loading">
      <template v-if="plant">
        <!-- 返回按钮 -->
        <div class="detail-header">
          <el-button :icon="Back" @click="$router.back()">返回</el-button>
          <el-button v-if="isAdmin" type="primary" :icon="Edit" @click="$router.push(`/plant/${plant.id}/edit`)">
            编辑
          </el-button>
        </div>

        <!-- 植物主信息 -->
        <div class="plant-content">
          <div class="plant-image-section">
            <el-image
              :src="plant.image || defaultImage"
              fit="cover"
              style="width: 100%; max-height: 400px; border-radius: 12px;"
              :preview-src-list="[plant.image || defaultImage]"
            >
              <template #error>
                <div class="image-error">
                  <el-icon :size="60"><Picture /></el-icon>
                  <span>暂无图片</span>
                </div>
              </template>
            </el-image>
          </div>

          <div class="plant-info-section">
            <h1 class="plant-name">{{ plant.name }}</h1>
            <p class="latin-name">{{ plant.latinName }}</p>
            <div class="info-tags">
              <el-tag v-if="plant.alias" type="info">别名：{{ plant.alias }}</el-tag>
              <el-tag type="success">{{ plant.medicinalParts || '待补充' }}</el-tag>
              <span class="view-count">
                <el-icon><View /></el-icon>
                浏览 {{ plant.viewCount || 0 }} 次
              </span>
            </div>
          </div>
        </div>

        <!-- 文化故事模块 -->
        <div class="culture-story-section">
          <el-divider content-position="left">
            <el-icon><Reading /></el-icon>
            <span class="section-label">文化故事</span>
          </el-divider>

          <!-- 有文化故事时显示 -->
          <div v-if="relatedStories.length > 0" class="stories-container">
            <div class="stories-grid">
              <el-card
                v-for="story in relatedStories"
                :key="story.id"
                class="story-card"
                shadow="hover"
                @click="openStoryDialog(story)"
              >
                <div class="story-image">
                  <el-image
                    :src="story.coverImage || plant.image || defaultImage"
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
                <template #header>
                  <div class="story-header">
                    <el-icon color="#667eea"><Reading /></el-icon>
                    <span class="story-title">{{ story.title }}</span>
                  </div>
                </template>
                <div class="story-content">
                  <p class="story-summary">{{ story.summary }}</p>
                  <div class="story-actions">
                    <el-button type="primary" link>
                      阅读全文 <el-icon><ArrowRight /></el-icon>
                    </el-button>
                  </div>
                </div>
                <div class="story-footer" v-if="story.source">
                  <span class="source">来源：{{ story.source }}</span>
                </div>
              </el-card>
            </div>
          </div>

          <!-- 没有文化故事时显示提示 -->
          <div v-else class="no-story">
            <el-empty description="暂无文化故事" :image-size="80">
              <template #image>
                <el-icon :size="60" color="#ccc"><Reading /></el-icon>
              </template>
            </el-empty>
          </div>
        </div>

        <!-- 形态特征 -->
        <el-divider content-position="left">
          <el-icon><Grid /></el-icon>
          <span class="section-label">形态特征</span>
        </el-divider>
        <div class="section-content">
          <p>{{ plant.morphology || '暂无描述' }}</p>
        </div>

        <!-- 功效作用 -->
        <el-divider content-position="left">
          <el-icon><MagicStick /></el-icon>
          <span class="section-label">功效作用</span>
        </el-divider>
        <div class="section-content">
          <p>{{ plant.efficacy || '暂无描述' }}</p>
        </div>

        <!-- 使用方法 -->
        <el-divider content-position="left">
          <el-icon><Document /></el-icon>
          <span class="section-label">使用方法</span>
        </el-divider>
        <div class="section-content">
          <p>{{ plant.usageMethod || '暂无描述' }}</p>
        </div>

        <!-- 注意事项 -->
        <el-divider content-position="left">
          <el-icon><Warning /></el-icon>
          <span class="section-label">注意事项</span>
        </el-divider>
        <div class="section-content attention">
          <el-alert :title="plant.attention || '暂无注意事项'" type="warning" :closable="false" show-icon />
        </div>
      </template>

      <el-empty v-else description="未找到该植物信息" />
    </el-card>

    <!-- 文化故事详情对话框 -->
    <el-dialog
      v-model="storyDialogVisible"
      :title="currentStory?.title"
      width="700px"
      class="story-dialog"
    >
      <div class="dialog-story-content" v-if="currentStory">
        <div class="story-cover">
          <el-image
            :src="currentStory.coverImage || plant.image || defaultImage"
            fit="cover"
            style="width: 100%; height: 200px; border-radius: 8px;"
          >
            <template #error>
              <div class="image-error">
                <el-icon :size="60"><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </template>
          </el-image>
        </div>
        <div class="story-text" v-html="formatContent(currentStory.content)"></div>
        <div class="story-source" v-if="currentStory.source">
          <el-divider />
          <span class="source-label">资料来源：</span>
          <span class="source-text">{{ currentStory.source }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="storyDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="$router.push(`/culture/${currentStory?.id}`)">
          在文化故事页查看
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  Back, Picture, View, Edit, Reading, ArrowRight,
  Grid, MagicStick, Document, Warning
} from '@element-plus/icons-vue'
import { plantAPI, cultureAPI } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const plant = ref(null)
const relatedStories = ref([])
const defaultImage = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
const storyDialogVisible = ref(false)
const currentStory = ref(null)

const isAdmin = (() => {
  const userStr = localStorage.getItem('user')
  if (!userStr) return false
  const user = JSON.parse(userStr)
  return user.role === 'admin'
})()

const loadPlantDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await plantAPI.getPlantDetail(id)
    plant.value = res.data

    // 加载相关文化故事
    if (res.data?.id) {
      const storyRes = await cultureAPI.getStoryPage({ pageNum: 1, pageSize: 10, plantId: res.data.id })
      relatedStories.value = storyRes.data?.records || []
    }
  } catch (error) {
    console.error('加载植物详情失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const openStoryDialog = (story) => {
  currentStory.value = story
  storyDialogVisible.value = true
}

const formatContent = (content) => {
  if (!content) return ''
  // 将换行转换为br标签，便于HTML显示
  return content.replace(/\n/g, '<br>')
}

onMounted(() => {
  loadPlantDetail()
})
</script>

<style scoped>
.plant-detail-page {
  max-width: 1200px;
  margin: 0 auto;
}

.detail-header {
  margin-bottom: 20px;
}

.plant-content {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
  background: white;
  padding: 20px;
  border-radius: 12px;
}

.plant-image-section {
  flex-shrink: 0;
  width: 400px;
  background: #f5f7fa;
}

.plant-info-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.plant-name {
  font-size: 32px;
  margin-bottom: 10px;
  color: #333;
}

.latin-name {
  color: #666;
  font-style: italic;
  font-size: 20px;
  margin-bottom: 20px;
}

.info-tags {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #999;
}

/* 文化故事模块 */
.culture-story-section {
  margin: 20px 0;
  background: white;
  padding: 20px;
  border-radius: 12px;
}

.section-label {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.stories-container {
  padding: 10px 0;
}

.stories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.story-card {
  border: 1px solid #e8e8e8;
  transition: all 0.3s;
  cursor: pointer;
}

.story-card:hover {
  border-color: #667eea;
  transform: translateY(-3px);
}

.story-image {
  background: #f5f7fa;
}

.story-image .image-error {
  width: 100%;
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #ccc;
}

.story-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.story-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.story-content {
  padding: 10px 0;
}

.story-summary {
  color: #666;
  font-size: 14px;
  line-height: 1.8;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.story-actions {
  text-align: right;
}

.story-footer {
  padding-top: 10px;
  border-top: 1px dashed #eee;
}

.source {
  color: #999;
  font-size: 12px;
}

.no-story {
  padding: 40px 0;
  text-align: center;
}

/* 详情内容 */
.section-content {
  padding: 0 20px 20px;
  line-height: 1.8;
  font-size: 15px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 10px;
}

.section-content p {
  white-space: pre-wrap;
}

.attention {
  background: white;
  padding: 20px;
  border-radius: 8px;
}

/* 故事对话框 */
.dialog-story-content {
  max-height: 60vh;
  overflow-y: auto;
}

.story-cover {
  margin-bottom: 20px;
}

.story-cover .image-error {
  width: 100%;
  height: 200px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #999;
}

.story-text {
  line-height: 2;
  font-size: 15px;
  color: #333;
  text-indent: 2em;
}

.story-source {
  color: #999;
  font-size: 13px;
}

.source-label {
  font-weight: bold;
}

/* 响应式 */
@media (max-width: 768px) {
  .plant-content {
    flex-direction: column;
  }

  .plant-image-section {
    width: 100%;
  }

  .stories-grid {
    grid-template-columns: 1fr;
  }
}
</style>
