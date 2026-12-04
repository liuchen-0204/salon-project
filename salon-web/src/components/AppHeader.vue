<template>
  <header class="site-header">
    <div class="container inner">
      <router-link to="/" class="brand">
        <span class="brand-mark">风</span>
        <span class="stack">
          <span class="brand-name">风尚 Salon</span>
          <span class="brand-sub">hair · style · salon</span>
        </span>
      </router-link>

      <!-- ========= 导航菜单（按角色切换） ========= -->
      <nav class="nav" :class="{ 'is-open': menuOpen }">
        <!-- 公共导航（所有人可见） -->
        <router-link
          v-for="item in publicNav"
          :key="item.to"
          :to="item.to"
          @click="menuOpen = false"
        >{{ item.label }}</router-link>

        <!-- 角色专属导航：顾客 -->
        <template v-if="role === 0">
          <router-link to="/recommend" @click="menuOpen = false">智能推荐</router-link>
        </template>

        <!-- 角色专属导航：发型师 -->
        <template v-else-if="role === 1">
          <router-link to="/stylist/dashboard" class="nav-accent" @click="menuOpen = false">📋 工作台</router-link>
        </template>

        <!-- 角色专属导航：管理员 -->
        <template v-else-if="role === 2">
          <router-link to="/admin" class="nav-accent" @click="menuOpen = false">🛠 管理后台</router-link>
        </template>
      </nav>

      <div class="header-actions">
        <form class="search-box" @submit.prevent="onSearch">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="7" />
            <path d="m20 20-3.5-3.5" stroke-linecap="round" />
          </svg>
          <input v-model="keyword" type="search" placeholder="搜索发型师 / 作品" />
        </form>

        <template v-if="auth.isLoggedIn">
          <!-- 快捷按钮：顾客 → 我的预约，发型师 → 工作台，管理员 → 后台 -->
          <router-link v-if="role === 0" to="/appointments" class="btn btn-outline btn-sm hide-sm">我的预约</router-link>
          <router-link v-else-if="role === 1" to="/stylist/dashboard" class="btn btn-outline btn-sm hide-sm">工作台</router-link>
          <router-link v-else-if="role === 2" to="/admin" class="btn btn-outline btn-sm hide-sm">管理后台</router-link>

          <div class="menu" ref="menuRef">
            <button class="avatar-btn" type="button" @click="open = !open" :title="auth.nickname">
              <img v-if="auth.user?.avatar" :src="assetUrl(auth.user.avatar)" :alt="auth.nickname" />
              <span v-else>{{ initial }}</span>
            </button>
            <div v-if="open" class="menu-panel">
              <div class="menu-head">
                <div class="strong">{{ auth.nickname }}</div>
                <div class="tiny muted">{{ roleText }}</div>
              </div>

              <!-- 顾客菜单项（已移除，顾客可通过头部快捷按钮进入我的预约） -->

              <!-- 发型师菜单项 -->
              <template v-if="role === 1">
                <router-link to="/stylist/dashboard" @click="open = false">📋 工作台</router-link>
                <router-link to="/appointments" @click="open = false">我的预约(作为顾客)</router-link>
              </template>

              <!-- 管理员菜单项 -->
              <template v-else-if="role === 2">
                <router-link to="/admin" @click="open = false">🛠 管理后台</router-link>
                <router-link to="/appointments" @click="open = false">我的预约(作为顾客)</router-link>
              </template>

              <button type="button" @click="logout">退出登录</button>
            </div>
          </div>
        </template>

        <template v-else>
          <router-link to="/login" class="btn btn-ghost btn-sm">登录</router-link>
          <router-link to="/register" class="btn btn-primary btn-sm">免费注册</router-link>
        </template>

        <button class="burger" type="button" @click="menuOpen = !menuOpen" aria-label="菜单">
          <span></span>
        </button>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { assetUrl } from '@/api/http'

const router = useRouter()
const auth = useAuthStore()

const role = computed(() => auth.user?.role)

const publicNav = [
  { to: '/', label: '首页' },
  { to: '/stylists', label: '发型师' },
  { to: '/works', label: '作品库' }
]

const keyword = ref('')
const menuOpen = ref(false)
const open = ref(false)
const menuRef = ref(null)

const initial = computed(() => (auth.nickname || '顾').slice(0, 1))
const roleText = computed(() => {
  const r = role.value
  return r === 2 ? '管理员' : r === 1 ? '发型师' : '会员顾客'
})

function onSearch() {
  const q = keyword.value.trim()
  if (!q) return
  router.push({ name: 'search', query: { q } })
  keyword.value = ''
}

function logout() {
  auth.clear()
  open.value = false
  router.push('/')
}

function onClickOutside(e) {
  if (menuRef.value && !menuRef.value.contains(e.target)) open.value = false
}

onMounted(() => document.addEventListener('click', onClickOutside))
onBeforeUnmount(() => document.removeEventListener('click', onClickOutside))
</script>

<style scoped>
.nav-accent {
  color: var(--accent, #b08968) !important;
  font-weight: 600;
}
.hide-sm { }
@media (max-width: 760px) {
  .hide-sm { display: none; }
}
</style>
