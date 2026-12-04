<template>
  <div class="admin-shell">
    <aside class="admin-side">
      <div class="admin-brand">
        <span class="admin-mark">管</span>
        <div>
          <strong>管理后台</strong>
          <span>ADMIN CONSOLE</span>
        </div>
      </div>

      <nav class="admin-menu">
        <button
          v-for="t in tabs"
          :key="t.key"
          type="button"
          class="admin-item"
          :class="{ 'is-active': active === t.key }"
          @click="active = t.key"
        >
          <span class="menu-dot"></span>
          <span>{{ t.label }}</span>
        </button>
      </nav>

      <div class="admin-user">
        <span class="admin-avatar">{{ initial }}</span>
        <div class="admin-user-info">
          <strong>{{ auth.nickname }}</strong>
          <span>系统管理员</span>
        </div>
        <button class="admin-logout" type="button" @click="logout">退出</button>
      </div>
    </aside>

    <main class="admin-main">
      <header class="admin-head">
        <div>
          <span class="eyebrow">ADMIN CONSOLE</span>
          <h1 class="display">{{ pageTitle }}</h1>
          <p class="muted">{{ todayLabel }} · 欢迎回来，{{ auth.nickname }}</p>
        </div>
        <div class="head-actions">
          <button class="btn btn-outline btn-sm" type="button" @click="load" :disabled="loading">
            {{ loading ? '刷新中…' : '刷新数据' }}
          </button>
          <button class="btn btn-outline btn-sm" type="button" @click="logout">退出登录</button>
        </div>
      </header>

      <div v-if="loading" class="stack gap-16">
        <div class="skeleton" style="height: 96px"></div>
        <div class="skeleton" style="height: 280px"></div>
      </div>

      <div v-else-if="error" class="panel empty-block">
        <p class="strong">后台数据加载失败</p>
        <p class="tiny muted">{{ error }}</p>
        <button class="btn btn-primary btn-sm" type="button" @click="load">重新加载</button>
      </div>

      <template v-else>
        <!-- ================= 数据看板 ================= -->
        <template v-if="active === 'dashboard'">
          <section class="kpi-grid">
            <div class="kpi-card">
              <span class="kpi-label">今日营业额</span>
              <strong class="kpi-value">¥{{ stats?.todayRevenue ?? 0 }}</strong>
              <em class="kpi-sub">今日 {{ stats?.todayAppointmentCount ?? 0 }} 笔服务单</em>
            </div>
            <div class="kpi-card">
              <span class="kpi-label">累计预约</span>
              <strong class="kpi-value">{{ stats?.totalAppointments ?? 0 }}</strong>
              <em class="kpi-sub">全部订单总量</em>
            </div>
            <div class="kpi-card">
              <span class="kpi-label">顾客总数</span>
              <strong class="kpi-value">{{ stats?.customerCount ?? 0 }}</strong>
              <em class="kpi-sub">注册顾客账号</em>
            </div>
            <div class="kpi-card accent">
              <span class="kpi-label">发型师档案</span>
              <strong class="kpi-value">{{ stats?.stylistProfileCount ?? 0 }}</strong>
              <em class="kpi-sub">在册发型师</em>
            </div>
          </section>

          <section class="panel chart-panel">
            <div class="panel-head">
              <h3>近 7 日营业额趋势</h3>
              <span class="tiny muted">按预约日期统计已成交订单</span>
            </div>
            <div class="bar-chart">
              <div v-for="d in last7" :key="d.date" class="bar-col">
                <span class="bar-value">¥{{ d.value }}</span>
                <div class="bar-track">
                  <div class="bar-fill" :style="{ height: barHeight(d.value) + '%' }"></div>
                </div>
                <span class="bar-label">{{ d.label }}</span>
              </div>
            </div>
          </section>

          <div class="two-col">
            <section class="panel">
              <div class="panel-head">
                <h3>发型师接单排行</h3>
                <span class="tiny muted">TOP {{ rank.length }}</span>
              </div>
              <div v-if="rank.length" class="rank-list">
                <div v-for="(r, idx) in rank" :key="r.stylistId" class="rank-row">
                  <span class="rank-no" :class="{ top: idx === 0, second: idx === 1, third: idx === 2 }">
                    {{ idx + 1 }}
                  </span>
                  <div class="rank-info">
                    <strong>{{ r.name }}</strong>
                    <span class="tiny muted">{{ r.title || '发型师' }}</span>
                  </div>
                  <div class="rank-meta">
                    <strong>{{ r.orderCount }} 单</strong>
                    <span class="tiny muted">¥{{ r.revenue }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="empty-block">
                <p class="tiny muted">暂无排行数据</p>
              </div>
            </section>

            <section class="panel">
              <div class="panel-head">
                <h3>热门服务 TOP</h3>
                <span class="tiny muted">按成交订单量</span>
              </div>
              <div v-if="hotServices.length" class="rank-list">
                <div v-for="(s, idx) in hotServices" :key="s.id" class="rank-row">
                  <span class="rank-no" :class="{ top: idx === 0, second: idx === 1, third: idx === 2 }">
                    {{ idx + 1 }}
                  </span>
                  <div class="rank-info">
                    <strong>{{ s.name }}</strong>
                    <span class="tiny muted">¥{{ s.price }}</span>
                  </div>
                  <div class="rank-meta">
                    <strong>{{ s.count }} 次</strong>
                    <span class="tiny muted">成交服务</span>
                  </div>
                </div>
              </div>
              <div v-else class="empty-block">
                <p class="tiny muted">暂无服务排行数据</p>
              </div>
            </section>
          </div>
        </template>

        <!-- ================= 订单管理 ================= -->
        <section v-else-if="active === 'orders'" class="panel">
          <div class="panel-head">
            <h3>全部订单</h3>
            <div class="chip-row">
              <button
                v-for="f in orderFilters"
                :key="f.key"
                type="button"
                class="chip"
                :class="{ 'is-on': orderStatus === f.key }"
                @click="orderStatus = f.key"
              >
                {{ f.label }}
              </button>
            </div>
          </div>

          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>顾客</th>
                  <th>发型师</th>
                  <th>服务项目</th>
                  <th>预约时间</th>
                  <th>金额</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="a in filteredAppointments"
                  :key="a.id"
                  class="row-clickable"
                  title="点击查看订单详情"
                  @click="orderDetail = a"
                >
                  <td class="mono tiny">{{ a.orderNo }}</td>
                  <td>{{ customerOf(a) }}</td>
                  <td>{{ stylistOf(a) }}</td>
                  <td>{{ serviceOf(a) }}</td>
                  <td class="tiny">{{ formatDateTime(a.appointTime) }}</td>
                  <td class="strong">¥{{ a.amount }}</td>
                  <td>
                    <span class="status" :class="statusMeta(a.status).cls">{{ statusMeta(a.status).label }}</span>
                  </td>
                </tr>
                <tr v-if="!filteredAppointments.length">
                  <td colspan="7" class="empty-cell">暂无相关订单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <p class="tiny muted" style="margin-top: 8px">点击任意订单行可查看下单 / 支付 / 完成 / 取消时间等详情</p>
        </section>

        <!-- ================= 作品管理 ================= -->
        <section v-else-if="active === 'works'" class="panel">
          <div class="panel-head">
            <h3>作品管理</h3>
            <span class="tiny muted">共 {{ works.length }} 件作品 · 下架后顾客端不再展示</span>
          </div>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>封面</th>
                  <th>标题</th>
                  <th>发型师</th>
                  <th>标签</th>
                  <th>点赞/浏览</th>
                  <th>发布时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="w in works" :key="w.id">
                  <td>
                    <img class="work-thumb" :src="assetUrl(w.imageUrl)" :alt="w.title" />
                  </td>
                  <td class="strong">{{ w.title }}</td>
                  <td>{{ w.stylistName || `发型师 #${w.stylistId}` }}</td>
                  <td class="tiny">{{ w.tags || '—' }}</td>
                  <td class="tiny">{{ w.likes ?? 0 }} / {{ w.views ?? 0 }}</td>
                  <td class="tiny">{{ formatDateTime(w.createTime) }}</td>
                  <td>
                    <template v-if="workDeleteId === w.id">
                      <button class="btn btn-danger-ghost btn-sm" type="button" @click="removeWork(w)">
                        确认下架
                      </button>
                      <button class="btn btn-outline btn-sm" type="button" @click="workDeleteId = null">
                        取消
                      </button>
                    </template>
                    <button
                      v-else
                      class="btn btn-danger-ghost btn-sm"
                      type="button"
                      @click="workDeleteId = w.id"
                    >
                      下架
                    </button>
                  </td>
                </tr>
                <tr v-if="!works.length">
                  <td colspan="7" class="empty-cell">暂无作品</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <!-- ================= 评论管理 ================= -->
        <section v-else-if="active === 'reviews'" class="panel">
          <div class="panel-head">
            <h3>顾客评价</h3>
            <div class="chip-row">
              <button
                v-for="f in reviewFilters"
                :key="f.key"
                type="button"
                class="chip"
                :class="{ 'is-on': reviewRating === f.key }"
                @click="reviewRating = f.key"
              >
                {{ f.label }}
              </button>
            </div>
          </div>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>顾客</th>
                  <th>发型师</th>
                  <th>评分</th>
                  <th>评价内容</th>
                  <th>发型师回复</th>
                  <th>评价时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="rv in filteredReviews" :key="rv.id">
                  <td class="mono tiny">{{ orderNoOf(rv) }}</td>
                  <td>{{ customerOfReview(rv) }}</td>
                  <td>{{ stylistName(rv.stylistId) }}</td>
                  <td><StarRating :value="rv.rating" /></td>
                  <td class="review-content">{{ rv.content || '—' }}</td>
                  <td class="review-content tiny muted">{{ rv.reply || '未回复' }}</td>
                  <td class="tiny">{{ (rv.createTime || '').slice(0, 10) }}</td>
                  <td>
                    <template v-if="confirmingId === rv.id">
                      <button class="btn btn-danger-ghost btn-sm" type="button" @click="removeReview(rv)">
                        确认删除
                      </button>
                      <button class="btn btn-outline btn-sm" type="button" @click="confirmingId = null">
                        取消
                      </button>
                    </template>
                    <button
                      v-else
                      class="btn btn-danger-ghost btn-sm"
                      type="button"
                      @click="confirmingId = rv.id"
                    >
                      删除
                    </button>
                  </td>
                </tr>
                <tr v-if="!filteredReviews.length">
                  <td colspan="8" class="empty-cell">暂无相关评价</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <!-- ================= 用户管理 ================= -->
        <section v-else class="panel">
          <div class="panel-head">
            <h3>用户列表</h3>
            <span class="tiny muted">共 {{ users.length }} 位用户</span>
          </div>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>用户名</th>
                  <th>昵称</th>
                  <th>角色</th>
                  <th>手机号</th>
                  <th>注册时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="u in users" :key="u.id">
                  <td class="mono tiny">{{ u.id }}</td>
                  <td class="strong">{{ u.username }}</td>
                  <td>{{ u.nickname || '—' }}</td>
                  <td>
                    <span class="role-tag" :class="'role-' + u.role">{{ roleLabel(u.role) }}</span>
                  </td>
                  <td class="tiny">{{ u.phone || '—' }}</td>
                  <td class="tiny">{{ (u.createTime || '').slice(0, 10) }}</td>
                  <td>
                    <template v-if="u.role === 2">
                      <span class="tiny muted">—</span>
                    </template>
                    <template v-else-if="userDeleteId === u.id">
                      <button class="btn btn-danger-ghost btn-sm" type="button" @click="removeUser(u)">
                        确认删除
                      </button>
                      <button class="btn btn-outline btn-sm" type="button" @click="userDeleteId = null">
                        取消
                      </button>
                    </template>
                    <button
                      v-else
                      class="btn btn-danger-ghost btn-sm"
                      type="button"
                      @click="userDeleteId = u.id"
                    >
                      删除
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </template>

      <!-- ================= 订单详情弹窗 ================= -->
      <div v-if="orderDetail" class="modal-mask" @click.self="orderDetail = null">
        <div class="modal-card">
          <div class="modal-head">
            <div>
              <h3>订单详情</h3>
              <span class="mono tiny muted">{{ orderDetail.orderNo }}</span>
            </div>
            <span class="status" :class="statusMeta(orderDetail.status).cls">
              {{ statusMeta(orderDetail.status).label }}
            </span>
          </div>

          <div class="detail-grid">
            <div class="detail-item">
              <span class="tiny muted">顾客</span>
              <strong>{{ customerOf(orderDetail) }}</strong>
            </div>
            <div class="detail-item">
              <span class="tiny muted">发型师</span>
              <strong>{{ stylistOf(orderDetail) }}</strong>
            </div>
            <div class="detail-item">
              <span class="tiny muted">服务项目</span>
              <strong>{{ serviceOf(orderDetail) }}</strong>
            </div>
            <div class="detail-item">
              <span class="tiny muted">金额</span>
              <strong>¥{{ orderDetail.amount }}</strong>
            </div>
            <div class="detail-item">
              <span class="tiny muted">预约时间</span>
              <strong>{{ formatDateTime(orderDetail.appointTime) }}</strong>
            </div>
            <div class="detail-item">
              <span class="tiny muted">支付方式</span>
              <strong>{{ orderDetail.payType || '—' }}</strong>
            </div>
          </div>

          <div class="timeline">
            <div class="timeline-item" :class="{ done: orderDetail.createTime }">
              <span class="timeline-dot"></span>
              <div>
                <strong>下单时间</strong>
                <span class="tiny muted">{{ fullDateTime(orderDetail.createTime) }}</span>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: orderDetail.payTime }">
              <span class="timeline-dot"></span>
              <div>
                <strong>支付时间</strong>
                <span class="tiny muted">{{ fullDateTime(orderDetail.payTime) }}</span>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: orderDetail.completeTime }">
              <span class="timeline-dot"></span>
              <div>
                <strong>完成时间</strong>
                <span class="tiny muted">{{ fullDateTime(orderDetail.completeTime) }}</span>
              </div>
            </div>
            <div class="timeline-item" :class="{ done: orderDetail.cancelTime }">
              <span class="timeline-dot"></span>
              <div>
                <strong>取消时间</strong>
                <span class="tiny muted">{{ fullDateTime(orderDetail.cancelTime) }}</span>
              </div>
            </div>
          </div>
          <p v-if="orderDetail.cancelReason" class="tiny muted">
            取消原因：{{ orderDetail.cancelReason }}
          </p>

          <button class="btn btn-primary" type="button" @click="orderDetail = null">关闭</button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  deleteAdminPortfolio,
  deleteAdminUser,
  deleteReview,
  getAdminPortfolios,
  getAllAppointments,
  getAllReviews,
  getAllUsers,
  getAdminStats,
  getServices,
  getStylistRank,
  getStylists
} from '@/api'
import { assetUrl } from '@/api/http'
import StarRating from '@/components/StarRating.vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const active = ref('dashboard')
const stats = ref(null)
const rank = ref([])
const appointments = ref([])
const users = ref([])
const services = ref([])
const stylists = ref([])
const reviews = ref([])
const reviewRating = ref('all')
const confirmingId = ref(null)
// 作品管理
const works = ref([])
const workDeleteId = ref(null)
// 用户删除确认
const userDeleteId = ref(null)
// 订单详情弹窗
const orderDetail = ref(null)
const loading = ref(true)
const error = ref('')
const orderStatus = ref('all')

