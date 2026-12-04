<template>
  <div class="staff-shell">
    <aside class="staff-side">
      <div class="side-brand">
        <span class="side-mark">风</span>
        <div class="side-brand-text">
          <strong>Salon 工作台</strong>
          <span>STYLIST</span>
        </div>
      </div>

      <nav class="side-menu">
        <button
          v-for="t in tabs"
          :key="t.key"
          type="button"
          class="side-item"
          :class="{ 'is-active': active === t.key }"
          @click="active = t.key"
        >
          <span class="side-icon" :class="'icon-' + t.key"></span>
          <span>{{ t.label }}</span>
          <em v-if="t.key === 'today' && todayList.length">{{ todayList.length }}</em>
          <em v-else-if="t.key === 'reviews' && reviews.length">{{ reviews.length }}</em>
        </button>
      </nav>

      <div class="side-user">
        <img v-if="profile?.avatar" :src="assetUrl(profile.avatar)" class="side-avatar" :alt="profile.realName" />
        <span v-else class="side-avatar fallback">{{ initial }}</span>
        <div class="side-user-info">
          <strong>{{ profile?.realName || auth.nickname }}</strong>
          <span>{{ profile?.title || '发型师' }}</span>
        </div>
        <button class="side-logout" type="button" title="退出登录" @click="logout">退出</button>
      </div>
    </aside>

    <main class="staff-main">
      <header class="staff-head">
        <div>
          <span class="eyebrow">STYLIST WORKBENCH</span>
          <h1 class="display">{{ greeting }}，{{ profile?.realName || auth.nickname }}</h1>
          <p class="muted">{{ todayLabel }} · 今天有 {{ todayList.length }} 位顾客预约</p>
        </div>
        <div class="head-actions">
          <button class="btn btn-outline btn-sm" type="button" @click="load" :disabled="loading">
            {{ loading ? '刷新中…' : '刷新数据' }}
          </button>
          <button class="btn btn-outline btn-sm" type="button" @click="logout">退出登录</button>
        </div>
      </header>

      <div v-if="loading" class="stack gap-16">
        <div class="skeleton" style="height: 118px"></div>
        <div class="skeleton" style="height: 320px"></div>
      </div>

      <template v-else>
        <section class="stat-grid">
          <div class="stat-card">
            <span class="stat-label">今日预约</span>
            <strong class="stat-value">{{ todayList.length }}</strong>
            <em class="stat-sub">待确认 {{ pendingToday }} 单</em>
          </div>
          <div class="stat-card">
            <span class="stat-label">本月收入</span>
            <strong class="stat-value green">¥{{ monthRevenue }}</strong>
            <em class="stat-sub">已完成服务 {{ monthDoneCount }} 单</em>
          </div>
          <div class="stat-card">
            <span class="stat-label">平均评分</span>
            <strong class="stat-value rose">{{ profile?.rating ?? '—' }} <small>★</small></strong>
            <em class="stat-sub">累计接单 {{ profile?.orderCount ?? orders.length }} 单</em>
          </div>
        </section>

        <section class="panel">
          <div class="panel-head">
            <h3>{{ panelTitle }}</h3>
            <div v-if="active === 'orders'" class="chip-row">
              <button
                v-for="f in filters"
                :key="f.key"
                type="button"
                class="chip"
                :class="{ 'is-on': statusFilter === f.key }"
                @click="statusFilter = f.key"
              >
                {{ f.label }}
              </button>
            </div>
            <span v-else class="tiny muted">共 {{ active === 'reviews' ? reviews.length : active === 'works' ? myWorks.length : todayList.length }} 条</span>
          </div>

          <div v-if="active === 'reviews'" class="review-list">
            <div class="review-toolbar">
              <input
                v-model="reviewKeyword"
                class="input review-search"
                type="text"
                placeholder="输入订单号搜索评价，如 AP1700000000001"
              />
              <span v-if="reviewKeyword" class="tiny muted">
                匹配 {{ filteredReviews.length }} / {{ reviews.length }} 条
              </span>
            </div>
            <article v-for="r in filteredReviews" :key="r.id" class="review-row">
              <div class="review-head">
                <div class="review-user">
                  <span class="review-avatar">{{ String(r.userId).slice(-2) }}</span>
                  <div>
                    <strong>顾客 #{{ r.userId }}</strong>
                    <span class="tiny muted">{{ (r.createTime || '').slice(0, 10) }}</span>
                  </div>
                </div>
                <StarRating :value="r.rating" />
              </div>

              <div class="review-order">
                <span class="tiny muted">订单号</span>
                <button
                  v-if="r.orderNo"
                  class="order-no"
                  type="button"
                  title="点击复制订单号"
                  @click="copyOrderNo(r.orderNo)"
                >{{ r.orderNo }}</button>
                <span v-else class="tiny muted">—</span>
              </div>

              <p class="review-text">{{ r.content || '顾客未填写文字评价' }}</p>

              <div v-if="r.reply" class="review-reply-block">
                <span class="tiny strong">我的回复</span>
                <p class="small">{{ r.reply }}</p>
              </div>

              <div class="reply-box">
                <textarea
                  v-model="replyDrafts[r.id]"
                  class="textarea"
                  maxlength="120"
                  :placeholder="r.reply ? '修改对这条评价的回复…' : '回复顾客的评价…'"
                ></textarea>
                <p v-if="replyErrors[r.id]" class="error-text">{{ replyErrors[r.id] }}</p>
                <button
                  class="btn btn-primary btn-sm"
                  type="button"
                  :disabled="replyingId === r.id"
                  @click="sendReply(r)"
                >
                  {{ replyingId === r.id ? '发送中…' : r.reply ? '更新回复' : '回复' }}
                </button>
              </div>
            </article>

            <div v-if="!filteredReviews.length" class="empty-block">
              <p class="strong">{{ reviews.length ? '没有匹配该订单号的评价' : '还没有收到评价' }}</p>
              <p class="tiny muted">{{ reviews.length ? '换个关键词试试' : '顾客完成服务并评价后会显示在这里' }}</p>
            </div>
          </div>

          <!-- 作品管理 -->
          <div v-else-if="active === 'works'" class="works-panel">
            <div class="work-upload card" :class="{ 'is-editing': editingWorkId }">
              <div class="work-upload-head">
                <h3 class="h6">{{ editingWorkId ? '编辑作品' : '发布新作品' }}</h3>
                <button
                  v-if="editingWorkId"
                  class="btn btn-outline btn-sm"
                  type="button"
                  @click="resetWorkForm"
                >
                  取消编辑
                </button>
              </div>
              <div class="work-upload-row">
                <div class="work-picker" :class="{ 'has-image': workForm.imageUrl }">
                  <img v-if="workForm.imageUrl" :src="assetUrl(workForm.imageUrl)" alt="作品封面" />
                  <div v-else class="picker-placeholder">
                    <span>{{ imageUploading ? '上传中…' : '点击选择图片' }}</span>
                    <span class="tiny muted">支持 jpg/png，最大 5MB</span>
                  </div>
                  <input
                    ref="fileInput"
                    type="file"
                    accept="image/*"
                    class="file-input"
                    @change="onPickImage"
                  />
                </div>
                <div class="work-form">
                  <input
                    v-model="workForm.title"
                    class="input"
                    type="text"
                    placeholder="作品标题，例如：韩式气垫烫"
                  />
                  <input
                    v-model="workForm.tags"
                    class="input"
                    type="text"
                    placeholder="标签（可选，用逗号分隔，如：烫发,中长发）"
                  />
                  <textarea
                    v-model="workForm.description"
                    class="textarea"
                    maxlength="200"
                    placeholder="作品描述，介绍这款发型的特点…"
                  ></textarea>
                  <p v-if="workError" class="error-text">{{ workError }}</p>
                  <button
                    class="btn btn-primary"
                    type="button"
                    :disabled="workSaving || !workForm.imageUrl || !workForm.title.trim()"
                    @click="submitWork"
                  >
                    {{ workSaving ? '提交中…' : editingWorkId ? '保存修改' : '发布作品' }}
                  </button>
                </div>
              </div>
            </div>

            <div class="works-grid" v-if="myWorks.length">
              <div
                v-for="w in myWorks"
                :key="w.id"
                class="work-item"
                :class="{ 'is-editing': editingWorkId === w.id }"
              >
                <div class="work-media">
                  <img :src="assetUrl(w.imageUrl)" :alt="w.title" />
                  <template v-if="workDeleteId === w.id">
                    <div class="work-delete-bar">
                      <button class="btn btn-danger btn-sm" type="button" @click="confirmDeleteWork(w)">
                        确认删除
                      </button>
                      <button class="btn btn-outline btn-sm" type="button" @click="workDeleteId = null">
                        取消
                      </button>
                    </div>
                  </template>
                  <template v-else>
                    <div class="work-actions">
                      <button
                        class="work-action-btn"
                        type="button"
                        title="编辑作品"
                        @click="startEdit(w)"
                      >
                        {{ editingWorkId === w.id ? '编辑中' : '编辑' }}
                      </button>
                      <button
                        class="work-action-btn danger"
                        type="button"
                        title="删除作品"
                        @click="workDeleteId = w.id"
                      >
                        删除
                      </button>
                    </div>
                  </template>
                </div>
                <div class="work-info">
                  <strong>{{ w.title }}</strong>
                  <span class="tiny muted">{{ w.tags || '无标签' }}</span>
                  <p class="small">{{ w.description || '无描述' }}</p>
                </div>
              </div>
            </div>
            <div v-else class="empty-block">
              <p class="strong">还没有发布作品</p>
              <p class="tiny muted">上传你的作品，让更多顾客看到你的手艺</p>
            </div>
          </div>

          <div v-else-if="visibleList.length" class="appt-list">
            <article v-for="a in visibleList" :key="a.id" class="appt-row">
              <div class="appt-time">
                <strong>{{ timeOf(a.appointTime) }}</strong>
                <span class="tiny muted">{{ monthDayOf(a.appointTime) }}</span>
              </div>

              <div class="appt-body">
                <div class="appt-title">
                  <strong>顾客 #{{ a.userId }}</strong>
                  <span class="tiny muted">订单号 {{ a.orderNo }}</span>
                </div>
                <div class="appt-sub tiny muted">
                  {{ serviceOf(a)?.name || '服务 #' + a.serviceId }}
                  · {{ serviceOf(a)?.durationMin ? serviceOf(a).durationMin + ' 分钟' : '时长待定' }}
                  <template v-if="a.remark">· 备注：{{ a.remark }}</template>
                </div>
              </div>

              <div class="appt-side">
                <span class="status" :class="statusMeta(a.status).cls">{{ statusMeta(a.status).label }}</span>
                <span class="appt-amount">¥{{ a.amount }}</span>
                <button
                  v-if="a.status === 1"
                  class="btn btn-primary btn-sm"
                  type="button"
                  @click="handleConfirm(a)"
                >
                  确认到店
                </button>
                <button
                  v-else-if="a.status === 2"
                  class="btn btn-primary btn-sm"
                  type="button"
                  @click="handleComplete(a)"
                >
                  完成服务
                </button>
              </div>
            </article>
          </div>

          <div v-else class="empty-block">
            <p class="strong">{{ active === 'today' ? '今天还没有预约' : '暂无相关预约' }}</p>
            <p class="tiny muted">顾客下单后会自动出现在这里</p>
          </div>
        </section>
      </template>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  completeAppointment,
  confirmAppointment,
  createPortfolio,
  deletePortfolio,
  getMyPortfolios,
  getReviewsByStylist,
  getServices,
  getStylistAppointments,
  getStylists,
  replyReview,
  updatePortfolio,
  uploadImage
} from '@/api'
import { assetUrl } from '@/api/http'
import StarRating from '@/components/StarRating.vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const orders = ref([])
const services = ref([])
const profile = ref(null)
const reviews = ref([])
const replyingId = ref(null)
const replyDrafts = reactive({})
const replyErrors = reactive({})
// 评价按订单号搜索关键词
const reviewKeyword = ref('')

