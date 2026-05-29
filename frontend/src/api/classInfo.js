import request from './request'

export function getClassPage(params) {
  return request.get('/class-info/page', { params })
}

export function getClassList() {
  return request.get('/class-info/list')
}

export function getClassById(id) {
  return request.get(`/class-info/${id}`)
}

export function saveClass(data) {
  return request.post('/class-info', data)
}

export function updateClass(data) {
  return request.put('/class-info', data)
}

export function deleteClass(id) {
  return request.delete(`/class-info/${id}`)
}
