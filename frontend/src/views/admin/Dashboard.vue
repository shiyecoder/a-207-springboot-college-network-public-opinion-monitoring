<template>
  <!-- 管理员系统概览仪表盘 -->
  <div class="admin-dashboard">
    <!-- 第一行：统计卡片 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="6">
        <div class="stat-card" style="border-left: 3px solid #1B65B9;">
          <div class="stat-icon" style="background: rgba(27,101,185,0.1); color: #1B65B9;">
            <el-icon :size="24"><DataAnalysis /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardData.totalOpinion || 0 }}</div>
            <div class="stat-label">总舆情数据量</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 3px solid #17a2b8;">
          <div class="stat-icon" style="background: rgba(23,162,184,0.1); color: #17a2b8;">
            <el-icon :size="24"><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardData.todayNew || 0 }}</div>
            <div class="stat-label">今日新增</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 3px solid #dc3545;">
          <div class="stat-icon" style="background: rgba(220,53,69,0.1); color: #dc3545;">
            <el-icon :size="24"><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardData.pendingWarning || 0 }}</div>
            <div class="stat-label">待处理预警</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 3px solid #28a745;">
          <div class="stat-icon" style="background: rgba(40,167,69,0.1); color: #28a745;">
            <el-icon :size="24"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ dashboardData.userCount || 0 }}</div>
            <div class="stat-label">系统用户数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行：情感分布 + 平台分布 + 舆情热词 + 高校舆情数量 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">情感分布</div>
          <div ref="sentimentChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">平台分布</div>
          <div ref="platformChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">舆情热词排行 TOP15</div>
          <div ref="keywordsChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第三行：高校舆情数量 + 高校情感分布 + 情绪词分布 + 地区分布 -->
    <el-row :gutter="12" class="chart-row">
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">各高校舆情数量</div>
          <div ref="universityBarChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">各高校情感分布</div>
          <div ref="sentimentStackChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">情绪词分布 TOP10</div>
          <div ref="emotionBarChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="chart-card">
          <div class="chart-title">地区分布</div>
          <div ref="areaChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 管理员仪表盘页面
 * 展示系统整体运行概览、舆情数据统计图表
 */
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { DataAnalysis, TrendCharts, Warning, User } from '@element-plus/icons-vue'
import { getAdminDashboard } from '@/api/system'
import * as echarts from 'echarts'

// 仪表盘数据
const dashboardData = reactive({
  totalOpinion: 0,
  todayNew: 0,
  pendingWarning: 0,
  userCount: 0,
  sentimentDistribution: [],
  platformDistribution: [],
  dateTrend: [],
  universityDistribution: [],
  sentimentByUniversity: [],
  emotionDistribution: [],
  areaDistribution: [],
  keywordsTop: []
})

// 图表DOM引用
const sentimentChartRef = ref(null)
const platformChartRef = ref(null)
const keywordsChartRef = ref(null)
const universityBarChartRef = ref(null)
const sentimentStackChartRef = ref(null)
const emotionBarChartRef = ref(null)
const areaChartRef = ref(null)

// 图表实例存储
const chartInstances = []

/** 蓝色主题配色方案 */
const blueColors = ['#1B65B9', '#2E86DE', '#54A0FF', '#48DBFB', '#0ABDE3', '#17a2b8', '#1289A7', '#0A3D62']
const sentimentColors = ['#28a745', '#dc3545', '#1B65B9'] // 正面-绿、负面-红、中性-蓝

