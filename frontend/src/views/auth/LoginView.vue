<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { loginApi } from '../../api/auth'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const showPassword = ref(false)
const message = reactive({ type: '', text: '' })
const form = reactive({
  username: '',
  password: ''
})

function setMessage(type, text) {
  message.type = type
  message.text = text
  if (type === 'error') {
    // 模拟 Element Plus 的消息提醒，如果有全局配置的话
  }
}

async function handleLogin() {
  if (!form.username || !form.password) {
    setMessage('error', '请先填写登录账号和密码')
    return
  }

  loading.value = true
  try {
    const data = await loginApi(form)
    userStore.setLogin(data)
    setMessage('success', `登录成功，欢迎回来`)
    setTimeout(() => router.push('/home'), 500)
  } catch (err) {
    setMessage('error', err?.message || '登录失败，请稍后再试')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="bg-gradient-to-br from-blue-50 via-white to-blue-100 min-h-screen w-full flex flex-col items-center justify-center relative overflow-hidden antialiased font-body">
    <!-- Background Decoration -->
    <div class="absolute bottom-4 right-4 text-primary/10 w-auto h-auto pointer-events-none opacity-30 select-none">
      <span class="material-symbols-outlined text-[200px]">school</span>
    </div>

    <!-- Main Login Card -->
    <main class="w-full max-w-[400px] px-8 py-10 bg-surface-container-lowest/95 backdrop-blur-xl border border-white/50 rounded-2xl shadow-[0_8px_30px_rgb(0,74,198,0.12)] z-10 mx-4">
      <!-- Header -->
      <header class="text-center mb-8">
        <h1 class="text-3xl font-extrabold text-primary font-headline tracking-tighter mb-2">智考宝</h1>
        <p class="text-sm font-normal text-on-surface-variant">欢迎回来，请登录您的账号</p>
      </header>

      <!-- Login Form -->
      <form class="space-y-5" @submit.prevent="handleLogin">
        <!-- Username -->
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-on-surface-variant text-left">用户名</label>
          <div class="relative w-full h-11">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[20px]">person</span>
            <input 
              v-model.trim="form.username"
              class="w-full h-full pl-10 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="请输入用户名" 
              type="text"
            />
          </div>
        </div>

        <!-- Password -->
        <div class="space-y-1.5">
          <div class="flex justify-between items-center">
            <label class="block text-sm font-medium text-on-surface-variant text-left">密码</label>
            <router-link to="/forgot-password" class="text-xs text-primary hover:underline">忘记密码？</router-link>
          </div>
          <div class="relative w-full h-11">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[20px]">lock</span>
            <input 
              v-model="form.password"
              class="w-full h-full pl-10 pr-10 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="请输入密码" 
              :type="showPassword ? 'text' : 'password'"
            />
            <button 
              type="button"
              @click="showPassword = !showPassword"
              class="absolute right-3 top-1/2 -translate-y-1/2 text-outline hover:text-primary transition-colors"
            >
              <span class="material-symbols-outlined text-[20px]">{{ showPassword ? 'visibility_off' : 'visibility' }}</span>
            </button>
          </div>
        </div>

        <!-- Notice Message -->
        <div v-if="message.text" :class="['text-xs text-center p-2 rounded-lg transition-all', message.type === 'error' ? 'bg-error-container text-on-error-container' : 'bg-green-100 text-green-800']">
          {{ message.text }}
        </div>

        <!-- Action Button -->
        <button 
          class="w-full h-11 mt-2 bg-primary hover:bg-on-primary-fixed-variant text-on-primary text-sm font-semibold rounded-xl flex items-center justify-center gap-2 shadow-lg shadow-primary/20 transition-all active:scale-[0.98] disabled:opacity-70"
          type="submit"
          :disabled="loading"
        >
          {{ loading ? '登录中...' : '立即登录 →' }}
        </button>
      </form>

      <!-- Footer Link -->
      <footer class="text-center mt-8">
        <p class="text-sm text-on-surface-variant">
          还没有账号？ <router-link class="text-primary font-semibold hover:underline" to="/register">点击注册</router-link>
        </p>
      </footer>
    </main>

    <!-- Global Page Footer -->
    <footer class="absolute bottom-6 w-full text-center text-[10px] md:text-xs text-outline space-y-2 z-0">
      <p class="font-medium">© 2026 智考宝 Academic Portal. All Rights Reserved.</p>
      <nav class="flex justify-center items-center gap-3">
        <a class="hover:text-primary transition-colors" href="#">隐私政策</a>
        <span class="text-outline-variant">|</span>
        <a class="hover:text-primary transition-colors" href="#">用户协议</a>
        <span class="text-outline-variant">|</span>
        <a class="hover:text-primary transition-colors" href="#">技术支持</a>
      </nav>
    </footer>
  </div>
</template>

<style scoped>
.font-headline {
  font-family: 'Manrope', sans-serif;
}
.font-body {
  font-family: 'Inter', sans-serif;
}
</style>