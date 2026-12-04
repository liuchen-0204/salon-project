<template>
  <div class="page">
    <div class="container-narrow">
      <div class="auth-card card">
        <div class="auth-head">
          <span class="brand-mark" style="margin: 0 auto 14px">风</span>
          <h1 class="display">欢迎回来</h1>
          <p class="small muted">登录后即可预约、查看我的订单与个性化推荐</p>
        </div>

        <form class="stack gap-16" @submit.prevent="submit">
          <div class="field">
            <label for="username">用户名</label>
            <input id="username" v-model="form.username" class="input" autocomplete="username" placeholder="请输入用户名" />
          </div>
          <div class="field">
            <label for="password">密码</label>
            <input
              id="password"
              v-model="form.password"
              class="input"
              type="password"
              autocomplete="current-password"
              placeholder="请输入密码"
            />
          </div>

          <p v-if="error" class="error-text">{{ error }}</p>

          <button class="btn btn-primary btn-block" type="submit" :disabled="loading">
            {{ loading ? '登录中…' : '登录' }}
          </button>
        </form>

        <p class="switch">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </p>

        <div class="demo">
          <span class="tiny muted">演示账号（密码 123456）</span>
          <div class="demo-row">
            <button type="button" @click="quick('alice')">顾客 alice</button>
            <button type="button" @click="quick('kevin')">发型师 kevin</button>
            <button type="button" @click="quick('admin')">管理员 admin</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const form = reactive({ username: '', password: '' })
const error = ref('')
const loading = ref(false)

function quick(username) {
  form.username = username
  form.password = '123456'
  error.value = ''
}

async function submit() {
  if (loading.value) return
  error.value = ''
  if (!form.username.trim() || !form.password) {
    error.value = '请输入用户名与密码'
    return
  }
  loading.value = true
  try {
    await auth.login({ username: form.username.trim(), password: form.password })
    const redirect = route.query.redirect
    router.push(typeof redirect === 'string' && redirect.startsWith('/') ? redirect : '/')
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-card { max-width: 440px; margin: 24px auto 0; padding: 34px; }
.auth-head { text-align: center; margin-bottom: 26px; }
.auth-head h1 { font-size: 28px; margin-bottom: 6px; }
.switch { text-align: center; margin-top: 18px; font-size: 13px; color: var(--muted); }
.switch a { color: var(--accent-deep); font-weight: 600; }
.demo { margin-top: 22px; padding-top: 18px; border-top: 1px dashed var(--rule); text-align: center; }
.demo-row { display: flex; gap: 8px; justify-content: center; flex-wrap: wrap; margin-top: 10px; }
.demo-row button {
  padding: 6px 12px; border: 1px solid var(--rule); border-radius: 999px;
  background: var(--surface); font-size: 12px; color: var(--ink-soft); cursor: pointer;
}
.demo-row button:hover { border-color: var(--accent); color: var(--accent-deep); }

@media (max-width: 760px) {
  .auth-card { padding: 24px; }
}
</style>
