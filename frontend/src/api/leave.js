import request from './request'

export function getLeavePage(params) {
  return request.get('/leave/page', { params })
}

export function saveLeave(data) {
  return request.post('/leave', data)
}

export function updateLeave(data) {
  return request.put('/leave', data)
}

export function auditLeave(data) {
  return request.put('/leave/audit', data)
}

export function deleteLeave(id) {
  return request.delete(`/leave/${id}`)
}
