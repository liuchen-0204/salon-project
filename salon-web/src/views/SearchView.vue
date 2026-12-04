<template>
  <div class="page">
    <div class="container">
      <div class="search-head">
        <span class="eyebrow">SEARCH</span>
        <h1 class="display">
          搜索结果 <span v-if="q" class="accent">“{{ q }}”</span>
        </h1>
        <form class="search-inline" @submit.prevent="apply">
          <input v-model="input" class="input" type="search" placeholder="搜索发型师、作品或风格" />
          <button class="btn btn-primary" type="submit">搜索</button>
        </form>
        <p v-if="notice" class="tiny muted">{{ notice }}</p>
      </div>

      <div v-if="loading" class="stack gap-16">
        <div class="skeleton" style="height: 120px"></div>
        <div class="skeleton" style="height: 240px"></div>
      </div>

      <template v-else>
        <section class="section" style="margin-top: 32px">
          <div class="section-head">
            <div>
              <h2>发型师</h2>
              <p>匹配姓名、职称与擅长方向，共 {{ stylists.length }} 位</p>
            </div>
          </div>
          <div v-if="stylists.length" class="grid-4">
            <StylistCard v-for="s in stylists" :key="s.id" :stylist="s" />
          </div>
          <EmptyState v-else title="没有匹配的发型师" description="试试更短的关键词" />
        </section>

        <section class="section">
          <div class="section-head">
            <div>
              <h2>作品</h2>
              <p>匹配标题、描述与标签，共 {{ portfolios.length }} 组</p>
            </div>
          </div>
          <div v-if="portfolios.length" class="grid-4">
            <PortfolioCard v-for="p in portfolios" :key="p.id" :item="p" />
          </div>
          <EmptyState v-else title="没有匹配的作品" description="换个风格词试试，例如「染发」" />
        </section>
      </template>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPortfolios, getStylists, searchAll } from '@/api'
import StylistCard from '@/components/StylistCard.vue'
import PortfolioCard from '@/components/PortfolioCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()

const q = ref(String(route.query.q || ''))
const input = ref(q.value)
const stylists = ref([])
const portfolios = ref([])
const loading = ref(true)
const notice = ref('')

function apply() {
  const value = input.value.trim()
  if (!value) return
  router.push({ name: 'search', query: { q: value } })
}

async function load() {
  q.value = String(route.query.q || '')
  input.value = q.value
  if (!q.value) {
    stylists.value = []
    portfolios.value = []
    loading.value = false
    return
  }
  loading.value = true
  notice.value = ''

  const tasks = [
    getStylists({ page: 1, size: 8, keyword: q.value }),
    getPortfolios({ page: 1, size: 12, keyword: q.value })
  ]
  const [st, pf] = await Promise.allSettled(tasks)
  stylists.value = st.status === 'fulfilled' ? st.value.records || [] : []
  portfolios.value = pf.status === 'fulfilled' ? pf.value.records || [] : []

  try {
    await searchAll(q.value)
    notice.value = '全文检索（Elasticsearch）已命中'
  } catch (e) {
    notice.value = '全文检索服务未启用，已使用数据库模糊匹配'
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(() => route.query.q, load)
</script>

<style scoped>
.search-head { text-align: center; padding-top: 18px; }
.search-head h1 { font-size: 34px; margin: 14px 0 20px; }
.search-inline { display: flex; gap: 10px; justify-content: center; max-width: 520px; margin: 0 auto; }
.search-inline .input { flex: 1; }

@media (max-width: 760px) {
  .search-head h1 { font-size: 26px; }
}
</style>
