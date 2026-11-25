<template>
  <!-- 情感分析数据大屏 -->
  <div class="screen-sentiment">
    <!-- 大屏标题 -->
    <div class="screen-header">
      <h1 class="screen-title">{{ screenTitle }}</h1>
      <div class="header-time">{{ currentTime }}</div>
    </div>

    <div class="screen-body">
      <!-- 第一行：情感KPI + 总体情感饼图 -->
      <div class="chart-row top-row">
        <!-- 左侧：情感KPI指标 -->
        <div class="chart-panel kpi-panel">
          <div class="panel-title">情感指标概览</div>
          <div class="sentiment-kpis">
            <div class="s-kpi positive">
              <div class="s-kpi-icon">😊</div>
              <div class="s-kpi-info">
                <div class="s-kpi-value">{{ sentimentStats.positive || 0 }}</div>
                <div class="s-kpi-label">正面舆情</div>
              </div>
              <div class="s-kpi-rate">{{ sentimentStats.positiveRate || '0' }}%</div>
            </div>
            <div class="s-kpi negative">
              <div class="s-kpi-icon">😠</div>
              <div class="s-kpi-info">
                <div class="s-kpi-value">{{ sentimentStats.negative || 0 }}</div>
                <div class="s-kpi-label">负面舆情</div>
              </div>
              <div class="s-kpi-rate">{{ sentimentStats.negativeRate || '0' }}%</div>
            </div>
            <div class="s-kpi neutral">
              <div class="s-kpi-icon">😐</div>
              <div class="s-kpi-info">
                <div class="s-kpi-value">{{ sentimentStats.neutral || 0 }}</div>
                <div class="s-kpi-label">中性舆情</div>
              </div>
              <div class="s-kpi-rate">{{ sentimentStats.neutralRate || '0' }}%</div>
            </div>
          </div>
        </div>
        <!-- 中间：情感分布饼图 -->
        <div class="chart-panel center-panel">
          <div class="panel-title">情感属性占比</div>
          <div ref="sentimentPieRef" class="chart-content"></div>
        </div>
        <!-- 右侧：情绪词雷达图 -->
        <div class="chart-panel right-panel">
          <div class="panel-title">情绪词分布雷达</div>
          <div ref="emotionRadarRef" class="chart-content"></div>
        </div>
      </div>

      <!-- 第二行：各高校情感堆叠柱状图（大） -->
      <div class="chart-row middle-row">
        <div class="chart-panel full">
          <div class="panel-title">各高校情感分布对比</div>
          <div ref="sentimentByUniRef" class="chart-content"></div>
        </div>
      </div>

      <!-- 第三行：情绪词分布柱状图 + 情感趋势折线图 -->
      <div class="chart-row bottom-row">
        <div class="chart-panel half">
          <div class="panel-title">情绪词频次TOP10</div>
          <div ref="emotionBarRef" class="chart-content"></div>
        </div>
        <div class="chart-panel half">
          <div class="panel-title">{{ sentimentTrendTitle }}</div>
          <div ref="sentimentTrendRef" class="chart-content"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 情感分析数据大屏
 * 展示舆情数据的情感分析可视化
 */
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import {
  getSentimentDistribution,
  getSentimentByUniversity,
  getEmotionDistribution,
  getDateTrend
} from '@/api/opinion'

const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const isSupervisor = currentUser.roleKey === 'supervisor'
const uniId = isSupervisor ? currentUser.universityId : undefined
const screenTitle = isSupervisor && currentUser.universityName
  ? `${currentUser.universityName} — 情感分析大屏`
  : '高校舆情情感分析大屏'

const currentTime = ref('')
let timeInterval = null
const chartInstances = []
const sentimentStats = reactive({})

// 图表引用
const sentimentPieRef = ref(null)
const emotionRadarRef = ref(null)
const sentimentByUniRef = ref(null)
const emotionBarRef = ref(null)
const sentimentTrendRef = ref(null)
const sentimentTrendTitle = ref('情感趋势变化')

const sentimentColors = { '正面': '#43e97b', '负面': '#ff6b6b', '中性': '#4facfe' }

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
    const [sentimentRes, byUniRes, emotionRes, trendRes] = await Promise.all([
      getSentimentDistribution(uniId),
      getSentimentByUniversity(),
      getEmotionDistribution(uniId),
      getDateTrend(uniId)
    ])

    const sentimentData = sentimentRes.code === 200 ? sentimentRes.data : []
    // 计算情感统计指标
    const total = sentimentData.reduce((s, i) => s + (i.value || 0), 0)
    sentimentData.forEach(item => {
      if (item.name === '正面') { sentimentStats.positive = item.value; sentimentStats.positiveRate = total > 0 ? ((item.value / total) * 100).toFixed(1) : '0' }
      else if (item.name === '负面') { sentimentStats.negative = item.value; sentimentStats.negativeRate = total > 0 ? ((item.value / total) * 100).toFixed(1) : '0' }
      else { sentimentStats.neutral = item.value; sentimentStats.neutralRate = total > 0 ? ((item.value / total) * 100).toFixed(1) : '0' }
    })

    initSentimentPie(sentimentData)
    initEmotionRadar(emotionRes.code === 200 ? emotionRes.data : [])
    initSentimentByUni(byUniRes.code === 200 ? normalizeSentimentByUni(byUniRes.data) : [])
    initEmotionBar(emotionRes.code === 200 ? emotionRes.data : [])
    initSentimentTrend(trendRes.code === 200 ? trendRes.data : [], sentimentData)
  } catch (e) {
    console.error('情感大屏数据加载失败:', e)
  }
}