/** 加载仪表盘数据 */
const loadData = async () => {
  try {
    const res = await getAdminDashboard()
    if (res.code === 200) {
      const data = res.data || {}
      dashboardData.totalOpinion = data.totalOpinion ?? data.totalOpinions ?? 0
      dashboardData.todayNew = data.todayNew ?? 0
      dashboardData.pendingWarning = data.pendingWarning ?? data.pendingWarnings ?? 0
      dashboardData.userCount = data.userCount ?? data.totalUsers ?? 0
      dashboardData.sentimentDistribution = data.sentimentDistribution || []
      dashboardData.platformDistribution = data.platformDistribution || []
      dashboardData.universityDistribution = data.universityDistribution || []
      dashboardData.keywordsTop = data.keywordsTop || []
      dashboardData.sentimentByUniversity = data.sentimentByUniversity || []
      dashboardData.emotionDistribution = data.emotionDistribution || []
      dashboardData.areaDistribution = data.areaDistribution || []
      // 数据加载完成后初始化图表
      initAllCharts()
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
    // 即使数据加载失败也初始化空图表
    initAllCharts()
  }
}

/** 初始化所有图表 */
const initAllCharts = () => {
  initSentimentChart()
  initPlatformChart()
  initKeywordsChart()
  initUniversityBarChart()
  initSentimentStackChart()
  initEmotionBarChart()
  initAreaChart()
}

/** 初始化情感分布饼图 */
const initSentimentChart = () => {
  const chart = echarts.init(sentimentChartRef.value)
  chartInstances.push(chart)
  const data = dashboardData.sentimentDistribution || []
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { color: '#666', fontSize: 11 }, itemWidth: 14, itemHeight: 10 },
    color: sentimentColors,
    series: [{
      type: 'pie',
      radius: ['35%', '58%'],
      center: ['50%', '42%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 1 },
      label: { show: true, formatter: '{b}\n{d}%', fontSize: 11 },
      data: data.map(item => ({ name: item.name, value: item.value }))
    }]
  })
}

/** 初始化平台分布饼图 */
const initPlatformChart = () => {
  const chart = echarts.init(platformChartRef.value)
  chartInstances.push(chart)
  const data = dashboardData.platformDistribution || []
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { color: '#666', fontSize: 11 }, itemWidth: 14, itemHeight: 10 },
    color: blueColors,
    series: [{
      type: 'pie',
      radius: ['35%', '58%'],
      center: ['50%', '42%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 1 },
      label: { show: true, formatter: '{b}\n{d}%', fontSize: 11 },
      data: data.map(item => ({ name: item.name, value: item.value }))
    }]
  })
}

/** 初始化舆情热词排行横向柱状图 */
const initKeywordsChart = () => {
  const chart = echarts.init(keywordsChartRef.value)
  chartInstances.push(chart)
  const raw = dashboardData.keywordsTop || []
  const data = raw.slice(0, 10)
  const sorted = [...data].sort((a, b) => Number(a.value) - Number(b.value))
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '8%', bottom: '2%', top: '2%', containLabel: true },
    xAxis: { type: 'value', axisLabel: { color: '#666', fontSize: 10 } },
    yAxis: {
      type: 'category',
      data: sorted.map(item => item.name),
      axisLabel: { color: '#666', fontSize: 10 }
    },
    series: [{
      name: '出现次数',
      type: 'bar',
      barWidth: '55%',
      label: { show: true, position: 'right', color: '#333', fontSize: 10 },
      itemStyle: {
        borderRadius: [0, 3, 3, 0],
        color: (params) => {
          const ratio = params.dataIndex / sorted.length
          const r = Math.round(27 + ratio * 57)
          const g = Math.round(101 + ratio * 59)
          const b = Math.round(185 + ratio * 70)
          return `rgb(${r},${g},${b})`
        }
      },
      data: sorted.map(item => Number(item.value))
    }]
  })
}

/** 初始化各高校舆情数量柱状图 */
const initUniversityBarChart = () => {
  const chart = echarts.init(universityBarChartRef.value)
  chartInstances.push(chart)
  const data = dashboardData.universityDistribution || []
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '5%', containLabel: true },
    xAxis: {
      type: 'category',
      data: data.map(item => item.name),
      axisLabel: { color: '#666', rotate: 35, interval: 0, fontSize: 9 }
    },
    yAxis: { type: 'value', axisLabel: { color: '#666', fontSize: 10 } },
    series: [{
      name: '舆情数量',
      type: 'bar',
      barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#1B65B9' },
          { offset: 1, color: '#54A0FF' }
        ]),
        borderRadius: [3, 3, 0, 0]
      },
      data: data.map(item => item.value)
    }]
  })
}

