<template>
  <div class="page">
    <div class="container">
      <div class="page-head">
        <div>
          <span class="eyebrow">BOOKING</span>
          <h1 class="display">预约下单</h1>
          <p class="muted">选择服务、日期与时段，提交后完成支付即预约成功</p>
        </div>
      </div>

      <div class="booking-grid">
        <div class="stack gap-24">
          <!-- Step 1 服务 -->
          <section class="card card-pad step">
            <header class="step-head">
              <span class="step-index">01</span>
              <div>
                <h3>选择服务</h3>
                <p class="tiny muted">不同服务时长不同，价格已含洗发造型</p>
              </div>
              <span v-if="selectedService" class="step-done">已选 ¥{{ selectedService.price }}</span>
            </header>
            <div class="service-grid">
              <button
                v-for="item in services"
                :key="item.id"
                type="button"
                class="service-card"
                :class="{ 'is-selected': selectedService?.id === item.id }"
                @click="selectedService = item"
              >
                <div class="spread">
                  <span class="strong">{{ item.name }}</span>
                  <span class="price-sm">¥{{ item.price }}</span>
                </div>
                <span class="tiny muted">{{ item.durationMin }} 分钟 · {{ item.description }}</span>
              </button>
            </div>
          </section>

          <!-- Step 2 日期 -->
          <section class="card card-pad step">
            <header class="step-head">
              <span class="step-index">02</span>
              <div>
                <h3>选择日期</h3>
                <p class="tiny muted">可预约未来 7 天</p>
              </div>
            </header>
            <div class="date-row">
              <button
                v-for="d in dates"
                :key="d.value"
                type="button"
                class="date-card"
                :class="{ 'is-selected': date === d.value }"
                @click="pickDate(d.value)"
              >
                <span class="tiny">{{ d.week }}</span>
                <strong>{{ d.day }}</strong>
                <span class="tiny muted">{{ d.label }}</span>
              </button>
            </div>
          </section>

          <!-- Step 3 时段 -->
          <section class="card card-pad step">
            <header class="step-head">
              <span class="step-index">03</span>
              <div>
                <h3>选择时段</h3>
                <p class="tiny muted">{{ dateLabel }} 的可预约档期</p>
              </div>
              <span v-if="loadingSlots" class="tiny muted">加载中…</span>
            </header>
            <div v-if="!loadingSlots && slots.length" class="slot-row">
              <button
                v-for="s in slots"
                :key="s.id"
                type="button"
                class="slot"
                :class="{ 'is-selected': timeSlot === s.timeSlot, 'is-disabled': s.status !== 0 }"
                :disabled="s.status !== 0"
                @click="timeSlot = s.timeSlot"
              >
                {{ s.timeSlot }}
                <span class="tiny">{{ s.status === 0 ? '可预约' : '已约满' }}</span>
              </button>
            </div>
            <div v-else-if="!loadingSlots" class="slot-empty">
              当天暂无可预约时段，试试其他日期
            </div>
          </section>

          <!-- Step 4 备注 -->
          <section class="card card-pad step">
            <header class="step-head">
              <span class="step-index">04</span>
              <div>
                <h3>备注需求</h3>
                <p class="tiny muted">告诉发型师你的想法，选填</p>
              </div>
            </header>
            <textarea
              v-model="remark"
              class="textarea"
              maxlength="200"
              placeholder="例如：想剪一个显脸小的短发，平时不太会打理…"
            ></textarea>
          </section>
        </div>

        <!-- 右侧结算 -->
        <aside class="summary card">
          <div class="summary-stylist">
            <img :src="assetUrl(stylist?.avatar)" :alt="stylist?.realName" />
            <div class="stack" style="gap: 2px">
              <span class="strong">{{ stylist?.realName }}</span>
              <span class="tiny muted">{{ stylist?.title }}</span>
            </div>
          </div>

          <div class="summary-lines">
            <div class="line"><span>服务</span><span>{{ selectedService?.name || '未选择' }}</span></div>
            <div class="line"><span>时长</span><span>{{ selectedService ? selectedService.durationMin + ' 分钟' : '—' }}</span></div>
            <div class="line"><span>日期</span><span>{{ date || '未选择' }}</span></div>
            <div class="line"><span>时段</span><span>{{ timeSlot || '未选择' }}</span></div>
          </div>

          <div class="summary-total">
            <span class="tiny muted">应付金额</span>
            <span class="total">¥{{ selectedService?.price || '0.00' }}</span>
          </div>

          <p v-if="error" class="error-text">{{ error }}</p>

          <button
            class="btn btn-primary btn-block"
            type="button"
            :disabled="!canSubmit || submitting"
            @click="submit"
          >
            {{ submitting ? '提交中…' : '提交预约' }}
          </button>
          <p class="tiny muted" style="text-align: center">
            提交后请在「我的预约」中完成支付
          </p>
        </aside>
      </div>
    </div>

    <!-- 成功弹层 -->
    <div v-if="created" class="mask" @click.self="created = null">
      <div class="dialog card">
        <span class="dialog-mark">✓</span>
        <h3>预约已创建</h3>
        <p class="small muted">订单号 {{ created.orderNo }}</p>
        <div class="dialog-lines">
          <div class="line"><span>预约时间</span><span>{{ formatDT(created.appointTime) }}</span></div>
          <div class="line"><span>金额</span><span>¥{{ created.amount }}</span></div>
        </div>
        <p v-if="payError" class="error-text">{{ payError }}</p>
        <div class="dialog-actions">
          <button class="btn btn-primary" type="button" :disabled="paying" @click="pay">
            {{ paying ? '支付中…' : paid ? '已完成支付' : '立即支付' }}
          </button>
          <router-link to="/appointments" class="btn btn-outline">我的预约</router-link>
        </div>
        <button class="dialog-close" type="button" @click="created = null">稍后再说</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  createAppointment,
  getSchedules,
  getServices,
  getStylist,
  payAppointment
} from '@/api'
import { assetUrl } from '@/api/http'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const stylist = ref(null)
const services = ref([])
const slots = ref([])
const selectedService = ref(null)
const date = ref('')
const timeSlot = ref('')
const remark = ref('')
const loadingSlots = ref(false)
const submitting = ref(false)
const error = ref('')
const created = ref(null)
const paying = ref(false)
const paid = ref(false)
const payError = ref('')

