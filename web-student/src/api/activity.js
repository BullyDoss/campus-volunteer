import request from './request'

export function getActivityList(params) {
  return request.get('/activity/list', { params })
}

export function getActivityDetail(id) {
  return request.get(`/activity/${id}`)
}

export function createActivity(data) {
  return request.post('/activity', data)
}

export function publishActivity(id) {
  return request.put(`/activity/${id}/publish`)
}