/** 初始化各高校情感分布堆叠柱状图 */
const initSentimentStackChart = () => {
  const chart = echarts.init(sentimentStackChartRef.value)
  chartInstances.push(chart)
  const data = dashboardData.sentimentByUniversity || []
  const universities = data.map(item => item.universityName || item.university_name || item.name)
  const sentimentFields = [
    { name: '正面', key: 'positiveCount' },
    { name: '中性', key: 'neutralCount' },
    { name: '负面', key: 'negativeCount' }
  ]
  const series = sentimentFields.map((s, index) => ({
    name: s.name,
    type: 'bar',
    stack: 'total',
    itemStyle: { color: sentimentColors[index % sentimentColors.length] },
    data: data.map(item => Number(item[s.key] || item[s.key.replace('Count', '_count')] || 0))
  }))
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { bottom: 0, textStyle: { color: '#666', fontSize: 10 }, itemWidth: 12, itemHeight: 8 },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
    xAxis: {
      type: 'category',
      data: universities,
      axisLabel: { color: '#666', rotate: 35, interval: 0, fontSize: 9 }
    },
    yAxis: { type: 'value', axisLabel: { color: '#666', fontSize: 10 } },
    series
  })
}

/** 初始化情绪词分布横向柱状图 */
const initEmotionBarChart = () => {
  const chart = echarts.init(emotionBarChartRef.value)
  chartInstances.push(chart)
  const raw = dashboardData.emotionDistribution || []
  const filtered = raw.filter(item => item.name && item.name !== '其他')
  const top10 = [...filtered].sort((a, b) => Number(b.value) - Number(a.value)).slice(0, 10)
  const sorted = [...top10].sort((a, b) => Number(a.value) - Number(b.value))
  const emotionColors = {
    '喜悦': '#28a745', '赞扬': '#2E86DE', '惊奇': '#f39c12',
    '愤怒': '#dc3545', '悲伤': '#6c757d', '恐惧': '#8e44ad',
    '厌恶': '#e67e22'
  }
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '10%', bottom: '2%', top: '2%', containLabel: true },
    xAxis: { type: 'value', axisLabel: { color: '#666', fontSize: 10 } },
    yAxis: {
      type: 'category',
      data: sorted.map(item => String(item.name)),
      axisLabel: { color: '#666', fontSize: 10 }
    },
    series: [{
      name: '数量',
      type: 'bar',
      barWidth: '55%',
      label: { show: true, position: 'right', color: '#333', fontSize: 10 },
      itemStyle: {
        borderRadius: [0, 3, 3, 0],
        color: (params) => {
          const name = sorted[params.dataIndex]?.name
          return emotionColors[name] || '#1B65B9'
        }
      },
      data: sorted.map(item => Number(item.value))
    }]
  })
}

/** 初始化地区分布饼图 */
const initAreaChart = () => {
  const chart = echarts.init(areaChartRef.value)
  chartInstances.push(chart)
  const data = dashboardData.areaDistribution || []
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { type: 'scroll', bottom: 0, textStyle: { color: '#666', fontSize: 10 }, itemWidth: 12, itemHeight: 8 },
    color: blueColors,
    series: [{
      type: 'pie',
      radius: ['30%', '55%'],
      center: ['50%', '40%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 1 },
      label: { show: true, formatter: '{b}\n{d}%', fontSize: 10 },
      data: data.map(item => ({ name: item.name, value: item.value }))
    }]
  })
}

/** 窗口大小变化时重绘所有图表 */
const handleResize = () => {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  // 销毁所有图表实例，释放内存
  chartInstances.forEach(chart => chart && chart.dispose())
})
</script>

<style scoped>
.admin-dashboard {
  padding: 12px;
  background: #f0f2f5;
  height: calc(100vh - 60px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.stat-row {
  margin-bottom: 10px;
  flex-shrink: 0;
}
.stat-card {
  background: #fff;
  border-radius: 6px;
  padding: 12px 14px;
  display: flex;
  align-items: center;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;
}
.stat-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.12);
}
.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}
.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}
.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}
.chart-row {
  margin-bottom: 10px;
  flex: 1;
  min-height: 0;
}
.chart-row :deep(.el-col) {
  height: 100%;
}
.chart-card {
  background: #fff;
  border-radius: 6px;
  padding: 10px 12px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  height: 100%;
  display: flex;
  flex-direction: column;
}
.chart-title {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 6px;
  border-bottom: 2px solid #1B65B9;
  margin-bottom: 6px;
  flex-shrink: 0;
}
.chart-container {
  width: 100%;
  flex: 1;
  min-height: 0;
}
</style>
