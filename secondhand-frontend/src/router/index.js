import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const FrontLayout = () => import('@/layouts/FrontLayout.vue')
const AdminLayout = () => import('@/layouts/AdminLayout.vue')

const routes = [
  {
    path: '/',
    component: FrontLayout,
    children: [
      { path: '', name: 'Home', component: () => import('@/views/front/HomeView.vue') },
      { path: 'category/:categoryId?', name: 'Category', component: () => import('@/views/front/CategoryView.vue') },
      { path: 'search', name: 'Search', component: () => import('@/views/front/SearchView.vue') },
      { path: 'product/:id', name: 'ProductDetail', component: () => import('@/views/front/ProductDetailView.vue') },
      { path: 'seller/:sellerId', name: 'Seller', component: () => import('@/views/front/SellerView.vue') },
      { path: 'publish', name: 'Publish', component: () => import('@/views/front/PublishView.vue'), meta: { requiresAuth: true } },
      { path: 'user/profile', name: 'Profile', component: () => import('@/views/front/user/ProfileView.vue'), meta: { requiresAuth: true } },
      { path: 'user/my-publish', name: 'MyPublish', component: () => import('@/views/front/user/MyPublishView.vue'), meta: { requiresAuth: true } },
      { path: 'user/my-buy', name: 'MyBuy', component: () => import('@/views/front/user/MyBuyView.vue'), meta: { requiresAuth: true } },
      { path: 'user/my-sell', name: 'MySell', component: () => import('@/views/front/user/MySellView.vue'), meta: { requiresAuth: true } },
      { path: 'user/favorites', name: 'Favorites', component: () => import('@/views/front/user/FavoriteView.vue'), meta: { requiresAuth: true } },
      { path: 'user/messages', name: 'Messages', component: () => import('@/views/front/user/MessageView.vue'), meta: { requiresAuth: true } },
      { path: 'user/setting', name: 'Setting', component: () => import('@/views/front/user/SettingView.vue'), meta: { requiresAuth: true } }
    ]
  },
  { path: '/login', name: 'Login', component: () => import('@/views/front/LoginView.vue') },
  { path: '/register', name: 'Register', component: () => import('@/views/front/RegisterView.vue') },
  { path: '/admin/login', name: 'AdminLogin', component: () => import('@/views/admin/AdminLoginView.vue') },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { admin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/admin/DashboardView.vue') },
      { path: 'users', name: 'AdminUsers', component: () => import('@/views/admin/UserManageView.vue') },
      { path: 'products', name: 'AdminProducts', component: () => import('@/views/admin/ProductAuditView.vue') },
      { path: 'reports', name: 'AdminReports', component: () => import('@/views/admin/ReportManageView.vue') },
      { path: 'notices', name: 'AdminNotices', component: () => import('@/views/admin/NoticeManageView.vue') },
      { path: 'categories', name: 'AdminCategories', component: () => import('@/views/admin/CategoryManageView.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 无需登录即可访问的公开页面
const PUBLIC_PATHS = ['/login', '/register', '/admin/login']

router.beforeEach((to) => {
  const userStore = useUserStore()

  // 后台管理端：必须是管理员身份
  if (to.meta.admin && !userStore.isAdmin) {
    return '/admin/login'
  }

  // 前台整站强制登录：非公开页面、未登录一律跳登录页
  const isPublic = PUBLIC_PATHS.includes(to.path)
  if (!isPublic && !to.meta.admin && !userStore.isLogin) {
    return '/login'
  }

  // 已登录访问前台登录 / 注册页，回到首页
  if ((to.path === '/login' || to.path === '/register') && userStore.isLogin) {
    return '/'
  }
  // 已是管理员访问后台登录页，直接进仪表盘
  if (to.path === '/admin/login' && userStore.isAdmin) {
    return '/admin/dashboard'
  }
  return true
})

export default router