// 作品管理
const myWorks = ref([])
const workLoading = ref(false)
const workForm = reactive({
  title: '',
  description: '',
  tags: '',
  imageUrl: ''
})
const imageUploading = ref(false)
const workSaving = ref(false)
const workError = ref('')
const workDeleteId = ref(null)
// 编辑状态：null 表示发布模式，否则为正在编辑的作品 id
const editingWorkId = ref(null)
const loading = ref(true)
const active = ref('workbench')
const statusFilter = ref('all')

const tabs = [
  { key: 'workbench', label: '工作台' },
  { key: 'today', label: '今日预约' },
  { key: 'orders', label: '全部订单' },
  { key: 'reviews', label: '评价管理' },
  { key: 'works', label: '作品管理' }
]

const filters = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待服务' },
  { key: 'done', label: '已完成' },
  { key: 'closed', label: '已取消' }
]

const STATUS_MAP = {
  0: { label: '待支付', cls: 'status-pending' },
  1: { label: '已预约', cls: 'status-active' },
  2: { label: '服务中', cls: 'status-active' },
  3: { label: '已完成', cls: 'status-done' },
  4: { label: '已取消', cls: 'status-cancel' },
  5: { label: '已退款', cls: 'status-cancel' }
}
const statusMeta = (s) => STATUS_MAP[s] || { label: '未知', cls: 'status-done' }