const tabs = [
  { key: 'dashboard', label: '数据看板' },
  { key: 'orders', label: '订单管理' },
  { key: 'works', label: '作品管理' },
  { key: 'reviews', label: '评论管理' },
  { key: 'users', label: '用户管理' }
]

const reviewFilters = [
  { key: 'all', label: '全部' },
  { key: '5', label: '5 星' },
  { key: '4', label: '4 星' },
  { key: 'low', label: '3 星及以下' }
]

const orderFilters = [
  { key: 'all', label: '全部' },
  { key: '0', label: '待支付' },
  { key: '1', label: '已预约' },
  { key: '2', label: '服务中' },
  { key: '3', label: '已完成' },
  { key: '4', label: '已取消' }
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

const roleLabel = (r) => (r === 2 ? '管理员' : r === 1 ? '发型师' : '顾客')
const initial = computed(() => (auth.nickname || '管').slice(0, 1))

const pageTitle = computed(() => {
  if (active.value === 'orders') return '订单管理'
  if (active.value === 'works') return '作品管理'
  if (active.value === 'reviews') return '评论管理'
  if (active.value === 'users') return '用户管理'
  return '经营数据概览'
})
const todayLabel = computed(() =>
  new Date().toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })
)

const pad = (n) => String(n).padStart(2, '0')
function dateKey(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

const last7 = computed(() => {
  const rows = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    const key = dateKey(d)
    const value = appointments.value
      .filter(
        (a) =>
          (a.appointTime || '').slice(0, 10) === key && a.status >= 1 && a.status <= 3
      )
      .reduce((sum, a) => sum + Number(a.amount || 0), 0)
    rows.push({
      date: key,
      label: `${d.getMonth() + 1}/${d.getDate()}`,
      value: Number(value.toFixed(2))
    })
  }
  return rows
})
const chartMax = computed(() => Math.max(...last7.value.map((d) => d.value), 1))
const barHeight = (v) => Math.max(v > 0 ? 6 : 2, (v / chartMax.value) * 100)

