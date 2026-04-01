import request from '@/utils/request'

/**
 * 获取仪表盘统计数据
 * @param {string} date - 日期（格式：yyyy-MM-dd），不传则查询今日数据
 * @returns {Promise} 返回统计数据
 */
export function getDashboardStatistics(date) {
  return request({
    url: '/dashboard',
    method: 'get',
    params: { date }
  })
}

/**
 * 获取今日仪表盘统计数据
 * @returns {Promise} 返回今日统计数据
 */
export function getDashboardTodayStatistics() {
  return getDashboardStatistics()
}