const pad = (n) => String(n).padStart(2, '0')
function dateKey(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}
const todayKey = dateKey(new Date())

const initial = computed(() => (profile.value?.realName || auth.nickname || '师').slice(0, 1))
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 11) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})
const todayLabel = computed(() =>
  new Date().toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })
)

const todayList = computed(() =>
  orders.value
    .filter((a) => (a.appointTime || '').slice(0, 10) === todayKey)
    .sort((a, b) => (a.appointTime || '').localeCompare(b.appointTime || ''))
)

const pendingToday = computed(
  () => todayList.value.filter((a) => a.status === 0 || a.status === 1).length
)

const monthDone = computed(() => {
  const monthPrefix = todayKey.slice(0, 7)
  return orders.value.filter(
    (a) => a.status === 3 && (a.appointTime || '').slice(0, 7) === monthPrefix
  )
})
const monthRevenue = computed(() =>
  monthDone.value.reduce((sum, a) => sum + Number(a.amount || 0), 0).toFixed(2)
)
const monthDoneCount = computed(() => monthDone.value.length)

const filteredOrders = computed(() => {
  const list = [...orders.value].sort(
    (a, b) => (b.appointTime || '').localeCompare(a.appointTime || '')
  )
  switch (statusFilter.value) {
    case 'pending':
      return list.filter((a) => a.status === 0 || a.status === 1 || a.status === 2)
    case 'done':
      return list.filter((a) => a.status === 3)
    case 'closed':
      return list.filter((a) => a.status === 4 || a.status === 5)
    default:
      return list
  }
})

