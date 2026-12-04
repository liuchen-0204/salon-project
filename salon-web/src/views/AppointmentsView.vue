<template>
  <div class="page">
    <div class="container">
      <div class="page-head">
        <div>
          <span class="eyebrow">MY BOOKINGS</span>
          <h1 class="display">我的预约</h1>
          <p class="muted">{{ auth.nickname }}，这里可以查看订单、支付与评价</p>
        </div>
        <router-link to="/stylists" class="btn btn-outline">继续预约</router-link>
      </div>

      <div class="tabs">
        <button
          v-for="t in tabs"
          :key="t.key"
          class="tab"
          :class="{ 'is-active': active === t.key }"
          type="button"
          @click="active = t.key"
        >
          {{ t.label }}
        </button>
      </div>

      <div v-if="loading" class="stack gap-16">
        <div v-for="i in 3" :key="i" class="skeleton" style="height: 120px"></div>
      </div>

      <div v-else-if="filtered.length" class="stack gap-16">
        <article v-for="a in filtered" :key="a.id" class="order card">
          <div class="order-date">
            <strong>{{ dayOf(a.appointTime) }}</strong>
            <span class="tiny">{{ monthOf(a.appointTime) }}</span>
            <span class="tiny muted">{{ timeOf(a.appointTime) }}</span>
          </div>

          <div class="order-main">
            <div class="row gap-12">
              <img v-if="stylistOf(a)?.avatar" :src="assetUrl(stylistOf(a).avatar)" class="order-avatar" />
              <div class="stack" style="gap: 2px">
                <span class="strong">{{ stylistOf(a)?.realName || '发型师 #' + a.stylistId }}</span>
                <span class="tiny muted">{{ serviceOf(a)?.name || '服务 #' + a.serviceId }}</span>
              </div>
              <span class="status" :class="statusMeta(a.status).cls">{{ statusMeta(a.status).label }}</span>
            </div>
            <div class="order-meta tiny muted">
              订单号 {{ a.orderNo }} · 时长 {{ serviceOf(a)?.durationMin || '—' }} 分钟
              <template v-if="a.remark"> · 备注：{{ a.remark }}</template>
            </div>

            <div v-if="reviewOf(a)" class="my-review">
              <div class="my-review-head">
                <span class="tiny strong">我的评价</span>
                <StarRating :value="reviewOf(a).rating" />
                <span class="tiny muted">{{ (reviewOf(a).createTime || '').slice(0, 10) }}</span>
              </div>
              <p class="my-review-text">{{ reviewOf(a).content || '未填写文字评价' }}</p>
              <div v-if="reviewOf(a).reply" class="my-review-reply">
                <span class="tiny strong">发型师回复</span>
                <p class="small">{{ reviewOf(a).reply }}</p>
              </div>
            </div>
          </div>

          <div class="order-side">
            <span class="order-amount">¥{{ a.amount }}</span>
            <div class="order-actions">
              <button v-if="a.status === 0" class="btn btn-primary btn-sm" type="button" @click="pay(a)">
                去支付
              </button>
              <button
                v-if="a.status === 0 || a.status === 1"
                class="btn btn-danger-ghost btn-sm"
                type="button"
                @click="cancel(a)"
              >
                取消预约
              </button>
              <button
                v-if="a.status === 3 && !reviewedIds.has(a.id)"
                class="btn btn-outline btn-sm"
                type="button"
                @click="openReview(a)"
              >
                写评价
              </button>
              <span v-if="a.status === 3 && reviewedIds.has(a.id)" class="tiny muted">已评价</span>
            </div>
          </div>
        </article>
      </div>

      <EmptyState v-else title="还没有相关预约" description="挑一位发型师，开始你的第一次预约">
        <router-link to="/stylists" class="btn btn-primary btn-sm">浏览发型师</router-link>
      </EmptyState>
    </div>

    <div v-if="reviewTarget" class="mask" @click.self="closeReview">
      <div class="dialog card">
        <h3>评价本次服务</h3>
        <p class="small muted">
          {{ stylistOf(reviewTarget)?.realName || '发型师' }} · {{ serviceOf(reviewTarget)?.name }}
        </p>
        <div class="star-picker">
          <button
            v-for="i in 5"
            :key="i"
            type="button"
            :class="{ 'is-on': i <= rating }"
            @click="rating = i"
          >
            ★
          </button>
        </div>
        <textarea
          v-model="content"
          class="textarea"
          maxlength="200"
          placeholder="说说这次的发型效果、服务体验…"
        ></textarea>
        <p v-if="reviewError" class="error-text">{{ reviewError }}</p>
        <div class="dialog-actions">
          <button class="btn btn-primary" type="button" :disabled="savingReview" @click="submitReviewAction">
            {{ savingReview ? '提交中…' : '提交评价' }}
          </button>
          <button class="btn btn-outline" type="button" @click="closeReview">取消</button>
        </div>
      </div>
    </div>

    <div v-if="cancelTarget" class="mask" @click.self="closeCancel">
      <div class="dialog card">
        <h3>取消预约</h3>
        <p class="small muted">
          {{ stylistOf(cancelTarget)?.realName || '发型师' }} ·
          {{ serviceOf(cancelTarget)?.name || '服务' }} ·
          {{ monthOf(cancelTarget.appointTime) }}{{ dayOf(cancelTarget.appointTime) }}日
          {{ timeOf(cancelTarget.appointTime) }}
        </p>
        <textarea
          v-model="cancelReason"
          class="textarea"
          maxlength="80"
          placeholder="取消原因（可留空）"
        ></textarea>
        <p v-if="cancelError" class="error-text">{{ cancelError }}</p>
        <div class="dialog-actions">
          <button class="btn btn-danger" type="button" :disabled="savingCancel" @click="submitCancel">
            {{ savingCancel ? '取消中…' : '确认取消预约' }}
          </button>
          <button class="btn btn-outline" type="button" @click="closeCancel">再想想</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  cancelAppointment,
  getMyAppointments,
  getMyReviews,
  getServices,
  getStylists,
  payAppointment,
  submitReview
} from '@/api'
import { assetUrl } from '@/api/http'
import { useAuthStore } from '@/stores/auth'
import EmptyState from '@/components/EmptyState.vue'
import StarRating from '@/components/StarRating.vue'

