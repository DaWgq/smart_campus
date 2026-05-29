import request from './request'

export function getNoticePage(params) {
  return request.get('/notice/page', { params })
}

export function getNoticeLatest() {
  return request.get('/notice/latest')
}

export function saveNotice(data) {
  return request.post('/notice', data)
}

export function updateNotice(data) {
  return request.put('/notice', data)
}

export function deleteNotice(id) {
  return request.delete(`/notice/${id}`)
}