const visibleList = computed(() => {
  if (active.value === 'orders') return filteredOrders.value
  if (active.value === 'today') return todayList.value
  return todayList.value
})

// 评价管理：按订单号/内容关键词过滤
const filteredReviews = computed(() => {
  const kw = reviewKeyword.value.trim().toLowerCase()
  if (!kw) return reviews.value
  return reviews.value.filter((r) =>
    (r.orderNo || '').toLowerCase().includes(kw) ||
    (r.content || '').toLowerCase().includes(kw)
  )
})

function copyOrderNo(orderNo) {
  if (navigator.clipboard?.writeText) {
    navigator.clipboard.writeText(orderNo).catch(() => {})
  }
}

const panelTitle = computed(() => {
  if (active.value === 'reviews') return '顾客评价'
  if (active.value === 'works') return '我的作品库'
  if (active.value === 'orders') return '全部订单'
  if (active.value === 'today') return '今日预约'
  return '今日预约列表'
})

const serviceOf = (a) => services.value.find((s) => s.id === a.serviceId)
const timeOf = (v) => (v ? v.slice(11, 16) : '--:--')
const monthDayOf = (v) => (v ? `${Number(v.slice(5, 7))}月${v.slice(8, 10)}日` : '')

async function load() {
  loading.value = true
  try {
    const [page, serviceList, stylistPage] = await Promise.all([
      getStylistAppointments({ page: 1, size: 100 }),
      getServices(),
      getStylists({ page: 1, size: 100 })
    ])
    orders.value = page.records || []
    services.value = serviceList || []
    profile.value =
      (stylistPage.records || []).find((s) => s.userId === auth.user?.userId) || null

    if (profile.value) {
      const reviewPage = await getReviewsByStylist(profile.value.id, { page: 1, size: 50 })
      reviews.value = reviewPage.records || []
      reviews.value.forEach((r) => {
        replyDrafts[r.id] = r.reply || ''
      })
      const workPage = await getMyPortfolios({ page: 1, size: 100 })
      myWorks.value = workPage.records || []
    }
  } catch (e) {
    alert('加载失败：' + e.message)
  } finally {
    loading.value = false
  }
}

