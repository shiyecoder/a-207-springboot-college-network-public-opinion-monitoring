<template>
  <!-- 舆情数据浏览页面 -->
  <div class="opinion-data-page">
    <!-- 搜索栏 -->
    <el-card shadow="hover" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 平台类型筛选 -->
        <el-form-item label="平台类型">
          <el-select v-model="queryParams.platformType" placeholder="请选择平台类型" clearable style="min-width: 200px;">
            <el-option label="微博" value="微博" />
            <el-option label="头条号" value="头条号" />
            <el-option label="微信公众号" value="微信公众号" />
            <el-option label="论坛" value="论坛" />
            <el-option label="新闻" value="新闻" />
          </el-select>
        </el-form-item>
        <!-- 情感属性筛选 -->
        <el-form-item label="情感属性">
          <el-select v-model="queryParams.sentiment" placeholder="请选择情感属性" clearable style="min-width: 200px;">
            <el-option label="正面" value="正面" />
            <el-option label="中性" value="中性" />
            <el-option label="负面" value="负面" />
          </el-select>
        </el-form-item>
        <!-- 关联高校筛选 -->
        <el-form-item label="关联高校">
          <el-select v-model="queryParams.universityId" placeholder="请选择高校" clearable style="min-width: 200px;">
            <el-option v-for="item in universityList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 敏感词筛选 -->
        <el-form-item label="敏感词">
          <el-select v-model="queryParams.sensitiveWord" placeholder="请选择敏感词" clearable filterable style="min-width: 200px;">
            <el-option v-for="item in sensitiveWordList" :key="item.id" :label="item.word" :value="item.word" />
          </el-select>
        </el-form-item>
        <!-- 关键词搜索 -->
        <el-form-item label="关键词">
          <el-input v-model="queryParams.keyword" placeholder="请输入关键词" clearable @keyup.enter="handleSearch" />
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

    <!-- 数据表格 -->
    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">舆情数据列表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%;">
        <!-- 标题列：最多显示30个字符 -->
        <el-table-column prop="title" label="标题" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.title && row.title.length > 30 ? row.title.substring(0, 30) + '...' : row.title }}
          </template>
        </el-table-column>
        <!-- 平台类型标签 -->
        <el-table-column prop="platformType" label="平台类型">
          <template #default="{ row }">
            <el-tag size="small" type="primary">{{ row.platformType }}</el-tag>
          </template>
        </el-table-column>
        <!-- 发布平台 -->
        <el-table-column prop="platform" label="发布平台" />
        <!-- 情感属性：正面绿色、中性蓝色、负面红色 -->
        <el-table-column prop="sentiment" label="情感属性">
          <template #default="{ row }">
            <el-tag
              size="small"
              :type="row.sentiment === '正面' ? 'success' : row.sentiment === '负面' ? 'danger' : ''"
            >
              {{ row.sentiment }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 发布人 -->
        <el-table-column prop="author" label="发布人" />
        <!-- 关联高校 -->
        <el-table-column prop="universityName" label="关联高校" />
        <!-- 阅读数 -->
        <el-table-column prop="readCount" label="阅读数" />
        <!-- 评论数 -->
        <el-table-column prop="commentCount" label="评论数" />
        <!-- 发布时间 -->
        <el-table-column label="发布时间">
          <template #default="{ row }">{{ formatTime(row.publishTime) }}</template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleDetail(row)">查看详情</el-button>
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="舆情数据详情" width="780px" destroy-on-close class="detail-dialog">
      <div class="detail-wrapper">
        <div class="detail-title-area">
          <h3 class="detail-main-title">{{ detailData.title }}</h3>
          <div class="detail-meta">
            <el-tag
              size="small"
              :type="detailData.sentiment === '正面' ? 'success' : detailData.sentiment === '负面' ? 'danger' : 'info'"
            >{{ detailData.sentiment }}</el-tag>
            <span class="meta-item">{{ detailData.platformType }}</span>
            <span class="meta-divider">|</span>
            <span class="meta-item">{{ detailData.author || '未知' }}</span>
            <span class="meta-divider">|</span>
            <span class="meta-item">{{ formatTime(detailData.publishTime) }}</span>
          </div>
        </div>

        <div class="detail-content-area">
          <div class="detail-content-text">{{ detailData.content || '暂无内容' }}</div>
        </div>

        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="发布平台">{{ detailData.platform || '-' }}</el-descriptions-item>
            <el-descriptions-item label="平台类型">{{ detailData.platformType || '-' }}</el-descriptions-item>
            <el-descriptions-item label="关联高校">{{ detailData.universityName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="来源地区">{{ detailData.area || '-' }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ formatTime(detailData.publishTime) }}</el-descriptions-item>
            <el-descriptions-item label="采集时间">{{ formatTime(detailData.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <div class="section-title">互动数据</div>
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-value">{{ detailData.readCount || 0 }}</div>
              <div class="stat-label">阅读数</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ detailData.commentCount || 0 }}</div>
              <div class="stat-label">评论数</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ detailData.likeCount || 0 }}</div>
              <div class="stat-label">点赞数</div>
            </div>
            <div class="stat-card">
              <div class="stat-value">{{ detailData.forwardCount || 0 }}</div>
              <div class="stat-label">转发数</div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">分析标签</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="情感属性">
              <el-tag
                size="small"
                :type="detailData.sentiment === '正面' ? 'success' : detailData.sentiment === '负面' ? 'danger' : 'info'"
              >{{ detailData.sentiment }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="情绪词">{{ detailData.emotionWord || '-' }}</el-descriptions-item>
            <el-descriptions-item label="关键词" :span="2">
              <div class="keywords-wrap">
                <el-tag
                  v-for="(kw, idx) in parseKeywords(detailData.keywords)"
                  :key="idx"
                  size="small"
                  type="info"
                  class="keyword-tag"
                >{{ kw }}</el-tag>
                <span v-if="!detailData.keywords">-</span>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-if="detailData.sourceUrl" class="detail-section">
          <div class="section-title">原文链接</div>
          <a :href="detailData.sourceUrl" target="_blank" class="link-text">{{ detailData.sourceUrl }}</a>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 舆情数据浏览页面
 * 提供舆情数据的条件搜索、列表展示、详情查看功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getOpinionDataList, getOpinionDataById } from '@/api/opinion'
import { getAllUniversities, getAllSensitiveWords } from '@/api/system'
import { formatTime } from '@/utils/date'

// 表格数据
const tableData = ref([])
const loading = ref(false)
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  platformType: undefined,
  sentiment: undefined,
  universityId: undefined,
  sensitiveWord: undefined,
  keyword: ''
})

