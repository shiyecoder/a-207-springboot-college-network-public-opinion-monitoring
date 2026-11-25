<template>
  <!-- 高校对比数据大屏 -->
  <div class="screen-compare">
    <!-- 大屏标题 -->
    <div class="screen-header">
      <h1 class="screen-title">{{ screenTitle }}</h1>
      <div class="header-time">{{ currentTime }}</div>
    </div>

    <div class="screen-body">
      <!-- 第一行：各高校舆情总量柱状图（大） -->
      <div class="chart-row">
        <div class="chart-panel full">
          <div class="panel-title">各高校舆情数据总量对比</div>
          <div ref="uniBarRef" class="chart-content"></div>
        </div>
      </div>

      <!-- 第二行：各高校情感堆叠 + 各高校互动指标雷达 -->
      <div class="chart-row">
        <div class="chart-panel half">
          <div class="panel-title">各高校情感属性对比</div>
          <div ref="sentimentStackRef" class="chart-content"></div>
        </div>
        <div class="chart-panel half">
          <div class="panel-title">各高校互动指标雷达</div>
          <div ref="engagementRadarRef" class="chart-content"></div>
        </div>
      </div>

      <!-- 第三行：各高校平台分布 + 各高校地区分布 + 高校热词对比 -->
      <div class="chart-row bottom-row">
        <div class="chart-panel third">
          <div class="panel-title">各高校平台覆盖</div>
          <div ref="platformGroupRef" class="chart-content"></div>
        </div>
        <div class="chart-panel third">
          <div class="panel-title">各高校关注度占比</div>
          <div ref="uniPieRef" class="chart-content"></div>
        </div>
        <div class="chart-panel third">
          <div class="panel-title">各高校阅读量对比</div>
          <div ref="readCompareRef" class="chart-content"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 高校对比数据大屏
 * 展示多高校之间的舆情数据对比分析
 */
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import {
  getUniversityDistribution,
  getSentimentByUniversity,
  getPlatformDistribution,
  getKeywordsTop
} from '@/api/opinion'

const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const isSupervisor = currentUser.roleKey === 'supervisor'
const uniId = isSupervisor ? currentUser.universityId : undefined
const screenTitle = isSupervisor && currentUser.universityName
  ? `${currentUser.universityName} — 舆情对比分析大屏`
  : '高校舆情对比分析大屏'

const currentTime = ref('')
let timeInterval = null
const chartInstances = []

// 图表引用
const uniBarRef = ref(null)
const sentimentStackRef = ref(null)
const engagementRadarRef = ref(null)
const platformGroupRef = ref(null)
const uniPieRef = ref(null)
const readCompareRef = ref(null)

// 大屏配色
const uniColors = ['#00d2ff', '#43e97b', '#fa709a', '#fee140', '#a18cd1']

const normalizeSentimentByUni = (rows) => {
  const result = {}
  ;(rows || []).forEach((item) => {
    const uniName = item.university || item.universityName || item.university_name || item.name
    if (!uniName) return
    if (!result[uniName]) {
      result[uniName] = { university: uniName, positive: 0, neutral: 0, negative: 0 }
    }
    if (item.sentiment) {
      if (item.sentiment === '正面') result[uniName].positive = item.count || 0
      else if (item.sentiment === '中性') result[uniName].neutral = item.count || 0
      else if (item.sentiment === '负面') result[uniName].negative = item.count || 0
    } else {
      result[uniName].positive = item.positiveCount || item.positive || 0
      result[uniName].neutral = item.neutralCount || item.neutral || 0
      result[uniName].negative = item.negativeCount || item.negative || 0
    }
  })
  return Object.values(result)
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  })
}

