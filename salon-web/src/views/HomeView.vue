<template>
  <div>
    <!-- Hero -->
    <section class="hero">
      <div class="container hero-grid">
        <div class="hero-copy">
          <span class="eyebrow">SINCE 2015 · 风尚旗舰店</span>
          <h1 class="display">
            为你的发，<br />
            遇见<span class="accent">对的造型师</span>
          </h1>
          <p class="lead">
            从剪裁到发色，从护理到造型。先看作品，再选发型师，在线选定时段，到店即享专属服务。
          </p>
          <div class="hero-actions">
            <router-link to="/stylists" class="btn btn-primary">浏览发型师</router-link>
            <router-link to="/works" class="btn btn-outline">看作品库</router-link>
          </div>
          <dl class="hero-stats">
            <div>
              <dt>{{ stats.stylists }}</dt>
              <dd>位签约发型师</dd>
            </div>
            <div>
              <dt>{{ stats.works }}</dt>
              <dd>组真实作品</dd>
            </div>
            <div>
              <dt>{{ stats.categories }}</dt>
              <dd>大服务品类</dd>
            </div>
          </dl>
        </div>

        <div class="hero-visual">
          <div class="hero-shot hero-shot-main">
            <img :src="assetUrl('/images/portfolio/p1.jpg')" alt="发型作品" />
          </div>
          <div class="hero-shot hero-shot-a">
            <img :src="assetUrl('/images/portfolio/p5.jpg')" alt="发型作品" />
          </div>
          <div class="hero-shot hero-shot-b">
            <img :src="assetUrl('/images/portfolio/p3.jpg')" alt="发型作品" />
          </div>
          <div class="hero-badge">
            <span class="hero-badge-score">4.9</span>
            <span class="tiny">平均评分<br />来自真实到店顾客</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 服务分类 -->
    <section class="container section">
      <div class="section-head">
        <div>
          <h2>你在找什么服务</h2>
          <p>五大品类，按需求快速定位</p>
        </div>
        <router-link to="/stylists" class="btn btn-ghost btn-sm">全部发型师 →</router-link>
      </div>
      <div class="grid-4 cat-grid">
        <button
          v-for="cat in categories"
          :key="cat.id"
          class="cat-card card"
          type="button"
          @click="pickCategory(cat.id)"
        >
          <CategoryIcon :name="cat.icon" />
          <span class="cat-name">{{ cat.name }}</span>
          <span class="tiny muted">查看价目 →</span>
        </button>
      </div>
    </section>

    <!-- 热门发型师 -->
    <section class="container section">
      <div class="section-head">
        <div>
          <h2>人气发型师</h2>
          <p>按综合评分与接单量排序</p>
        </div>
        <router-link to="/stylists" class="btn btn-ghost btn-sm">查看全部 →</router-link>
      </div>
      <div v-if="loadingStylists" class="grid-4">
        <div v-for="i in 4" :key="i" class="skeleton" style="height: 360px"></div>
      </div>
      <div v-else-if="stylists.length" class="grid-4">
        <StylistCard v-for="s in stylists" :key="s.id" :stylist="s" />
      </div>
      <EmptyState v-else title="暂时没有可预约的发型师" description="请稍后再来" />
    </section>

    <!-- 作品精选 -->
    <section class="container section">
      <div class="section-head">
        <div>
          <h2>本周作品精选</h2>
          <p>每一张都来自店内的真实创作</p>
        </div>
        <router-link to="/works" class="btn btn-ghost btn-sm">进入作品库 →</router-link>
      </div>
      <div v-if="loadingWorks" class="grid-4">
        <div v-for="i in 8" :key="i" class="skeleton" style="height: 340px"></div>
      </div>
      <div v-else class="grid-4">
        <PortfolioCard v-for="p in portfolios" :key="p.id" :item="p" />
      </div>
    </section>

    <!-- 服务价目 -->
    <section class="container section" ref="priceSection">
      <div class="section-head">
        <div>
          <h2>服务价目</h2>
          <p>价格透明，时长清晰，预约时直接选择</p>
        </div>
      </div>
      <div class="chips-row">
        <button class="chip" :class="{ 'is-active': activeCategory === null }" @click="activeCategory = null">
          全部
        </button>
        <button
          v-for="cat in categories"
          :key="cat.id"
          class="chip"
          :class="{ 'is-active': activeCategory === cat.id }"
          @click="activeCategory = cat.id"
        >
          {{ cat.name }}
        </button>
      </div>
      <div class="price-list card">
        <div v-for="item in filteredServices" :key="item.id" class="price-row">
          <div class="stack" style="gap: 2px">
            <span class="strong">{{ item.name }}</span>
            <span class="tiny muted">{{ item.description }}</span>
          </div>
          <div class="price-right">
            <span class="tiny muted">{{ item.durationMin }} 分钟</span>
            <span class="price">¥{{ item.price }}</span>
          </div>
        </div>
        <div v-if="!filteredServices.length" class="loading">该分类暂无服务项目</div>
      </div>
    </section>

    <!-- 推荐 CTA -->
    <section class="container section">
      <div class="cta card">
        <div>
          <span class="eyebrow">AI 智能推荐</span>
          <h2 class="display" style="margin-top: 12px">不知道选谁？让我们为你匹配</h2>
          <p class="muted" style="margin-top: 8px">
            基于你的浏览与预约偏好，结合发型师擅长标签与评分，为你推荐最合适的发型师与作品。
          </p>
        </div>
        <router-link :to="auth.isLoggedIn ? '/recommend' : '/login?redirect=/recommend'" class="btn btn-dark">
          获取我的推荐
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getCategories, getPortfolios, getServices, getStylists } from '@/api'
import { assetUrl } from '@/api/http'
import { useAuthStore } from '@/stores/auth'
import StylistCard from '@/components/StylistCard.vue'
import PortfolioCard from '@/components/PortfolioCard.vue'
import CategoryIcon from '@/components/CategoryIcon.vue'
import EmptyState from '@/components/EmptyState.vue'