// 高校下拉选项
const universityList = ref([])

// 敏感词下拉选项
const sensitiveWordList = ref([])

// 详情对话框
const detailVisible = ref(false)
const detailData = reactive({})

/** 加载舆情数据列表 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getOpinionDataList(queryParams)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载舆情数据失败:', error)
  } finally {
    loading.value = false
  }
}

/** 加载高校列表（下拉框用） */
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

/** 加载敏感词列表（下拉框用） */
const loadSensitiveWords = async () => {
  try {
    const res = await getAllSensitiveWords()
    if (res.code === 200) {
      sensitiveWordList.value = (res.data || []).filter(item => item.status === 1)
    }
  } catch (error) {
    console.error('加载敏感词列表失败:', error)
  }
}

/** 重置搜索条件 */
const resetSearch = () => {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.platformType = undefined
  queryParams.sentiment = undefined
  queryParams.universityId = undefined
  queryParams.sensitiveWord = undefined
  queryParams.keyword = ''
  loadData()
}

/** 解析关键词字符串为数组 */
const parseKeywords = (keywords) => {
  if (!keywords) return []
  return keywords.replace(/\([^)]*\)/g, '').split(/[,，、\s;；]+/).filter(w => w.trim().length > 0)
}

/** 查看详情 */
const handleDetail = async (row) => {
  try {
    const res = await getOpinionDataById(row.id)
    if (res.code === 200) {
      Object.assign(detailData, res.data)
      detailVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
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
  loadSensitiveWords()
})
</script>

<style scoped>
/* 页面容器 */
.opinion-data-page {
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
/* 详情弹窗 */
.detail-wrapper {
  max-height: 65vh;
  overflow-y: auto;
  padding: 0 4px;
}
.detail-title-area {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}
.detail-main-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 1.5;
  margin: 0 0 10px 0;
}
.detail-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #909399;
}
.meta-divider {
  color: #dcdfe6;
}
.detail-content-area {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
  border-left: 3px solid #409eff;
}
.detail-content-text {
  line-height: 1.8;
  color: #606266;
  font-size: 14px;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 180px;
  overflow-y: auto;
}
.detail-section {
  margin-bottom: 20px;
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
  padding-left: 8px;
  border-left: 3px solid #409eff;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}
.stat-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  transition: background 0.2s;
}
.stat-card:hover {
  background: #ecf5ff;
}
.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #409eff;
  margin-bottom: 4px;
}
.stat-label {
  font-size: 12px;
  color: #909399;
}
.keywords-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.keyword-tag {
  border-radius: 4px;
}
.link-text {
  color: #409eff;
  text-decoration: none;
  word-break: break-all;
  font-size: 13px;
}
.link-text:hover {
  text-decoration: underline;
}
</style>
