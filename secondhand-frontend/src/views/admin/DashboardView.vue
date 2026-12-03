<template>
  <div class="dashboard">
    <!-- 顶部统计卡片 -->
    <div class="kpi-row">
      <div v-for="card in cards" :key="card.label" class="kpi-card">
        <div class="kpi-icon" :style="{ background: card.gradient }">
          <el-icon :size="22"><component :is="card.icon" /></el-icon>
        </div>
        <div class="kpi-body">
          <div class="kpi-label">{{ card.label }}</div>
          <div class="kpi-value">{{ card.value }}</div>
          <div class="kpi-sub">{{ card.sub }}</div>
        </div>
      </div>
    </div>

    <!-- 上排：趋势 + 分类占比 -->
    <div class="chart-row chart-row-main">
      <div class="chart-card">
        <div class="chart-title">
          <el-icon color="#4f6ef7"><TrendCharts /></el-icon>
          近 7 天订单与新增用户趋势
        </div>
        <div ref="trendChart" class="chart flex-1"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">
          <el-icon color="#9254de"><PieChart /></el-icon>
          分类商品占比
        </div>
        <div ref="categoryPie" class="chart flex-1"></div>
      </div>
    </div>

    <!-- 下排：商品状态 / 订单状态 / 热销榜单 -->
    <div class="chart-row chart-row-sub">
      <div class="chart-card">
        <div class="chart-title">
          <el-icon color="#36cfc9"><Goods /></el-icon>
          商品状态分布
        </div>
        <div ref="productStatusChart" class="chart"></div>
      </div>
      <div class="chart-card">
        <div class="chart-title">
          <el-icon color="#f6bd16"><Tickets /></el-icon>
          订单状态分布
        </div>
        <div ref="orderStatusChart" class="chart"></div>
      </div>
      <div class="chart-card top-card">
        <div class="chart-title">
          <el-icon color="#ff7875"><Star /></el-icon>
          人气商品 Top 5
        </div>
        <div class="top-list">
          <div v-for="(p, i) in topProducts" :key="p.id" class="top-item">
            <span class="rank" :class="`rank-${i + 1}`">{{ i + 1 }}</span>
            <img :src="resolveImage(p.images && p.images[0])" class="top-thumb" />
            <div class="top-info">
              <div class="top-title" :title="p.title">{{ p.title }}</div>
              <div class="top-meta">
                <span class="price">¥{{ formatPrice(p.price) }}</span>
                <span>浏览 {{ p.viewCount || 0 }} · 收藏 {{ p.favoriteCount || 0 }}</span>
              </div>
            </div>
          </div>
          <div v-if="!topProducts.length" class="empty">暂无数据</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboard } from '@/api/admin'
import { PRODUCT_STATUS, ORDER_STATUS, formatPrice, resolveImage } from '@/utils/format'

const PALETTE = ['#4f6ef7', '#36cfc9', '#f6bd16', '#ff7875', '#9254de', '#52c41a', '#13c2c2', '#fa8c16']

const data = ref({})
const topProducts = ref([])

const trendChart = ref(null)
const categoryPie = ref(null)
const productStatusChart = ref(null)
const orderStatusChart = ref(null)

let trendInst = null
let pieInst = null
let productInst = null
let orderInst = null

const cards = computed(() => [
  { label: '用户总数', value: data.value.userTotal ?? '-', sub: '平台注册用户', icon: 'User', gradient: 'linear-gradient(135deg,#4f6ef7,#6a8bff)' },
  { label: '近7天新增', value: data.value.newUsers7 ?? '-', sub: '本周新注册', icon: 'UserFilled', gradient: 'linear-gradient(135deg,#36cfc9,#5fd9d2)' },
  { label: '商品总数', value: data.value.productTotal ?? '-', sub: '全部闲置商品', icon: 'Goods', gradient: 'linear-gradient(135deg,#9254de,#b37fe8)' },
  { label: '在售商品', value: data.value.onSaleCount ?? '-', sub: '当前可交易', icon: 'ShoppingCart', gradient: 'linear-gradient(135deg,#52c41a,#7bd45a)' },
  { label: '订单总数', value: data.value.orderTotal ?? '-', sub: '累计交易订单', icon: 'Tickets', gradient: 'linear-gradient(135deg,#fa8c16,#ffab5c)' },
  { label: '成交额(元)', value: data.value.totalAmount ?? '-', sub: '已完成订单金额', icon: 'Wallet', gradient: 'linear-gradient(135deg,#ff7875,#ffa3a3)' }
])

