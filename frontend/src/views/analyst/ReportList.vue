<template>
  <!-- 舆情报告管理页面 -->
  <div class="report-list-page">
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
        <!-- 关联高校筛选 -->
        <el-form-item label="关联高校">
          <el-select v-model="queryParams.universityId" placeholder="请选择高校" clearable style="min-width: 200px;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="min-width: 200px;">
            <el-option label="草稿" value="草稿" />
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
          <span class="card-title">报告列表</span>
          <div class="header-btns">
            <el-button type="success" @click="handleGenerate">
              <el-icon><MagicStick /></el-icon> 生成报告
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增报告
            </el-button>
          </div>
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
        <!-- 关联高校 -->
        <el-table-column prop="universityName" label="关联高校" />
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
        <el-table-column label="操作" width="260">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button v-if="row.status === '草稿'" type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === '草稿'" type="warning" link size="small" @click="handlePublish(row)">发布</el-button>
            <el-button v-if="row.status === '已发布'" type="success" link size="small" @click="handlePush(row)">推送</el-button>
            <el-button v-if="row.status === '草稿'" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑报告对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑报告' : '新增报告'" width="750px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="报告标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入报告标题" />
        </el-form-item>
        <el-form-item label="报告类型" prop="reportType">
          <el-select v-model="formData.reportType" placeholder="请选择报告类型" style="width: 100%; min-width: 200px;">
            <el-option label="日报" value="日报" />
            <el-option label="周报" value="周报" />
            <el-option label="月报" value="月报" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联高校" prop="universityId">
          <el-select v-model="formData.universityId" placeholder="请选择高校" clearable style="width: 100%; min-width: 200px;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告内容" prop="content">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="12"
            placeholder="请输入报告内容"
            style="width: 100%;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 生成报告对话框 -->
    <el-dialog v-model="generateVisible" title="生成舆情报告" width="500px" destroy-on-close>
      <el-form ref="generateFormRef" :model="generateForm" :rules="generateRules" label-width="100px">
        <el-form-item label="关联高校" prop="universityId">
          <el-select v-model="generateForm.universityId" placeholder="请选择高校" style="width: 100%;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告类型" prop="reportType">
          <el-select v-model="generateForm.reportType" placeholder="请选择报告类型" style="width: 100%;">
            <el-option label="日报" value="日报" />
            <el-option label="周报" value="周报" />
            <el-option label="月报" value="月报" />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="generate-tip">
        <el-icon><InfoFilled /></el-icon>
        <span>系统将根据所选高校和类型对应的时间范围内的舆情数据，自动生成包含情感分析、平台分布、热门关键词、敏感词预警等内容的舆情报告。生成后为草稿状态，可进一步编辑。</span>
      </div>
      <template #footer>
        <el-button @click="generateVisible = false">取 消</el-button>
        <el-button type="success" @click="submitGenerate" :loading="generateLoading">生 成</el-button>
      </template>
    </el-dialog>

    <!-- 查看报告详情对话框 -->
    <el-dialog v-model="detailVisible" title="报告详情" width="750px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报告标题" :span="2">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="报告类型">
          <el-tag :type="reportTypeTag(detailData.reportType)" size="small">{{ detailData.reportType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ detailData.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联高校">{{ detailData.universityName }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ detailData.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ detailData.publishTime ? formatTime(detailData.publishTime) : '未发布' }}</el-descriptions-item>
        <el-descriptions-item label="推送时间" v-if="detailData.pushTime">{{ formatTime(detailData.pushTime) }}</el-descriptions-item>
        <el-descriptions-item label="报告内容" :span="2">
          <div class="detail-content">{{ detailData.content }}</div>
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
 * 舆情报告管理页面
 * 提供报告的搜索、新增、编辑、查看、删除、推送功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, MagicStick, InfoFilled } from '@element-plus/icons-vue'
import { getReportList, getReportById, addReport, updateReport, deleteReport, publishReport, pushReport, generateReport } from '@/api/opinion'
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
  reportType: undefined,
  universityId: undefined,
  status: undefined
})

// 高校下拉选项
const universityList = ref([])

// 新增/编辑对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  title: '',
  reportType: undefined,
  universityId: undefined,
  content: '',
  status: '草稿'
})

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '请输入报告标题', trigger: 'blur' }],
  reportType: [{ required: true, message: '请选择报告类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入报告内容', trigger: 'blur' }]
}

