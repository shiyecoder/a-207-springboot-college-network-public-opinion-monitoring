<template>
  <!-- 校内主管人员本校与其他高校舆情对比分析页面 -->
  <div class="compare-view-page">
    <!-- 第一行：各高校舆情数量对比柱状图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">各高校舆情数量对比（本校高亮）</div>
          <div ref="universityCountBarRef" class="chart-container chart-container-lg"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行：情感分布对比 + 负面占比对比 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">各高校情感分布对比</div>
          <div ref="sentimentStackBarRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">本校 vs 其他高校负面舆情占比</div>
          <div ref="negativeRateBarRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 校内主管人员本校与其他高校舆情对比分析页面
 * 通过图表展示本校与其他高校的舆情数据对比，本校使用高亮颜色标记
 */
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getUniversityDistribution, getSentimentByUniversity } from '@/api/opinion'
import { getUniversityById } from '@/api/system'
import { useUserStore } from '@/store'

// 获取当前用户所属高校ID
const userStore = useUserStore()

// 图表DOM引用
const universityCountBarRef = ref(null)
const sentimentStackBarRef = ref(null)
const negativeRateBarRef = ref(null)

// 图表实例存储（用于resize和销毁）
const chartInstances = []

// 本校名称（用于高亮标记）
const myUniversityName = ref('')

/** 蓝色主题配色 */
const otherColor = '#54A0FF'       // 其他高校颜色
const myColor = '#1B65B9'          // 本校高亮颜色
/** 情感颜色：正面-绿、中性-蓝、负面-红 */
const sentimentColors = ['#28a745', '#1B65B9', '#dc3545']

// 原始数据存储
const universityData = ref([])
const sentimentData = ref([])

/** 加载本校名称 */
const loadMyUniversity = async () => {
  try {
    if (userStore.universityId) {
      const res = await getUniversityById(userStore.universityId)
      if (res.code === 200) {
        myUniversityName.value = res.data.name || ''
      }
    }
  } catch (error) {
    console.error('加载本校信息失败:', error)
  }
}

/** 加载高校舆情数量分布数据 */
const loadUniversityData = async () => {
  try {
    const res = await getUniversityDistribution()
    if (res.code === 200) {
      universityData.value = res.data || []
    }
  } catch (error) {
    console.error('加载高校分布数据失败:', error)
  }
}

/** 加载各高校情感分布数据 */
const loadSentimentData = async () => {
  try {
    const res = await getSentimentByUniversity()
    if (res.code === 200) {
      sentimentData.value = res.data || []
    }
  } catch (error) {
    console.error('加载高校情感分布数据失败:', error)
  }
}

/** 初始化各高校舆情数量对比柱状图（本校高亮） */
const initUniversityCountBar = () => {
  const chart = echarts.init(universityCountBarRef.value)
  chartInstances.push(chart)
  const data = universityData.value
  const myName = myUniversityName.value

  // 为每个柱状条设置颜色，本校使用高亮色
  const colors = data.map(item =>
    item.name === myName
      ? new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#1B65B9' },
          { offset: 1, color: '#0A3D62' }
        ])
      : new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#54A0FF' },
          { offset: 1, color: '#48DBFB' }
        ])
  )

  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(item => item.name),
      axisLabel: {
        color: '#666',
        rotate: 30,
        interval: 0,
        // 本校名称加粗显示
        formatter: (value) => value === myName ? `{bold|${value}}` : value,
        rich: { bold: { fontWeight: 'bold', color: '#1B65B9' } }
      }
    },
    yAxis: { type: 'value', axisLabel: { color: '#666' } },
    series: [{
      name: '舆情数量',
      type: 'bar',
      barWidth: '50%',
      itemStyle: {
        color: (params) => colors[params.dataIndex],
        borderRadius: [4, 4, 0, 0]
      },
      data: data.map(item => item.value)
    }]
  })
}

