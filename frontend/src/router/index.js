import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    component: () => import('../views/auth/LoginView.vue')
  },
  {
    path: '/register',
    component: () => import('../views/auth/RegisterView.vue')
  },
  {
    path: '/forgot-password',
    component: () => import('../views/auth/ForgotPasswordView.vue')
  },
  {
    path: '/',
    component: () => import('../layouts/DefaultLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', component: () => import('../views/student/HomeView.vue') },
      { path: 'exam', component: () => import('../views/student/ExamView.vue') },
      { path: 'mistake', component: () => import('../views/student/MistakeView.vue') },
      { path: 'class', component: () => import('../views/teacher/ClassView.vue') },
      { path: 'bank', component: () => import('../views/teacher/QuestionBankView.vue') },
      { path: 'exam-manage', component: () => import('../views/teacher/ExamManageView.vue') },
      { path: 'users', component: () => import('../views/admin/UserManageView.vue') }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return '/login'
  }

  if ((to.path === '/login' || to.path === '/register' || to.path === '/forgot-password') && userStore.isLoggedIn) {
    return '/home'
  }
})

export default router
