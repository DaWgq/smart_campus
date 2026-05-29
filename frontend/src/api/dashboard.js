import request from './request'

export function getDashboardStats() {
  return request.get('/dashboard/stats')
}

export function getDashboardCharts() {
  return request.get('/dashboard/charts')
}
