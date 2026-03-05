<template>
  <div class="login-page">
    <div class="grid-bg"></div>
    <div class="login-box">
      <h1 class="logo">周报助手</h1>
      <p class="tagline">WEEKLY REPORT · 定时发送</p>
      <form @submit.prevent="onSubmit" class="login-form">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" class="input" type="text" placeholder="请输入用户名" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" class="input" type="password" placeholder="请输入密码" required />
        </div>
        <p v-if="error" class="error">{{ error }}</p>
        <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
          {{ loading ? '登录中...' : '登 录' }}
        </button>
      </form>
    </div>
    <div class="corner corner-tl"></div>
    <div class="corner corner-tr"></div>
    <div class="corner corner-bl"></div>
    <div class="corner corner-br"></div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

async function onSubmit() {
  error.value = ''
  loading.value = true
  try {
    const res: any = await login(username.value, password.value)
    if (res?.code === 200 && res?.data) {
      userStore.setAuth(
        res.data.token,
        res.data.user,
        res.data.roles || [],
        res.data.permissions || []
      )
      router.push('/')
    } else {
      error.value = res?.message || '登录失败'
    }
  } catch (e: any) {
    error.value = e?.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.grid-bg {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 212, 170, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 212, 170, 0.03) 1px, transparent 1px);
  background-size: 40px 40px;
}

.login-box {
  position: relative;
  width: 100%;
  max-width: 400px;
  padding: 2.5rem;
  background: rgba(17, 24, 39, 0.9);
  border: 1px solid var(--border);
  border-radius: 16px;
  box-shadow: 0 0 60px var(--accent-glow);
}

.logo {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
  color: var(--accent);
  text-align: center;
  letter-spacing: 0.2em;
  margin-bottom: 0.25rem;
}

.tagline {
  font-size: 0.75rem;
  color: var(--text-muted);
  text-align: center;
  letter-spacing: 0.3em;
  margin-bottom: 2rem;
}

.login-form .form-group {
  margin-bottom: 1.25rem;
}

.btn-block {
  width: 100%;
  margin-top: 0.5rem;
  padding: 0.85rem;
  font-size: 1rem;
}

.error {
  color: var(--danger);
  font-size: 0.85rem;
  margin-bottom: 0.5rem;
}

.corner {
  position: absolute;
  width: 60px;
  height: 60px;
  border-color: var(--accent);
  border-style: solid;
  border-width: 0;
  opacity: 0.4;
}

.corner-tl { top: 24px; left: 24px; border-top-width: 2px; border-left-width: 2px; }
.corner-tr { top: 24px; right: 24px; border-top-width: 2px; border-right-width: 2px; }
.corner-bl { bottom: 24px; left: 24px; border-bottom-width: 2px; border-left-width: 2px; }
.corner-br { bottom: 24px; right: 24px; border-bottom-width: 2px; border-right-width: 2px; }
</style>
