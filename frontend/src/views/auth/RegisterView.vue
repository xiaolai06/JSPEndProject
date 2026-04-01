<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { registerApi } from '../../api/auth'

const router = useRouter()
const loading = ref(false)
const showPassword = ref(false)
const message = reactive({ type: '', text: '' })
const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  agree: false
})

function setMessage(type, text) {
  message.type = type
  message.text = text
}

async function handleRegister() {
  if (!form.username || !form.nickname || !form.password || !form.confirmPassword) {
    setMessage('error', '请完整填写注册信息')
    return
  }
  if (form.password !== form.confirmPassword) {
    setMessage('error', '两次输入的密码不一致')
    return
  }
  if (!form.agree) {
    setMessage('error', '请先阅读并同意用户协议')
    return
  }

  loading.value = true
  try {
    await registerApi(form)
    setMessage('success', '注册成功，即将前往登录页')
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (err) {
    setMessage('error', err?.message || '注册失败，请稍后再试')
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

    <!-- Main Registration Card -->
    <main class="w-full max-w-[400px] px-8 py-8 bg-surface-container-lowest/95 backdrop-blur-xl border border-white/50 rounded-2xl shadow-[0_8px_30px_rgb(0,74,198,0.12)] z-10 mx-4">
      <!-- Header -->
      <header class="text-center mb-6">
        <h1 class="text-3xl font-extrabold text-primary font-headline tracking-tighter mb-2">智考宝</h1>
        <p class="text-sm font-normal text-on-surface-variant">加入智考宝，开启高效刷题之旅</p>
      </header>

      <!-- Registration Form -->
      <form class="space-y-4" @submit.prevent="handleRegister">
        <!-- Username -->
        <div class="space-y-1">
          <label class="block text-xs font-medium text-on-surface-variant text-left">用户名</label>
          <div class="relative w-full h-10">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[18px]">person</span>
            <input 
              v-model.trim="form.username"
              class="w-full h-full pl-9 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="3-20位字母数字下划线" 
              type="text"
            />
          </div>
        </div>

        <!-- Nickname -->
        <div class="space-y-1">
          <label class="block text-xs font-medium text-on-surface-variant text-left">昵称</label>
          <div class="relative w-full h-10">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[18px]">badge</span>
            <input 
              v-model.trim="form.nickname"
              class="w-full h-full pl-9 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="大家如何称呼你" 
              type="text"
            />
          </div>
        </div>

        <!-- Password -->
        <div class="space-y-1">
          <label class="block text-xs font-medium text-on-surface-variant text-left">设置密码</label>
          <div class="relative w-full h-10">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[18px]">lock</span>
            <input 
              v-model="form.password"
              class="w-full h-full pl-9 pr-9 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="至少 6 位字符" 
              :type="showPassword ? 'text' : 'password'"
            />
            <button 
              type="button" 
              @click="showPassword = !showPassword"
              class="absolute right-3 top-1/2 -translate-y-1/2 text-outline hover:text-primary transition-colors"
            >
              <span class="material-symbols-outlined text-[18px]">{{ showPassword ? 'visibility_off' : 'visibility' }}</span>
            </button>
          </div>
        </div>

        <!-- Confirm Password -->
        <div class="space-y-1">
          <label class="block text-xs font-medium text-on-surface-variant text-left">确认密码</label>
          <div class="relative w-full h-10">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[18px]">lock_reset</span>
            <input 
              v-model="form.confirmPassword"
              class="w-full h-full pl-9 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="请再次输入密码" 
              type="password"
            />
          </div>
        </div>

        <!-- Terms & Conditions -->
        <div class="flex items-center gap-2 mt-4">
          <input 
            v-model="form.agree"
            id="terms"
            class="w-4 h-4 rounded border-outline-variant text-primary focus:ring-primary cursor-pointer" 
            type="checkbox"
          />
          <label class="text-[11px] text-on-surface-variant cursor-pointer" for="terms">
            我已阅读并同意 <a class="text-primary hover:underline font-medium" href="#">《用户协议》</a>
          </label>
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
          {{ loading ? '处理中...' : '立即注册 →' }}
        </button>
      </form>

      <!-- Footer Link -->
      <footer class="text-center mt-6">
        <p class="text-sm text-on-surface-variant">
          已有账号？ <router-link class="text-primary font-semibold hover:underline" to="/login">点击登录</router-link>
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