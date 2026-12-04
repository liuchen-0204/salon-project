<template>
  <div v-if="pages > 1" class="pager">
    <button class="btn btn-outline btn-sm" :disabled="current <= 1" @click="go(current - 1)">上一页</button>
    <button
      v-for="p in visiblePages"
      :key="p"
      class="pager-num"
      :class="{ 'is-active': p === current }"
      type="button"
      @click="go(p)"
    >
      {{ p }}
    </button>
    <button class="btn btn-outline btn-sm" :disabled="current >= pages" @click="go(current + 1)">
      下一页
    </button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  current: { type: Number, default: 1 },
  pages: { type: Number, default: 1 }
})
const emit = defineEmits(['change'])

const visiblePages = computed(() => {
  const total = props.pages
  const cur = props.current
  if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1)
  const start = Math.max(2, Math.min(cur - 2, total - 4))
  const list = Array.from({ length: 5 }, (_, i) => start + i)
  return [1, ...(start > 2 ? ['…'] : []), ...list, ...(start + 4 < total ? ['…'] : [total])]
})

function go(p) {
  if (typeof p !== 'number' || p === props.current) return
  emit('change', p)
}
</script>

<style scoped>
.pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 36px;
  flex-wrap: wrap;
}

.pager-num {
  min-width: 34px;
  height: 34px;
  border: 1px solid transparent;
  border-radius: 10px;
  background: transparent;
  color: var(--ink-soft);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.pager-num:hover { background: var(--accent-soft); }

.pager-num.is-active {
  background: var(--ink);
  color: #fff;
}

.pager-num:disabled { cursor: default; }
</style>
