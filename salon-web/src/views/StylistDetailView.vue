<template>
  <div class="page">
    <div class="container">
      <router-link to="/stylists" class="back">← 返回发型师列表</router-link>

      <div v-if="loading" class="skeleton" style="height: 280px; margin-top: 18px"></div>

      <template v-else-if="stylist">
        <section class="profile card">
          <div class="profile-media">
            <img :src="assetUrl(stylist.avatar)" :alt="stylist.realName" />
          </div>
          <div class="profile-body">
            <span class="eyebrow">{{ stylist.title || '发型师' }}</span>
            <h1 class="display">{{ stylist.realName }}</h1>
            <div class="row gap-16" style="flex-wrap: wrap; margin: 10px 0 16px">
              <StarRating :value="stylist.rating" />
              <span class="tiny muted">已服务 {{ stylist.orderCount }} 单</span>
              <span class="tiny muted">{{ stylist.experienceYears }} 年从业经验</span>
            </div>
            <p class="intro">{{ stylist.intro }}</p>
            <div class="chips-row">
              <span v-for="t in tags" :key="t" class="tag">{{ t }}</span>
            </div>
            <div class="profile-actions">
              <router-link :to="`/booking/${stylist.id}`" class="btn btn-primary">
                立即预约 {{ stylist.realName }}
              </router-link>
              <router-link to="/works" class="btn btn-outline">看更多作品</router-link>
            </div>
          </div>
          <div class="profile-stats">
            <div><strong>{{ workTotal }}</strong><span class="tiny muted">作品</span></div>
            <div><strong>{{ reviewTotal }}</strong><span class="tiny muted">评价</span></div>
            <div><strong>{{ stylist.orderCount }}</strong><span class="tiny muted">接单</span></div>
          </div>
        </section>

        <div class="tabs">
          <button class="tab" :class="{ 'is-active': tab === 'works' }" type="button" @click="tab = 'works'">
            作品集 <span class="count">{{ workTotal }}</span>
          </button>
          <button class="tab" :class="{ 'is-active': tab === 'reviews' }" type="button" @click="tab = 'reviews'">
            顾客评价 <span class="count">{{ reviewTotal }}</span>
          </button>
        </div>

        <section v-if="tab === 'works'">
          <div v-if="works.length" class="grid-3">
            <PortfolioCard v-for="p in works" :key="p.id" :item="p" />
          </div>
          <EmptyState v-else title="这位发型师还没有上传作品" description="可以先看看其他发型师" />
        </section>

        <section v-else>
          <div v-if="reviews.length" class="review-list">
            <article v-for="r in reviews" :key="r.id" class="review card">
              <div class="review-head">
                <span class="review-avatar">{{ String(r.userId || '顾').slice(-1) }}</span>
                <div class="stack" style="gap: 2px">
                  <span class="strong">顾客 #{{ r.userId }}</span>
                  <span class="tiny muted">{{ formatDate(r.createTime) }}</span>
                </div>
                <StarRating :value="r.rating" />
              </div>
              <p class="review-content">{{ r.content }}</p>
              <div v-if="r.reply" class="review-reply">
                <span class="tiny strong accent">发型师回复</span>
                <p class="small">{{ r.reply }}</p>
              </div>
            </article>
          </div>
          <EmptyState v-else title="暂无评价" description="成为第一个留下评价的顾客" />
        </section>
      </template>

      <EmptyState v-else title="发型师不存在" description="该发型师可能已下架">
        <router-link to="/stylists" class="btn btn-outline btn-sm">返回列表</router-link>
      </EmptyState>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getPortfolios, getReviewsByStylist, getStylist } from '@/api'
import { assetUrl } from '@/api/http'
import StarRating from '@/components/StarRating.vue'
import PortfolioCard from '@/components/PortfolioCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()

const stylist = ref(null)
const works = ref([])
const reviews = ref([])
const workTotal = ref(0)
const reviewTotal = ref(0)
const loading = ref(true)
const tab = ref('works')

