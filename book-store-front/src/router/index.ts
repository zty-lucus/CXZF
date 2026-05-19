import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    component: () => import('@/layouts/BlankLayout.vue'),
    children: [
      { path: '', name: 'Login', component: () => import('@/views/login/LoginView.vue') }
    ]
  },
  {
    path: '/register',
    component: () => import('@/layouts/BlankLayout.vue'),
    children: [
      { path: '', name: 'Register', component: () => import('@/views/register/RegisterView.vue') }
    ]
  },
  {
    path: '/taobao/callback',
    component: () => import('@/layouts/BlankLayout.vue'),
    children: [
      { path: '', name: 'TaobaoCallback', component: () => import('@/views/taobao/TaobaoCallbackView.vue') }
    ]
  },
  {
    path: '/tmall/callback',
    component: () => import('@/layouts/BlankLayout.vue'),
    children: [
      { path: '', name: 'TmallCallback', component: () => import('@/views/taobao/TaobaoCallbackView.vue') }
    ]
  },
  {
    path: '/',
    component: () => import('@/layouts/DefaultLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/DashboardView.vue'), meta: { title: '工作台' } },
      { path: 'search', name: 'Search', component: () => import('@/views/search/SearchView.vue'), meta: { title: 'AI商品搜索' } },
      { path: 'competitor', name: 'CompetitorAnalysis', component: () => import('@/views/competitor/CompetitorAnalysisView.vue'), meta: { title: '竞品分析' } },
      { path: 'ai-image', name: 'AiImage', component: () => import('@/views/ai-image/AiImageView.vue'), meta: { title: 'AI改图' } },
      { path: 'product', name: 'ProductList', component: () => import('@/views/product/ProductListView.vue'), meta: { title: '商品管理' } },
      { path: 'product/add', name: 'ProductAdd', component: () => import('@/views/product/ProductEditView.vue'), meta: { title: '新增商品' } },
      { path: 'product/edit/:id', name: 'ProductEdit', component: () => import('@/views/product/ProductEditView.vue'), meta: { title: '编辑商品' } },
      { path: 'product/detail/:id', name: 'ProductDetail', component: () => import('@/views/product/ProductDetailView.vue'), meta: { title: '商品详情' } },
      { path: 'upload', name: 'UploadList', component: () => import('@/views/upload/UploadListView.vue'), meta: { title: '上传淘宝' } },
      { path: 'history', name: 'UploadHistory', component: () => import('@/views/history/UploadHistoryView.vue'), meta: { title: '上传历史' } },
      { path: 'category', name: 'Category', component: () => import('@/views/category/CategoryManageView.vue'), meta: { title: '分类管理' } },
      { path: 'taobao/auth', name: 'TaobaoAuth', component: () => import('@/views/taobao/TaobaoAuthView.vue'), meta: { title: '淘宝授权' } },
      { path: 'settings', name: 'Settings', component: () => import('@/views/settings/SystemSettingsView.vue'), meta: { title: '系统设置', requiresAdmin: true } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/profile/ProfileView.vue'), meta: { title: '个人中心' } },
      { path: 'workflow/style-analysis', name: 'StyleAnalysis', component: () => import('@/views/workflow/StyleAnalysisView.vue'), meta: { title: '竞品风格分析' } },
      { path: 'workflow/style-process', name: 'StyleProcess', component: () => import('@/views/workflow/StyleProcessView.vue'), meta: { title: 'AI风格化处理' } },
      { path: 'workflow/upload-confirm', name: 'UploadConfirm', component: () => import('@/views/workflow/UploadConfirmView.vue'), meta: { title: '确认上传' } },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
const publicPaths = ['/login', '/register', '/taobao/callback', '/tmall/callback']
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (!publicPaths.includes(to.path) && !token) {
    next('/login')
    return
  }
  // 管理员专属页面校验（后端也会二次校验）
  if (to.meta.requiresAdmin) {
    try {
      const payload = JSON.parse(atob(token!.split('.')[1]))
      if (payload.role !== 'admin') {
        next('/dashboard')
        return
      }
    } catch {
      // token 解析失败，放行让后端拦截
    }
  }
  next()
})

export default router