const hotServices = computed(() => {
  const counts = new Map()
  appointments.value
    .filter((a) => a.status >= 1 && a.status <= 3)
    .forEach((a) => counts.set(a.serviceId, (counts.get(a.serviceId) || 0) + 1))
  return [...counts.entries()]
    .map(([id, count]) => {
      const service = services.value.find((s) => s.id === id)
      return { id, name: service?.name || `服务 #${id}`, price: service?.price ?? '—', count }
    })
    .sort((a, b) => b.count - a.count)
    .slice(0, 5)
})

const filteredAppointments = computed(() => {
  const list = [...appointments.value].sort(
    (a, b) => (b.createTime || '').localeCompare(a.createTime || '')
  )
  if (orderStatus.value === 'all') return list
  return list.filter((a) => String(a.status) === orderStatus.value)
})

const filteredReviews = computed(() => {
  const list = [...reviews.value].sort(
    (a, b) => (b.createTime || '').localeCompare(a.createTime || '')
  )
  if (reviewRating.value === 'all') return list
  if (reviewRating.value === 'low') return list.filter((r) => r.rating <= 3)
  return list.filter((r) => r.rating === Number(reviewRating.value))
})

const customerOf = (a) => {
  const u = users.value.find((x) => x.id === a.userId)
  return u?.nickname || u?.username || `顾客 #${a.userId}`
}
const customerOfReview = (r) => {
  const u = users.value.find((x) => x.id === r.userId)
  return u?.nickname || u?.username || `顾客 #${r.userId}`
}
const stylistName = (id) => {
  const s = stylists.value.find((x) => x.id === id)
  return s?.realName || `发型师 #${id}`
}
const orderNoOf = (r) => {
  const a = appointments.value.find((x) => x.id === r.appointmentId)
  return a?.orderNo || `订单 #${r.appointmentId}`
}
const stylistOf = (a) => {
  const s = stylists.value.find((x) => x.id === a.stylistId)
  return s?.realName || `发型师 #${a.stylistId}`
}
const serviceOf = (a) => {
  const s = services.value.find((x) => x.id === a.serviceId)
  return s?.name || `服务 #${a.serviceId}`
}
const formatDateTime = (v) => (v ? `${v.slice(5, 10)} ${v.slice(11, 16)}` : '—')
// 完整到秒的时间，用于订单详情
const fullDateTime = (v) => (v ? v.replace('T', ' ').slice(0, 19) : '未记录')

