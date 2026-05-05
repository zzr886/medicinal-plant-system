<template>
  <div class="manage-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>文化故事管理</h2>
          <div class="header-actions">
            <el-button type="primary" @click="$router.push('/culture/add')">添加故事</el-button>
            <el-button :icon="HomeFilled" @click="$router.push('/')">返回首页</el-button>
          </div>
        </div>
      </template>

      <el-table :data="stories" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="summary" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column prop="plantId" label="关联植物ID" width="120" />
        <el-table-column prop="source" label="来源" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showDetail(row)">查看</el-button>
            <el-button type="warning" size="small" @click="$router.push(`/culture/${row.id}/edit`)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && stories.length === 0" description="暂无数据" />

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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="故事详情" width="700px" destroy-on-close>
      <div v-if="currentStory">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-image
              v-if="currentStory.coverImage"
              :src="currentStory.coverImage"
              fit="cover"
              style="width: 100%; height: 200px; border-radius: 8px"
            />
            <div v-else class="no-image">暂无封面</div>
          </el-col>
          <el-col :span="16">
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="标题">{{ currentStory.title }}</el-descriptions-item>
              <el-descriptions-item label="来源">{{ currentStory.source || '-' }}</el-descriptions-item>
              <el-descriptions-item label="关联植物ID">{{ currentStory.plantId || '-' }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatTime(currentStory.createTime) }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>
        <el-divider />
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="简介">{{ currentStory.summary || '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <div class="content-section">
          <h4>正文内容</h4>
          <div class="story-content" v-html="currentStory.content"></div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { HomeFilled } from '@element-plus/icons-vue'
import { cultureAPI } from '@/api'

const loading = ref(false)
const stories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const detailVisible = ref(false)
const currentStory = ref(null)
const jumpPage = ref(1)

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadStories = async () => {
  loading.value = true
  try {
    const res = await cultureAPI.getStoryPage({ pageNum: pageNum.value, pageSize: pageSize.value, sortField: 'id', sortOrder: 'asc' })
    stories.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDetail = (row) => {
  currentStory.value = row
  detailVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除 "${row.title}"？`, '确认删除', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cultureAPI.deleteStory(row.id)
    ElMessage.success('删除成功')
    loadStories()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const goFirstPage = () => {
  pageNum.value = 1
  jumpPage.value = 1
  loadStories()
}

const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    pageNum.value = jumpPage.value
    loadStories()
    window.scrollTo(0, 0)
  }
}

onMounted(() => {
  loadStories()
})
</script>

<style scoped>
.manage-page {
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

.header-actions {
  display: flex;
  gap: 10px;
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

.no-image {
  width: 100%;
  height: 200px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.content-section h4 {
  margin: 0 0 10px;
  font-size: 16px;
  color: #333;
}

.story-content {
  line-height: 1.8;
  color: #666;
  max-height: 300px;
  overflow-y: auto;
}
</style>
