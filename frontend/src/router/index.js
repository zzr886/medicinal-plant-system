import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/HomeIndex.vue')
  },
  {
    path: '/plant',
    name: 'PlantList',
    component: () => import('@/views/plant/PlantList.vue')
  },
  {
    path: '/plant/:id',
    name: 'PlantDetail',
    component: () => import('@/views/plant/PlantDetail.vue')
  },
  {
    path: '/plant/:id/edit',
    name: 'EditPlant',
    component: () => import('@/views/plant/EditPlant.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/plant/add',
    name: 'AddPlant',
    component: () => import('@/views/plant/EditPlant.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/category',
    name: 'Category',
    component: () => import('@/views/category/CategoryIndex.vue')
  },
  {
    path: '/culture',
    name: 'CultureList',
    component: () => import('@/views/culture/CultureList.vue')
  },
  {
    path: '/culture/:id',
    name: 'CultureDetail',
    component: () => import('@/views/culture/CultureDetail.vue')
  },
  {
    path: '/qa',
    name: 'QA',
    component: () => import('@/views/qa/QAIndex.vue')
  },
  {
    path: '/qa/:id',
    name: 'QADetail',
    component: () => import('@/views/qa/QADetail.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { guest: true }
  },
  {
    path: '/upload',
    name: 'PlantUpload',
    component: () => import('@/views/user/PlantUpload.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user-center',
    name: 'UserCenter',
    component: () => import('@/views/user/UserCenter.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'AdminPending',
    component: () => import('@/views/admin/PendingPlants.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/stories',
    name: 'AdminPendingStories',
    component: () => import('@/views/admin/PendingStories.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/plant-manage',
    name: 'PlantManage',
    component: () => import('@/views/admin/PlantManage.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/culture-manage',
    name: 'CultureManage',
    component: () => import('@/views/admin/CultureManage.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/culture/add',
    name: 'AddCulture',
    component: () => import('@/views/culture/EditCulture.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/culture/:id/edit',
    name: 'EditCulture',
    component: () => import('@/views/culture/EditCulture.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStr = localStorage.getItem('user')
  const user = userStr ? JSON.parse(userStr) : null

  if (to.meta.requiresAdmin && (!user || user.role !== 'admin')) {
    ElMessage.warning('仅管理员可访问')
    next('/')
    return
  }

  if (to.meta.requiresAuth && !user) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }

  if (to.meta.guest && user) {
    next('/')
    return
  }

  next()
})

export default router