async function load() {
  loading.value = true
  error.value = ''
  try {
    const [s, r, appts, userList, serviceList, stylistPage, reviewList, workPage] = await Promise.all([
      getAdminStats(),
      getStylistRank(10),
      getAllAppointments(),
      getAllUsers(),
      getServices(),
      getStylists({ page: 1, size: 100 }),
      getAllReviews(),
      getAdminPortfolios({ page: 1, size: 100 })
    ])
    stats.value = s
    rank.value = r || []
    appointments.value = appts || []
    users.value = userList || []
    services.value = serviceList || []
    stylists.value = stylistPage.records || []
    reviews.value = reviewList || []
    works.value = workPage.records || []
  } catch (e) {
    error.value = e.message || '请求失败'
  } finally {
    loading.value = false
  }
}

async function removeReview(rv) {
  try {
    await deleteReview(rv.id)
    reviews.value = reviews.value.filter((r) => r.id !== rv.id)
    confirmingId.value = null
  } catch (e) {
    alert(e.message || '删除失败')
  }
}

async function removeWork(w) {
  try {
    await deleteAdminPortfolio(w.id)
    works.value = works.value.filter((x) => x.id !== w.id)
    workDeleteId.value = null
  } catch (e) {
    alert(e.message || '下架失败')
  }
}

