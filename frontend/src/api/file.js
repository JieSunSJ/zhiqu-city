import request from './request'

/**
 * 上传图片到 OSS，返回 { url }
 * @param file 文件
 * @param folder 可选目录，如 posts / activities
 */
export function uploadFile(file, folder) {
  const formData = new FormData()
  formData.append('file', file)
  if (folder) {
    formData.append('folder', folder)
  }
  return request.post('/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 60000
  })
}
