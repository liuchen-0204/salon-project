<template>
  <span class="cat-icon">
    <svg v-if="name === 'scissors'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <circle cx="6" cy="18" r="2.6" />
      <circle cx="18" cy="18" r="2.6" />
      <path d="M8 16 18.5 3.5M16 16 5.5 3.5" stroke-linecap="round" />
    </svg>
    <svg v-else-if="name === 'palette'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <path d="M12 3a9 9 0 1 0 0 18c1.6 0 2-1 2-2 0-1.6-1.6-1.8-1.6-3.2 0-1.2 1-2.2 2.2-2.2H17A4 4 0 0 0 21 9.6C21 5.9 17 3 12 3Z" />
      <circle cx="8" cy="8" r="1.1" />
      <circle cx="5.6" cy="12.4" r="1.1" />
      <circle cx="12.6" cy="6.2" r="1.1" />
    </svg>
    <svg v-else-if="name === 'barber'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <rect x="8" y="3" width="8" height="18" rx="3" />
      <path d="M8 8.5h8M8 12h8M8 15.5h8" stroke-linecap="round" />
    </svg>
    <svg v-else-if="name === 'lotion'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <path d="M9 8h6v12a1 1 0 0 1-1 1H10a1 1 0 0 1-1-1V8Z" stroke-linejoin="round" />
      <path d="M10 8V5.5h4V8M11.4 3h1.2" stroke-linecap="round" />
    </svg>
    <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
      <circle cx="12" cy="7.5" r="3.2" />
      <path d="M5 20c0-3.6 3.1-6 7-6s7 2.4 7 6" stroke-linecap="round" />
    </svg>
  </span>
</template>

<script setup>
defineProps({
  name: { type: String, default: '' }
})
</script>

<style scoped>
.cat-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  background: var(--accent-soft);
  color: var(--accent-deep);
  flex-shrink: 0;
}

.cat-icon svg { width: 24px; height: 24px; }
</style>
