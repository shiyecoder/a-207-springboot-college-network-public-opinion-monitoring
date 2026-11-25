<template>
  <!-- 情感分析任务管理页面 -->
  <div class="sentiment-task-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 任务名称输入 -->
        <el-form-item label="任务名称">
          <el-input v-model="queryParams.taskName" placeholder="请输入任务名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 任务状态筛选 -->
        <el-form-item label="任务状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="min-width: 200px;">
            <el-option label="待执行" value="待执行" />
            <el-option label="执行中" value="执行中" />
            <el-option label="已完成" value="已完成" />
            <el-option label="失败" value="失败" />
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
          <span class="card-title">情感分析任务列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新建任务
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <!-- 任务名称 -->
        <el-table-column prop="taskName" label="任务名称" show-overflow-tooltip />
        <!-- 分析范围 -->
        <el-table-column prop="universityName" label="分析范围" width="140">
          <template #default="{ row }">
            <span>{{ row.universityName || '全部高校' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="platformType" label="分析平台" width="120">
          <template #default="{ row }">
            <span>{{ row.platformType || '全部平台' }}</span>
          </template>
        </el-table-column>
        <!-- 状态标签：不同状态不同颜色 -->
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <!-- 总数据量 -->
        <el-table-column prop="totalCount" label="总数据量" />
        <!-- 已处理（含进度条） -->
        <el-table-column label="已处理">
          <template #default="{ row }">
            <div class="progress-cell">
              <span>{{ row.processedCount || 0 }} / {{ row.totalCount || 0 }}</span>
              <el-progress
                :percentage="row.totalCount ? Math.round((row.processedCount / row.totalCount) * 100) : 0"
                :stroke-width="6"
                :color="'#1B65B9'"
                style="margin-top: 4px;"
              />
            </div>
          </template>
        </el-table-column>
        <!-- 正面数 -->
        <el-table-column prop="positiveCount" label="正面数" />
        <!-- 中性数 -->
        <el-table-column prop="neutralCount" label="中性数" />
        <!-- 负面数 -->
        <el-table-column prop="negativeCount" label="负面数" />
        <!-- 创建人 -->
        <el-table-column prop="creatorName" label="创建人" />
        <!-- 开始时间 -->
        <el-table-column label="开始时间">
          <template #default="{ row }">{{ formatTime(row.startTime) }}</template>
        </el-table-column>
        <!-- 结束时间 -->
        <el-table-column label="结束时间">
          <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '待执行' || row.status === '失败'"
              type="success"
              link
              size="small"
              @click="handleExecute(row)"
            >{{ row.status === '失败' ? '重新执行' : '执行' }}</el-button>
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新建任务对话框 -->
    <el-dialog v-model="dialogVisible" title="新建情感分析任务" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="formData.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="分析范围">
          <el-select
            v-model="formData.universityId"
            placeholder="全部高校"
            clearable
            style="width: 100%;"
            @change="handleUniversityChange"
          >
            <el-option v-for="u in universityOptions" :key="u.id" :label="u.name" :value="u.id" />
          </el-select>
          <div class="form-tip">不选则分析全部高校数据</div>
        </el-form-item>
        <el-form-item label="分析平台">
          <el-select
            v-model="formData.platformType"
            placeholder="全部平台"
            clearable
            :loading="platformLoading"
            style="width: 100%;"
          >
            <el-option v-for="p in platformOptions" :key="p" :label="p" :value="p" />
          </el-select>
          <div class="form-tip">不选则分析全部平台数据</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 任务详情对话框 -->
    <el-dialog v-model="detailVisible" title="任务详情" width="600px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务名称" :span="2">{{ detailData.taskName }}</el-descriptions-item>
        <el-descriptions-item label="分析范围">{{ detailData.universityName || '全部高校' }}</el-descriptions-item>
        <el-descriptions-item label="分析平台">{{ detailData.platformType || '全部平台' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ detailData.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="总数据量">{{ detailData.totalCount }}</el-descriptions-item>
        <el-descriptions-item label="已处理">{{ detailData.processedCount }}</el-descriptions-item>
        <el-descriptions-item label="正面数">{{ detailData.positiveCount }}</el-descriptions-item>
        <el-descriptions-item label="中性数">{{ detailData.neutralCount }}</el-descriptions-item>
        <el-descriptions-item label="负面数">{{ detailData.negativeCount }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatTime(detailData.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatTime(detailData.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <!-- 进度条展示 -->
      <div class="detail-progress" v-if="detailData.totalCount">
        <div class="progress-label">处理进度</div>
        <el-progress
          :percentage="Math.round((detailData.processedCount / detailData.totalCount) * 100)"
          :stroke-width="14"
          :color="'#1B65B9'"
        />
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 情感分析任务管理页面
 * 提供任务的新建、执行、查看、删除功能
 */
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getSentimentTaskList,
  getSentimentTaskById,
  addSentimentTask,
  deleteSentimentTask,
  executeSentimentTask,
  getPlatformsByUniversity
} from '@/api/opinion'
import { getAllUniversities } from '@/api/system'
import { formatTime } from '@/utils/date'

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  taskName: '',
  status: undefined
})

// 新建对话框
const dialogVisible = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)
const formData = reactive({
  taskName: '',
  universityId: undefined,
  platformType: undefined
})

// 高校列表选项
const universityOptions = ref([])
const platformOptions = ref([])
const platformLoading = ref(false)

// 表单验证规则
const formRules = {
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }]
}

// 详情对话框
const detailVisible = ref(false)
const detailData = reactive({})
let refreshTimer = null

/** 根据状态返回标签类型 */
const statusTagType = (status) => {
  const map = {
    '待执行': 'info',
    '执行中': '',
    '已完成': 'success',
    '失败': 'danger'
  }
  return map[status] || 'info'
}

/** 加载任务列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getSentimentTaskList(queryParams)
    if (res.code === 200) {
      const rows = res.data.records || res.data.list || []
      tableData.value = rows.map(item => ({
        ...item,
        totalCount: item.totalCount || 0,
        processedCount: item.processedCount || 0,
        positiveCount: item.positiveCount || 0,
        neutralCount: item.neutralCount || 0,
        negativeCount: item.negativeCount || 0,
        creatorName: item.creatorName || '-'
      }))
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载任务列表失败:', error)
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
  queryParams.taskName = ''
  queryParams.status = undefined
  loadData()
}

/** 新建任务 */
const handleAdd = async () => {
  formData.taskName = ''
  formData.universityId = undefined
  formData.platformType = undefined
  dialogVisible.value = true
  await loadPlatforms()
}

/** 加载可用平台列表（传universityId则按高校过滤，否则加载全部） */
const loadPlatforms = async (universityId) => {
  platformLoading.value = true
  try {
    const res = universityId
      ? await getPlatformsByUniversity(universityId)
      : await getPlatformsByUniversity()
    if (res.code === 200) {
      platformOptions.value = res.data || []
    }
  } catch (error) {
    console.error('加载平台列表失败:', error)
  } finally {
    platformLoading.value = false
  }
}

/** 分析高校变更后重新加载可用平台 */
const handleUniversityChange = async (universityId) => {
  formData.platformType = undefined
  await loadPlatforms(universityId || undefined)
}

/** 提交新建任务 */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const payload = { taskName: formData.taskName }
    if (formData.universityId) payload.universityId = formData.universityId
    if (formData.platformType) payload.platformType = formData.platformType
    const res = await addSentimentTask(payload)
    if (res.code === 200) {
      ElMessage.success('任务创建成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg || '创建失败')
    }
  } catch (error) {
    ElMessage.error('创建失败')
  } finally {
    submitLoading.value = false
  }
}

