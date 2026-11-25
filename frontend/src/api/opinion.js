import request from '../utils/request'

/**
 * 舆情业务相关API接口
 * 包含舆情数据、预警、报告、热点事件、情感分析等功能
 */

// ==================== 舆情数据 ====================
/** 获取舆情数据列表 */
export function getOpinionDataList(params) { return request.get('/opinion/data/list', { params }) }
/** 获取舆情数据详情 */
export function getOpinionDataById(id) { return request.get(`/opinion/data/${id}`) }
/** 新增舆情数据 */
export function addOpinionData(data) { return request.post('/opinion/data', data) }
/** 修改舆情数据 */
export function updateOpinionData(data) { return request.put('/opinion/data', data) }
/** 删除舆情数据 */
export function deleteOpinionData(id) { return request.delete(`/opinion/data/${id}`) }

// ==================== 舆情统计 ====================
export function getStatistics(universityId) { return request.get('/opinion/data/statistics', { params: { universityId } }) }
export function getSentimentDistribution(universityId) { return request.get('/opinion/data/sentiment-distribution', { params: { universityId } }) }
export function getPlatformDistribution(universityId) { return request.get('/opinion/data/platform-distribution', { params: { universityId } }) }
export function getUniversityDistribution() { return request.get('/opinion/data/university-distribution') }
export function getDateTrend(universityId) { return request.get('/opinion/data/date-trend', { params: { universityId } }) }
export function getSentimentByUniversity() { return request.get('/opinion/data/sentiment-by-university') }
export function getEmotionDistribution(universityId) { return request.get('/opinion/data/emotion-distribution', { params: { universityId } }) }
export function getAreaDistribution(universityId) { return request.get('/opinion/data/area-distribution', { params: { universityId } }) }
export function getKeywordsTop(limit = 20, universityId) { return request.get('/opinion/data/keywords-top', { params: { limit, universityId } }) }
/** 获取指定高校下的平台列表（仅有数据的平台） */
export function getPlatformsByUniversity(universityId) { return request.get('/opinion/data/platforms', { params: { universityId } }) }

// ==================== 舆情预警 ====================
/** 获取预警列表 */
export function getWarningList(params) { return request.get('/warning/list', { params }) }
/** 获取预警详情 */
export function getWarningById(id) { return request.get(`/warning/${id}`) }
/** 新增预警 */
export function addWarning(data) { return request.post('/warning', data) }
/** 修改预警（状态更新、处理结果等） */
export function updateWarning(data) { return request.put('/warning', data) }
/** 删除预警 */
export function deleteWarning(id) { return request.delete(`/warning/${id}`) }
/** 获取待处理预警数量 */
export function getPendingWarningCount() { return request.get('/warning/pending-count') }

// ==================== 舆情报告 ====================
/** 获取报告列表 */
export function getReportList(params) { return request.get('/report/list', { params }) }
/** 获取报告详情 */
export function getReportById(id) { return request.get(`/report/${id}`) }
/** 新增报告 */
export function addReport(data) { return request.post('/report', data) }
/** 修改报告 */
export function updateReport(data) { return request.put('/report', data) }
/** 删除报告 */
export function deleteReport(id) { return request.delete(`/report/${id}`) }
/** 发布报告 */
export function publishReport(id) { return request.post(`/report/publish/${id}`) }
/** 推送报告 */
export function pushReport(id) { return request.post(`/report/push/${id}`) }
/** 自动生成舆情报告 */
export function generateReport(data) { return request.post('/report/generate', data) }

// ==================== 热点事件 ====================
/** 获取热点事件列表 */
export function getHotEventList(params) { return request.get('/hot-event/list', { params }) }
/** 获取热点事件详情 */
export function getHotEventById(id) { return request.get(`/hot-event/${id}`) }
/** 新增热点事件 */
export function addHotEvent(data) { return request.post('/hot-event', data) }
/** 修改热点事件 */
export function updateHotEvent(data) { return request.put('/hot-event', data) }
/** 删除热点事件 */
export function deleteHotEvent(id) { return request.delete(`/hot-event/${id}`) }

// ==================== 情感分析任务 ====================
/** 获取情感分析任务列表 */
export function getSentimentTaskList(params) { return request.get('/sentiment/task/list', { params }) }
/** 获取任务详情 */
export function getSentimentTaskById(id) { return request.get(`/sentiment/task/${id}`) }
/** 新增任务 */
export function addSentimentTask(data) { return request.post('/sentiment/task', data) }
/** 修改任务 */
export function updateSentimentTask(data) { return request.put('/sentiment/task', data) }
/** 删除任务 */
export function deleteSentimentTask(id) { return request.delete(`/sentiment/task/${id}`) }
/** 执行任务 */
export function executeSentimentTask(id) { return request.post(`/sentiment/task/execute/${id}`) }
