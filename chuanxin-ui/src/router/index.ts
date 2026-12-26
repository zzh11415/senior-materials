import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

/**
 * 路由表
 * - requiresAuth：需要登录（上传 / 我的资料 / 个人中心）
 * - requiresAdmin：需要管理员（后台）
 * 前端守卫只是体验层，真正的权限校验必须在后端完成。
 */
const router = createRouter({
  history: createWebHistory('/'),
  routes: [
    { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
    { path: '/material/:id', name: 'material', component: () => import('../views/MaterialDetailView.vue') },
    { path: '/upload', name: 'upload', component: () => import('../views/UploadView.vue'), meta: { requiresAuth: true } },
    { path: '/my', name: 'my-materials', component: () => import('../views/MyMaterialsView.vue'), meta: { requiresAuth: true } },
    { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
    { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue') },
    { path: '/discussion', name: 'discussion', component: () => import('../views/DiscussionListView.vue') },
    { path: '/discussion/:id', name: 'post', component: () => import('../views/PostDetailView.vue') },
    { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { requiresAuth: true } },
    {
      path: '/admin',
      component: () => import('../views/admin/AdminLayout.vue'),
      meta: { requiresAdmin: true },
      children: [
        { path: '', redirect: { name: 'admin-dashboard' } },
        { path: 'dashboard', name: 'admin-dashboard', component: () => import('../views/admin/DashboardView.vue') },
        { path: 'audit', name: 'admin-audit', component: () => import('../views/admin/MaterialAuditView.vue') },
        { path: 'courses', name: 'admin-courses', component: () => import('../views/admin/CourseManageView.vue') },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

// 全局守卫：登录 / 后台双保险
router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.requiresAdmin && !store.isAdmin()) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAuth && !store.isLoggedIn()) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
})

router.afterEach((to) => {
  const map: Record<string, string> = {
    home: '资料库', material: '资料详情', upload: '上传资料', 'my-materials': '我的资料',
    login: '登录', register: '注册', discussion: '讨论区', post: '讨论详情',
    profile: '个人中心', 'admin-dashboard': '后台概览', 'admin-audit': '资料审核',
    'admin-courses': '课程管理',
  }
  const label = typeof to.name === 'string' ? map[to.name] : ''
  document.title = label ? `${label} · 传薪` : '传薪 · 学长学姐资料库'
})

export default router
