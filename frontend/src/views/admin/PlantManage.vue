<template>
  <div class="manage-page page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>植物管理</h2>
          <div class="header-actions">
            <el-button type="primary" @click="$router.push('/plant/add')">添加植物</el-button>
            <el-button :icon="HomeFilled" @click="$router.push('/')">返回首页</el-button>
          </div>
        </div>
      </template>

      <el-table :data="plants" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="植物名称" min-width="150">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px">
              <el-image
                v-if="row.image"
                :src="row.image"
                fit="cover"
                style="width: 50px; height: 50px; border-radius: 4px"
              />
              <div>
                <strong>{{ row.name }}</strong>
                <br />
                <span style="color: #999; font-size: 12px">{{ row.latinName }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="alias" label="别名" min-width="120" />
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        <el-table-column prop="createTime" label="添加时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showDetail(row)">查看</el-button>
            <el-button type="warning" size="small" @click="$router.push(`/plant/${row.id}/edit`)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && plants.length === 0" description="暂无数据" />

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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="植物详情" width="700px" destroy-on-close>
      <div v-if="currentPlant">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-image
              v-if="currentPlant.image"
              :src="currentPlant.image"
              fit="cover"
              style="width: 100%; height: 200px; border-radius: 8px"
            />
            <div v-else class="no-image">暂无图片</div>
          </el-col>
          <el-col :span="16">
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="植物名称">{{ currentPlant.name }}</el-descriptions-item>
              <el-descriptions-item label="学名">{{ currentPlant.latinName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="别名">{{ currentPlant.alias || '-' }}</el-descriptions-item>
              <el-descriptions-item label="浏览量">{{ currentPlant.viewCount || 0 }}</el-descriptions-item>
              <el-descriptions-item label="添加时间">{{ formatTime(currentPlant.createTime) }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>
        <el-divider />
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="形态特征">{{ currentPlant.morphology || '-' }}</el-descriptions-item>
          <el-descriptions-item label="药用部位">{{ currentPlant.medicinalParts || '-' }}</el-descriptions-item>
          <el-descriptions-item label="功效">{{ currentPlant.efficacy || '-' }}</el-descriptions-item>
          <el-descriptions-item label="使用方法">{{ currentPlant.usageMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注意事项">{{ currentPlant.attention || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { HomeFilled } from '@element-plus/icons-vue'
import { plantAPI } from '@/api'

const loading = ref(false)
const plants = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const detailVisible = ref(false)
const currentPlant = ref(null)
const jumpPage = ref(1)

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadPlants = async () => {
  loading.value = true
  try {
    const res = await plantAPI.getPlantPage({ pageNum: pageNum.value, pageSize: pageSize.value, sortField: 'id', sortOrder: 'asc' })
    plants.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDetail = (row) => {
  currentPlant.value = row
  detailVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除 "${row.name}"？`, '确认删除', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await plantAPI.deletePlant(row.id)
    ElMessage.success('删除成功')
    loadPlants()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const goFirstPage = () => {
  pageNum.value = 1
  jumpPage.value = 1
  loadPlants()
}

const handleJump = () => {
  if (jumpPage.value >= 1 && jumpPage.value <= totalPages.value) {
    pageNum.value = jumpPage.value
    loadPlants()
    window.scrollTo(0, 0)
  }
}

onMounted(() => {
  loadPlants()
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
</style>