const WEEK = ['日', '一', '二', '三', '四', '五', '六']

const dates = computed(() => {
  const list = []
  for (let i = 1; i <= 7; i++) {
    const d = new Date()
    d.setDate(d.getDate() + i)
    const value = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
      d.getDate()
    ).padStart(2, '0')}`
    list.push({ value, day: d.getDate(), week: `周${WEEK[d.getDay()]}`, label: `${d.getMonth() + 1}月` })
  }
  return list
})

const dateLabel = computed(() => {
  const d = dates.value.find((x) => x.value === date.value)
  return d ? `${d.label}${d.day} ${d.week}` : '所选日期'
})

const canSubmit = computed(
  () => Boolean(selectedService.value && date.value && timeSlot.value) && auth.isLoggedIn
)

function formatDT(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : ''
}

async function loadSlots() {
  if (!date.value) return
  loadingSlots.value = true
  timeSlot.value = ''
  try {
    const list = await getSchedules(route.params.stylistId, date.value)
    slots.value = (list || []).filter((s) => s.status !== 2)
  } catch (e) {
    slots.value = []
    console.warn(e.message)
  } finally {
    loadingSlots.value = false
  }
}

function pickDate(value) {
  date.value = value
  loadSlots()
}

async function submit() {
  if (!canSubmit.value || submitting.value) return
  error.value = ''
  submitting.value = true
  try {
    const start = timeSlot.value.split('-')[0]
    const payload = {
      stylistId: Number(route.params.stylistId),
      serviceId: selectedService.value.id,
      appointTime: `${date.value}T${start}:00`,
      remark: remark.value || null
    }
    created.value = await createAppointment(payload)
    paid.value = false
    payError.value = ''
  } catch (e) {
    error.value = e.message || '预约失败，请重试'
  } finally {
    submitting.value = false
  }
}

async function pay() {
  if (paid.value) return
  paying.value = true
  payError.value = ''
  try {
    await payAppointment(created.value.id)
    paid.value = true
    setTimeout(() => router.push('/appointments'), 700)
  } catch (e) {
    payError.value = e.message || '支付失败'
  } finally {
    paying.value = false
  }
}

onMounted(async () => {
  try {
    const [s, list] = await Promise.all([
      getStylist(route.params.stylistId),
      getServices()
    ])
    stylist.value = s
    services.value = list || []
    if (services.value.length) selectedService.value = services.value[0]
  } catch (e) {
    error.value = e.message
  }
  date.value = dates.value[0]?.value || ''
  loadSlots()
})
</script>

<style scoped>
.page-head h1 { font-size: 38px; margin: 14px 0 6px; }

.booking-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 26px;
  align-items: start;
  margin-top: 26px;
}

.step { }
.step-head { display: flex; align-items: flex-start; gap: 14px; margin-bottom: 18px; }
.step-index {
  font-family: var(--font-serif);
  font-size: 20px;
  font-weight: 700;
  color: var(--accent);
  line-height: 1;
}
.step-head h3 { font-size: 16px; }
.step-done { margin-left: auto; font-size: 12px; color: var(--green); font-weight: 600; }

.service-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; }
.service-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  border: 1px solid var(--rule);
  border-radius: 14px;
  background: var(--surface);
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s ease, background 0.18s ease;
}
.service-card:hover { border-color: var(--accent); }
.service-card.is-selected { border-color: var(--accent); background: var(--accent-soft); }
.price-sm { color: var(--accent-deep); font-weight: 700; font-family: var(--font-serif); }

.date-row { display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); gap: 8px; }
.date-card {
  display: flex; flex-direction: column; align-items: center; gap: 2px;
  padding: 12px 4px;
  border: 1px solid var(--rule); border-radius: 12px;
  background: var(--surface); cursor: pointer;
  transition: all 0.18s ease;
}
.date-card strong { font-size: 19px; font-family: var(--font-serif); }
.date-card:hover { border-color: var(--accent); }
.date-card.is-selected { background: var(--ink); border-color: var(--ink); color: #fff; }
.date-card.is-selected .tiny,
.date-card.is-selected .tiny.muted { color: rgba(255, 255, 255, 0.7); }

.slot-row { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 10px; }
.slot {
  display: flex; flex-direction: column; align-items: center; gap: 2px;
  padding: 10px 6px;
  border: 1px solid var(--rule); border-radius: 12px;
  background: var(--surface); font-weight: 600; font-size: 14px;
  cursor: pointer; transition: all 0.18s ease;
}
.slot:hover:not(.is-disabled) { border-color: var(--accent); }
.slot.is-selected { background: var(--accent); border-color: var(--accent); color: #fff; }
.slot.is-selected .tiny { color: rgba(255, 255, 255, 0.8); }
.slot.is-disabled { opacity: 0.5; cursor: not-allowed; }
.slot .tiny { font-weight: 400; color: var(--muted); }

.slot-empty { padding: 20px; text-align: center; color: var(--muted); font-size: 13px; background: var(--bg); border-radius: 12px; }

.summary { position: sticky; top: calc(var(--header-h) + 20px); padding: 22px; display: flex; flex-direction: column; gap: 18px; }
.summary-stylist { display: flex; align-items: center; gap: 12px; padding-bottom: 16px; border-bottom: 1px solid var(--rule); }
.summary-stylist img { width: 52px; height: 52px; border-radius: 14px; object-fit: cover; background: var(--bg-deep); }
.summary-lines { display: flex; flex-direction: column; gap: 10px; }
.line { display: flex; align-items: center; justify-content: space-between; font-size: 13px; }
.line span:first-child { color: var(--muted); }
.summary-total { display: flex; align-items: baseline; justify-content: space-between; padding-top: 14px; border-top: 1px solid var(--rule); }
.total { font-family: var(--font-serif); font-size: 30px; font-weight: 700; color: var(--accent-deep); }

.mask { position: fixed; inset: 0; background: rgba(28, 25, 23, 0.45); display: grid; place-items: center; z-index: 80; padding: 20px; }
.dialog { width: 100%; max-width: 420px; padding: 30px; border-radius: 22px; text-align: center; }
.dialog-mark {
  width: 54px; height: 54px; margin: 0 auto 14px;
  border-radius: 50%; display: grid; place-items: center;
  background: rgba(107, 158, 126, 0.14); color: var(--green); font-size: 26px;
}
.dialog h3 { font-size: 20px; margin-bottom: 4px; }
.dialog-lines { margin: 18px 0; padding: 14px; background: var(--bg); border-radius: 12px; display: flex; flex-direction: column; gap: 8px; }
.dialog-actions { display: flex; gap: 10px; justify-content: center; flex-wrap: wrap; }
.dialog-close { margin-top: 14px; border: 0; background: transparent; color: var(--muted); font-size: 12px; cursor: pointer; }

@media (max-width: 980px) {
  .booking-grid { grid-template-columns: 1fr; }
  .summary { position: static; }
  .date-row { grid-template-columns: repeat(4, minmax(0, 1fr)); }
  .slot-row { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}

@media (max-width: 760px) {
  .page-head h1 { font-size: 30px; }
  .service-grid { grid-template-columns: 1fr; }
  .date-row { grid-template-columns: repeat(4, minmax(0, 1fr)); }
  .slot-row { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
</style>
