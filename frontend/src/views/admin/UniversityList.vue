<template>
  <!-- 高校管理页面 -->
  <div class="university-list-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="高校名称">
          <el-input v-model="queryParams.name" placeholder="请输入高校名称" clearable @keyup.enter="handleSearch" />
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

    <!-- 表格 -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">高校列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增高校
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <el-table-column prop="name" label="高校名称" />
        <el-table-column prop="code" label="高校编码" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="Logo">
          <template #default="{ row }">
            <el-image
              v-if="row.logo"
              :src="resolveLogoUrl(row.logo)"
              style="width: 40px; height: 40px; border-radius: 4px;"
              fit="cover"
              :preview-src-list="[resolveLogoUrl(row.logo)]"
              preview-teleported
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="150">
          <template #default="{ row }">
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑高校' : '新增高校'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="高校名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入高校名称" />
        </el-form-item>
        <el-form-item label="高校编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入高校编码" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述信息" />
        </el-form-item>
        <el-form-item label="Logo">
          <el-upload
            class="logo-uploader"
            action="/api/file/upload"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleLogoSuccess"
          >
            <img v-if="formData.logo" :src="resolveLogoUrl(formData.logo)" class="logo-preview" />
            <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 高校管理页面
 * 提供高校的增删改查功能，支持Logo上传
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getUniversityList, addUniversity, updateUniversity, deleteUniversity } from '@/api/system'
import { formatTime } from '@/utils/date'

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: ''
})

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  name: '',
  code: '',
  description: '',
  logo: ''
})

// 上传请求头
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + (localStorage.getItem('token') || '')
}))

const resolveLogoUrl = (logo) => {
  if (!logo) return ''
  if (logo.startsWith('http://') || logo.startsWith('https://') || logo.startsWith('/api/file/download/')) {
    return logo
  }
  return `/api/file/download/${logo}`
}

// 表单验证规则
const formRules = {
  name: [{ required: true, message: '请输入高校名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入高校编码', trigger: 'blur' }]
}

/** 加载高校列表 */
const loadList = async () => {
  loading.value = true
  try {
    const res = await getUniversityList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  loadList()
}

/** 重置搜索 */
const resetSearch = () => {
  queryParams.name = ''
  queryParams.pageNum = 1
  loadList()
}

/** 分页大小改变 */
const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  loadList()
}

/** 当前页改变 */
const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadList()
}

/** 重置表单 */
const resetForm = () => {
  formData.id = undefined
  formData.name = ''
  formData.code = ''
  formData.description = ''
  formData.logo = ''
}

/** 新增高校 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑高校 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    name: row.name,
    code: row.code,
    description: row.description,
    logo: row.logo
  })
  dialogVisible.value = true
}

/** Logo上传成功回调 */
const handleLogoSuccess = (response) => {
  if (response.code === 200) {
    formData.logo = response.data
    ElMessage.success('Logo上传成功')
  } else {
    ElMessage.error('Logo上传失败')
  }
}

/** 提交表单 */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const api = isEdit.value ? updateUniversity : addUniversity
    const res = await api(formData)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadList()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } finally {
    submitLoading.value = false
  }
}

/** 删除高校 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除高校「${row.name}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteUniversity(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.university-list-page {
  padding: 20px;
}
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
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
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
/* Logo上传样式 */
.logo-uploader {
  display: inline-block;
}
.logo-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.3s;
}
.logo-uploader :deep(.el-upload):hover {
  border-color: #1B65B9;
}
.logo-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
}
.logo-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
