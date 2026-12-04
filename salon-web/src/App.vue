<template>
  <template v-if="isStaff">
    <router-view />
  </template>
  <template v-else>
    <AppHeader />
    <main>
      <router-view />
    </main>
    <SiteFooter />
  </template>
</template>

<script setup>
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import AppHeader from '@/components/AppHeader.vue'
import SiteFooter from '@/components/SiteFooter.vue'

const auth = useAuthStore()
const isStaff = computed(() => auth.user?.role === 1 || auth.user?.role === 2)
</script>