const shortDate = (d) => (d || '').slice(5)

const renderTrend = () => {
  const trend = data.value.orderTrend || []
  const userTrend = data.value.userTrend || []
  const xData = trend.map((t) => shortDate(t.date))
  const orderData = trend.map((t) => t.count)
  const userData = userTrend.map((t) => t.count)

  trendInst = echarts.init(trendChart.value)
  trendInst.setOption({
    color: ['#4f6ef7', '#36cfc9'],
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.96)', borderColor: '#e5e7eb', textStyle: { color: '#1f2937' } },
    legend: { data: ['订单数', '新增用户'], right: 0, top: 0, icon: 'roundRect', itemWidth: 14, itemHeight: 8 },
    grid: { left: 12, right: 16, top: 36, bottom: 8, containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, axisLine: { lineStyle: { color: '#e5e7eb' } }, axisTick: { show: false }, axisLabel: { color: '#6b7280' } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#f1f4f9' } }, axisLabel: { color: '#6b7280' } },
    series: [
      {
        name: '订单数', type: 'line', smooth: true, symbol: 'circle', symbolSize: 8, data: orderData,
        lineStyle: { width: 3 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(79,110,247,0.32)' }, { offset: 1, color: 'rgba(79,110,247,0.02)' }]) }
      },
      {
        name: '新增用户', type: 'line', smooth: true, symbol: 'circle', symbolSize: 8, data: userData,
        lineStyle: { width: 3 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(54,207,201,0.30)' }, { offset: 1, color: 'rgba(54,207,201,0.02)' }]) }
      }
    ]
  })
}

const renderCategoryPie = () => {
  const ratio = data.value.categoryRatio || []
  pieInst = echarts.init(categoryPie.value)
  pieInst.setOption({
    color: PALETTE,
    tooltip: { trigger: 'item', backgroundColor: 'rgba(255,255,255,0.96)', borderColor: '#e5e7eb', textStyle: { color: '#1f2937' }, formatter: '{b}<br/>{c} 件（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 10, itemHeight: 10, itemGap: 12, textStyle: { color: '#6b7280', fontSize: 11 } },
    series: [{
      type: 'pie', radius: ['40%', '66%'], center: ['50%', '42%'],
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { scale: true, scaleSize: 6, label: { show: true, fontWeight: 600 } },
      data: ratio.map((c) => ({ name: c.categoryName, value: c.count }))
    }]
  })
}

const renderStatusBar = (instRef, el, ratio, dict, color) => {
  const inst = echarts.init(el)
  const labels = ratio.map((r) => dict[r.status])
  const values = ratio.map((r) => r.count)
  inst.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255,255,255,0.96)', borderColor: '#e5e7eb', textStyle: { color: '#1f2937' }, axisPointer: { type: 'shadow' } },
    grid: { left: 12, right: 28, top: 8, bottom: 8, containLabel: true },
    xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#f1f4f9' } }, axisLabel: { color: '#6b7280' } },
    yAxis: { type: 'category', data: labels, inverse: true, axisLine: { lineStyle: { color: '#e5e7eb' } }, axisTick: { show: false }, axisLabel: { color: '#6b7280', fontSize: 11 } },
    series: [{
      type: 'bar', data: values, barWidth: '52%',
      itemStyle: { borderRadius: [0, 8, 8, 0], color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: color + '55' }, { offset: 1, color }]) },
      label: { show: true, position: 'right', color: '#6b7280', fontSize: 11 }
    }]
  })
  return inst
}