/** 情感分布饼图 */
const initSentimentPie = (data) => {
  const chart = echarts.init(sentimentPieRef.value)
  chartInstances.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)', backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#4facfe', textStyle: { color: '#fff' } },
    color: ['#43e97b', '#ff6b6b', '#4facfe'],
    series: [{
      type: 'pie',
      radius: ['35%', '65%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 8, borderColor: 'rgba(10,20,40,0.8)', borderWidth: 3 },
      label: { color: '#cee8ff', fontSize: 14, fontWeight: 'bold', formatter: '{b}\n{c}条\n{d}%' },
      emphasis: { label: { fontSize: 18 }, itemStyle: { shadowBlur: 20, shadowColor: 'rgba(0,210,255,0.3)' } },
      data: data.map(i => ({ name: i.name, value: i.value }))
    }]
  })
}

/** 情绪词雷达图 */
const initEmotionRadar = (data) => {
  const chart = echarts.init(emotionRadarRef.value)
  chartInstances.push(chart)
  const top8 = [...data].sort((a, b) => (b.count || b.value) - (a.count || a.value)).slice(0, 8)
  const maxVal = Math.max(...top8.map(i => i.count || i.value || 0), 1)
  chart.setOption({
    tooltip: { backgroundColor: 'rgba(0,0,0,0.7)', borderColor: '#a18cd1', textStyle: { color: '#fff' } },
    radar: {
      indicator: top8.map(i => ({ name: i.name || i.emotion, max: maxVal * 1.2 })),
      shape: 'polygon',
      splitNumber: 4,
      axisName: { color: '#8ec6f0', fontSize: 11 },
      splitLine: { lineStyle: { color: 'rgba(0,210,255,0.15)' } },
      splitArea: { areaStyle: { color: ['rgba(0,30,80,0.3)', 'rgba(0,50,120,0.2)'] } },
      axisLine: { lineStyle: { color: 'rgba(0,210,255,0.2)' } }
    },
    series: [{
      type: 'radar',
      data: [{
        value: top8.map(i => i.count || i.value),
        name: '情绪词频次',
        lineStyle: { color: '#a18cd1', width: 2 },
        areaStyle: { color: 'rgba(161,140,209,0.25)' },
        itemStyle: { color: '#a18cd1' }
      }]
    }]
  })
}

/** 各高校情感堆叠柱状图 */
const initSentimentByUni = (data) => {
  const chart = echarts.init(sentimentByUniRef.value)
  chartInstances.push(chart)
  // data形如 [{name:'清华大学', positive:xx, negative:xx, neutral:xx}]
  const universities = data.map(i => i.university)
  const seriesData = ['正面', '负面', '中性'].map(sentiment => ({
    name: sentiment,
    type: 'bar',
    stack: 'sentiment',
    barWidth: 30,
    data: data.map(i => {
      if (sentiment === '正面') return i.positive || 0
      if (sentiment === '负面') return i.negative || 0
      return i.neutral || 0
    }),
    itemStyle: { borderRadius: sentiment === '中性' ? [4, 4, 0, 0] : 0, color: sentimentColors[sentiment] }
  }))
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    legend: { top: 5, textStyle: { color: '#8ec6f0' }, itemWidth: 14, itemHeight: 10 },
    grid: { left: 50, right: 20, top: 35, bottom: 25 },
    xAxis: {
      type: 'category',
      data: universities,
      axisLabel: { color: '#8ec6f0', fontSize: 12 },
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(30,90,160,0.3)' } },
      axisLabel: { color: '#8ec6f0' },
      axisLine: { show: false }
    },
    series: seriesData
  })
}