/** 加载所有数据 */
const loadData = async () => {
  try {
    const [uniRes, sentimentRes, platformRes, keywordsRes] = await Promise.all([
      getUniversityDistribution(),
      getSentimentByUniversity(),
      getPlatformDistribution(uniId),
      getKeywordsTop(20, uniId)
    ])

    const uniData = (uniRes.code === 200 ? uniRes.data : []).filter(i => i && i.name)
    const sentimentData = sentimentRes.code === 200 ? normalizeSentimentByUni(sentimentRes.data) : []

    initUniBar(uniData)
    initSentimentStack(sentimentData)
    initEngagementRadar(sentimentData)
    initPlatformGroup(platformRes.code === 200 ? platformRes.data : [])
    initUniPie(uniData)
    initReadCompare(sentimentData)
  } catch (e) {
    console.error('高校对比大屏数据加载失败:', e)
  }
}

/** 各高校舆情总量柱状图 */
const initUniBar = (data) => {
  const chart = echarts.init(uniBarRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    grid: { left: 50, right: 50, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: data.map(i => i.name),
      axisLabel: { color: '#8ec6f0', fontSize: 13, fontWeight: 'bold' },
      axisLine: { lineStyle: { color: '#1a3a5c' } },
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
      data: data.map((i, idx) => ({
        value: i.count || i.value,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [
            { offset: 0, color: 'rgba(0,30,80,0.3)' },
            { offset: 1, color: uniColors[idx % uniColors.length] }
          ])
        }
      })),
      barWidth: 50,
      label: { show: true, position: 'top', color: '#cee8ff', fontSize: 14, fontWeight: 'bold' }
    }]
  })
}

/** 各高校情感堆叠柱状图 */
const initSentimentStack = (data) => {
  const chart = echarts.init(sentimentStackRef.value)
  chartInstances.push(chart)
  const universities = data.map(i => i.university)
  const sentimentTypes = ['正面', '负面', '中性']
  const sentimentColors = ['#43e97b', '#ff6b6b', '#4facfe']

  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    legend: { top: 5, textStyle: { color: '#8ec6f0' }, itemWidth: 14, itemHeight: 10 },
    grid: { left: 50, right: 15, top: 35, bottom: 25 },
    xAxis: {
      type: 'category',
      data: universities,
      axisLabel: { color: '#8ec6f0', fontSize: 11 },
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(30,90,160,0.3)' } },
      axisLabel: { color: '#8ec6f0' },
      axisLine: { show: false }
    },
    series: sentimentTypes.map((type, idx) => ({
      name: type,
      type: 'bar',
      stack: 'total',
      barWidth: 28,
      data: data.map(i => {
        if (type === '正面') return i.positive || 0
        if (type === '负面') return i.negative || 0
        return i.neutral || 0
      }),
      itemStyle: { color: sentimentColors[idx], borderRadius: type === '中性' ? [4, 4, 0, 0] : 0 }
    }))
  })
}

