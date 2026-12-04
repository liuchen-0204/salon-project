<template>
  <article class="stylist-card card">
    <router-link :to="`/stylists/${stylist.id}`" class="portrait">
      <img :src="assetUrl(stylist.avatar)" :alt="stylist.realName" loading="lazy" />
      <span class="years">{{ stylist.experienceYears }} 年经验</span>
    </router-link>
    <div class="body">
      <div class="spread">
        <div>
          <h3>
            <router-link :to="`/stylists/${stylist.id}`">{{ stylist.realName }}</router-link>
          </h3>
          <p class="tiny muted">{{ stylist.title }}</p>
        </div>
        <StarRating :value="stylist.rating" />
      </div>
      <div class="tags">
        <span v-for="tag in tags" :key="tag" class="tag">{{ tag }}</span>
      </div>
      <div class="spread meta">
        <span class="tiny muted">已服务 {{ stylist.orderCount }} 单</span>
        <router-link :to="`/booking/${stylist.id}`" class="btn btn-primary btn-sm">立即预约</router-link>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { assetUrl } from '@/api/http'
import StarRating from '@/components/StarRating.vue'

const props = defineProps({
  stylist: { type: Object, required: true }
})

const tags = computed(() =>
  (props.stylist.tags || '')
    .split(',')
    .map((t) => t.trim())
    .filter(Boolean)
    .slice(0, 3)
)
</script>

<style scoped>
.stylist-card {
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.stylist-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow);
}

.portrait {
  position: relative;
  display: block;
  aspect-ratio: 4 / 3.4;
  overflow: hidden;
  background: var(--bg-deep);
}

.portrait img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.stylist-card:hover .portrait img { transform: scale(1.05); }

.years {
  position: absolute;
  left: 12px;
  top: 12px;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(28, 25, 23, 0.72);
  color: #fff;
  font-size: 11px;
  letter-spacing: 0.04em;
  backdrop-filter: blur(4px);
}

.body {
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.body h3 { font-size: 17px; }

.tags { display: flex; flex-wrap: wrap; gap: 6px; }

.meta {
  border-top: 1px solid var(--rule);
  padding-top: 12px;
}
</style>
