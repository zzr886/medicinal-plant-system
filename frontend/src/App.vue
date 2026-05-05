<template>
  <div class="app-container">
    <!-- 左侧导航栏 -->
    <div class="sidebar" :class="{ 'collapsed': isCollapsed }">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon :size="28"><Connection /></el-icon>
          <span v-if="!isCollapsed">药用植物系统</span>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
        :collapse="isCollapsed"
        :collapse-transition="false"
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>

        <el-menu-item index="/plant">
          <el-icon><Grid /></el-icon>
          <template #title>植物百科</template>
        </el-menu-item>

        <el-menu-item index="/category">
          <el-icon><FolderOpened /></el-icon>
          <template #title>分类浏览</template>
        </el-menu-item>

        <el-menu-item index="/culture">
          <el-icon><Reading /></el-icon>
          <template #title>文化故事</template>
        </el-menu-item>

        <el-menu-item index="/qa">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>互动问答</template>
        </el-menu-item>

        <el-menu-item index="/upload" v-if="currentUser">
          <el-icon><Upload /></el-icon>
          <template #title>上传植物</template>
        </el-menu-item>

        <el-menu-item index="/user-center" v-if="currentUser">
          <el-icon><User /></el-icon>
          <template #title>用户中心</template>
        </el-menu-item>

        <el-menu-item index="/admin" v-if="currentUser && currentUser.role === 'admin'">
          <el-icon><Setting /></el-icon>
          <template #title>系统管理</template>
        </el-menu-item>

        <el-menu-item index="/admin/plant-manage" v-if="currentUser && currentUser.role === 'admin'">
          <el-icon><Grid /></el-icon>
          <template #title>植物管理</template>
        </el-menu-item>

        <el-menu-item index="/admin/culture-manage" v-if="currentUser && currentUser.role === 'admin'">
          <el-icon><Reading /></el-icon>
          <template #title>文化故事管理</template>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon v-if="isCollapsed"><DArrowRight /></el-icon>
          <el-icon v-else><DArrowLeft /></el-icon>
          <span v-if="!isCollapsed">收起</span>
        </div>
      </div>
    </div>

    <!-- 右侧主内容区 -->
    <div class="main-wrapper">
      <!-- 顶部栏 -->
      <div class="topbar">
        <div class="topbar-left">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索药用植物..."
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <div class="topbar-right">
          <template v-if="!currentUser">
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
          </template>
          <template v-else>
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :icon="UserFilled" />
                <span class="username">{{ currentUser.nickname || currentUser.username }}</span>
                <el-tag v-if="currentUser.role === 'admin'" type="danger" size="small">管理员</el-tag>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>

      <!-- 主内容区 -->
      <div class="main-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Connection,
  HomeFilled,
  Grid,
  FolderOpened,
  Reading,
  ChatDotRound,
  Upload,
  Setting,
  Search,
  UserFilled,
  User,
  DArrowLeft,
  DArrowRight
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)
const currentUser = ref(null)
const isCollapsed = ref(false)
const searchKeyword = ref('')

const loadUser = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    currentUser.value = JSON.parse(userStr)
  }
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/plant', query: { keyword: searchKeyword.value } })
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    currentUser.value = null
    ElMessage.success('已退出登录')
    router.push('/')
  }
}

onMounted(() => {
  loadUser()
  window.addEventListener('user-updated', loadUser)
})
</script>

<style scoped>
.app-container {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

/* 左侧导航栏 */
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-header {
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
}

.sidebar-menu {
  flex: 1;
  background: transparent;
  border: none;
  padding: 10px 0;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.8) !important;
  height: 50px;
  line-height: 50px;
  margin: 2px 8px;
  border-radius: 8px;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.1) !important;
  color: white !important;
}

:deep(.el-menu-item.is-active) {
  background: rgba(64, 158, 255, 0.2) !important;
  color: #409eff !important;
  border-left: 3px solid #409eff;
}

:deep(.el-sub-menu .el-menu-item) {
  padding-left: 54px !important;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.collapse-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  padding: 8px;
  border-radius: 6px;
  transition: all 0.3s;
  white-space: nowrap;
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: white;
}

/* 右侧主内容区 */
.main-wrapper {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left 0.3s;
}

.sidebar.collapsed + .main-wrapper {
  margin-left: 64px;
}

/* 顶部栏 */
.topbar {
  background: white;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 50;
}

.topbar-left {
  flex: 1;
  max-width: 400px;
}

.search-input {
  width: 100%;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 8px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.username {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 主内容区 */
.main-content {
  flex: 1;
  padding: 24px;
}

/* 底部 */
.footer {
  background: white;
  padding: 16px 24px;
  text-align: center;
  border-top: 1px solid #e8e8e8;
}

.footer p {
  margin: 0;
  font-size: 13px;
  color: #999;
}
</style>
