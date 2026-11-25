<template>
  <!-- 舆情预警管理页面 -->
  <div class="warning-list-page">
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
        <!-- 关联高校筛选 -->
        <el-form-item label="关联高校">
          <el-select v-model="queryParams.universityId" placeholder="请选择高校" clearable style="min-width: 200px;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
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
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增预警
          </el-button>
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
        <!-- 关联高校 -->
        <el-table-column prop="universityName" label="关联高校" />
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
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑预警对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑预警' : '新增预警'" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="预警标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入预警标题" />
        </el-form-item>
        <el-form-item label="预警内容" prop="content">
          <el-input v-model="formData.content" type="textarea" :rows="4" placeholder="请输入预警内容" />
        </el-form-item>
        <el-form-item label="预警类型" prop="warningType">
          <el-select v-model="formData.warningType" placeholder="请选择预警类型" style="width: 100%; min-width: 200px;">
            <el-option label="敏感词触发" value="敏感词触发" />
            <el-option label="负面情绪异常" value="负面情绪异常" />
            <el-option label="热点异常增长" value="热点异常增长" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警级别" prop="warningLevel">
          <el-select v-model="formData.warningLevel" placeholder="请选择预警级别" style="width: 100%; min-width: 200px;">
            <el-option label="低" value="低" />
            <el-option label="中" value="中" />
            <el-option label="高" value="高" />
            <el-option label="紧急" value="紧急" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联高校" prop="universityId">
          <el-select v-model="formData.universityId" placeholder="请选择高校" clearable style="width: 100%; min-width: 200px;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%; min-width: 200px;">
            <el-option label="未处理" value="未处理" />
            <el-option label="已过期" value="已过期" />
            <el-option label="已阅" value="已阅" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已结案" value="已结案" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>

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
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 舆情预警管理页面
 * 提供预警的搜索、新增、编辑、查看、删除功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getWarningList, getWarningById, addWarning, updateWarning, deleteWarning } from '@/api/opinion'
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
  warningType: undefined,
  warningLevel: undefined,
  status: undefined,
  universityId: undefined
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
  content: '',
  warningType: undefined,
  warningLevel: undefined,
  universityId: undefined,
  status: '未处理'
})

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '请输入预警标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入预警内容', trigger: 'blur' }],
  warningType: [{ required: true, message: '请选择预警类型', trigger: 'change' }],
  warningLevel: [{ required: true, message: '请选择预警级别', trigger: 'change' }]
}

// 详情对话框
const detailVisible = ref(false)
const detailData = reactive({})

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
  queryParams.warningType = undefined
  queryParams.warningLevel = undefined
  queryParams.status = undefined
  queryParams.universityId = undefined
  loadData()
}

/** 重置表单数据 */
const resetFormData = () => {
  formData.id = undefined
  formData.title = ''
  formData.content = ''
  formData.warningType = undefined
  formData.warningLevel = undefined
  formData.universityId = undefined
  formData.status = '未处理'
}

/** 新增预警 */
const handleAdd = () => {
  isEdit.value = false
  resetFormData()
  dialogVisible.value = true
}

/** 编辑预警 */
const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const res = await getWarningById(row.id)
    if (res.code === 200) {
      const data = res.data
      formData.id = data.id
      formData.title = data.title
      formData.content = data.content
      formData.warningType = data.warningType
      formData.warningLevel = data.warningLevel
      formData.universityId = data.universityId
      formData.status = data.status
      dialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
  }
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
    ElMessage.error('获取详情失败')
  }
}

/** 提交表单 */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const api = isEdit.value ? updateWarning : addWarning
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

/** 删除预警 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除预警「${row.title}」吗？`, '提示', { type: 'warning' })
    const res = await deleteWarning(row.id)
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

// 页面加载时初始化
onMounted(() => {
  loadData()
  loadUniversities()
})
</script>

<style scoped>
/* 页面容器 */
.warning-list-page {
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
/* 详情内容 */
.detail-content {
  max-height: 400px;
  overflow-y: auto;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}
</style>
