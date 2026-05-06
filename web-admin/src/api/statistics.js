import request from './request'

export function getDashboardData() {
  return request.get('/statistics/dashboard')
}

export function exportHours(params) {
  return request.get('/statistics/export/hours', {
    params,
    responseType: 'blob'
  })
}