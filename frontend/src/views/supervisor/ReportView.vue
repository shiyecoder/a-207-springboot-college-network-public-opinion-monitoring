<template>
  <!-- 校内主管人员舆情报告查看页面（只读） -->
  <div class="report-view-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 报告类型筛选 -->
        <el-form-item label="报告类型">
          <el-select v-model="queryParams.reportType" placeholder="请选择报告类型" clearable style="min-width: 200px;">
            <el-option label="日报" value="日报" />
            <el-option label="周报" value="周报" />
            <el-option label="月报" value="月报" />
          </el-select>
        </el-form-item>
        <!-- 状态筛选（主管只能看到已发布和已推送） -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="min-width: 200px;">
            <el-option label="已发布" value="已发布" />
            <el-option label="已推送" value="已推送" />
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
          <span class="card-title">舆情报告列表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <!-- 报告标题 -->
        <el-table-column prop="title" label="报告标题" show-overflow-tooltip />
        <!-- 报告类型标签 -->
        <el-table-column prop="reportType" label="报告类型">
          <template #default="{ row }">
            <el-tag :type="reportTypeTag(row.reportType)" size="small">{{ row.reportType }}</el-tag>
          </template>
        </el-table-column>
        <!-- 创建人 -->
        <el-table-column prop="creatorName" label="创建人" />
        <!-- 状态标签 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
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

    <!-- 报告详情对话框（只读） -->
    <el-dialog v-model="detailVisible" title="舆情报告详情" width="750px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报告标题" :span="2">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="报告类型">
          <el-tag :type="reportTypeTag(detailData.reportType)" size="small">{{ detailData.reportType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ detailData.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="关联高校">{{ detailData.universityName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ detailData.publishTime ? formatTime(detailData.publishTime) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="推送时间" v-if="detailData.pushTime">{{ formatTime(detailData.pushTime) }}</el-descriptions-item>
        <el-descriptions-item label="报告内容" :span="2">
          <pre class="report-content">{{ detailData.content }}</pre>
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
 * 校内主管人员舆情报告查看页面
 * 仅展示本校相关报告，只读，不可编辑或删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getReportList, getReportById } from '@/api/opinion'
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
  reportType: undefined,
  status: undefined,
  universityId: userStore.universityId,
  excludeDraft: true
})

// 详情对话框
const detailVisible = ref(false)
const detailData = reactive({})

/** 报告类型标签样式 */
const reportTypeTag = (type) => {
  const map = { '日报': '', '周报': 'success', '月报': 'warning' }
  return map[type] || 'info'
}

/** 状态标签样式 */
const statusTagType = (status) => {
  const map = { '草稿': 'info', '已发布': 'success', '已推送': '' }
  return map[status] || 'info'
}

/** 加载报告列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getReportList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载报告列表失败:', error)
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
  queryParams.reportType = undefined
  queryParams.status = undefined
  // 始终保留本校过滤条件
  queryParams.universityId = userStore.universityId
  loadData()
}

/** 查看报告详情 */
const handleView = async (row) => {
  try {
    const res = await getReportById(row.id)
    if (res.code === 200) {
      Object.assign(detailData, res.data)
      detailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取报告详情失败')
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
.report-view-page {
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
/* 报告内容区域（预格式化文本） */
.report-content {
  max-height: 400px;
  overflow-y: auto;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
  font-size: 14px;
  margin: 0;
  padding: 8px 0;
}
</style>
