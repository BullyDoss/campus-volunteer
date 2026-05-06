import request from './request'

export function getMyEnrollments(params) {
  return request.get('/enrollment/my', { params })
}

export function enroll(activityId) {
  return request.post(`/enrollment/${activityId}`)
}

export function cancelEnrollment(id) {
  return request.put(`/enrollment/${id}/cancel`)
}