<template>
  <div class="page">
    <div class="container-narrow">
      <div class="auth-card card">
        <div class="auth-head">
          <span class="brand-mark" style="margin: 0 auto 14px">风</span>
          <h1 class="display">创建账号</h1>
          <p class="small muted">注册即刻开始，预约你的第一位发型师</p>
        </div>

        <form class="stack gap-16" @submit.prevent="submit">
          <div class="field">
            <label for="username">用户名</label>
            <input id="username" v-model="form.username" class="input" placeholder="3-20 位字符" />
          </div>
          <div class="field">
            <label for="password">密码</label>
            <input id="password" v-model="form.password" class="input" type="password" placeholder="6-20 位字符" />
          </div>
          <div class="field">
            <label for="phone">手机号</label>
            <input id="phone" v-model="form.phone" class="input" placeholder="11 位手机号" maxlength="11" />
          </div>
          <div class="field">
            <label for="nickname">昵称（选填）</label>
            <input id="nickname" v-model="form.nickname" class="input" placeholder="怎么称呼你" />
          </div>

          <p v-if="error" class="error-text">{{ error }}</p>

          <button class="btn btn-primary btn-block" type="submit" :disabled="loading">
            {{ loading ? '注册中…' : '注册并登录' }}
          </button>
        </form>

        <p class="switch">已有账号？<router-link to="/login">去登录</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({ username: '', password: '', phone: '', nickname: '' })
const error = ref('')
const loading = ref(false)

function validate() {
  if (form.username.trim().length < 3 || form.username.trim().length > 20) return '用户名长度需为 3-20 位'
  if (form.password.length < 6 || form.password.length > 20) return '密码长度需为 6-20 位'
  if (!/^1[3-9]\d{9}$/.test(form.phone)) return '请输入正确的手机号'
  return ''
}

async function submit() {
  if (loading.value) return
  error.value = validate()
  if (error.value) return
  loading.value = true
  try {
    await auth.register({
      username: form.username.trim(),
      password: form.password,
      phone: form.phone,
      nickname: form.nickname.trim() || form.username.trim()
    })
    router.push('/')
  } catch (e) {
    error.value = e.message || '注册失败'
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

@media (max-width: 760px) {
  .auth-card { padding: 24px; }
}
</style>
