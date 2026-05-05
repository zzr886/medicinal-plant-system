<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="220px" class="admin-aside">
        <div class="aside-header">
          <el-icon :size="24"><Connection /></el-icon>
          <span>管理系统</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          class="admin-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/admin/pending">
            <el-icon><Bell /></el-icon>
            <span>审核管理</span>
            <el-badge v-if="pendingCount > 0" :value="pendingCount" class="pending-badge" />
          </el-menu-item>
          <el-menu-item index="/admin/plant-manage">
            <el-icon><Grid /></el-icon>
            <span>植物管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/culture-manage">
            <el-icon><Document /></el-icon>
            <span>文化故事管理</span>
          </el-menu-item>
          <el-menu-item @click="goHome">
            <el-icon><HomeFilled /></el-icon>
            <span>返回首页</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="admin-header">
          <div class="header-left">
            <h3>审核管理</h3>
          </div>
          <div class="header-right">
            <el-button :icon="HomeFilled" @click="goHome">返回首页</el-button>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32">{{ userInitials }}</el-avatar>
                <span>{{ currentUser?.nickname || currentUser?.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="admin-main">
          <PendingPlants />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Connection, Bell, Grid, HomeFilled, Document } from '@element-plus/icons-vue'
import { uploadAPI } from '@/api'
import PendingPlants from './PendingPlants.vue'

const router = useRouter()
const pendingCount = ref(0)
const currentUser = ref(null)

const userInitials = computed(() => {
  const name = currentUser.value?.nickname || currentUser.value?.username || 'A'
  return name.charAt(0).toUpperCase()
})

const loadPendingCount = async () => {
  try {
    const res = await uploadAPI.getPendingPlants({ pageNum: 1, pageSize: 1 })
    pendingCount.value = res.data?.total || 0
  } catch (e) {
    // ignore
  }
}

const goHome = () => {
  router.push('/')
}

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    currentUser.value = JSON.parse(userStr)
  }
  loadPendingCount()
})
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

.admin-aside {
  background: #304156;
  overflow: hidden;
}

.aside-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: white;
  font-size: 16px;
  font-weight: bold;
  background: #263445;
}

.admin-menu {
  border-right: none;
}

.pending-badge {
  margin-left: 8px;
}

.admin-header {
  background: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.header-left h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
}

.user-info:hover {
  background: #f5f7fa;
}

.admin-main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
