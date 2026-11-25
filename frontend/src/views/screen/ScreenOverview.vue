<template>
  <!-- 舆情总览数据大屏 -->
  <div class="screen-overview">
    <!-- 大屏标题 -->
    <div class="screen-header">
      <h1 class="screen-title">{{ screenTitle }}</h1>
      <div class="header-time">{{ currentTime }}</div>
    </div>

    <div class="screen-body">
      <!-- 第一行：KPI统计卡片 -->
      <div class="kpi-row">
        <div class="kpi-card">
          <div class="kpi-value">{{ statistics.total || statistics.totalCount || 0 }}</div>
          <div class="kpi-label">舆情数据总量</div>
          <div class="kpi-icon"><el-icon :size="36"><DataAnalysis /></el-icon></div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value">{{ statistics.todayNew || statistics.todayCount || 0 }}</div>
          <div class="kpi-label">今日新增数据</div>
          <div class="kpi-icon"><el-icon :size="36"><TrendCharts /></el-icon></div>
        </div>
        <div class="kpi-card warning-card">
          <div class="kpi-value">{{ statistics.negativeCount || 0 }}</div>
          <div class="kpi-label">负面舆情数量</div>
          <div class="kpi-icon"><el-icon :size="36"><Warning /></el-icon></div>
        </div>
        <div class="kpi-card success-card">
          <div class="kpi-value">{{ positiveRate }}%</div>
          <div class="kpi-label">正面舆情占比</div>
          <div class="kpi-icon"><el-icon :size="36"><Sunny /></el-icon></div>
        </div>
        <div v-if="!isSupervisor" class="kpi-card">
          <div class="kpi-value">{{ statistics.universityCount || 5 }}</div>
          <div class="kpi-label">监控高校数量</div>
          <div class="kpi-icon"><el-icon :size="36"><OfficeBuilding /></el-icon></div>
        </div>
      </div>

      <!-- 第二行：日期趋势（大）+ 情感分布饼图 -->
      <div class="chart-row">
        <div class="chart-panel large">
          <div class="panel-title">{{ trendTitle }}</div>
          <div ref="trendChartRef" class="chart-content"></div>
        </div>
        <div class="chart-panel small">
          <div class="panel-title">情感属性分布</div>
          <div ref="sentimentChartRef" class="chart-content"></div>
        </div>
      </div>

      <!-- 第三行：平台分布 + 热门关键词 + 地区分布 -->
      <div class="chart-row bottom-row">
        <div class="chart-panel third">
          <div class="panel-title">发布平台分布</div>
          <div ref="platformChartRef" class="chart-content"></div>
        </div>
        <div class="chart-panel third">
          <div class="panel-title">热门关键词TOP15</div>
          <div ref="keywordsChartRef" class="chart-content"></div>
        </div>
        <div class="chart-panel third">
          <div class="panel-title">发布地区分布</div>
          <div ref="areaChartRef" class="chart-content"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 舆情总览大屏
 * 展示系统整体舆情数据的可视化总览
 */
import { ref, reactive, onMounted, onBeforeUnmount, computed } from 'vue'
import { DataAnalysis, TrendCharts, Warning, Sunny, OfficeBuilding } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getStatistics,
  getSentimentDistribution,
  getPlatformDistribution,
  getDateTrend,
  getAreaDistribution,
  getKeywordsTop
} from '@/api/opinion'

// 读取当前用户信息，校内主管人员只显示本校数据
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const isSupervisor = currentUser.roleKey === 'supervisor'
const uniId = isSupervisor ? currentUser.universityId : undefined
const screenTitle = isSupervisor && currentUser.universityName
  ? `${currentUser.universityName} — 舆情监控总览大屏`
  : '高校网络舆情监控与情感分析总览大屏'

const statistics = reactive({})
const currentTime = ref('')
let timeInterval = null
const chartInstances = []

// 图表DOM引用
const trendTitle = ref('舆情数据趋势')
const trendChartRef = ref(null)
const sentimentChartRef = ref(null)
const platformChartRef = ref(null)
const keywordsChartRef = ref(null)
const areaChartRef = ref(null)

// 正面占比
const positiveRate = computed(() => {
  const total = statistics.total || statistics.totalCount || 0
  const positive = statistics.positiveCount || 0
  return total > 0 ? ((positive / total) * 100).toFixed(1) : '0.0'
})

/** 更新当前时间 */
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  })
}

/** 深蓝色大屏配色 */
const colors = ['#00d2ff', '#00f2fe', '#4facfe', '#43e97b', '#fa709a', '#fee140', '#a18cd1', '#fbc2eb', '#ff6b6b', '#48dbfb']
const sentimentColors = ['#43e97b', '#ff6b6b', '#4facfe'] // 正面/负面/中性