// 生成报告对话框
const generateVisible = ref(false)
const generateLoading = ref(false)
const generateFormRef = ref(null)
const generateForm = reactive({
  universityId: undefined,
  reportType: undefined
})
const generateRules = {
  universityId: [{ required: true, message: '请选择高校', trigger: 'change' }],
  reportType: [{ required: true, message: '请选择报告类型', trigger: 'change' }]
}

// 详情对话框
const detailVisible = ref(false)
const detailData = reactive({})

/** 报告类型标签样式 */
const reportTypeTag = (type) => {
  const map = { '日报': '', '周报': 'success', '月报': 'warning' }
  return map[type] || 'info'
}

/** 状态标签类型 */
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

/** 加载高校列表 */
const loadUniversities = async () => {
  try {
    const res = await getAllUniversities()
    if (res.code === 200) {
      universityList.value = res.data || []
    }
  } catch (error) {
    console.error('加载高校列表失败:', error)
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
  queryParams.universityId = undefined
  queryParams.status = undefined
  loadData()
}

/** 重置表单数据 */
const resetFormData = () => {
  formData.id = undefined
  formData.title = ''
  formData.reportType = undefined
  formData.universityId = undefined
  formData.content = ''
  formData.status = '草稿'
}

/** 新增报告 */
const handleAdd = () => {
  isEdit.value = false
  resetFormData()
  dialogVisible.value = true
}

/** 编辑报告 */
const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getReportById(row.id)
    if (res.code === 200) {
      const data = res.data
      formData.id = data.id
      formData.title = data.title
      formData.reportType = data.reportType
      formData.universityId = data.universityId
      formData.content = data.content
      formData.status = data.status
      dialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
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
    ElMessage.error('获取详情失败')
  }
}

/** 提交表单 */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const api = isEdit.value ? updateReport : addReport
    const res = await api({ ...formData })
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitLoading.value = false
  }
}

/** 打开生成报告对话框 */
const handleGenerate = () => {
  generateForm.universityId = undefined
  generateForm.reportType = undefined
  generateVisible.value = true
}

/** 提交生成报告 */
const submitGenerate = async () => {
  if (!generateFormRef.value) return
  await generateFormRef.value.validate()
  generateLoading.value = true
  try {
    const res = await generateReport({ ...generateForm })
    if (res.code === 200) {
      ElMessage.success('报告生成成功')
      generateVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg || '生成失败')
    }
  } catch (error) {
    ElMessage.error('生成报告失败')
  } finally {
    generateLoading.value = false
  }
}

/** 删除报告 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除报告「${row.title}」吗？`, '提示', { type: 'warning' })
    const res = await deleteReport(row.id)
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

/** 发布报告 — 草稿 → 已发布，所有角色可见 */
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要发布报告「${row.title}」吗？发布后将对校内主管可见，且不可再编辑。`,
      '确认发布', { type: 'warning', confirmButtonText: '确认发布' }
    )
    const res = await publishReport(row.id)
    if (res.code === 200) {
      ElMessage.success('报告已发布成功')
      loadData()
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发布失败')
    }
  }
}

/** 推送报告 — 已发布 → 已推送，记录推送操作 */
const handlePush = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要推送报告「${row.title}」吗？推送后将通知关联高校的主管人员。`,
      '确认推送', { type: 'warning', confirmButtonText: '确认推送' }
    )
    const res = await pushReport(row.id)
    if (res.code === 200) {
      ElMessage.success('报告已推送成功')
      loadData()
    } else {
      ElMessage.error(res.message || '推送失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('推送失败')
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

// 页面加载时初始化
onMounted(() => {
  loadData()
  loadUniversities()
})
</script>

<style scoped>
/* 页面容器 */
.report-list-page {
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
.header-btns {
  display: flex;
  gap: 10px;
}
/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
/* 生成报告提示 */
.generate-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 16px;
  background: #f0f9eb;
  border-radius: 6px;
  margin-top: 8px;
  color: #67c23a;
  font-size: 13px;
  line-height: 1.6;
}
.generate-tip .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
}
/* 详情内容 */
.detail-content {
  max-height: 400px;
  overflow-y: auto;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}
</style>