const renderCharts = () => {
  renderTrend()
  renderCategoryPie()
  productInst = renderStatusBar(productInst, productStatusChart.value, data.value.productStatusRatio || [], PRODUCT_STATUS, '#36cfc9')
  orderInst = renderStatusBar(orderInst, orderStatusChart.value, data.value.orderStatusRatio || [], ORDER_STATUS, '#f6bd16')
}

const onResize = () => {
  trendInst?.resize()
  pieInst?.resize()
  productInst?.resize()
  orderInst?.resize()
}

onMounted(async () => {
  const res = await getDashboard()
  data.value = res.data || {}
  topProducts.value = data.value.topProducts || []
  await nextTick()
  renderCharts()
  setTimeout(onResize, 150)
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  trendInst?.dispose()
  pieInst?.dispose()
  productInst?.dispose()
  orderInst?.dispose()
})
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 16px; height: 100%; min-height: 0; }

/* KPI 卡片 */
.kpi-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.kpi-card {
  background: #fff; border-radius: 16px; padding: 15px 16px;
  box-shadow: 0 2px 10px rgba(31, 41, 55, 0.06);
  display: flex; align-items: center; gap: 13px;
  transition: transform 0.18s, box-shadow 0.18s;
}
.kpi-card:hover { transform: translateY(-3px); box-shadow: 0 8px 22px rgba(31, 41, 55, 0.12); }
.kpi-icon { width: 42px; height: 42px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.kpi-label { font-size: 13px; color: var(--text-light); }
.kpi-value { font-size: 22px; font-weight: 700; margin-top: 2px; color: var(--text); }
.kpi-sub { font-size: 12px; color: #9aa5b1; margin-top: 2px; }

/* 图表区 */
.chart-row { display: grid; gap: 16px; }
.chart-row-main { grid-template-columns: minmax(0, 2fr) minmax(0, 1fr); flex: 1; min-height: 300px; }
.chart-row-sub { grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) minmax(0, 1fr); }
.chart-card {
  background: #fff; border-radius: 16px; padding: 18px;
  box-shadow: 0 2px 10px rgba(31, 41, 55, 0.06);
  display: flex; flex-direction: column; min-height: 0; min-width: 0;
}
.chart-title { font-weight: 600; margin-bottom: 12px; display: flex; align-items: center; gap: 8px; }
.chart { width: 100%; height: 195px; min-height: 0; }
.chart.flex-1 { flex: 1; height: auto; }

/* 热销榜单 */
.top-card { overflow: hidden; }
.top-list { flex: 1; display: flex; flex-direction: column; gap: 12px; overflow-y: auto; }
.top-item { display: flex; align-items: center; gap: 12px; }
.rank {
  width: 22px; height: 22px; border-radius: 7px; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 700; color: #fff; background: #cbd2d9;
}
.rank-1 { background: linear-gradient(135deg,#ff7875,#ffa3a3); }
.rank-2 { background: linear-gradient(135deg,#fa8c16,#ffab5c); }
.rank-3 { background: linear-gradient(135deg,#f6bd16,#ffd666); }
.top-thumb { width: 46px; height: 46px; border-radius: 10px; object-fit: cover; background: #f1f4fb; flex-shrink: 0; }
.top-info { flex: 1; min-width: 0; }
.top-title { font-size: 14px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.top-meta { display: flex; gap: 10px; font-size: 12px; color: var(--text-light); margin-top: 3px; }
.top-meta .price { color: #e63946; font-weight: 700; }
.empty { text-align: center; color: var(--text-light); padding: 30px 0; }

@media (max-width: 900px) {
  .kpi-row { grid-template-columns: repeat(2, 1fr); }
  .chart-row-main, .chart-row-sub { grid-template-columns: 1fr; }
}
</style>
