import request from './request'

export function getActivityList(params) {
  return request.get('/activities', { params })
}

export function getActivityDetail(id) {
  return request.get(`/activities/${id}`)
}

export function createActivity(data) {
  return request.post('/activities', data)
}

export function joinActivity(id) {
  return request.post(`/activities/${id}/join`)
}

export function cancelJoinActivity(id) {
  return request.post(`/activities/${id}/cancel`)
}