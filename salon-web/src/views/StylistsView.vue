<template>
  <div class="page">
    <div class="container">
      <div class="page-head">
        <div>
          <span class="eyebrow">OUR TEAM</span>
          <h1 class="display">发型师团队</h1>
          <p class="muted">共 {{ total }} 位发型师，按你的需求筛选与排序</p>
        </div>
        <div class="toolbar">
          <select v-model="sort" class="select sort-select" @change="reload">
            <option value="rating">按评分排序</option>
            <option value="orders">按接单量排序</option>
          </select>
        </div>
      </div>

      <div class="filters card">
        <div class="field" style="flex: 1; min-width: 220px">
          <label>关键词</label>
          <input
            v-model="keyword"
            class="input"
            type="search"
            placeholder="搜索姓名、职称或擅长方向"
            @keyup.enter="reload"
          />
        </div>
        <div class="field" style="flex: 2; min-width: 260px">
          <label>擅长标签</label>
          <div class="chips-row">
            <button class="chip btn-sm" :class="{ 'is-active': tag === '' }" @click="pickTag('')">全部</button>
            <button
              v-for="t in tagOptions"
              :key="t"
              class="chip btn-sm"
              :class="{ 'is-active': tag === t }"
              @click="pickTag(t)"
            >
              {{ t }}
            </button>
          </div>
        </div>
        <button class="btn btn-primary" type="button" @click="reload">查询</button>
      </div>

      <div v-if="loading" class="grid-4" style="margin-top: 26px">
        <div v-for="i in 8" :key="i" class="skeleton" style="height: 360px"></div>
      </div>
      <div v-else-if="stylists.length" class="grid-4" style="margin-top: 26px">
        <StylistCard v-for="s in stylists" :key="s.id" :stylist="s" />
      </div>
      <EmptyState
        v-else
        title="没有符合条件的发型师"
        description="试试更换关键词或标签"
      >
        <button class="btn btn-outline btn-sm" type="button" @click="reset">重置筛选</button>
      </EmptyState>

      <Pagination :current="page" :pages="pages" @change="onPage" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getStylists } from '@/api'
import StylistCard from '@/components/StylistCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import Pagination from '@/components/Pagination.vue'

const stylists = ref([])
const loading = ref(true)
const keyword = ref('')
const tag = ref('')
const sort = ref('rating')
const page = ref(1)
const pages = ref(1)
const total = ref(0)
const tagOptions = ref([])

async function load() {
  loading.value = true
  try {
    const data = await getStylists({
      page: page.value,
      size: 8,
      sort: sort.value,
      keyword: keyword.value || undefined,
      tag: tag.value || undefined
    })
    stylists.value = data.records || []
    total.value = data.total || 0
    pages.value = data.pages || 1
    collectTags(data.records || [])
  } catch (e) {
    stylists.value = []
    total.value = 0
    pages.value = 1
    console.warn(e.message)
  } finally {
    loading.value = false
  }
}

function collectTags(list) {
  if (tagOptions.value.length) return
  const set = new Set()
  list.forEach((s) =>
    (s.tags || '')
      .split(',')
      .map((x) => x.trim())
      .filter(Boolean)
      .forEach((x) => set.add(x))
  )
  tagOptions.value = Array.from(set).slice(0, 10)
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

function reset() {
  keyword.value = ''
  tag.value = ''
  sort.value = 'rating'
  reload()
}

onMounted(load)
</script>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 26px;
}

.page-head h1 {
  font-size: 38px;
  margin: 14px 0 6px;
}

.toolbar { flex-shrink: 0; }
.sort-select { width: 160px; height: 40px; }

.filters {
  display: flex;
  align-items: flex-end;
  gap: 20px;
  padding: 20px 24px;
  flex-wrap: wrap;
}

.chips-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.chip.btn-sm { height: 34px; }

@media (max-width: 760px) {
  .page-head { flex-direction: column; align-items: flex-start; }
  .page-head h1 { font-size: 30px; }
  .filters { padding: 16px; }
}
</style>
