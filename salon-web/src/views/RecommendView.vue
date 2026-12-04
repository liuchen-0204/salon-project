<template>
  <div class="page">
    <div class="container">
      <section class="hero card">
        <div>
          <span class="eyebrow">AI RECOMMEND</span>
          <h1 class="display">为 {{ auth.nickname }} 挑选的</h1>
          <p class="muted" style="max-width: 560px; margin-top: 8px">
            基于你的浏览与预约记录，结合发型师擅长标签、评分与热度综合排序，越用越懂你。
          </p>
        </div>
        <button class="btn btn-dark" type="button" :disabled="loading" @click="refresh">
          {{ loading ? '重新计算中…' : '换一批推荐' }}
        </button>
      </section>

      <p v-if="error" class="error-text" style="margin-top: 16px">{{ error }}</p>

      <section class="section" style="margin-top: 40px">
        <div class="section-head">
          <div>
            <h2>推荐发型师</h2>
            <p>匹配你的风格偏好</p>
          </div>
          <router-link to="/stylists" class="btn btn-ghost btn-sm">全部发型师 →</router-link>
        </div>
        <div v-if="loading" class="grid-4">
          <div v-for="i in 4" :key="i" class="skeleton" style="height: 360px"></div>
        </div>
        <div v-else-if="stylists.length" class="grid-4">
          <StylistCard v-for="s in stylists" :key="s.id" :stylist="s" />
        </div>
        <EmptyState v-else title="暂时没有个性化推荐" description="收藏或预约几次后，推荐会更准确">
          <router-link to="/stylists" class="btn btn-outline btn-sm">先逛逛</router-link>
        </EmptyState>
      </section>

      <section class="section">
        <div class="section-head">
          <div>
            <h2>猜你喜欢</h2>
            <p>根据你的点击与点赞推算</p>
          </div>
        </div>
        <div v-if="!loading && portfolios.length" class="grid-4">
          <PortfolioCard v-for="p in portfolios" :key="p.id" :item="p" />
        </div>
        <EmptyState v-else-if="!loading" title="还没有猜你喜欢的作品" description="先去作品库点点赞" />
      </section>

      <section class="section">
        <div class="section-head">
          <div>
            <h2>店内热门</h2>
            <p>不看画像，大家都在看</p>
          </div>
        </div>
        <div v-if="!loading && hot.length" class="grid-4">
          <PortfolioCard v-for="p in hot" :key="'hot-' + p.id" :item="p" />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getHot, recommendPortfolios, recommendStylists } from '@/api'
import { useAuthStore } from '@/stores/auth'
import StylistCard from '@/components/StylistCard.vue'
import PortfolioCard from '@/components/PortfolioCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const auth = useAuthStore()

const stylists = ref([])
const portfolios = ref([])
const hot = ref([])
const loading = ref(true)
const error = ref('')

async function refresh() {
  loading.value = true
  error.value = ''
  try {
    const [st, pf] = await Promise.all([recommendStylists(8), recommendPortfolios(8)])
    stylists.value = st || []
    portfolios.value = pf || []
  } catch (e) {
    error.value = `${e.message}（推荐服务依赖 Redis，请确认已启动）`
    stylists.value = []
    portfolios.value = []
  }

  try {
    const data = await getHot()
    hot.value = data?.portfolios || []
    if (!stylists.value.length && data?.stylists?.length) {
      stylists.value = data.stylists
    }
  } catch (e) {
    hot.value = []
  } finally {
    loading.value = false
  }
}

onMounted(refresh)
</script>

<style scoped>
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  padding: 36px 40px;
  background:
    radial-gradient(700px 240px at 90% 0%, rgba(176, 137, 104, 0.18), transparent 70%),
    var(--surface);
  flex-wrap: wrap;
}
.hero h1 { font-size: 32px; margin: 14px 0 0; }

@media (max-width: 760px) {
  .hero { padding: 24px; }
  .hero h1 { font-size: 26px; }
}
</style>
