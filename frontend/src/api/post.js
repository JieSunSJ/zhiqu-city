import request from './request'

export function getPostList(params) {
  return request.get('/posts', { params })
}

export function getPostDetail(id) {
  return request.get(`/posts/${id}`)
}

export function createPost(data) {
  return request.post('/posts', data)
}

/** 切换点赞 */
export function toggleLike(id) {
  return request.post(`/posts/${id}/like`)
}

/** 评论列表 */
export function getComments(id, params) {
  return request.get(`/posts/${id}/comments`, { params })
}

/** 发表评论 */
export function addComment(id, content) {
  return request.post(`/posts/${id}/comments`, { content })
}

/** 删除评论 */
export function deleteComment(id) {
  return request.delete(`/comments/${id}`)
}
