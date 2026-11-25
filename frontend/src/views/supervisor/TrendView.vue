<template>
  <!-- 校内主管人员舆情趋势浏览页面 -->
  <div class="trend-view-page">
    <!-- 第一行：舆情热度变化趋势折线图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">
            {{ chartMode === 'fallback' ? '舆情数据平台分布' : '舆情热度变化趋势' }}
            <span v-if="chartMode === 'hour'" class="chart-subtitle">（按小时分布）</span>
          </div>
          <div ref="heatTrendRef" class="chart-container chart-container-lg"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行：情绪变化趋势堆叠面积图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">
            {{ chartMode === 'fallback' ? '情感分布统计' : '情绪变化趋势（正面/中性/负面）' }}
            <span v-if="chartMode === 'hour'" class="chart-subtitle">（按小时分布）</span>
          </div>
          <div ref="sentimentTrendRef" class="chart-container chart-container-lg"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第三行：热点话题演变条形图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">热点话题排行</div>
          <div ref="topicBarRef" class="chart-container chart-container-lg"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 校内主管人员舆情趋势浏览页面
 * 通过折线图、堆叠面积图、横向条形图展示本校舆情趋势
 */
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getOpinionDataList } from '@/api/opinion'
import { useUserStore } from '@/store'

// 获取当前用户所属高校ID
const userStore = useUserStore()

// 图表DOM引用
const heatTrendRef = ref(null)
const sentimentTrendRef = ref(null)
const topicBarRef = ref(null)

// 图表实例存储（用于resize和销毁）
const chartInstances = []

/** 情感颜色 */
const sentimentColors = { positive: '#28a745', neutral: '#1B65B9', negative: '#dc3545' }

/** 提取日期部分 yyyy-MM-dd */
const extractDate = (timeStr) => {
  if (!timeStr) return null
  const match = String(timeStr).match(/\d{4}-\d{2}-\d{2}/)
  return match ? match[0] : null
}

/** 提取小时部分 HH:00 */
const extractHour = (timeStr) => {
  if (!timeStr) return null
  const match = String(timeStr).match(/(\d{2}):\d{2}:\d{2}/)
  return match ? match[1] + ':00' : null
}

/** 生成 00:00 ~ 23:00 的完整小时列表 */
const allHours = () => {
  const hours = []
  for (let i = 0; i < 24; i++) {
    hours.push(String(i).padStart(2, '0') + ':00')
  }
  return hours
}

/**
 * 补全日期范围内所有日期（填0），保证折线图连续
 */
const fillDateRange = (dateMap, template = () => 0) => {
  const dates = Object.keys(dateMap).sort()
  if (dates.length <= 1) return dateMap
  const start = new Date(dates[0])
  const end = new Date(dates[dates.length - 1])
  const filled = {}
  for (let d = new Date(start); d <= end; d.setDate(d.getDate() + 1)) {
    const key = d.toISOString().substring(0, 10)
    filled[key] = dateMap[key] !== undefined ? dateMap[key] : template()
  }
  return filled
}

/** 加载本校全部舆情数据（复用，避免重复请求） */
let cachedRecords = null
const loadAllRecords = async () => {
  if (cachedRecords) return cachedRecords
  const res = await getOpinionDataList({
    universityId: userStore.universityId,
    pageNum: 1,
    pageSize: 9999
  })
  cachedRecords = res.code === 200 ? (res.data.records || res.data.list || []) : []
  return cachedRecords
}

/**
 * 判断数据的时间分散度，返回模式：
 * 'date' - 日期维度（>2天数据）
 * 'hour' - 小时维度（<=2天但有多个小时点）
 * 'fallback' - 所有数据时间集中（按平台/情感分类展示）
 */
const detectMode = (records) => {
  const dateSet = new Set()
  const hourSet = new Set()
  records.forEach(item => {
    const d = extractDate(item.publishTime)
    const h = extractHour(item.publishTime)
    if (d) dateSet.add(d)
    if (h) hourSet.add(h)
  })
  if (dateSet.size > 2) return 'date'
  if (hourSet.size > 2) return 'hour'
  return 'fallback'
}

/** 当前展示模式 */
const chartMode = ref('date')

