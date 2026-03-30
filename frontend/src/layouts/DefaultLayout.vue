<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const nickname = computed(() => userStore.userInfo?.nickname || userStore.userInfo?.username || '用户')
const role = computed(() => userStore.role)

// 按角色显示不同菜单
const menus = computed(() => {
  if (role.value === 0) return [
    { path: '/users', label: '用户管理', icon: '👥' }
  ]
  if (role.value === 1) return [
    { path: '/class',       label: '我的班级', icon: '🏫' },
    { path: '/bank',        label: '题库管理', icon: '📚' },
    { path: '/exam-manage', label: '考试管理', icon: '📝' }
  ]
  return [
    { path: '/home',    label: '首页',   icon: '🏠' },
    { path: '/exam',    label: '参加考试', icon: '✏️' },
    { path: '/mistake', label: '错题本',  icon: '📖' }
  ]
})

const roleLabel = computed(() => {
  const map = { 0: '管理员', 1: '教师', 2: '学生' }
  return map[role.value] ?? '用户'
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-logo">
        <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
          <rect width="48" height="48" rx="12" fill="#2563EB"/>
          <path d="M14 24l8 8 12-16" stroke="#fff" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <span>智考宝</span>
      </div>

      <nav class="sidebar-nav">
        <router-link
          v-for="menu in menus"
          :key="menu.path"
          :to="menu.path"
          class="nav-item"
          :class="{ active: route.path === menu.path }"
        >
          <span class="nav-icon">{{ menu.icon }}</span>
          <span>{{ menu.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <div class="avatar">{{ nickname.charAt(0) }}</div>
          <div class="user-detail">
            <p class="user-name">{{ nickname }}</p>
            <p class="user-role">{{ roleLabel }}</p>
          </div>
        </div>
        <button class="logout-btn" @click="handleLogout">退出</button>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <header class="topbar">
        <h2 class="page-title">{{ menus.find(m => m.path === route.path)?.label || '首页' }}</h2>
      </header>
      <div class="page-body">
        <router-view />
      </div>
    </main>
  </div>
</template>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: #f1f5f9;
  font-family: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* ---- 侧边栏 ---- */
.sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #1e293b;
  display: flex;
  flex-direction: column;
  padding: 0;
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  z-index: 100;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 28px 24px 24px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 2px;
  border-bottom: 1px solid rgba(255,255,255,0.07);
}

.sidebar-logo svg {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 10px;
  color: #94a3b8;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: background 0.15s, color 0.15s;
}

.nav-item:hover {
  background: rgba(255,255,255,0.07);
  color: #e2e8f0;
}

.nav-item.active {
  background: #2563eb;
  color: #fff;
}

.nav-icon {
  font-size: 16px;
  width: 20px;
  text-align: center;
}

.sidebar-footer {
  padding: 16px 16px 20px;
  border-top: 1px solid rgba(255,255,255,0.07);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #2563eb;
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-detail {
  overflow: hidden;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  color: #e2e8f0;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  font-size: 11px;
  color: #64748b;
  margin: 2px 0 0;
}

.logout-btn {
  width: 100%;
  height: 34px;
  background: rgba(239,68,68,0.12);
  color: #f87171;
  border: 1px solid rgba(239,68,68,0.2);
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.15s;
}

.logout-btn:hover {
  background: rgba(239,68,68,0.22);
}

/* ---- 主内容区 ---- */
.main-content {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.topbar {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  padding: 0 28px;
  position: sticky;
  top: 0;
  z-index: 50;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
}

.page-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.page-body {
  flex: 1;
  padding: 28px;
}
</style>
