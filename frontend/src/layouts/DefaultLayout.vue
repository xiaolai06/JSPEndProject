<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const nickname = computed(() => userStore.userInfo?.nickname || '用户')
const role = computed(() => userStore.role)

const menus = computed(() => {
  if (role.value === 2) {
    return [
      { label: '首页', path: '/home' },
      { label: '参加考试', path: '/exam' },
      { label: '错题本', path: '/mistake' }
    ]
  }

  if (role.value === 1) {
    return [
      { label: '我的班级', path: '/class' },
      { label: '题库管理', path: '/bank' },
      { label: '考试管理', path: '/exam-manage' }
    ]
  }

  return [{ label: '用户管理', path: '/users' }]
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <p class="badge">JSPEndProject</p>
        <h2>智考宝</h2>
        <p class="sidebar-tip">已登录后进入正式业务结构</p>
      </div>

      <nav class="menu-list">
        <button
          v-for="item in menus"
          :key="item.path"
          class="menu-item"
          :class="{ active: route.path === item.path }"
          @click="router.push(item.path)"
        >
          {{ item.label }}
        </button>
      </nav>
    </aside>

    <section class="main-panel">
      <header class="topbar">
        <div>
          <p class="topbar-title">欢迎回来</p>
          <p class="topbar-subtitle">{{ nickname }}</p>
        </div>
        <button class="logout" @click="handleLogout">退出登录</button>
      </header>

      <main class="page-panel">
        <router-view />
      </main>
    </section>
  </div>
</template>