/** 初始化舆情热度变化趋势图 */
const initHeatTrend = async () => {
  try {
    const records = await loadAllRecords()
    const mode = detectMode(records)
    chartMode.value = mode

    const chart = echarts.init(heatTrendRef.value)
    chartInstances.push(chart)

    if (mode === 'fallback') {
      const platformMap = {}
      records.forEach(item => {
        const p = item.platformType || '其他'
        platformMap[p] = (platformMap[p] || 0) + 1
      })
      const platforms = Object.keys(platformMap).sort((a, b) => platformMap[b] - platformMap[a])
      const values = platforms.map(p => platformMap[p])
      const colors = ['#1B65B9', '#2E86DE', '#54A0FF', '#48DBFB', '#0ABDE3', '#17a2b8', '#6c757d']

      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '6%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: platforms, axisLabel: { color: '#666' } },
        yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#666' } },
        series: [{
          name: '舆情数量',
          type: 'bar',
          barWidth: '50%',
          itemStyle: {
            color: (params) => colors[params.dataIndex % colors.length],
            borderRadius: [4, 4, 0, 0]
          },
          label: { show: true, position: 'top', color: '#666' },
          data: values
        }]
      })
      return
    }

    let xLabels, counts

    if (mode === 'hour') {
      const hourMap = {}
      records.forEach(item => {
        const h = extractHour(item.publishTime)
        if (!h) return
        hourMap[h] = (hourMap[h] || 0) + 1
      })
      xLabels = allHours()
      counts = xLabels.map(h => hourMap[h] || 0)
    } else {
      const dateMap = {}
      records.forEach(item => {
        const dateStr = extractDate(item.publishTime)
        if (!dateStr) return
        dateMap[dateStr] = (dateMap[dateStr] || 0) + 1
      })
      const filledMap = fillDateRange(dateMap, () => 0)
      xLabels = Object.keys(filledMap).sort()
      counts = xLabels.map(d => filledMap[d])
    }

    chart.setOption({
      tooltip: {
        trigger: 'axis',
        formatter: (params) => {
          const p = params[0]
          return `${p.axisValue}<br/>${p.marker} ${p.seriesName}: <b>${p.value}</b> 条`
        }
      },
      grid: { left: '3%', right: '4%', bottom: '8%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xLabels,
        axisLabel: { color: '#666', rotate: xLabels.length > 15 ? 45 : 0 },
        name: mode === 'hour' ? '时段' : '日期',
        nameTextStyle: { color: '#999', fontSize: 12 }
      },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#666' } },
      series: [{
        name: '舆情数量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { color: '#1B65B9', width: 2 },
        itemStyle: { color: '#1B65B9' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(27,101,185,0.3)' },
            { offset: 1, color: 'rgba(27,101,185,0.05)' }
          ])
        },
        data: counts
      }]
    })
  } catch (error) {
    console.error('初始化热度趋势图失败:', error)
  }
}

/** 初始化情绪变化趋势图 */
const initSentimentTrend = async () => {
  try {
    const records = await loadAllRecords()
    const mode = detectMode(records)

    const chart = echarts.init(sentimentTrendRef.value)
    chartInstances.push(chart)

    if (mode === 'fallback') {
      const sentimentMap = { '正面': 0, '中性': 0, '负面': 0 }
      records.forEach(item => {
        const s = item.sentiment
        if (sentimentMap[s] !== undefined) sentimentMap[s]++
        else sentimentMap['中性']++
      })
      const categories = ['正面', '中性', '负面']
      const values = categories.map(c => sentimentMap[c])
      const colors = [sentimentColors.positive, sentimentColors.neutral, sentimentColors.negative]

      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '6%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: categories, axisLabel: { color: '#666', fontSize: 14 } },
        yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#666' } },
        series: [{
          name: '数量',
          type: 'bar',
          barWidth: '40%',
          itemStyle: {
            color: (params) => colors[params.dataIndex],
            borderRadius: [4, 4, 0, 0]
          },
          label: { show: true, position: 'top', color: '#666', fontSize: 14 },
          data: values
        }]
      })
      return
    }

    let xLabels, positiveData, neutralData, negativeData

    if (mode === 'hour') {
      const hourMap = {}
      records.forEach(item => {
        const h = extractHour(item.publishTime)
        if (!h) return
        if (!hourMap[h]) hourMap[h] = { positive: 0, neutral: 0, negative: 0 }
        if (item.sentiment === '正面') hourMap[h].positive++
        else if (item.sentiment === '负面') hourMap[h].negative++
        else hourMap[h].neutral++
      })
      xLabels = allHours()
      positiveData = xLabels.map(h => (hourMap[h] || { positive: 0 }).positive)
      neutralData = xLabels.map(h => (hourMap[h] || { neutral: 0 }).neutral)
      negativeData = xLabels.map(h => (hourMap[h] || { negative: 0 }).negative)
    } else {
      const dateMap = {}
      records.forEach(item => {
        const dateStr = extractDate(item.publishTime)
        if (!dateStr) return
        if (!dateMap[dateStr]) dateMap[dateStr] = { positive: 0, neutral: 0, negative: 0 }
        if (item.sentiment === '正面') dateMap[dateStr].positive++
        else if (item.sentiment === '负面') dateMap[dateStr].negative++
        else dateMap[dateStr].neutral++
      })
      const filledMap = fillDateRange(dateMap, () => ({ positive: 0, neutral: 0, negative: 0 }))
      xLabels = Object.keys(filledMap).sort()
      positiveData = xLabels.map(d => filledMap[d].positive)
      neutralData = xLabels.map(d => filledMap[d].neutral)
      negativeData = xLabels.map(d => filledMap[d].negative)
    }

    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
      legend: { bottom: 0, data: ['正面', '中性', '负面'], textStyle: { color: '#666' } },
      grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xLabels,
        axisLabel: { color: '#666', rotate: xLabels.length > 15 ? 45 : 0 },
        name: mode === 'hour' ? '时段' : '日期',
        nameTextStyle: { color: '#999', fontSize: 12 }
      },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { color: '#666' } },
      series: [
        {
          name: '正面',
          type: 'line',
          stack: 'sentiment',
          smooth: true,
          symbol: 'circle',
          symbolSize: 4,
          lineStyle: { width: 2, color: sentimentColors.positive },
          itemStyle: { color: sentimentColors.positive },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(40,167,69,0.4)' },
              { offset: 1, color: 'rgba(40,167,69,0.05)' }
            ])
          },
          data: positiveData
        },
        {
          name: '中性',
          type: 'line',
          stack: 'sentiment',
          smooth: true,
          symbol: 'circle',
          symbolSize: 4,
          lineStyle: { width: 2, color: sentimentColors.neutral },
          itemStyle: { color: sentimentColors.neutral },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(27,101,185,0.4)' },
              { offset: 1, color: 'rgba(27,101,185,0.05)' }
            ])
          },
          data: neutralData
        },
        {
          name: '负面',
          type: 'line',
          stack: 'sentiment',
          smooth: true,
          symbol: 'circle',
          symbolSize: 4,
          lineStyle: { width: 2, color: sentimentColors.negative },
          itemStyle: { color: sentimentColors.negative },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(220,53,69,0.4)' },
              { offset: 1, color: 'rgba(220,53,69,0.05)' }
            ])
          },
          data: negativeData
        }
      ]
    })
  } catch (error) {
    console.error('初始化情绪趋势图失败:', error)
  }
}

