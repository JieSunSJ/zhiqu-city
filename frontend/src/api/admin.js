import request from './request'

export function getAdminDashboard() {
  return request.get('/admin/dashboard')
}

export function getAdminUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, { status })
}

export function getAdminPosts(params) {
  return request.get('/admin/posts', { params })
}

export function deleteAdminPost(id) {
  return request.delete(`/admin/posts/${id}`)
}

export function getAdminActivities(params) {
  return request.get('/admin/activities', { params })
}

export function updateActivityStatus(id, status) {
  return request.put(`/admin/activities/${id}/status`, { status })
}
