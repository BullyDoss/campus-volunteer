import request from './request'

export function getEnrollmentList(params) {
  return request.get('/enrollment/list', { params })
}

export function auditEnrollment(id, data) {
  return request.put(`/enrollment/${id}/audit`, data)
}