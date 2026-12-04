<template>
  <div class="empty">
    <h3>{{ title }}</h3>
    <p class="small">{{ description }}</p>
    <div v-if="$slots.default" style="margin-top: 16px">
      <slot />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, default: '暂无内容' },
  description: { type: String, default: '换个条件试试看' }
})
</script>
