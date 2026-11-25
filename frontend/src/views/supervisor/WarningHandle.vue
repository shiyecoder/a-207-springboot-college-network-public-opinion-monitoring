<template>
  <!-- 校内主管人员舆情预警处理页面 -->
  <div class="warning-handle-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 预警类型筛选 -->
        <el-form-item label="预警类型">
          <el-select v-model="queryParams.warningType" placeholder="请选择预警类型" clearable style="min-width: 200px;">
            <el-option label="敏感词触发" value="敏感词触发" />
            <el-option label="负面情绪异常" value="负面情绪异常" />
            <el-option label="热点异常增长" value="热点异常增长" />
          </el-select>
        </el-form-item>
        <!-- 预警级别筛选 -->
        <el-form-item label="预警级别">
          <el-select v-model="queryParams.warningLevel" placeholder="请选择预警级别" clearable style="min-width: 200px;">
            <el-option label="低" value="低" />
            <el-option label="中" value="中" />
            <el-option label="高" value="高" />
            <el-option label="紧急" value="紧急" />
          </el-select>
        </el-form-item>
        <!-- 状态筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="min-width: 200px;">
            <el-option label="未处理" value="未处理" />
            <el-option label="已过期" value="已过期" />
            <el-option label="已阅" value="已阅" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已结案" value="已结案" />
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
          <span class="card-title">预警列表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <!-- 预警标题 -->
        <el-table-column prop="title" label="预警标题" show-overflow-tooltip />
        <!-- 预警类型标签 -->
        <el-table-column prop="warningType" label="预警类型">
          <template #default="{ row }">
            <el-tag size="small">{{ row.warningType }}</el-tag>
          </template>
        </el-table-column>
        <!-- 预警级别标签：紧急-红色、高-珊瑚色、中-蓝色、低-绿色 -->
        <el-table-column prop="warningLevel" label="预警级别">
          <template #default="{ row }">
            <el-tag :color="levelColor(row.warningLevel)" size="small" style="color: #fff; border: none;">
              {{ row.warningLevel }}
            </el-tag>
          </template>
        </el-table-column>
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
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="primary" link size="small" @click="handleProcess(row)">处理</el-button>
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

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="预警详情" width="650px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预警标题" :span="2">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="预警类型">
          <el-tag size="small">{{ detailData.warningType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警级别">
          <el-tag :color="levelColor(detailData.warningLevel)" size="small" style="color: #fff; border: none;">
            {{ detailData.warningLevel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联高校">{{ detailData.universityName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ detailData.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="预警内容" :span="2">
          <div class="detail-content">{{ detailData.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item v-if="detailData.handleResult" label="处理结果" :span="2">
          <div class="detail-content">{{ detailData.handleResult }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>

    <!-- 预警处理对话框 -->
    <el-dialog v-model="processVisible" title="预警处理" width="650px" destroy-on-close>
      <!-- 预警基本信息展示 -->
      <el-descriptions :column="2" border class="process-info">
        <el-descriptions-item label="预警标题" :span="2">{{ processData.title }}</el-descriptions-item>
        <el-descriptions-item label="预警类型">
          <el-tag size="small">{{ processData.warningType }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警级别">
          <el-tag :color="levelColor(processData.warningLevel)" size="small" style="color: #fff; border: none;">
            {{ processData.warningLevel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警内容" :span="2">
          <div class="detail-content">{{ processData.content }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 处理表单 -->
      <el-divider content-position="left">处理操作</el-divider>
      <el-form ref="processFormRef" :model="processForm" :rules="processRules" label-width="100px">
        <!-- 处理状态 -->
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="processForm.status" placeholder="请选择处理状态" style="width: 100%; min-width: 200px;">
            <el-option label="已阅" value="已阅" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已结案" value="已结案" />
          </el-select>
        </el-form-item>
        <!-- 处理结果 -->
        <el-form-item label="处理结果" prop="handleResult">
          <el-input v-model="processForm.handleResult" type="textarea" :rows="4" placeholder="请输入处理结果说明" />
        </el-form-item>
        <!-- 附件上传 -->
        <el-form-item label="附件上传">
          <el-upload
            ref="uploadRef"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :file-list="fileList"
            :limit="5"
          >
            <el-button type="primary" size="small">
              <el-icon><Upload /></el-icon> 选择文件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">支持常见文件格式，单个文件不超过10MB，最多上传5个</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitProcess" :loading="submitLoading">提 交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 校内主管人员舆情预警处理页面
 * 支持查看本校预警和进行处理操作（状态更新、填写处理结果、上传附件）
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Upload } from '@element-plus/icons-vue'
import { getWarningList, getWarningById, updateWarning } from '@/api/opinion'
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
  warningType: undefined,
  warningLevel: undefined,
  status: undefined,
  universityId: userStore.universityId
})

// 查看详情对话框
const detailVisible = ref(false)
const detailData = reactive({})

// 处理对话框
const processVisible = ref(false)
const processData = reactive({})
const processFormRef = ref(null)
const submitLoading = ref(false)
const uploadRef = ref(null)
const fileList = ref([])

// 处理表单
const processForm = reactive({
  id: undefined,
  status: undefined,
  handleResult: '',
  attachment: ''
})

// 处理表单验证规则
const processRules = {
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
  handleResult: [{ required: true, message: '请输入处理结果', trigger: 'blur' }]
}

// 文件上传请求头（携带token）
const uploadHeaders = reactive({
  Authorization: userStore.token ? `Bearer ${userStore.token}` : ''
})

/** 预警级别对应颜色 */
const levelColor = (level) => {
  const map = {
    '紧急': '#dc3545',
    '高': '#E8675A',
    '中': '#1B65B9',
    '低': '#28a745'
  }
  return map[level] || '#909399'
}

/** 状态标签类型 */
const statusTagType = (status) => {
  const map = {
    '未处理': 'danger',
    '已过期': 'info',
    '已阅': 'warning',
    '处理中': '',
    '已结案': 'success'
  }
  return map[status] || 'info'
}

/** 加载预警列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getWarningList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载预警列表失败:', error)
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
  queryParams.warningType = undefined
  queryParams.warningLevel = undefined
  queryParams.status = undefined
  // 始终保留本校过滤条件
  queryParams.universityId = userStore.universityId
  loadData()
}

/** 查看预警详情 */
const handleView = async (row) => {
  try {
    const res = await getWarningById(row.id)
    if (res.code === 200) {
      Object.assign(detailData, res.data)
      detailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取预警详情失败')
  }
}

/** 打开处理对话框 */
const handleProcess = async (row) => {
  try {
    const res = await getWarningById(row.id)
    if (res.code === 200) {
      Object.assign(processData, res.data)
      // 初始化处理表单
      processForm.id = res.data.id
      processForm.status = res.data.status === '未处理' ? undefined : res.data.status
      processForm.handleResult = res.data.handleResult || ''
      processForm.attachment = res.data.attachment || ''
      fileList.value = []
      processVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取预警详情失败')
  }
}

/** 文件上传前校验 */
const beforeUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('上传文件大小不能超过 10MB')
  }
  return isLt10M
}

/** 文件上传成功回调 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    // 拼接附件路径（多个用逗号分隔）
    const url = response.data || response.url || ''
    if (url) {
      processForm.attachment = processForm.attachment ? processForm.attachment + ',' + url : url
    }
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(response.msg || '文件上传失败')
  }
}

/** 文件上传失败回调 */
const handleUploadError = () => {
  ElMessage.error('文件上传失败')
}

/** 提交处理结果 */
const submitProcess = async () => {
  if (!processFormRef.value) return
  await processFormRef.value.validate()
  submitLoading.value = true
  try {
    const submitData = {
      id: processForm.id,
      status: processForm.status,
      handleResult: processForm.handleResult,
      attachment: processForm.attachment
    }
    const res = await updateWarning(submitData)
    if (res.code === 200) {
      ElMessage.success('处理成功')
      processVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg || '处理失败')
    }
  } catch (error) {
    ElMessage.error('处理失败')
  } finally {
    submitLoading.value = false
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
.warning-handle-page {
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
  max-height: 400px;
  overflow-y: auto;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}
/* 处理对话框中的信息描述区域 */
.process-info {
  margin-bottom: 8px;
}
</style>