async function sendReply(r) {
  const text = (replyDrafts[r.id] || '').trim()
  if (!text) {
    replyErrors[r.id] = '回复内容不能为空'
    return
  }
  replyingId.value = r.id
  replyErrors[r.id] = ''
  try {
    await replyReview(r.id, text)
    r.reply = text
  } catch (e) {
    replyErrors[r.id] = e.message || '回复失败，请重试'
  } finally {
    replyingId.value = null
  }
}

async function onPickImage(e) {
  const file = e.target.files && e.target.files[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    workError.value = '图片大小不能超过 5MB'
    e.target.value = ''
    return
  }
  workError.value = ''
  imageUploading.value = true
  try {
    const res = await uploadImage(file)
    workForm.imageUrl = res.url
  } catch (err) {
    workError.value = err.message || '图片上传失败'
  } finally {
    imageUploading.value = false
    e.target.value = ''
  }
}

function resetWorkForm() {
  workForm.title = ''
  workForm.description = ''
  workForm.tags = ''
  workForm.imageUrl = ''
  editingWorkId.value = null
  workError.value = ''
}

function startEdit(w) {
  editingWorkId.value = w.id
  workForm.title = w.title || ''
  workForm.description = w.description || ''
  workForm.tags = w.tags || ''
  workForm.imageUrl = w.imageUrl || ''
  workError.value = ''
  workDeleteId.value = null
}

async function submitWork() {
  if (!workForm.imageUrl) {
    workError.value = '请先上传作品图片'
    return
  }
  if (!workForm.title.trim()) {
    workError.value = '请填写作品标题'
    return
  }
  workSaving.value = true
  workError.value = ''
  const payload = {
    title: workForm.title.trim(),
    description: workForm.description.trim(),
    tags: workForm.tags.trim(),
    imageUrl: workForm.imageUrl
  }
  try {
    if (editingWorkId.value) {
      await updatePortfolio(editingWorkId.value, payload)
    } else {
      await createPortfolio(payload)
    }
    resetWorkForm()
    // 重新加载作品列表
    const workPage = await getMyPortfolios({ page: 1, size: 100 })
    myWorks.value = workPage.records || []
  } catch (e) {
    workError.value = e.message || (editingWorkId.value ? '保存失败，请重试' : '发布失败，请重试')
  } finally {
    workSaving.value = false
  }
}

async function confirmDeleteWork(w) {
  try {
    await deletePortfolio(w.id)
    myWorks.value = myWorks.value.filter((x) => x.id !== w.id)
    workDeleteId.value = null
    // 若删除的正是正在编辑的作品，退出编辑模式
    if (editingWorkId.value === w.id) {
      resetWorkForm()
    }
  } catch (e) {
    alert(e.message || '删除失败')
  }
}

async function handleConfirm(a) {
  if (!window.confirm('确认顾客已到店？订单将变更为「服务中」')) return
  try {
    await confirmAppointment(a.id)
    a.status = 2
  } catch (e) {
    alert(e.message)
  }
}

async function handleComplete(a) {
  if (!window.confirm('确认本次服务已完成？')) return
  try {
    await completeAppointment(a.id)
    a.status = 3
  } catch (e) {
    alert(e.message)
  }
}

function logout() {
  auth.clear()
  router.push('/')
}

onMounted(load)
</script>

<style scoped>
.staff-shell {
  min-height: 100vh;
  display: flex;
  background: var(--bg);
}

/* ---------- 侧边栏 ---------- */
.staff-side {
  width: 232px;
  flex-shrink: 0;
  background: var(--surface);
  border-right: 1px solid var(--rule);
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 0;
  height: 100vh;
}

.side-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 22px 20px 18px;
  border-bottom: 1px solid var(--rule);
}
.side-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: var(--accent);
  color: #fff;
  font-family: var(--font-serif);
  font-size: 17px;
}
.side-brand-text { display: flex; flex-direction: column; line-height: 1.3; }
.side-brand-text strong { font-size: 15px; }
.side-brand-text span { font-size: 10px; letter-spacing: 0.18em; color: var(--muted); }