/** 加载所有数据 */
const loadData = async () => {
  try {
    const [statsRes, sentimentRes, platformRes, trendRes, areaRes, keywordsRes] = await Promise.all([
      getStatistics(uniId),
      getSentimentDistribution(uniId),
      getPlatformDistribution(uniId),
      getDateTrend(uniId),
      getAreaDistribution(uniId),
      getKeywordsTop(15, uniId)
    ])
    if (statsRes.code === 200) Object.assign(statistics, statsRes.data)
    const trendData = trendRes.code === 200 ? trendRes.data : []
    const platformData = platformRes.code === 200 ? platformRes.data : []
    initTrendChart(trendData, platformData)
    initSentimentChart(sentimentRes.code === 200 ? sentimentRes.data : [])
    initPlatformChart(platformData)
    initKeywordsChart(keywordsRes.code === 200 ? keywordsRes.data : [])
    initAreaChart(areaRes.code === 200 ? areaRes.data : [])
  } catch (e) {
    console.error('大屏数据加载失败:', e)
  }
}

/** 日期趋势折线图 - 面积图（数据点不足时自动切换为柱状图） */
const initTrendChart = (data, platformData) => {
  const chart = echarts.init(trendChartRef.value)
  chartInstances.push(chart)

  if (!data || data.length <= 2) {
    trendTitle.value = '各平台舆情数据对比'
    const pData = (platformData || []).sort((a, b) => (b.value || b.count || 0) - (a.value || a.count || 0)).slice(0, 10)
    const names = pData.map(i => i.name || i.platformType || '未知')
    const values = pData.map(i => i.value || i.count || 0)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#00d2ff', textStyle: { color: '#fff' } },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: names,
        axisLine: { lineStyle: { color: '#1a3a5c' } },
        axisLabel: { color: '#8ec6f0', fontSize: 11, rotate: names.length > 6 ? 20 : 0 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: 'rgba(30,90,160,0.3)' } },
        axisLabel: { color: '#8ec6f0' },
        axisLine: { show: false }
      },
      series: [{
        type: 'bar',
        data: values,
        barWidth: '40%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#00d2ff' },
            { offset: 1, color: 'rgba(0,210,255,0.2)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        label: { show: true, position: 'top', color: '#8ec6f0', fontSize: 11 }
      }]
    })
    return
  }

  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#00d2ff', textStyle: { color: '#fff' } },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: data.map(i => i.date || i.name),
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8ec6f0', fontSize: 11 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(30,90,160,0.3)' } },
      axisLabel: { color: '#8ec6f0' },
      axisLine: { show: false }
    },
    series: [{
      type: 'line',
      data: data.map(i => i.count || i.value),
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { color: '#00d2ff', width: 2 },
      itemStyle: { color: '#00d2ff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(0,210,255,0.4)' },
          { offset: 1, color: 'rgba(0,210,255,0.02)' }
        ])
      }
    }]
  })
}

/** 情感分布饼图 - 玫瑰图 */
const initSentimentChart = (data) => {
  const chart = echarts.init(sentimentChartRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)', backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#00d2ff', textStyle: { color: '#fff' } },
    legend: { bottom: 5, textStyle: { color: '#8ec6f0', fontSize: 12 }, itemWidth: 14, itemHeight: 10 },
    color: sentimentColors,
    series: [{
      type: 'pie',
      radius: ['30%', '65%'],
      center: ['50%', '45%'],
      roseType: 'area',
      itemStyle: { borderRadius: 8, borderColor: 'rgba(10,20,40,0.8)', borderWidth: 2 },
      label: { color: '#cee8ff', fontSize: 13, formatter: '{b}\n{d}%' },
      data: data.map(item => ({ name: item.name, value: item.value }))
    }]
  })
}

/** 平台分布水平柱状图 */
const initPlatformChart = (data) => {
  const chart = echarts.init(platformChartRef.value)
  chartInstances.push(chart)
  const sorted = [...data].sort((a, b) => (a.count || a.value) - (b.count || b.value))
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#4facfe', textStyle: { color: '#fff' } },
    grid: { left: 80, right: 20, top: 10, bottom: 10 },
    xAxis: { type: 'value', show: false },
    yAxis: {
      type: 'category',
      data: sorted.map(i => i.name),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8ec6f0', fontSize: 11 }
    },
    series: [{
      type: 'bar',
      data: sorted.map(i => i.count || i.value),
      barWidth: 16,
      itemStyle: {
        borderRadius: [0, 8, 8, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#0a3d7c' },
          { offset: 1, color: '#4facfe' }
        ])
      },
      label: { show: true, position: 'right', color: '#8ec6f0', fontSize: 11 }
    }]
  })
}