/** 各高校互动指标雷达图 */
const initEngagementRadar = (data) => {
  const chart = echarts.init(engagementRadarRef.value)
  chartInstances.push(chart)
  // 使用各高校的总量作为雷达图数据
  const indicators = data.map(i => {
    const total = (i.positive || 0) + (i.negative || 0) + (i.neutral || 0)
    return { name: i.university, total }
  })
  const maxVal = Math.max(...indicators.map(i => i.total), 1)

  chart.setOption({
    tooltip: { backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    radar: {
      indicator: indicators.map(i => ({ name: i.name, max: maxVal * 1.2 })),
      shape: 'polygon',
      splitNumber: 4,
      center: ['50%', '52%'],
      radius: '65%',
      axisName: { color: '#8ec6f0', fontSize: 11 },
      splitLine: { lineStyle: { color: 'rgba(0,210,255,0.15)' } },
      splitArea: { areaStyle: { color: ['rgba(0,30,80,0.3)', 'rgba(0,50,120,0.2)'] } },
      axisLine: { lineStyle: { color: 'rgba(0,210,255,0.2)' } }
    },
    series: [{
      type: 'radar',
      data: [
        {
          value: indicators.map(i => i.total),
          name: '舆情总量',
          lineStyle: { color: '#00d2ff', width: 2 },
          areaStyle: { color: 'rgba(0,210,255,0.2)' },
          itemStyle: { color: '#00d2ff' }
        }
      ]
    }]
  })
}

/** 平台覆盖柱状图 */
const initPlatformGroup = (data) => {
  const chart = echarts.init(platformGroupRef.value)
  chartInstances.push(chart)
  const sorted = [...data].sort((a, b) => (b.count || b.value) - (a.count || a.value)).slice(0, 8)
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    grid: { left: 80, right: 15, top: 10, bottom: 10 },
    xAxis: { type: 'value', show: false },
    yAxis: {
      type: 'category',
      data: sorted.map(i => i.name).reverse(),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8ec6f0', fontSize: 11 }
    },
    series: [{
      type: 'bar',
      data: sorted.map((i, idx) => ({
        value: i.count || i.value,
        itemStyle: {
          borderRadius: [0, 6, 6, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: 'rgba(0,30,80,0.3)' },
            { offset: 1, color: uniColors[idx % uniColors.length] }
          ])
        }
      })).reverse(),
      barWidth: 16,
      label: { show: true, position: 'right', color: '#8ec6f0', fontSize: 10 }
    }]
  })
}

/** 各高校关注度占比饼图 */
const initUniPie = (data) => {
  const chart = echarts.init(uniPieRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)', backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#00d2ff', textStyle: { color: '#fff' } },
    color: uniColors,
    series: [{
      type: 'pie',
      radius: ['30%', '62%'],
      center: ['50%', '50%'],
      roseType: 'radius',
      itemStyle: { borderRadius: 6, borderColor: 'rgba(10,20,40,0.8)', borderWidth: 2 },
      label: { color: '#cee8ff', fontSize: 12, formatter: '{b}\n{d}%' },
      data: data.map(i => ({ name: i.name, value: i.count || i.value }))
    }]
  })
}

/** 各高校阅读量对比柱状图 */
const initReadCompare = (data) => {
  const chart = echarts.init(readCompareRef.value)
  chartInstances.push(chart)
  const universities = data.map(i => i.university)
  // 用正面+负面+中性总量作为数据
  const totals = data.map(i => (i.positive || 0) + (i.negative || 0) + (i.neutral || 0))

  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    grid: { left: 10, right: 10, top: 10, bottom: 45 },
    xAxis: {
      type: 'category',
      data: universities,
      axisLabel: { color: '#8ec6f0', fontSize: 10, rotate: 15 },
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisTick: { show: false }
    },
    yAxis: { type: 'value', show: false },
    series: [{
      type: 'bar',
      data: totals.map((v, idx) => ({
        value: v,
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: uniColors[idx % uniColors.length]
        }
      })),
      barWidth: 30,
      label: { show: true, position: 'top', color: '#cee8ff', fontSize: 11 }
    }]
  })
}

const handleResize = () => { chartInstances.forEach(c => c && c.resize()) }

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
.screen-compare {
  background: linear-gradient(135deg, #0a1628 0%, #0d2137 50%, #0a1628 100%);
  height: 100vh;
  overflow: hidden;
  color: #cee8ff;
  padding: 10px 15px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}
.screen-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.screen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 20px;
  background: linear-gradient(90deg, rgba(0,210,255,0.08), rgba(67,233,123,0.04));
  border-bottom: 1px solid rgba(67,233,123,0.2);
  margin-bottom: 12px;
  border-radius: 4px;
}
.screen-title {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(90deg, #00d2ff, #43e97b);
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

/* 行布局 */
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
.chart-panel.full { flex: 1; }
.chart-panel.half { flex: 1; }
.chart-panel.third { flex: 1; }
.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #43e97b;
  padding-left: 10px;
  border-left: 3px solid #43e97b;
  margin-bottom: 6px;
}
.chart-content {
  flex: 1;
  min-height: 0;
}
</style>