const auth = useAuthStore()

const categories = ref([])
const services = ref([])
const stylists = ref([])
const portfolios = ref([])
const stats = ref({ stylists: 0, works: 0, categories: 0 })

const loadingStylists = ref(true)
const loadingWorks = ref(true)
const activeCategory = ref(null)
const priceSection = ref(null)

const filteredServices = computed(() =>
  activeCategory.value === null
    ? services.value
    : services.value.filter((s) => s.categoryId === activeCategory.value)
)

function pickCategory(id) {
  activeCategory.value = id
  priceSection.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

onMounted(async () => {
  try {
    const [cats, svc] = await Promise.all([getCategories(), getServices()])
    categories.value = cats || []
    services.value = svc || []
    stats.value.categories = categories.value.length
  } catch (e) {
    console.warn(e.message)
  }

  try {
    const page = await getStylists({ page: 1, size: 4, sort: 'rating' })
    stylists.value = page.records || []
    stats.value.stylists = page.total || 0
  } catch (e) {
    console.warn(e.message)
  } finally {
    loadingStylists.value = false
  }

  try {
    const page = await getPortfolios({ page: 1, size: 8 })
    portfolios.value = page.records || []
    stats.value.works = page.total || 0
  } catch (e) {
    console.warn(e.message)
  } finally {
    loadingWorks.value = false
  }
})
</script>

<style scoped>
.hero { padding: 56px 0 8px; }

.hero-grid {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 56px;
  align-items: center;
}

.hero-copy h1 {
  font-size: clamp(34px, 4.6vw, 56px);
  line-height: 1.18;
  margin: 20px 0 18px;
}

.lead {
  font-size: 16px;
  color: var(--ink-soft);
  max-width: 480px;
}

.hero-actions {
  display: flex;
  gap: 12px;
  margin: 28px 0 40px;
  flex-wrap: wrap;
}

.hero-stats {
  display: flex;
  gap: 40px;
  padding-top: 24px;
  border-top: 1px solid var(--rule);
  max-width: 480px;
}

.hero-stats dt {
  font-family: var(--font-serif);
  font-size: 30px;
  font-weight: 700;
  color: var(--accent-deep);
  line-height: 1.2;
}

.hero-stats dd { font-size: 12px; color: var(--muted); }

.hero-visual {
  position: relative;
  height: 520px;
}

.hero-shot {
  position: absolute;
  border-radius: 22px;
  overflow: hidden;
  box-shadow: var(--shadow-lg);
  background: var(--bg-deep);
}

.hero-shot img { width: 100%; height: 100%; object-fit: cover; }

.hero-shot-main {
  width: 72%;
  height: 88%;
  right: 0;
  top: 0;
  border-radius: 26px 26px 26px 90px;
}

.hero-shot-a {
  width: 40%;
  height: 42%;
  left: 0;
  bottom: 8%;
  border-radius: 22px 22px 22px 60px;
  border: 5px solid var(--bg);
}

.hero-shot-b {
  width: 34%;
  height: 34%;
  right: 8%;
  bottom: -4%;
  border-radius: 22px;
  border: 5px solid var(--bg);
}

.hero-badge {
  position: absolute;
  left: 4%;
  top: 6%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: var(--surface);
  border-radius: 16px;
  box-shadow: var(--shadow);
}

.hero-badge-score {
  font-family: var(--font-serif);
  font-size: 26px;
  font-weight: 700;
  color: var(--accent-deep);
}

.cat-grid { grid-template-columns: repeat(5, minmax(0, 1fr)); }

.cat-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 20px;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.cat-card:hover {
  transform: translateY(-3px);
  border-color: rgba(176, 137, 104, 0.5);
  box-shadow: var(--shadow);
}

.cat-name { font-weight: 700; font-size: 15px; }

.chips-row {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.price-list { overflow: hidden; }

.price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 18px 24px;
  border-bottom: 1px solid var(--rule);
}

.price-row:last-child { border-bottom: 0; }

.price-right {
  display: flex;
  align-items: baseline;
  gap: 16px;
  flex-shrink: 0;
}

.price {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 700;
  color: var(--accent-deep);
}

.cta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  padding: 40px;
  background:
    radial-gradient(600px 200px at 100% 0%, rgba(176, 137, 104, 0.16), transparent 70%),
    var(--surface);
}

.cta h2 { font-size: 28px; }

@media (max-width: 980px) {
  .hero-grid { grid-template-columns: 1fr; gap: 36px; }
  .hero-visual { height: 380px; max-width: 480px; }
  .cat-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}

@media (max-width: 760px) {
  .hero { padding: 32px 0 0; }
  .hero-stats { gap: 24px; }
  .hero-stats dt { font-size: 24px; }
  .cat-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .hero-visual { height: 300px; }
  .cta { flex-direction: column; align-items: flex-start; padding: 26px; }
  .cta h2 { font-size: 22px; }
  .price-row { padding: 16px 18px; }
}
</style>
