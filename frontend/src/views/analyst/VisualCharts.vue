<template>
  <!-- 舆情可视化展示页面 -->
  <div class="visual-charts-page">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #1B65B9;">
          <div class="stat-icon" style="background: rgba(27,101,185,0.1); color: #1B65B9;">
            <el-icon :size="32"><DataAnalysis /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
            <div class="stat-label">总舆情量</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #28a745;">
          <div class="stat-icon" style="background: rgba(40,167,69,0.1); color: #28a745;">
            <el-icon :size="32"><CircleCheckFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.positiveRate || '0%' }}</div>
            <div class="stat-label">正面占比</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #17a2b8;">
          <div class="stat-icon" style="background: rgba(23,162,184,0.1); color: #17a2b8;">
            <el-icon :size="32"><InfoFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.neutralRate || '0%' }}</div>
            <div class="stat-label">中性占比</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #dc3545;">
          <div class="stat-icon" style="background: rgba(220,53,69,0.1); color: #dc3545;">
            <el-icon :size="32"><WarningFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.negativeRate || '0%' }}</div>
            <div class="stat-label">负面占比</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第一行图表：情感分布饼图 + 平台分布饼图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">情感分布饼图</div>
          <div ref="sentimentPieRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">平台分布饼图</div>
          <div ref="platformPieRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行图表：各高校情感分布对比 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">各高校情感分布对比</div>
          <div ref="sentimentByUniRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第三行图表：高校舆情数量柱状图 + 热词排行榜 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">高校舆情数量柱状图</div>
          <div ref="universityBarRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">热词排行榜</div>
          <div ref="keywordsBarRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第四行图表：情绪词分布 + 地区分布 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">情绪词分布</div>
          <div ref="emotionPieRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">地区分布</div>
          <div ref="areaPieRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 舆情可视化展示页面
 * 通过多种图表展示舆情数据的统计分析结果
 */
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { DataAnalysis, CircleCheckFilled, InfoFilled, WarningFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getStatistics,
  getSentimentDistribution,
  getPlatformDistribution,
  getUniversityDistribution,
  getSentimentByUniversity,
  getKeywordsTop,
  getEmotionDistribution,
  getAreaDistribution
} from '@/api/opinion'

// 统计概览数据
const statistics = reactive({
  totalCount: 0,
  positiveRate: '0%',
  neutralRate: '0%',
  negativeRate: '0%'
})

// 图表DOM引用
const sentimentPieRef = ref(null)
const platformPieRef = ref(null)
const sentimentByUniRef = ref(null)
const universityBarRef = ref(null)
const keywordsBarRef = ref(null)
const emotionPieRef = ref(null)
const areaPieRef = ref(null)

// 图表实例存储（用于resize和销毁）
const chartInstances = []

/** 蓝色主题配色方案 */
const blueColors = ['#1B65B9', '#2E86DE', '#54A0FF', '#48DBFB', '#0ABDE3', '#17a2b8', '#1289A7', '#0A3D62']
/** 情感颜色：正面-绿、中性-蓝、负面-红 */
const sentimentColors = ['#28a745', '#1B65B9', '#dc3545']

/** 加载统计概览数据 */
const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    if (res.code === 200) {
      Object.assign(statistics, res.data)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

/** 初始化情感分布饼图 */
const initSentimentPie = async () => {
  try {
    const res = await getSentimentDistribution()
    const data = res.code === 200 ? (res.data || []) : []
    const chart = echarts.init(sentimentPieRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, textStyle: { color: '#666' } },
      color: sentimentColors,
      series: [{
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}\n{d}%' },
        data: data.map(item => ({ name: item.name, value: item.value }))
      }]
    })
  } catch (error) {
    console.error('初始化情感分布饼图失败:', error)
  }
}

/** 初始化平台分布饼图 */
const initPlatformPie = async () => {
  try {
    const res = await getPlatformDistribution()
    const data = res.code === 200 ? (res.data || []) : []
    const chart = echarts.init(platformPieRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, textStyle: { color: '#666' } },
      color: blueColors,
      series: [{
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}\n{d}%' },
        data: data.map(item => ({ name: item.name, value: item.value }))
      }]
    })
  } catch (error) {
    console.error('初始化平台分布饼图失败:', error)
  }
}

/** 初始化各高校情感分布对比堆叠柱状图 */
const initSentimentByUni = async () => {
  try {
    const res = await getSentimentByUniversity()
    const data = res.code === 200 ? (res.data || []) : []
    const chart = echarts.init(sentimentByUniRef.value)
    chartInstances.push(chart)
    const universities = data.map(item => item.universityName || item.university_name || item.name)
    const fields = [
      { name: '正面', key: 'positiveCount' },
      { name: '中性', key: 'neutralCount' },
      { name: '负面', key: 'negativeCount' }
    ]
    const series = fields.map((s, index) => ({
      name: s.name,
      type: 'bar',
      stack: 'total',
      itemStyle: { color: sentimentColors[index] },
      data: data.map(item => Number(item[s.key] || 0))
    }))
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      legend: { bottom: 0, textStyle: { color: '#666' } },
      grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
      xAxis: {
        type: 'category',
        data: universities,
        axisLabel: { color: '#666', rotate: 30, interval: 0 }
      },
      yAxis: { type: 'value', axisLabel: { color: '#666' } },
      series
    })
  } catch (error) {
    console.error('初始化高校情感对比图失败:', error)
  }
}

