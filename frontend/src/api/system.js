import request from '../utils/request'

// ==================== 用户管理 ====================
export function getUserList(params) { return request.get('/user/list', { params }) }
export function getUserById(id, roleKey) { return request.get(`/user/${id}`, { params: { roleKey } }) }
export function addUser(data) { return request.post('/user', data) }
export function updateUser(data) { return request.put('/user', data) }
export function deleteUser(id, roleKey) { return request.delete(`/user/${id}`, { params: { roleKey } }) }
export function resetPassword(data) { return request.put('/user/resetPassword', data) }
export function getUserCount() { return request.get('/user/count') }

// ==================== 菜单 ====================
export function getMenuTreeByRole(roleKey) { return request.get(`/menu/treeByRole/${roleKey}`) }

// ==================== 高校管理 ====================
export function getUniversityList(params) { return request.get('/university/list', { params }) }
export function getAllUniversities() { return request.get('/university/all') }
export function getUniversityById(id) { return request.get(`/university/${id}`) }
export function addUniversity(data) { return request.post('/university', data) }
export function updateUniversity(data) { return request.put('/university', data) }
export function deleteUniversity(id) { return request.delete(`/university/${id}`) }

// ==================== 敏感词管理 ====================
export function getSensitiveWordList(params) { return request.get('/sensitive/list', { params }) }
export function getAllSensitiveWords() { return request.get('/sensitive/all') }
export function addSensitiveWord(data) { return request.post('/sensitive', data) }
export function updateSensitiveWord(data) { return request.put('/sensitive', data) }
export function deleteSensitiveWord(id) { return request.delete(`/sensitive/${id}`) }
export function batchImportSensitiveWords(data) { return request.post('/sensitive/batch-import', data) }

// ==================== 预警规则管理 ====================
export function getWarningRuleList(params) { return request.get('/warning-rule/list', { params }) }
export function getAllWarningRules() { return request.get('/warning-rule/all') }
export function addWarningRule(data) { return request.post('/warning-rule', data) }
export function updateWarningRule(data) { return request.put('/warning-rule', data) }
export function deleteWarningRule(id) { return request.delete(`/warning-rule/${id}`) }

// ==================== 系统配置 ====================
export function getSysConfigList(params) { return request.get('/config/list', { params }) }
export function getAllSysConfigs() { return request.get('/config/all') }
export function addSysConfig(data) { return request.post('/config', data) }
export function updateSysConfig(data) { return request.put('/config', data) }
export function deleteSysConfig(id) { return request.delete(`/config/${id}`) }

// ==================== 操作日志 ====================
export function getSysLogList(params) { return request.get('/log/list', { params }) }

// ==================== 仪表盘 ====================
export function getAdminDashboard() { return request.get('/dashboard/admin') }
export function getAnalystDashboard() { return request.get('/dashboard/analyst') }
export function getSupervisorDashboard(universityId) { return request.get(`/dashboard/supervisor/${universityId}`) }

// ==================== 文件上传 ====================
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
