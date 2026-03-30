import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/login',    component: () => import('../views/auth/LoginView.vue') },
  { path: '/register', component: () => import('../views/auth/RegisterView.vue') },
  {
    path: '/',
    component: () => import('../layouts/DefaultLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      // 学生
      { path: 'home',    component: () => import('../views/student/HomeView.vue') },
      { path: 'exam',    component: () => import('../views/student/ExamView.vue') },
      { path: 'mistake', component: () => import('../views/student/MistakeView.vue') },
      // 教师
      { path: 'class',       component: () => import('../views/teacher/ClassView.vue') },
      { path: 'bank',        component: () => import('../views/teacher/QuestionBankView.vue') },
      { path: 'exam-manage', component: () => import('../views/teacher/ExamManageView.vue') },
      // 管理员
      { path: 'users', component: () => import('../views/admin/UserManageView.vue') },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫：未登录访问需要认证的页面 -> 自动跳转登录页
router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return '/login'
  }
})

export default router
