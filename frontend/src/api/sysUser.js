import request from './request'

export function getUserPage(params) {
  return request.get('/sys-user/page', { params })
}

export function getUserList() {
  return request.get('/sys-user/list')
}

export function getUserById(id) {
  return request.get(`/sys-user/${id}`)
}

export function saveUser(data) {
  return request.post('/sys-user', data)
}

export function updateUser(data) {
  return request.put('/sys-user', data)
}

export function deleteUser(id) {
  return request.delete(`/sys-user/${id}`)
}
