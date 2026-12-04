<template>
  <span class="stars" :title="`${value} 分`">
    <span v-for="i in 5" :key="i">{{ i <= Math.round(value) ? '★' : '☆' }}</span>
    <span class="rating-num">{{ Number(value || 0).toFixed(1) }}</span>
  </span>
</template>

<script setup>
defineProps({
  value: { type: [Number, String], default: 0 }
})
</script>

<style scoped>
.rating-num {
  margin-left: 6px;
  color: var(--muted);
  font-size: 12px;
  letter-spacing: 0;
}
</style>