.side-menu { padding: 14px 10px; display: flex; flex-direction: column; gap: 4px; }
.side-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  font-size: 13px;
  color: var(--muted);
  cursor: pointer;
  text-align: left;
  transition: background 0.16s ease, color 0.16s ease;
}
.side-item:hover { background: var(--accent-soft); color: var(--accent-deep); }
.side-item.is-active {
  background: var(--accent-soft);
  color: var(--accent-deep);
  font-weight: 600;
  box-shadow: inset 3px 0 0 var(--accent);
}
.side-item em {
  margin-left: auto;
  font-style: normal;
  font-size: 11px;
  padding: 1px 7px;
  border-radius: 999px;
  background: var(--accent);
  color: #fff;
}
.side-icon {
  width: 8px;
  height: 8px;
  border-radius: 3px;
  background: var(--rule);
}
.side-item.is-active .side-icon { background: var(--accent); }

.side-user {
  margin-top: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 16px 20px;
  border-top: 1px solid var(--rule);
}
.side-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}
.side-avatar.fallback {
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, var(--accent), var(--accent-deep));
  color: #fff;
  font-size: 14px;
}
.side-user-info { display: flex; flex-direction: column; min-width: 0; line-height: 1.35; }
.side-user-info strong { font-size: 13px; }
.side-user-info span { font-size: 11px; color: var(--muted); }
.side-logout {
  margin-left: auto;
  border: 0;
  background: transparent;
  font-size: 11px;
  color: var(--muted);
  cursor: pointer;
}
.side-logout:hover { color: var(--danger); }

/* ---------- 主区域 ---------- */
.staff-main {
  flex: 1;
  min-width: 0;
  padding: 34px clamp(20px, 3vw, 42px) 56px;
}

.staff-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  margin-bottom: 24px;
}
.staff-head h1 { font-size: 32px; margin: 12px 0 4px; }
.head-actions { display: flex; gap: 10px; }

.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 22px;
}
.stat-card {
  background: var(--surface);
  border: 1px solid var(--rule);
  border-radius: var(--radius);
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 2px;
  box-shadow: var(--shadow-sm);
}
.stat-label { font-size: 12px; letter-spacing: 0.08em; color: var(--muted); }
.stat-value { font-family: var(--font-serif); font-size: 30px; line-height: 1.2; color: var(--accent-deep); }
.stat-value.green { color: var(--green); }
.stat-value.rose { color: var(--rose); }
.stat-value small { font-size: 15px; }
.stat-sub { font-style: normal; font-size: 12px; color: var(--muted); }

.panel {
  background: var(--surface);
  border: 1px solid var(--rule);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  padding: 18px 22px;
}
.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}
.panel-head h3 { font-size: 15px; }

