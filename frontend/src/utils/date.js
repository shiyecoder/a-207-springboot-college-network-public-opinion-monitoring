/**
 * 全局时间格式化工具函数
 * 统一处理系统中所有时间的格式化显示
 */

/**
 * 格式化时间为指定格式
 * @param {string|Date|number} time - 时间值（字符串、Date对象或时间戳）
 * @param {string} format - 格式化模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return '-'
  
  let date
  if (typeof time === 'string') {
    // 处理各种字符串格式
    date = new Date(time.replace(/-/g, '/'))
  } else if (typeof time === 'number') {
    date = new Date(time)
  } else if (time instanceof Date) {
    date = time
  } else {
    return '-'
  }

  // 检查日期是否有效
  if (isNaN(date.getTime())) return '-'

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化为日期（不含时间）
 * @param {string|Date|number} time - 时间值
 * @returns {string} YYYY-MM-DD 格式的日期
 */
export function formatDate(time) {
  return formatTime(time, 'YYYY-MM-DD')
}

/**
 * 获取相对时间描述
 * @param {string|Date|number} time - 时间值
 * @returns {string} 如"刚刚"、"5分钟前"、"2小时前"等
 */
export function timeAgo(time) {
  if (!time) return '-'
  const date = new Date(typeof time === 'string' ? time.replace(/-/g, '/') : time)
  const now = new Date()
  const diff = (now.getTime() - date.getTime()) / 1000

  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  if (diff < 2592000) return Math.floor(diff / 86400) + '天前'
  if (diff < 31536000) return Math.floor(diff / 2592000) + '个月前'
  return Math.floor(diff / 31536000) + '年前'
}