/** 初始化高校舆情数量柱状图 */
const initUniversityBar = async () => {
  try {
    const res = await getUniversityDistribution()
    const data = res.code === 200 ? (res.data || []) : []
    const chart = echarts.init(universityBarRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: data.map(item => item.name),
        axisLabel: { color: '#666', rotate: 30, interval: 0 }
      },
      yAxis: { type: 'value', axisLabel: { color: '#666' } },
      series: [{
        name: '舆情数量',
        type: 'bar',
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1B65B9' },
            { offset: 1, color: '#54A0FF' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        data: data.map(item => item.value)
      }]
    })
  } catch (error) {
    console.error('初始化高校柱状图失败:', error)
  }
}

/** 初始化热词排行榜（横向柱状图） */
const initKeywordsBar = async () => {
  try {
    const res = await getKeywordsTop(20)
    const data = res.code === 200 ? (res.data || []) : []
    // 倒序排列，让排名靠前的在上方
    const sorted = [...data].reverse()
    const chart = echarts.init(keywordsBarRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
      xAxis: { type: 'value', axisLabel: { color: '#666' } },
      yAxis: {
        type: 'category',
        data: sorted.map(item => item.name),
        axisLabel: { color: '#666' }
      },
      series: [{
        name: '出现次数',
        type: 'bar',
        barWidth: '60%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#54A0FF' },
            { offset: 1, color: '#1B65B9' }
          ]),
          borderRadius: [0, 4, 4, 0]
        },
        data: sorted.map(item => item.value)
      }]
    })
  } catch (error) {
    console.error('初始化热词排行榜失败:', error)
  }
}

/** 初始化情绪词分布横向柱状图 */
const initEmotionPie = async () => {
  try {
    const res = await getEmotionDistribution()
    const raw = res.code === 200 ? (res.data || []) : []
    const filtered = raw.filter(item => item.name && item.name !== '其他')
    const sorted = [...filtered].sort((a, b) => Number(a.value) - Number(b.value))
    const emotionColors = {
      '喜悦': '#28a745', '赞扬': '#2E86DE', '惊奇': '#f39c12',
      '愤怒': '#dc3545', '悲伤': '#6c757d', '恐惧': '#8e44ad',
      '厌恶': '#e67e22'
    }
    const chart = echarts.init(emotionPieRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '10%', bottom: '3%', top: '3%', containLabel: true },
      xAxis: { type: 'value', axisLabel: { color: '#666' } },
      yAxis: {
        type: 'category',
        data: sorted.map(item => item.name),
        axisLabel: { color: '#666', fontSize: 13 }
      },
      series: [{
        name: '数量',
        type: 'bar',
        barWidth: '55%',
        label: { show: true, position: 'right', color: '#333', fontSize: 12 },
        itemStyle: {
          borderRadius: [0, 4, 4, 0],
          color: (params) => {
            const name = sorted[params.dataIndex]?.name
            return emotionColors[name] || '#1B65B9'
          }
        },
        data: sorted.map(item => Number(item.value))
      }]
    })
  } catch (error) {
    console.error('初始化情绪词分布失败:', error)
  }
}

/** 初始化地区分布饼图 */
const initAreaPie = async () => {
  try {
    const res = await getAreaDistribution()
    const data = res.code === 200 ? (res.data || []) : []
    const chart = echarts.init(areaPieRef.value)
    chartInstances.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { type: 'scroll', bottom: 0, textStyle: { color: '#666' } },
      color: blueColors,
      series: [{
        type: 'pie',
        radius: ['35%', '60%'],
        center: ['50%', '42%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}\n{d}%', fontSize: 11 },
        data: data.map(item => ({ name: item.name, value: item.value }))
      }]
    })
  } catch (error) {
    console.error('初始化地区分布失败:', error)
  }
}

/** 窗口大小变化时重绘所有图表 */
const handleResize = () => {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(async () => {
  // 加载统计数据
  await loadStatistics()
  // 并行初始化所有图表
  initSentimentPie()
  initPlatformPie()
  initSentimentByUni()
  initUniversityBar()
  initKeywordsBar()
  initEmotionPie()
  initAreaPie()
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
/* 可视化页面容器 */
.visual-charts-page {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 120px);
}
/* 统计卡片行 */
.stat-row {
  margin-bottom: 20px;
}
/* 统计卡片 */
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;
}
.stat-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}
.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}
.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 6px;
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
</style>