.chip-row { display: flex; gap: 6px; flex-wrap: wrap; }
.chip {
  height: 28px;
  padding: 0 12px;
  border-radius: 999px;
  border: 1px solid var(--rule);
  background: var(--bg);
  color: var(--muted);
  font-size: 12px;
  cursor: pointer;
}
.chip.is-on { background: var(--accent); border-color: var(--accent); color: #fff; }

.appt-list { display: flex; flex-direction: column; }
.appt-row {
  display: grid;
  grid-template-columns: 92px 1fr auto;
  gap: 16px;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px dashed var(--rule);
}
.appt-row:last-child { border-bottom: 0; }

.appt-time {
  display: flex;
  flex-direction: column;
  padding-right: 14px;
  border-right: 1px solid var(--rule);
  line-height: 1.3;
}
.appt-time strong { font-size: 18px; color: var(--accent-deep); }

.appt-body { min-width: 0; display: flex; flex-direction: column; gap: 4px; }
.appt-title { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.appt-sub { line-height: 1.5; }

.appt-side { display: flex; align-items: center; gap: 10px; }
.appt-amount { font-family: var(--font-serif); font-size: 17px; font-weight: 700; color: var(--ink); }

.review-list { display: flex; flex-direction: column; }
.review-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 0 14px;
  border-bottom: 1px dashed var(--rule);
}
.review-search { max-width: 340px; }
.review-order {
  display: flex;
  align-items: center;
  gap: 8px;
}
.order-no {
  border: 1px dashed var(--rule);
  background: var(--bg);
  border-radius: 6px;
  padding: 2px 10px;
  font-size: 12px;
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  color: var(--accent-deep);
  cursor: pointer;
}
.order-no:hover { border-color: var(--accent); background: var(--accent-soft); }
.review-row {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 0;
  border-bottom: 1px dashed var(--rule);
}
.review-row:last-child { border-bottom: 0; }
.review-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.review-user { display: flex; align-items: center; gap: 10px; }
.review-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--accent-soft);
  color: var(--accent-deep);
  font-size: 12px;
  font-weight: 600;
}
.review-user > div { display: flex; flex-direction: column; line-height: 1.35; }
.review-text { font-size: 13px; line-height: 1.7; color: var(--ink-soft); }
.review-reply-block {
  background: var(--bg);
  border-radius: 10px;
  padding: 10px 12px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.reply-box { display: flex; flex-direction: column; align-items: flex-start; gap: 8px; }
.reply-box .textarea { width: 100%; min-height: 58px; }

.works-panel { display: flex; flex-direction: column; gap: 20px; }
.work-upload { padding: 18px; }
.work-upload h3 { margin-bottom: 0; }
.work-upload.is-editing {
  border-color: var(--accent);
  box-shadow: 0 0 0 3px var(--accent-soft);
}
.work-upload-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}
.work-upload-row { display: flex; gap: 18px; flex-wrap: wrap; }
.work-picker {
  position: relative;
  width: 180px;
  height: 180px;
  border: 1.5px dashed var(--rule);
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  background: var(--bg);
}
.work-picker:hover { border-color: var(--accent); }
.work-picker img { width: 100%; height: 100%; object-fit: cover; }
.picker-placeholder { display: flex; flex-direction: column; align-items: center; gap: 6px; padding: 16px; text-align: center; }
.file-input { position: absolute; inset: 0; opacity: 0; cursor: pointer; }
.work-form { flex: 1; min-width: 240px; display: flex; flex-direction: column; gap: 10px; }
.work-form .textarea { min-height: 70px; resize: vertical; }

.works-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}
.work-item { background: var(--surface); border: 1px solid var(--rule); border-radius: var(--radius); overflow: hidden; display: flex; flex-direction: column; }
.work-item.is-editing {
  border-color: var(--accent);
  box-shadow: 0 0 0 3px var(--accent-soft);
}
.work-media { position: relative; aspect-ratio: 3 / 3.4; background: var(--bg-deep); }
.work-media img { width: 100%; height: 100%; object-fit: cover; }
.work-actions {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  gap: 8px;
}
.work-action-btn {
  padding: 5px 12px;
  border: none;
  border-radius: 999px;
  background: rgba(0,0,0,0.55);
  color: #fff;
  font-size: 12px;
  cursor: pointer;
  backdrop-filter: blur(4px);
}
.work-action-btn:hover { background: var(--accent); }
.work-action-btn.danger:hover { background: rgba(212, 131, 106, 0.9); }
.work-item.is-editing .work-action-btn:first-child { background: var(--accent); }
.work-delete-bar {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: rgba(0,0,0,0.55);
  backdrop-filter: blur(4px);
}
.work-info { padding: 12px 14px; display: flex; flex-direction: column; gap: 2px; }
.work-info p { margin-top: 4px; color: var(--ink-soft); line-height: 1.5; }


.empty-block { padding: 46px 0; text-align: center; }
.empty-block .strong { font-size: 15px; }

@media (max-width: 900px) {
  .staff-shell { flex-direction: column; }
  .staff-side {
    width: 100%;
    height: auto;
    position: static;
  }
  .side-brand { padding: 16px 18px 12px; }
  .side-menu { flex-direction: row; overflow-x: auto; padding: 10px 12px; }
  .side-item { white-space: nowrap; }
  .side-user { display: none; }
  .staff-main { padding: 24px 18px 40px; }
  .staff-head h1 { font-size: 26px; }
  .stat-grid { grid-template-columns: 1fr; }
  .appt-row { grid-template-columns: 1fr; gap: 10px; }
  .appt-time { flex-direction: row; align-items: baseline; gap: 8px; border-right: 0; border-bottom: 1px solid var(--rule); padding: 0 0 8px; }
  .appt-side { flex-wrap: wrap; }
}
</style>