/** 解析关键词：去除括号权重，拆分为独立词 */
const parseKeywords = (raw) => {
  if (!raw) return []
  return raw.replace(/\([^)]*\)/g, '').replace(/（[^）]*）/g, '')
    .split(/[,，、\s;；]+/)
    .map(w => w.trim())
    .filter(w => w.length >= 2)
}

/** 初始化热点话题排行条形图 */
const initTopicBar = async () => {
  try {
    const records = await loadAllRecords()
    const keywordMap = {}
    records.forEach(item => {
      parseKeywords(item.keywords).forEach(kw => {
        keywordMap[kw] = (keywordMap[kw] || 0) + 1
      })
    })
    const data = Object.keys(keywordMap)
      .map(name => ({ name, value: keywordMap[name] }))
      .sort((a, b) => b.value - a.value)
      .slice(0, 15)
    const sorted = [...data].reverse()
    const maxVal = sorted.length > 0 ? sorted[sorted.length - 1].value : 1

    const chart = echarts.init(topicBarRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
        formatter: (params) => {
          const p = params[0]
          return `${p.name}<br/>${p.marker} 出现次数: <b>${p.value}</b>`
        }
      },
      grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: '#666' }
      },
      yAxis: {
        type: 'category',
        data: sorted.map(item => item.name),
        axisLabel: { color: '#333', fontSize: 13 }
      },
      series: [{
        name: '出现次数',
        type: 'bar',
        barWidth: '60%',
        itemStyle: {
          color: (params) => {
            const ratio = params.value / maxVal
            const r = Math.round(84 + (27 - 84) * ratio)
            const g = Math.round(160 + (101 - 160) * ratio)
            const b = Math.round(255 + (185 - 255) * ratio)
            return `rgb(${r},${g},${b})`
          },
          borderRadius: [0, 4, 4, 0]
        },
        label: {
          show: true,
          position: 'right',
          color: '#666',
          fontSize: 12
        },
        data: sorted.map(item => item.value)
      }]
    })
  } catch (error) {
    console.error('初始化热点话题图失败:', error)
  }
}

/** 窗口大小变化时重绘所有图表 */
const handleResize = () => {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(async () => {
  cachedRecords = null
  await Promise.all([
    initHeatTrend(),
    initSentimentTrend(),
    initTopicBar()
  ])
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  // 销毁所有图表实例，释放内存
  chartInstances.forEach(chart => chart && chart.dispose())
})
</script>

<style scoped>
/* 页面容器 */
.trend-view-page {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 120px);
}
/* 图表行 */
.chart-row {
  margin-bottom: 20px;
}
/* 图表卡片 */
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 12px;
  border-bottom: 2px solid #1B65B9;
  margin-bottom: 12px;
}
.chart-subtitle {
  font-size: 13px;
  font-weight: 400;
  color: #909399;
  margin-left: 4px;
}
/* 图表容器 */
.chart-container {
  width: 100%;
  height: 320px;
}
/* 大图表容器 */
.chart-container-lg {
  height: 400px;
}
</style>