const tags = computed(() =>
  (stylist.value?.tags || '')
    .split(',')
    .map((t) => t.trim())
    .filter(Boolean)
)

function formatDate(value) {
  if (!value) return ''
  return value.replace('T', ' ').slice(0, 16)
}

async function load() {
  const id = route.params.id
  loading.value = true
  tab.value = 'works'
  try {
    stylist.value = await getStylist(id)
  } catch (e) {
    stylist.value = null
    loading.value = false
    return
  }

  try {
    const [workPage, reviewPage] = await Promise.all([
      getPortfolios({ page: 1, size: 9, stylistId: id }),
      getReviewsByStylist(id, { page: 1, size: 20 })
    ])
    works.value = workPage.records || []
    workTotal.value = workPage.total || 0
    reviews.value = reviewPage.records || []
    reviewTotal.value = reviewPage.total || 0
  } catch (e) {
    console.warn(e.message)
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(() => route.params.id, load)
</script>

<style scoped>
.back { display: inline-block; font-size: 13px; color: var(--muted); margin-bottom: 6px; }
.back:hover { color: var(--accent-deep); }

.profile {
  display: grid;
  grid-template-columns: 250px 1fr 150px;
  gap: 32px;
  padding: 28px;
  align-items: stretch;
  margin-top: 10px;
}

.profile-media { border-radius: 18px; overflow: hidden; aspect-ratio: 4 / 4.6; background: var(--bg-deep); }
.profile-media img { width: 100%; height: 100%; object-fit: cover; }
.profile-body h1 { font-size: 34px; margin: 10px 0 0; }
.intro { color: var(--ink-soft); font-size: 14px; margin-bottom: 18px; max-width: 560px; }
.chips-row { display: flex; gap: 8px; flex-wrap: wrap; }
.profile-actions { display: flex; gap: 12px; margin-top: 26px; flex-wrap: wrap; }

.profile-stats {
  border-left: 1px solid var(--rule);
  padding-left: 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 18px;
}

.profile-stats strong { display: block; font-family: var(--font-serif); font-size: 24px; color: var(--accent-deep); }
.profile-stats .tiny { display: block; }

.tabs { display: flex; gap: 8px; margin: 36px 0 22px; border-bottom: 1px solid var(--rule); }
.tab {
  position: relative;
  padding: 12px 4px 14px;
  margin-right: 22px;
  border: 0;
  background: transparent;
  font-size: 15px;
  font-weight: 600;
  color: var(--muted);
  cursor: pointer;
}
.tab.is-active { color: var(--ink); }
.tab.is-active::after { content: ''; position: absolute; left: 0; right: 0; bottom: -1px; height: 2px; background: var(--ink); }
.count { font-size: 12px; color: var(--muted); margin-left: 4px; }

.review-list { display: flex; flex-direction: column; gap: 16px; }
.review { padding: 20px 22px; }
.review-head { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.review-head .stars { margin-left: auto; }
.review-avatar {
  width: 40px; height: 40px; border-radius: 50%;
  display: grid; place-items: center;
  background: var(--accent-soft); color: var(--accent-deep);
  font-weight: 700;
}
.review-content { font-size: 14px; color: var(--ink-soft); }
.review-reply { margin-top: 12px; padding: 12px 14px; border-radius: 12px; background: var(--bg); }
.review-reply p { margin-top: 4px; color: var(--ink-soft); }

@media (max-width: 980px) {
  .profile { grid-template-columns: 200px 1fr; }
  .profile-stats { grid-column: 1 / -1; flex-direction: row; border-left: 0; border-top: 1px solid var(--rule); padding: 20px 0 0; justify-content: flex-start; gap: 48px; }
}

@media (max-width: 760px) {
  .profile { grid-template-columns: 1fr; padding: 18px; gap: 20px; }
  .profile-media { max-width: 220px; }
  .profile-body h1 { font-size: 26px; }
  .profile-stats { gap: 32px; }
}
</style>