const auth = useAuthStore()

const orders = ref([])
const stylists = ref([])
const services = ref([])
const reviewedIds = ref(new Set())
const myReviews = ref([])
const loading = ref(true)
const active = ref('all')
const reviewTarget = ref(null)
const rating = ref(5)
const content = ref('')
const savingReview = ref(false)
const reviewError = ref('')
const cancelTarget = ref(null)
const cancelReason = ref('')
const savingCancel = ref(false)
const cancelError = ref('')

const tabs = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待支付' },
  { key: 'ongoing', label: '进行中' },
  { key: 'done', label: '已完成' },
  { key: 'closed', label: '已取消' }
]

const filtered = computed(() => {
  const list = orders.value
  switch (active.value) {
    case 'pending':
      return list.filter((a) => a.status === 0)
    case 'ongoing':
      return list.filter((a) => a.status === 1 || a.status === 2)
    case 'done':
      return list.filter((a) => a.status === 3)
    case 'closed':
      return list.filter((a) => a.status === 4 || a.status === 5)
    default:
      return list
  }
})

const STATUS_MAP = {
  0: { label: '待支付', cls: 'status-pending' },
  1: { label: '已预约', cls: 'status-active' },
  2: { label: '服务中', cls: 'status-active' },
  3: { label: '已完成', cls: 'status-done' },
  4: { label: '已取消', cls: 'status-cancel' },
  5: { label: '已退款', cls: 'status-cancel' }
}

function statusMeta(status) {
  return STATUS_MAP[status] || { label: '未知', cls: 'status-done' }
}

const stylistOf = (a) => stylists.value.find((s) => s.id === a.stylistId)
const serviceOf = (a) => services.value.find((s) => s.id === a.serviceId)

const reviewMap = computed(
  () => new Map(myReviews.value.map((r) => [r.appointmentId, r]))
)
const reviewOf = (a) => reviewMap.value.get(a.id)

const dayOf = (v) => (v ? v.slice(8, 10) : '--')
const monthOf = (v) => (v ? `${Number(v.slice(5, 7))}月` : '')
const timeOf = (v) => (v ? v.slice(11, 16) : '')

async function load() {
  loading.value = true
  try {
    const [page, st, sv, reviews] = await Promise.all([
      getMyAppointments({ page: 1, size: 50 }),
      getStylists({ page: 1, size: 100 }),
      getServices(),
      getMyReviews({ page: 1, size: 100 })
    ])
    orders.value = page.records || []
    stylists.value = st.records || []
    services.value = sv || []
    reviewedIds.value = new Set((reviews.records || []).map((r) => r.appointmentId))
    myReviews.value = reviews.records || []
  } catch (e) {
    reviewError.value = ''
    console.warn(e.message)
  } finally {
    loading.value = false
  }
}

async function pay(a) {
  if (!window.confirm(`确认支付 ¥${a.amount} 吗？（演示环境为模拟支付）`)) return
  try {
    await payAppointment(a.id)
    a.status = 1
  } catch (e) {
    alert(e.message)
  }
}

function cancel(a) {
  cancelTarget.value = a
  cancelReason.value = ''
  cancelError.value = ''
}