/** 热门关键词柱状图 */
const initKeywordsChart = (data) => {
  const chart = echarts.init(keywordsChartRef.value)
  chartInstances.push(chart)
  const sorted = [...data].sort((a, b) => (b.count || b.value) - (a.count || a.value)).slice(0, 15)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#43e97b', textStyle: { color: '#fff' } },
    grid: { left: 10, right: 10, top: 10, bottom: 50 },
    xAxis: {
      type: 'category',
      data: sorted.map(i => i.name || i.keyword),
      axisLabel: { color: '#8ec6f0', fontSize: 10, rotate: 35 },
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisTick: { show: false }
    },
    yAxis: { type: 'value', show: false },
    series: [{
      type: 'bar',
      data: sorted.map((i, idx) => ({
        value: i.count || i.value,
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [
            { offset: 0, color: 'rgba(0,210,255,0.1)' },
            { offset: 1, color: colors[idx % colors.length] }
          ])
        }
      })),
      barWidth: 18,
      label: { show: true, position: 'top', color: '#8ec6f0', fontSize: 10 }
    }]
  })
}

/** 地区分布饼图 */
const initAreaChart = (data) => {
  const chart = echarts.init(areaChartRef.value)
  chartInstances.push(chart)
  const top10 = [...data].sort((a, b) => (b.count || b.value) - (a.count || a.value)).slice(0, 10)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)', backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#a18cd1', textStyle: { color: '#fff' } },
    legend: { type: 'scroll', bottom: 0, textStyle: { color: '#8ec6f0', fontSize: 10 }, pageTextStyle: { color: '#8ec6f0' }, itemWidth: 10, itemHeight: 8 },
    color: colors,
    series: [{
      type: 'pie',
      radius: ['25%', '60%'],
      center: ['50%', '42%'],
      itemStyle: { borderRadius: 5, borderColor: 'rgba(10,20,40,0.8)', borderWidth: 2 },
      label: { color: '#cee8ff', fontSize: 11, formatter: '{b}\n{d}%' },
      data: top10.map(i => ({ name: i.name, value: i.count || i.value }))
    }]
  })
}

/** 窗口resize自适应 */
const handleResize = () => {
  chartInstances.forEach(c => c && c.resize())
}

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  clearInterval(timeInterval)
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => c && c.dispose())
})
</script>

<style scoped>
.screen-overview {
  background: linear-gradient(135deg, #0a1628 0%, #0d2137 50%, #0a1628 100%);
  height: 100vh;
  overflow: hidden;
  color: #cee8ff;
  padding: 10px 15px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}
.screen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 20px;
  background: linear-gradient(90deg, rgba(0,210,255,0.08), rgba(0,210,255,0.02));
  border-bottom: 1px solid rgba(0,210,255,0.2);
  margin-bottom: 12px;
  border-radius: 4px;
}
.screen-title {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(90deg, #00d2ff, #4facfe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: 3px;
  margin: 0;
}
.header-time {
  color: #8ec6f0;
  font-size: 14px;
  font-family: 'Courier New', monospace;
}

.screen-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* KPI卡片 */
.kpi-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}
.kpi-card {
  flex: 1;
  background: linear-gradient(135deg, rgba(0,30,60,0.8), rgba(0,50,100,0.4));
  border: 1px solid rgba(0,210,255,0.15);
  border-radius: 8px;
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}
.kpi-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 3px;
  height: 100%;
  background: linear-gradient(180deg, #00d2ff, #4facfe);
}
.warning-card::before { background: linear-gradient(180deg, #ff6b6b, #fa709a); }
.success-card::before { background: linear-gradient(180deg, #43e97b, #38f9d7); }
.kpi-value {
  font-size: 28px;
  font-weight: 700;
  color: #00d2ff;
  font-family: 'DIN', 'Arial', sans-serif;
}
.warning-card .kpi-value { color: #ff6b6b; }
.success-card .kpi-value { color: #43e97b; }
.kpi-label {
  font-size: 12px;
  color: #6ea8d4;
  margin-top: 4px;
}
.kpi-icon {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  opacity: 0.2;
  color: #4facfe;
}

/* 图表区域 */
.chart-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  flex: 1;
  min-height: 0;
}
.chart-panel {
  background: linear-gradient(135deg, rgba(0,30,60,0.6), rgba(0,40,80,0.3));
  border: 1px solid rgba(0,210,255,0.12);
  border-radius: 8px;
  padding: 10px;
  display: flex;
  flex-direction: column;
}
.chart-panel.large { flex: 2; }
.chart-panel.small { flex: 1; }
.chart-panel.third { flex: 1; }
.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #4facfe;
  padding-left: 10px;
  border-left: 3px solid #00d2ff;
  margin-bottom: 6px;
}
.chart-content {
  flex: 1;
  min-height: 0;
}
</style>
