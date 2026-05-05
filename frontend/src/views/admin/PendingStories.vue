<template>
  <div class="admin-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>文化故事审核</h2>
          <div class="header-actions">
            <el-button :icon="Connection" @click="goPlants">植物审核</el-button>
            <el-button :icon="Refresh" @click="loadPending" :loading="loading">刷新</el-button>
            <el-button :icon="HomeFilled" @click="goHome">返回首页</el-button>
          </div>
        </div>
      </template>

      <el-table :data="pendingList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="故事标题" min-width="200">
          <template #default="{ row }">
            <div>
              <strong>{{ row.title }}</strong>
              <br />
              <span style="color: #999; font-size: 12px">{{ row.summary?.substring(0, 50) }}{{ row.summary?.length > 50 ? '...' : '' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="plantName" label="关联植物" min-width="120">
          <template #default="{ row }">
            {{ row.plantId ? `ID:${row.plantId}` : (row.plantName || '-') }}
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" min-width="120" />
        <el-table-column prop="submitterId" label="提交人ID" width="100" />
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showDetail(row)">查看详情</el-button>
            <el-button type="success" size="small" @click="handleApprove(row)">通过</el-button>
            <el-button type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && pendingList.length === 0" description="暂无待审核故事" />

      <div class="pagination-wrapper" v-if="pendingList.length > 0">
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
    <el-dialog v-model="detailVisible" title="故事详情" width="800px" destroy-on-close>
      <div v-if="currentStory" class="story-detail">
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
              <el-descriptions-item label="故事标题">{{ currentStory.title }}</el-descriptions-item>
              <el-descriptions-item label="关联植物">{{ currentStory.plantId ? `ID: ${currentStory.plantId}` : (currentStory.plantName || '-') }}</el-descriptions-item>
              <el-descriptions-item label="来源">{{ currentStory.source || '-' }}</el-descriptions-item>
              <el-descriptions-item label="提交人ID">{{ currentStory.submitterId }}</el-descriptions-item>
              <el-descriptions-item label="提交时间">{{ formatTime(currentStory.createTime) }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>
        <el-divider />
        <div class="detail-section">
          <h4>故事简介</h4>
          <p>{{ currentStory.summary || '暂无简介' }}</p>
        </div>
        <el-divider />
        <div class="detail-section">
          <h4>故事内容</h4>
          <div class="content-text">{{ currentStory.content }}</div>
        </div>
      </div>
    </el-dialog>

    <!-- 拒绝原因对话框 -->
    <el-dialog v-model="rejectVisible" title="拒绝原因" width="400px">
      <el-form>
        <el-form-item label="请输入拒绝原因">
          <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject" :loading="actionLoading">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, HomeFilled, Connection } from '@element-plus/icons-vue'
import { uploadAPI } from '@/api'

const router = useRouter()
const loading = ref(false)
const actionLoading = ref(false)
const pendingList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const detailVisible = ref(false)
const rejectVisible = ref(false)
const currentStory = ref(null)
const rejectReason = ref('')
const jumpPage = ref(1)

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadPending = async () => {
  loading.value = true
  try {
    const res = await uploadAPI.getPendingStories({ pageNum: pageNum.value, pageSize: pageSize.value })
    pendingList.value = res.data?.records || []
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

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm(`确认通过 "${row.title}" 的审核？通过后该故事将上线展示。`, '确认通过', {
      confirmButtonText: '确认通过',
      cancelButtonText: '取消',
      type: 'success'
    })
    actionLoading.value = true
    await uploadAPI.approveStory(row.id)
    ElMessage.success('审核通过，故事已上线')
    loadPending()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  } finally {
    actionLoading.value = false
  }
}

const handleReject = (row) => {
  currentStory.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  actionLoading.value = true
  try {
    await uploadAPI.rejectStory(currentStory.value.id, rejectReason.value)
    ElMessage.success('已拒绝')
    rejectVisible.value = false
    loadPending()
  } catch (e) {
    console.error(e)
  } finally {
    actionLoading.value = false
  }
}

const goFirstPage = () => {
  pageNum.value = 1
  jumpPage.value = 1
  loadPending()
}

const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    pageNum.value = jumpPage.value
    loadPending()
    window.scrollTo(0, 0)
  }
}

const goPlants = () => {
  router.push('/admin')
}

const goHome = () => {
  router.push('/')
}

onMounted(() => {
  loadPending()
})
</script>

<style scoped>
.admin-page {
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

.story-detail {
  padding: 10px 0;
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

.detail-section h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
}

.detail-section p {
  margin: 0;
  color: #666;
  line-height: 1.6;
}

.content-text {
  color: #444;
  line-height: 1.8;
  white-space: pre-wrap;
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