async function removeUser(u) {
  try {
    await deleteAdminUser(u.id)
    users.value = users.value.filter((x) => x.id !== u.id)
    userDeleteId.value = null
  } catch (e) {
    alert(e.message || '删除失败')
    userDeleteId.value = null
  }
}

function logout() {
  auth.clear()
  router.push('/')
}

onMounted(load)
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
  display: flex;
  background: var(--bg);
}

/* ---------- 深色侧边栏 ---------- */
.admin-side {
  width: 232px;
  flex-shrink: 0;
  background: linear-gradient(180deg, #2a2520, #1c1917);
  color: #d4ccc2;
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 0;
  height: 100vh;
}
.admin-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 22px 20px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.admin-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: var(--accent);
  color: #fff;
  font-family: var(--font-serif);
  font-size: 15px;
}
.admin-brand div { display: flex; flex-direction: column; line-height: 1.3; }
.admin-brand strong { font-size: 15px; color: #fff; }
.admin-brand span { font-size: 10px; letter-spacing: 0.18em; color: #9a9288; }

.admin-menu { padding: 14px 10px; display: flex; flex-direction: column; gap: 4px; }
.admin-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: #9a9288;
  font-size: 13px;
  text-align: left;
  cursor: pointer;
  transition: background 0.16s ease, color 0.16s ease;
}
.admin-item:hover { color: #fff; }
.admin-item.is-active {
  background: rgba(176, 137, 104, 0.22);
  color: #fff;
  font-weight: 600;
  box-shadow: inset 3px 0 0 var(--accent-light, #d4a574);
}
.menu-dot { width: 7px; height: 7px; border-radius: 3px; background: #4a423b; }
.admin-item.is-active .menu-dot { background: var(--accent-light, #d4a574); }

.admin-user {
  margin-top: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}
.admin-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, var(--accent), var(--accent-deep));
  color: #fff;
  font-size: 14px;
  flex-shrink: 0;
}
.admin-user-info { display: flex; flex-direction: column; line-height: 1.35; min-width: 0; }
.admin-user-info strong { font-size: 13px; color: #fff; }
.admin-user-info span { font-size: 11px; color: #9a9288; }
.admin-logout {
  margin-left: auto;
  border: 0;
  background: transparent;
  color: #9a9288;
  font-size: 11px;
  cursor: pointer;
}
.admin-logout:hover { color: #fff; }

/* ---------- 主区域 ---------- */
.admin-main {
  flex: 1;
  min-width: 0;
  padding: 34px clamp(20px, 3vw, 42px) 56px;
}
.admin-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  margin-bottom: 24px;
}
.admin-head h1 { font-size: 32px; margin: 12px 0 4px; }
.head-actions { display: flex; gap: 10px; }

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 20px;
}
.kpi-card {
  background: var(--surface);
  border: 1px solid var(--rule);
  border-radius: var(--radius);
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 2px;
  box-shadow: var(--shadow-sm);
}
.kpi-card.accent { background: var(--ink); border-color: var(--ink); }
.kpi-label { font-size: 12px; letter-spacing: 0.08em; color: var(--muted); }
.kpi-card.accent .kpi-label,
.kpi-card.accent .kpi-sub { color: rgba(255, 255, 255, 0.72); }
.kpi-value { font-family: var(--font-serif); font-size: 30px; line-height: 1.2; color: var(--accent-deep); }
.kpi-card.accent .kpi-value { color: var(--accent-light, #d4a574); }
.kpi-sub { font-style: normal; font-size: 12px; color: var(--muted); }

.panel {
  background: var(--surface);
  border: 1px solid var(--rule);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  padding: 18px 22px;
  margin-bottom: 16px;
}
.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}
.panel-head h3 { font-size: 15px; }

.chart-panel { margin-bottom: 16px; }
.bar-chart {
  display: flex;
  align-items: flex-end;
  gap: 16px;
  height: 210px;
  padding: 10px 6px 4px;
}
.bar-col { flex: 1; display: flex; flex-direction: column; align-items: center; height: 100%; }
.bar-value { font-size: 11px; color: var(--muted); margin-bottom: 4px; }
.bar-track {
  flex: 1;
  width: 100%;
  max-width: 54px;
  display: flex;
  align-items: flex-end;
  background: var(--bg);
  border-radius: 8px;
  overflow: hidden;
}
.bar-fill {
  width: 100%;
  border-radius: 8px 8px 0 0;
  background: linear-gradient(180deg, var(--accent), var(--accent-soft));
  transition: height 0.4s ease;
}
.bar-label { font-size: 11px; color: var(--muted); margin-top: 6px; }

.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }

.rank-list { display: flex; flex-direction: column; }
.rank-row {
  display: grid;
  grid-template-columns: 30px 1fr auto;
  gap: 12px;
  align-items: center;
  padding: 9px 0;
  border-bottom: 1px dashed var(--rule);
}
.rank-row:last-child { border-bottom: 0; }
.rank-no {
  width: 26px;
  height: 26px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: var(--bg-deep);
  font-size: 12px;
  font-weight: 700;
  color: var(--muted);
}
.rank-no.top { background: var(--accent); color: #fff; }
.rank-no.second { background: var(--accent-light, #d4a574); color: #fff; }
.rank-no.third { background: var(--accent-deep); color: #fff; }
.rank-info { display: flex; flex-direction: column; line-height: 1.35; min-width: 0; }
.rank-info strong { font-size: 13px; }
.rank-meta { text-align: right; display: flex; flex-direction: column; line-height: 1.35; }
.rank-meta strong { font-size: 13px; }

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

.table-wrap { overflow-x: auto; }
.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  min-width: 720px;
}
.data-table th {
  text-align: left;
  font-size: 12px;
  font-weight: 600;
  color: var(--muted);
  padding: 10px 12px;
  border-bottom: 1px solid var(--rule);
  white-space: nowrap;
}
.data-table td {
  padding: 11px 12px;
  border-bottom: 1px solid var(--rule);
  white-space: nowrap;
}
.data-table tbody tr:last-child td { border-bottom: 0; }
.data-table tbody tr:hover { background: rgba(176, 137, 104, 0.06); }
.mono { font-family: ui-monospace, SFMono-Regular, Menlo, monospace; }
.review-content { max-width: 260px; white-space: normal !important; line-height: 1.5; }
.data-table td .btn + .btn { margin-left: 6px; }
.empty-cell { text-align: center; color: var(--muted); padding: 36px 0 !important; }

.role-tag {
  display: inline-flex;
  align-items: center;
  height: 22px;
  padding: 0 9px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  background: var(--bg-deep);
  color: var(--muted);
}
.role-tag.role-0 { background: rgba(106, 143, 184, 0.14); color: var(--blue); }
.role-tag.role-1 { background: var(--accent-soft); color: var(--accent-deep); }
.role-tag.role-2 { background: rgba(28, 25, 23, 0.9); color: #fff; }

.empty-block { padding: 36px 0; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 8px; }

/* ---------- 订单行可点击 ---------- */
.row-clickable { cursor: pointer; }

/* ---------- 作品缩略图 ---------- */
.work-thumb {
  width: 46px;
  height: 46px;
  border-radius: 8px;
  object-fit: cover;
  display: block;
  background: var(--bg-deep);
}

/* ---------- 订单详情弹窗 ---------- */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(28, 25, 23, 0.5);
  backdrop-filter: blur(3px);
  display: grid;
  place-items: center;
  z-index: 100;
  padding: 20px;
}
.modal-card {
  width: min(560px, 100%);
  max-height: 86vh;
  overflow-y: auto;
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.25);
}
.modal-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--rule);
}
.modal-head h3 { font-size: 17px; margin-bottom: 2px; }
.detail-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.detail-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  background: var(--bg);
  border-radius: 10px;
  padding: 10px 12px;
}
.detail-item strong { font-size: 13px; }

/* 订单时间线 */
.timeline {
  display: flex;
  flex-direction: column;
  gap: 0;
  border: 1px solid var(--rule);
  border-radius: 10px;
  overflow: hidden;
}
.timeline-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-bottom: 1px dashed var(--rule);
}
.timeline-item:last-child { border-bottom: 0; }
.timeline-item div { display: flex; flex-direction: column; gap: 1px; }
.timeline-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--rule);
  flex-shrink: 0;
}
.timeline-item.done .timeline-dot { background: var(--accent); }
.timeline-item.done strong { color: var(--accent-deep); }

@media (max-width: 1024px) {
  .kpi-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 900px) {
  .admin-shell { flex-direction: column; }
  .admin-side { width: 100%; height: auto; position: static; }
  .admin-brand { padding: 16px 18px 12px; }
  .admin-menu { flex-direction: row; overflow-x: auto; padding: 10px 12px; }
  .admin-item { white-space: nowrap; }
  .admin-user { display: none; }
  .admin-main { padding: 24px 18px 40px; }
  .admin-head h1 { font-size: 26px; }
  .two-col { grid-template-columns: 1fr; }
  .bar-chart { height: 170px; gap: 8px; }
}
@media (max-width: 560px) {
  .kpi-grid { grid-template-columns: 1fr; }
}
</style>
