<template>
  <!-- 校内主管人员热点事件跟踪查看页面 -->
  <div class="hot-event-view-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 事件标题搜索 -->
        <el-form-item label="事件标题">
          <el-input v-model="queryParams.title" placeholder="请输入事件标题" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="min-width: 200px;">
            <el-option label="进行中" value="进行中" />
            <el-option label="已结束" value="已结束" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">热点事件列表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <!-- 事件标题 -->
        <el-table-column prop="title" label="事件标题" show-overflow-tooltip />
        <!-- 事件阶段标签（不同阶段不同颜色） -->
        <el-table-column prop="stage" label="事件阶段">
          <template #default="{ row }">
            <el-tag :color="stageColor(row.eventStage)" size="small" style="color: #fff; border: none;">
              {{ row.eventStage || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="heatValue" label="热度值" width="140">
          <template #default="{ row }">
            <span class="heat-value" :style="{ color: heatColor(row.heatValue) }">
              {{ formatHeat(row.heatValue) }}
            </span>
          </template>
        </el-table-column>
        <!-- 状态标签 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '进行中' ? '' : 'info'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <!-- 开始时间 -->
        <el-table-column label="开始时间">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 事件详情对话框 -->
    <el-dialog v-model="detailVisible" title="热点事件详情" width="700px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="事件标题" :span="2">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="事件阶段">
          <el-tag :color="stageColor(detailData.eventStage)" size="small" style="color: #fff; border: none;">
            {{ detailData.eventStage || '-' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="热度值">
          <span class="heat-value" :style="{ color: heatColor(detailData.heatValue), fontSize: '16px', fontWeight: 'bold' }">
            {{ formatHeat(detailData.heatValue) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailData.status === '进行中' ? '' : 'info'" size="small">{{ detailData.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联高校">{{ detailData.universityName }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatTime(detailData.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatTime(detailData.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="事件描述" :span="2">
          <div class="detail-content">{{ detailData.description }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 校内主管人员热点事件跟踪查看页面
 * 展示本校相关热点事件，支持搜索和详情查看
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getHotEventList, getHotEventById } from '@/api/opinion'
import { useUserStore } from '@/store'
import { formatTime } from '@/utils/date'

// 获取当前用户所属高校ID
const userStore = useUserStore()

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)

// 查询参数（始终带上本校universityId进行过滤）
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  status: undefined,
  universityId: userStore.universityId
})

// 详情对话框
const detailVisible = ref(false)
const detailData = reactive({})

/** 格式化热度值（万为单位） */
const formatHeat = (val) => {
  if (!val) return '0'
  if (val >= 10000) return (val / 10000).toFixed(1) + '万'
  return val.toLocaleString()
}

/** 根据热度值返回颜色 */
const heatColor = (val) => {
  if (!val) return '#909399'
  if (val >= 100000) return '#dc3545'
  if (val >= 50000) return '#e6a23c'
  return '#1B65B9'
}

/** 事件阶段对应颜色 */
const stageColor = (stage) => {
  const map = {
    '萌芽期': '#17a2b8',
    '发展期': '#1B65B9',
    '高峰期': '#dc3545',
    '衰退期': '#28a745',
    '消亡期': '#909399'
  }
  return map[stage] || '#909399'
}

/** 加载热点事件列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getHotEventList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载热点事件列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索条件 */
const resetSearch = () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.title = ''
  queryParams.status = undefined
  // 始终保留本校过滤条件
  queryParams.universityId = userStore.universityId
  loadData()
}

/** 查看事件详情 */
const handleView = async (row) => {
  try {
    const res = await getHotEventById(row.id)
    if (res.code === 200) {
      Object.assign(detailData, res.data)
      detailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取事件详情失败')
  }
}

/** 分页大小变化 */
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  loadData()
}

/** 页码变化 */
const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadData()
}

// 页面加载时初始化
onMounted(() => {
  loadData()
})
</script>

<style scoped>
/* 页面容器 */
.hot-event-view-page {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 120px);
}
/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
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
/* 详情内容区域 */
.detail-content {
  max-height: 200px;
  overflow-y: auto;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}
</style>
