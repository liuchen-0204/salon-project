<template>
  <div class="page">
    <div class="container">
      <div class="page-head">
        <div>
          <span class="eyebrow">GALLERY</span>
          <h1 class="display">作品库</h1>
          <p class="muted">共 {{ total }} 组作品，点开可直接查看创作者</p>
        </div>
        <form class="search-inline" @submit.prevent="reload">
          <input v-model="keyword" class="input" type="search" placeholder="搜索作品标题或描述" />
          <button class="btn btn-primary" type="submit">搜索</button>
        </form>
      </div>

      <div class="chips-row">
        <button class="chip" :class="{ 'is-active': tag === '' }" @click="pickTag('')">全部</button>
        <button
          v-for="t in tagOptions"
          :key="t"
          class="chip"
          :class="{ 'is-active': tag === t }"
          @click="pickTag(t)"
        >
          {{ t }}
        </button>
      </div>

      <div v-if="loading" class="grid-4" style="margin-top: 24px">
        <div v-for="i in 8" :key="i" class="skeleton" style="height: 340px"></div>
      </div>
      <div v-else-if="items.length" class="grid-4" style="margin-top: 24px">
        <PortfolioCard v-for="p in items" :key="p.id" :item="p" />
      </div>
      <EmptyState v-else title="没有找到相关作品" description="换个标签或关键词再试试" />

      <Pagination :current="page" :pages="pages" @change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getPortfolios } from '@/api'
import PortfolioCard from '@/components/PortfolioCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import Pagination from '@/components/Pagination.vue'

const items = ref([])
const tagOptions = ref([])
const loading = ref(true)
const keyword = ref('')
const tag = ref('')
const page = ref(1)
const pages = ref(1)
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const data = await getPortfolios({
      page: page.value,
      size: 12,
      tag: tag.value || undefined,
      keyword: keyword.value || undefined
    })
    items.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 1
    if (!tagOptions.value.length) collectTags(items.value)
  } catch (e) {
    items.value = []
    console.warn(e.message)
  } finally {
    loading.value = false
  }
}

function collectTags(list) {
  const set = new Set()
  list.forEach((p) =>
    (p.tags || '')
      .split(',')
      .map((x) => x.trim())
      .filter(Boolean)
      .forEach((x) => set.add(x))
  )
  tagOptions.value = Array.from(set).slice(0, 12)
}

function reload() {
  page.value = 1
  load()
}

function pickTag(t) {
  tag.value = t
  reload()
}

function onPage(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(load)
</script>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 22px;
  flex-wrap: wrap;
}
.page-head h1 { font-size: 38px; margin: 14px 0 6px; }
.search-inline { display: flex; gap: 10px; }
.search-inline .input { width: 260px; }
.chips-row { display: flex; gap: 8px; flex-wrap: wrap; }

@media (max-width: 760px) {
  .page-head h1 { font-size: 30px; }
  .search-inline { width: 100%; }
  .search-inline .input { flex: 1; width: auto; }
}
</style>
