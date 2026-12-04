<template>
  <article class="work-card">
    <div class="media">
      <img :src="assetUrl(item.imageUrl)" :alt="item.title" loading="lazy" />
      <div class="overlay">
        <div class="overlay-text">
          <p class="tiny">{{ item.description }}</p>
          <router-link
            v-if="item.stylistId"
            :to="`/stylists/${item.stylistId}`"
            class="btn btn-outline btn-sm"
          >
            查看发型师
          </router-link>
        </div>
      </div>
    </div>
    <div class="foot">
      <div class="stack" style="gap: 2px; min-width: 0">
        <h4>{{ item.title }}</h4>
        <span class="tiny muted ellipsis">{{ item.tags }}</span>
      </div>
      <button
        class="like"
        :class="{ 'is-liked': liked }"
        type="button"
        @click="onLike"
        :title="liked ? '已点赞' : '点赞作品'"
      >
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
          <path
            d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"
            stroke-linejoin="round"
          />
        </svg>
        <span>{{ item.likes }}</span>
      </button>
    </div>
  </article>
</template>

<script setup>
import { ref } from 'vue'
import { assetUrl } from '@/api/http'
import { likePortfolio } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'

const props = defineProps({
  item: { type: Object, required: true }
})

const auth = useAuthStore()
const router = useRouter()
const liked = ref(false)
const pending = ref(false)

async function onLike() {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  if (liked.value || pending.value) return
  pending.value = true
  try {
    await likePortfolio(props.item.id)
    props.item.likes += 1
    liked.value = true
  } catch (e) {
    // 点赞失败不打断浏览
    console.warn(e.message)
  } finally {
    pending.value = false
  }
}
</script>

<style scoped>
.work-card {
  background: var(--surface);
  border: 1px solid var(--rule);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.work-card:hover { transform: translateY(-3px); box-shadow: var(--shadow); }

.media {
  position: relative;
  aspect-ratio: 3 / 3.4;
  overflow: hidden;
  background: var(--bg-deep);
}

.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.work-card:hover .media img { transform: scale(1.06); }

.overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: flex-end;
  padding: 16px;
  background: linear-gradient(to top, rgba(28, 25, 23, 0.82), rgba(28, 25, 23, 0.08) 55%, transparent);
  opacity: 0;
  transition: opacity 0.25s ease;
}

.work-card:hover .overlay { opacity: 1; }

.overlay-text { color: #fff; display: flex; flex-direction: column; gap: 10px; }
.overlay-text .tiny { color: rgba(255, 255, 255, 0.82); line-height: 1.5; }

.foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
}

.foot h4 { font-size: 15px; }

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.like {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  border: 1px solid var(--rule);
  border-radius: 999px;
  background: var(--surface);
  color: var(--muted);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.18s ease;
  flex-shrink: 0;
}

.like svg { width: 15px; height: 15px; }
.like:hover { border-color: var(--rose); color: var(--rose); }
.like.is-liked { border-color: var(--rose); background: rgba(212, 131, 106, 0.1); color: var(--rose); }
</style>
