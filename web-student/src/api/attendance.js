import request from './request'

export function getMyAttendances(params) {
  return request.get('/attendance/my', { params })
}

export function getQrCode(activityId) {
  return request.get(`/attendance/qrcode/${activityId}`)
}

export function signIn(data) {
  return request.post('/attendance/signin', data)
}

export function signOut(data) {
  return request.post('/attendance/signout', data)
}