/** 情绪词频次柱状图 */
const initEmotionBar = (data) => {
  const chart = echarts.init(emotionBarRef.value)
  chartInstances.push(chart)
  const top10 = [...data].sort((a, b) => (b.count || b.value) - (a.count || a.value)).slice(0, 10)
  const emotionColors = ['#43e97b', '#ff6b6b', '#4facfe', '#fee140', '#a18cd1', '#fa709a', '#00d2ff', '#fbc2eb', '#48dbfb', '#ff9f43']
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    grid: { left: 80, right: 20, top: 10, bottom: 10 },
    xAxis: { type: 'value', show: false },
    yAxis: {
      type: 'category',
      data: top10.map(i => i.name || i.emotion).reverse(),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8ec6f0', fontSize: 12 }
    },
    series: [{
      type: 'bar',
      data: top10.map((i, idx) => ({
        value: i.count || i.value,
        itemStyle: { borderRadius: [0, 6, 6, 0], color: emotionColors[idx % emotionColors.length] }
      })).reverse(),
      barWidth: 18,
      label: { show: true, position: 'right', color: '#8ec6f0', fontSize: 11 }
    }]
  })
}

/** 情感趋势折线图（数据点不足时自动切换为情感对比柱状图） */
const initSentimentTrend = (data, sentimentData) => {
  const chart = echarts.init(sentimentTrendRef.value)
  chartInstances.push(chart)

  if (!data || data.length <= 2) {
    sentimentTrendTitle.value = '情感类别数据统计'
    const sData = sentimentData || []
    const names = sData.map(i => i.name || '未知')
    const values = sData.map(i => i.value || 0)
    const barColors = { '正面': '#43e97b', '中性': '#4facfe', '负面': '#ff6b6b' }
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
      grid: { left: 45, right: 15, top: 15, bottom: 25 },
      xAxis: {
        type: 'category',
        data: names,
        axisLabel: { color: '#8ec6f0', fontSize: 13 },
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
        data: names.map((n, idx) => ({
          value: values[idx],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: barColors[n] || '#4facfe' },
              { offset: 1, color: 'rgba(0,0,0,0.1)' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        })),
        barWidth: '35%',
        label: { show: true, position: 'top', color: '#cee8ff', fontSize: 14, fontWeight: 'bold' }
      }]
    })
    return
  }

  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(0,0,0,0.7)', textStyle: { color: '#fff' } },
    legend: { top: 5, textStyle: { color: '#8ec6f0' }, itemWidth: 14, itemHeight: 10 },
    grid: { left: 45, right: 15, top: 35, bottom: 25 },
    xAxis: {
      type: 'category',
      data: data.map(i => i.date || i.name),
      axisLabel: { color: '#8ec6f0', fontSize: 10 },
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(30,90,160,0.3)' } },
      axisLabel: { color: '#8ec6f0' },
      axisLine: { show: false }
    },
    color: ['#4facfe'],
    series: [{
      name: '舆情总量',
      type: 'line',
      data: data.map(i => i.count || i.value),
      smooth: true,
      symbol: 'circle',
      symbolSize: 5,
      lineStyle: { width: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(79,172,254,0.3)' },
          { offset: 1, color: 'rgba(79,172,254,0.02)' }
        ])
      }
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
.screen-sentiment {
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
  background: linear-gradient(90deg, rgba(161,140,209,0.1), rgba(161,140,209,0.02));
  border-bottom: 1px solid rgba(161,140,209,0.2);
  margin-bottom: 12px;
  border-radius: 4px;
}
.screen-title {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(90deg, #a18cd1, #fbc2eb);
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
  border: 1px solid rgba(161,140,209,0.12);
  border-radius: 8px;
  padding: 10px;
  display: flex;
  flex-direction: column;
}
.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #a18cd1;
  padding-left: 10px;
  border-left: 3px solid #a18cd1;
  margin-bottom: 6px;
}
.chart-content { flex: 1; min-height: 0; }

/* 顶部行 */
.kpi-panel { flex: 1; }
.center-panel { flex: 1; }
.right-panel { flex: 1; }

/* 情感KPI */
.sentiment-kpis {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 10px 5px;
  flex: 1;
  justify-content: center;
}
.s-kpi {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 8px;
  background: rgba(0,30,60,0.5);
  border: 1px solid rgba(0,210,255,0.1);
}
.s-kpi.positive { border-left: 3px solid #43e97b; }
.s-kpi.negative { border-left: 3px solid #ff6b6b; }
.s-kpi.neutral { border-left: 3px solid #4facfe; }
.s-kpi-icon { font-size: 28px; }
.s-kpi-info { flex: 1; }
.s-kpi-value {
  font-size: 22px;
  font-weight: 700;
  color: #00d2ff;
}
.s-kpi.positive .s-kpi-value { color: #43e97b; }
.s-kpi.negative .s-kpi-value { color: #ff6b6b; }
.s-kpi.neutral .s-kpi-value { color: #4facfe; }
.s-kpi-label { font-size: 11px; color: #6ea8d4; margin-top: 2px; }
.s-kpi-rate {
  font-size: 18px;
  font-weight: 600;
  color: #8ec6f0;
}

/* 中间行 */
.chart-panel.full { flex: 1; }
/* 底部行 */
.chart-panel.half { flex: 1; }
</style>
