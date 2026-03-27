<script setup>
import { reactive, ref } from 'vue'
import {
  registerApi,
  loginApi,
  saveToken,
  clearToken,
  getToken
} from './api/auth'

const activeTab = ref('login')
const loading = ref(false)
const message = reactive({ type: '', text: '' })

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const token = ref(getToken())

function setMessage(type, text) {
  message.type = type
  message.text = text
}

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) {
    setMessage('error', '请先填写登录账号和密码')
    return
  }

  loading.value = true
  try {
    const res = await loginApi(loginForm)
    saveToken(res.token)
    token.value = res.token
    setMessage('success', `登录成功，欢迎你：${res.nickname || res.username}`)
  } catch (err) {
    setMessage('error', err?.message || '登录失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.nickname || !registerForm.password || !registerForm.confirmPassword) {
    setMessage('error', '请完整填写注册信息')
    return
  }

  loading.value = true
  try {
    await registerApi(registerForm)
    setMessage('success', '注册成功，请切换到登录页登录')
    activeTab.value = 'login'
    loginForm.username = registerForm.username
    loginForm.password = ''
  } catch (err) {
    setMessage('error', err?.message || '注册失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

function handleLogout() {
  clearToken()
  token.value = ''
  setMessage('success', '已退出登录')
}
</script>

<template>
  <main class="auth-shell">
    <section class="auth-card">
      <header class="auth-header">
        <p class="badge">JSPEndProject</p>
        <h1>登录 / 注册</h1>
        <p class="subtitle">前端已接入后端认证接口：<code>/api/auth/login</code>、<code>/api/auth/register</code></p>
      </header>

      <div class="tabs">
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'login' }"
          @click="activeTab = 'login'"
        >
          登录
        </button>
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'register' }"
          @click="activeTab = 'register'"
        >
          注册
        </button>
      </div>

      <form v-if="activeTab === 'login'" class="form" @submit.prevent="handleLogin">
        <label>
          用户名
          <input v-model.trim="loginForm.username" placeholder="请输入账号" />
        </label>
        <label>
          密码
          <input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </label>
        <button class="submit" :disabled="loading" type="submit">
          {{ loading ? '登录中...' : '立即登录' }}
        </button>
      </form>

      <form v-else class="form" @submit.prevent="handleRegister">
        <label>
          用户名
          <input v-model.trim="registerForm.username" placeholder="3-20位字母数字下划线" />
        </label>
        <label>
          昵称
          <input v-model.trim="registerForm.nickname" placeholder="请输入昵称" />
        </label>
        <label>
          密码
          <input v-model="registerForm.password" type="password" placeholder="6-32位密码" />
        </label>
        <label>
          确认密码
          <input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" />
        </label>
        <button class="submit" :disabled="loading" type="submit">
          {{ loading ? '提交中...' : '立即注册' }}
        </button>
      </form>

      <div v-if="message.text" class="notice" :class="message.type">
        {{ message.text }}
      </div>

      <section class="token-box">
        <p class="token-title">当前 Token（登录成功后会保存到 localStorage）</p>
        <p class="token-value">{{ token || '暂无 Token' }}</p>
        <button v-if="token" class="logout" @click="handleLogout">退出登录</button>
      </section>
    </section>
  </main>
</template>