/** 初始化各高校情感分布对比堆叠柱状图 */
const initSentimentStackBar = () => {
  const chart = echarts.init(sentimentStackBarRef.value)
  chartInstances.push(chart)
  const data = sentimentData.value
  // 提取高校名称列表
  const universities = [...new Set(data.map(item => item.university || item.universityName || item.university_name || item.name).filter(Boolean))]
  // 固定情感类别
  const sentiments = ['正面', '中性', '负面']
  // 构建系列数据
  const series = sentiments.map((sentiment, index) => ({
    name: sentiment,
    type: 'bar',
    stack: 'total',
    itemStyle: { color: sentimentColors[index % sentimentColors.length] },
    data: universities.map(uni => {
      const found = data.find(d => (d.university || d.universityName || d.university_name || d.name) === uni)
      if (!found) return 0
      if (found.sentiment) {
        const row = data.find(d => (d.university || d.universityName || d.university_name || d.name) === uni && d.sentiment === sentiment)
        return row ? row.count : 0
      }
      if (sentiment === '正面') return found.positiveCount || found.positive || 0
      if (sentiment === '中性') return found.neutralCount || found.neutral || 0
      return found.negativeCount || found.negative || 0
    })
  }))
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { bottom: 0, textStyle: { color: '#666' } },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: universities,
      axisLabel: {
        color: '#666',
        rotate: 30,
        interval: 0,
        // 本校名称加粗显示
        formatter: (value) => value === myUniversityName.value ? `{bold|${value}}` : value,
        rich: { bold: { fontWeight: 'bold', color: '#1B65B9' } }
      }
    },
    yAxis: { type: 'value', axisLabel: { color: '#666' } },
    series
  })
}

/** 初始化本校vs其他高校负面占比对比横向柱状图 */
const initNegativeRateBar = () => {
  const chart = echarts.init(negativeRateBarRef.value)
  chartInstances.push(chart)
  const myName = myUniversityName.value

  // 从情感数据中计算各高校负面占比
  const uniMap = {}
  sentimentData.value.forEach(item => {
    const uniName = item.university || item.universityName || item.university_name || item.name
    if (!uniName) return
    if (!uniMap[uniName]) {
      uniMap[uniName] = { total: 0, negative: 0 }
    }
    if (item.sentiment) {
      uniMap[uniName].total += item.count || 0
      if (item.sentiment === '负面') {
        uniMap[uniName].negative += item.count || 0
      }
    } else {
      const positive = item.positiveCount || item.positive || 0
      const neutral = item.neutralCount || item.neutral || 0
      const negative = item.negativeCount || item.negative || 0
      uniMap[uniName].total += positive + neutral + negative
      uniMap[uniName].negative += negative
    }
  })

  // 计算负面占比并排序
  const rateData = Object.entries(uniMap)
    .filter(([, v]) => v.total > 0)
    .map(([name, v]) => ({
      name,
      value: parseFloat(((v.negative / v.total) * 100).toFixed(2))
    }))
    .sort((a, b) => a.value - b.value) // 升序排列

  // 为本校设置不同颜色
  const barColors = rateData.map(item =>
    item.name === myName ? '#1B65B9' : '#E8675A'
  )

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => `${params[0].name}: ${params[0].value}%`
    },
    grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { color: '#666', formatter: '{value}%' }
    },
    yAxis: {
      type: 'category',
      data: rateData.map(item => item.name),
      axisLabel: {
        color: '#666',
        // 本校名称加粗显示
        formatter: (value) => value === myName ? `{bold|${value}}` : value,
        rich: { bold: { fontWeight: 'bold', color: '#1B65B9' } }
      }
    },
    series: [{
      name: '负面占比',
      type: 'bar',
      barWidth: '60%',
      itemStyle: {
        color: (params) => barColors[params.dataIndex],
        borderRadius: [0, 4, 4, 0]
      },
      data: rateData.map(item => item.value)
    }]
  })
}

/** 窗口大小变化时重绘所有图表 */
const handleResize = () => {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(async () => {
  // 并行加载数据
  await Promise.all([
    loadMyUniversity(),
    loadUniversityData(),
    loadSentimentData()
  ])
  // 初始化所有图表
  initUniversityCountBar()
  initSentimentStackBar()
  initNegativeRateBar()
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  // 销毁所有图表实例，释放内存
  chartInstances.forEach(chart => chart && chart.dispose())
})
</script>

<style scoped>
/* 对比分析页面容器 */
.compare-view-page {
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
/* 图表容器 */
.chart-container {
  width: 100%;
  height: 360px;
}
/* 大图表容器 */
.chart-container-lg {
  height: 400px;
}
</style>
