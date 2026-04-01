<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const message = reactive({ type: '', text: '' })
const form = reactive({
  username: '',
  newPassword: '',
  confirmPassword: ''
})

function setMessage(type, text) {
  message.type = type
  message.text = text
}

async function handleResetPassword() {
  if (!form.username || !form.newPassword || !form.confirmPassword) {
    setMessage('error', '请完整填写信息')
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    setMessage('error', '两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    // 这里未来对接修改密码接口
    // await resetPasswordApi(form)
    setMessage('success', '密码重置成功，请使用新密码登录')
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (err) {
    setMessage('error', err?.message || '重置失败，请核对用户名')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="bg-gradient-to-br from-blue-50 via-white to-blue-100 min-h-screen w-full flex flex-col items-center justify-center relative overflow-hidden antialiased font-body">
    <!-- Background Decoration -->
    <div class="absolute bottom-4 right-4 text-primary/10 w-auto h-auto pointer-events-none opacity-30 select-none">
      <span class="material-symbols-outlined text-[200px]">lock_reset</span>
    </div>

    <!-- Main Card -->
    <main class="w-full max-w-[400px] px-8 py-10 bg-surface-container-lowest/95 backdrop-blur-xl border border-white/50 rounded-2xl shadow-[0_8px_30px_rgb(0,74,198,0.12)] z-10 mx-4">
      <!-- Header -->
      <header class="text-center mb-8">
        <h1 class="text-3xl font-extrabold text-primary font-headline tracking-tighter mb-2">找回密码</h1>
        <p class="text-sm font-normal text-on-surface-variant">重置您的账户密码</p>
      </header>

      <!-- Form -->
      <form class="space-y-5" @submit.prevent="handleResetPassword">
        <!-- Username -->
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-on-surface-variant text-left">用户名</label>
          <div class="relative w-full h-11">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[20px]">person</span>
            <input 
              v-model.trim="form.username"
              class="w-full h-full pl-10 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="请输入您的用户名" 
              type="text"
            />
          </div>
        </div>

        <!-- New Password -->
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-on-surface-variant text-left">新密码</label>
          <div class="relative w-full h-11">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[20px]">lock</span>
            <input 
              v-model="form.newPassword"
              class="w-full h-full pl-10 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="请输入新密码" 
              type="password"
            />
          </div>
        </div>

        <!-- Confirm Password -->
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-on-surface-variant text-left">确认新密码</label>
          <div class="relative w-full h-11">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-outline material-symbols-outlined text-[20px]">lock_reset</span>
            <input 
              v-model="form.confirmPassword"
              class="w-full h-full pl-10 pr-4 bg-surface-container-lowest border border-outline-variant/60 rounded-xl text-sm text-on-surface focus:ring-2 focus:ring-primary focus:border-transparent outline-none transition-all placeholder:text-outline-variant"
              placeholder="请再次输入新密码" 
              type="password"
            />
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
          {{ loading ? '处理中...' : '提交重置 →' }}
        </button>
      </form>

      <!-- Footer Link -->
      <footer class="text-center mt-8">
        <p class="text-sm text-on-surface-variant">
          想起来了？ <router-link class="text-primary font-semibold hover:underline" to="/login">返回登录</router-link>
        </p>
      </footer>
    </main>

    <!-- Global Page Footer -->
    <footer class="absolute bottom-6 w-full text-center text-[10px] md:text-xs text-outline space-y-2 z-0">
      <p class="font-medium">© 2026 智考宝 Academic Portal. All Rights Reserved.</p>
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