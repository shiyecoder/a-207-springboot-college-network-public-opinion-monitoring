<template>
  <!-- 预警规则管理页面 -->
  <div class="warning-rule-list-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="规则名称">
          <el-input v-model="queryParams.ruleName" placeholder="请输入规则名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="规则类型">
          <el-select v-model="queryParams.ruleType" placeholder="请选择规则类型" clearable style="min-width: 200px;">
            <el-option v-for="item in ruleTypeOptions" :key="item" :label="item" :value="item" />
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

    <!-- 表格 -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">预警规则列表</span>
          <div class="header-btns">
            <el-button type="success" @click="handleTrigger" :loading="triggerLoading">
              <el-icon><VideoPlay /></el-icon> 立即扫描
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增规则
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <el-table-column prop="ruleName" label="规则名称" />
        <el-table-column label="规则类型">
          <template #default="{ row }">
            <el-tag :type="getRuleTypeTag(row.ruleType)" size="small">{{ row.ruleType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="阈值" />
        <el-table-column prop="universityName" label="关联高校" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑预警规则' : '新增预警规则'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="formData.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" prop="ruleType">
          <el-select v-model="formData.ruleType" placeholder="请选择规则类型" style="width: 100%; min-width: 200px;">
            <el-option v-for="item in ruleTypeOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="阈值" prop="threshold">
          <el-input-number v-model="formData.threshold" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="关联高校">
          <el-select v-model="formData.universityId" placeholder="请选择关联高校" clearable style="width: 100%; min-width: 200px;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入规则描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
 * 预警规则管理页面
 * 提供预警规则的增删改查功能，支持关联高校
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, VideoPlay } from '@element-plus/icons-vue'
import { getWarningRuleList, addWarningRule, updateWarningRule, deleteWarningRule, getAllUniversities } from '@/api/system'
import request from '@/utils/request'
import { formatTime } from '@/utils/date'

// 规则类型选项
const ruleTypeOptions = ['敏感词触发', '负面比例', '热度阈值']

/** 根据规则类型返回tag类型 */
const getRuleTypeTag = (type) => {
  const map = {
    '敏感词触发': 'danger',
    '负面比例': 'warning',
    '热度阈值': ''
  }
  return map[type] || ''
}

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)

// 高校下拉列表
const universityList = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  ruleName: '',
  ruleType: ''
})

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  ruleName: '',
  ruleType: '',
  threshold: 0,
  universityId: undefined,
  description: '',
  status: 1
})

// 表单验证规则
const formRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  ruleType: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  threshold: [{ required: true, message: '请输入阈值', trigger: 'blur' }]
}

/** 加载预警规则列表 */
const loadList = async () => {
  loading.value = true
  try {
    const res = await getWarningRuleList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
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
  loadList()
}

/** 重置搜索 */
const resetSearch = () => {
  queryParams.ruleName = ''
  queryParams.ruleType = ''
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
  formData.ruleName = ''
  formData.ruleType = ''
  formData.threshold = 0
  formData.universityId = undefined
  formData.description = ''
  formData.status = 1
}

/** 新增规则 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑规则 */
const handleEdit = (row) => {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    ruleName: row.ruleName,
    ruleType: row.ruleType,
    threshold: row.threshold,
    universityId: row.universityId,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

/** 提交表单 */
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const api = isEdit.value ? updateWarningRule : addWarningRule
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

/** 删除规则 */
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除规则「${row.ruleName}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await deleteWarningRule(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  }).catch(() => {})
}

const triggerLoading = ref(false)

/** 手动触发预警规则扫描 */
const handleTrigger = async () => {
  triggerLoading.value = true
  try {
    const res = await request.post('/warning-rule/trigger')
    if (res.code === 200) {
      ElMessage.success('预警规则扫描完成，请到预警管理中查看结果')
    } else {
      ElMessage.error(res.msg || '扫描失败')
    }
  } catch (e) {
    ElMessage.error('扫描失败：' + (e.message || '未知错误'))
  } finally {
    triggerLoading.value = false
  }
}

onMounted(() => {
  loadList()
  loadUniversities()
})
</script>

<style scoped>
.warning-rule-list-page {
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
.header-btns {
  display: flex;
  gap: 10px;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
