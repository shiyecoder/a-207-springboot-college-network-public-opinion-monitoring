<template>
  <!-- 多高校对比分析页面 -->
  <div class="compare-analysis-page">
    <!-- 第一行：各高校舆情数量对比柱状图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <div class="chart-card">
          <div class="chart-title">各高校舆情数量对比柱状图</div>
          <div ref="universityCountBarRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行：情感分布对比 + 负面占比对比 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">各高校情感分布对比（堆叠柱状图）</div>
          <div ref="sentimentStackBarRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">各高校负面舆情占比对比（横向柱状图）</div>
          <div ref="negativeRateBarRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部：高校对比数据表格 -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">高校舆情数据对比表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <!-- 高校名称 -->
        <el-table-column prop="universityName" label="高校名称" />
        <!-- 总舆情数 -->
        <el-table-column prop="totalCount" label="总舆情数" />
        <!-- 正面数 -->
        <el-table-column prop="positiveCount" label="正面数" />
        <!-- 中性数 -->
        <el-table-column prop="neutralCount" label="中性数" />
        <!-- 负面数 -->
        <el-table-column prop="negativeCount" label="负面数" />
        <!-- 正面占比 -->
        <el-table-column label="正面占比">
          <template #default="{ row }">
            <span style="color: #28a745;">{{ calcRate(row.positiveCount, row.totalCount) }}</span>
          </template>
        </el-table-column>
        <!-- 负面占比 -->
        <el-table-column label="负面占比">
          <template #default="{ row }">
            <span style="color: #dc3545;">{{ calcRate(row.negativeCount, row.totalCount) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 多高校对比分析页面
 * 通过图表和表格展示不同高校的舆情数据对比
 */
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getUniversityDistribution, getSentimentByUniversity } from '@/api/opinion'
import { getAllUniversities } from '@/api/system'

// 图表DOM引用
const universityCountBarRef = ref(null)
const sentimentStackBarRef = ref(null)
const negativeRateBarRef = ref(null)

// 图表实例存储
const chartInstances = []

// 表格数据
const allTableData = ref([]) // 全量数据（用于前端分页）
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)

/** 蓝色主题配色方案 */
const blueColors = ['#1B65B9', '#2E86DE', '#54A0FF', '#48DBFB', '#0ABDE3', '#17a2b8']
/** 情感颜色：正面-绿、中性-蓝、负面-红 */
const sentimentColors = ['#28a745', '#1B65B9', '#dc3545']

// 原始数据存储
const universityData = ref([])
const sentimentData = ref([])

/** 前端分页后的表格数据 */
const tableData = computed(() => {
  const start = (pageNum.value - 1) * pageSize.value
  return allTableData.value.slice(start, start + pageSize.value)
})

/** 总条数 */
const total = computed(() => allTableData.value.length)

/** 计算占比 */
const calcRate = (count, totalCount) => {
  if (!totalCount || totalCount === 0) return '0.00%'
  return ((count / totalCount) * 100).toFixed(2) + '%'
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

/** 构建表格数据 */
const buildTableData = () => {
  // 从情感分布数据构建高校对比表格
  const uniMap = {}
  sentimentData.value.forEach(item => {
    const uniName = item.university || item.universityName || item.university_name || item.name
    if (!uniName) return
    if (!uniMap[uniName]) {
      uniMap[uniName] = { universityName: uniName, positiveCount: 0, neutralCount: 0, negativeCount: 0, totalCount: 0 }
    }
    if (item.sentiment) {
      if (item.sentiment === '正面') {
        uniMap[uniName].positiveCount = item.count || 0
      } else if (item.sentiment === '中性') {
        uniMap[uniName].neutralCount = item.count || 0
      } else if (item.sentiment === '负面') {
        uniMap[uniName].negativeCount = item.count || 0
      }
    } else {
      uniMap[uniName].positiveCount = item.positiveCount || item.positive || 0
      uniMap[uniName].neutralCount = item.neutralCount || item.neutral || 0
      uniMap[uniName].negativeCount = item.negativeCount || item.negative || 0
    }
  })
  // 如果没有情感数据，从高校分布数据构建基础信息
  if (Object.keys(uniMap).length === 0) {
    universityData.value.forEach(item => {
      uniMap[item.name] = { universityName: item.name, totalCount: item.value || 0, positiveCount: 0, neutralCount: 0, negativeCount: 0 }
    })
  }
  // 计算总数
  Object.values(uniMap).forEach(item => {
    item.totalCount = item.positiveCount + item.neutralCount + item.negativeCount
    // 如果总数为0但universityData中有值，使用universityData的值
    if (item.totalCount === 0) {
      const found = universityData.value.find(u => u.name === item.universityName)
      if (found) item.totalCount = found.value || 0
    }
  })
  allTableData.value = Object.values(uniMap)
}

/** 初始化各高校舆情数量对比柱状图 */
const initUniversityCountBar = () => {
  const chart = echarts.init(universityCountBarRef.value)
  chartInstances.push(chart)
  const data = universityData.value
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
      axisLabel: { color: '#666', rotate: 30, interval: 0 }
    },
    yAxis: { type: 'value', axisLabel: { color: '#666' } },
    series
  })
}

/** 初始化各高校负面舆情占比对比横向柱状图 */
const initNegativeRateBar = () => {
  const chart = echarts.init(negativeRateBarRef.value)
  chartInstances.push(chart)
  // 从表格数据计算负面占比
  const rateData = allTableData.value
    .filter(item => item.totalCount > 0)
    .map(item => ({
      name: item.universityName,
      value: parseFloat(((item.negativeCount / item.totalCount) * 100).toFixed(2))
    }))
    .sort((a, b) => a.value - b.value) // 升序排列，值大的在上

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
      axisLabel: { color: '#666' }
    },
    series: [{
      name: '负面占比',
      type: 'bar',
      barWidth: '60%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#E8675A' },
          { offset: 1, color: '#dc3545' }
        ]),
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

/** 分页大小变化 */
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
}

/** 页码变化 */
const handleCurrentChange = (val) => {
  pageNum.value = val
}

onMounted(async () => {
  loading.value = true
  // 并行加载数据
  await Promise.all([loadUniversityData(), loadSentimentData()])
  // 构建表格数据
  buildTableData()
  loading.value = false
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
.compare-analysis-page {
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
/* 表格卡片 */
.table-card {
  margin-bottom: 16px;
}
/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