function closeCancel() {
  if (savingCancel.value) return
  cancelTarget.value = null
}

async function submitCancel() {
  if (!cancelTarget.value || savingCancel.value) return
  savingCancel.value = true
  cancelError.value = ''
  try {
    await cancelAppointment(cancelTarget.value.id, cancelReason.value.trim() || '顾客主动取消')
    cancelTarget.value.status = 4
    cancelTarget.value = null
  } catch (e) {
    cancelError.value = e.message || '取消失败，请重试'
  } finally {
    savingCancel.value = false
  }
}

function openReview(a) {
  reviewTarget.value = a
  rating.value = 5
  content.value = ''
  reviewError.value = ''
}

function closeReview() {
  reviewTarget.value = null
}

async function submitReviewAction() {
  if (!reviewTarget.value || savingReview.value) return
  if (!content.value.trim()) {
    reviewError.value = '请填写评价内容'
    return
  }
  savingReview.value = true
  reviewError.value = ''
  try {
    await submitReview({
      appointmentId: reviewTarget.value.id,
      rating: rating.value,
      content: content.value.trim()
    })
    reviewedIds.value = new Set([...reviewedIds.value, reviewTarget.value.id])
    myReviews.value.push({
      appointmentId: reviewTarget.value.id,
      rating: rating.value,
      content: content.value.trim(),
      reply: '',
      createTime: new Date().toISOString()
    })
    reviewTarget.value = null
  } catch (e) {
    reviewError.value = e.message
  } finally {
    savingReview.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; margin-bottom: 22px; flex-wrap: wrap; }
.page-head h1 { font-size: 38px; margin: 14px 0 6px; }

.tabs { display: flex; gap: 6px; margin-bottom: 22px; flex-wrap: wrap; }
.tab {
  padding: 8px 16px; border: 1px solid var(--rule); border-radius: 999px;
  background: var(--surface); font-size: 13px; font-weight: 600; cursor: pointer;
  color: var(--muted);
}
.tab.is-active { background: var(--ink); border-color: var(--ink); color: #fff; }

.order { display: grid; grid-template-columns: 110px 1fr auto; gap: 22px; padding: 20px 22px; align-items: center; }
.order-date {
  display: flex; flex-direction: column; align-items: flex-start;
  padding-right: 20px; border-right: 1px solid var(--rule);
}
.order-date strong { font-family: var(--font-serif); font-size: 30px; line-height: 1.1; color: var(--accent-deep); }
.order-main { min-width: 0; display: flex; flex-direction: column; gap: 8px; }
.order-avatar { width: 44px; height: 44px; border-radius: 12px; object-fit: cover; background: var(--bg-deep); }
.order-main .status { margin-left: auto; }
.order-meta { white-space: normal; }
.my-review {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px 12px;
  background: var(--bg);
  border-radius: 10px;
}
.my-review-head { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.my-review-text { font-size: 12px; line-height: 1.6; color: var(--ink-soft); }
.my-review-reply {
  margin-top: 2px;
  padding-top: 6px;
  border-top: 1px dashed var(--rule);
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.order-side { display: flex; flex-direction: column; align-items: flex-end; gap: 10px; }
.order-amount { font-family: var(--font-serif); font-size: 22px; font-weight: 700; }
.order-actions { display: flex; gap: 8px; flex-wrap: wrap; justify-content: flex-end; }

.mask { position: fixed; inset: 0; background: rgba(28, 25, 23, 0.45); display: grid; place-items: center; z-index: 80; padding: 20px; }
.dialog { width: 100%; max-width: 440px; padding: 26px; border-radius: 22px; }
.dialog h3 { font-size: 19px; margin-bottom: 4px; }
.star-picker { display: flex; gap: 6px; margin: 18px 0; }
.star-picker button {
  border: 0; background: transparent; font-size: 26px; line-height: 1;
  color: var(--rule); cursor: pointer; transition: color 0.15s ease, transform 0.15s ease;
}
.star-picker button.is-on { color: var(--accent); }
.star-picker button:hover { transform: scale(1.1); }
.dialog-actions { display: flex; gap: 10px; margin-top: 16px; }
.btn-danger { background: var(--danger); color: #fff; }
.btn-danger:hover { filter: brightness(0.94); }

@media (max-width: 760px) {
  .page-head h1 { font-size: 30px; }
  .order { grid-template-columns: 1fr; gap: 14px; }
  .order-date { flex-direction: row; align-items: baseline; gap: 8px; border-right: 0; border-bottom: 1px solid var(--rule); padding: 0 0 10px; }
  .order-date strong { font-size: 22px; }
  .order-side { flex-direction: row; align-items: center; justify-content: space-between; }
}
</style>