/** 执行任务 */
const handleExecute = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要执行任务「${row.taskName}」吗？`, '提示', { type: 'warning' })
    const res = await executeSentimentTask(row.id)
    if (res.code === 200) {
      ElMessage.success('任务已开始执行，正在分析中...')
      row.status = '执行中'
      row.processedCount = 0
      loadData()
      if (refreshTimer) clearInterval(refreshTimer)
      refreshTimer = setInterval(async () => {
        await loadData()
        const current = tableData.value.find(i => i.id === row.id)
        if (current && current.status === '已完成') {
          clearInterval(refreshTimer)
          refreshTimer = null
          ElMessage.success(`任务「${row.taskName}」执行完成！共分析 ${current.totalCount} 条数据，正面 ${current.positiveCount} 条，中性 ${current.neutralCount} 条，负面 ${current.negativeCount} 条`)
        } else if (!current || current.status === '失败') {
          clearInterval(refreshTimer)
          refreshTimer = null
          if (current && current.status === '失败') {
            ElMessage.error('任务执行失败')
          }
        }
      }, 3000)
    } else {
      ElMessage.error(res.msg || '执行失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('执行失败')
    }
  }
}

/** 查看任务详情 */
const handleView = async (row) => {
  try {
    const res = await getSentimentTaskById(row.id)
    if (res.code === 200) {
      Object.assign(detailData, res.data)
      detailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
}

/** 删除任务 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除任务「${row.taskName}」吗？`, '提示', { type: 'warning' })
    const res = await deleteSentimentTask(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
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

/** 加载高校列表选项 */
const loadUniversities = async () => {
  try {
    const res = await getAllUniversities()
    if (res.code === 200) {
      universityOptions.value = res.data || []
    }
  } catch (e) {
    console.error('加载高校列表失败:', e)
  }
}

onMounted(() => {
  loadData()
  loadUniversities()
})

onBeforeUnmount(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})
</script>

<style scoped>
/* 页面容器 */
.sentiment-task-page {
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
/* 进度条单元格 */
.progress-cell {
  min-width: 120px;
}
/* 详情进度条 */
.detail-progress {
  margin-top: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}
.progress-label {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}
.form-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  margin-top: 4px;
}
</style>
