import request from './request'

export function getRolePage(params) {
  return request.get('/sys-role/page', { params })
}

export function getRoleList() {
  return request.get('/sys-role/list')
}

export function getRoleById(id) {
  return request.get(`/sys-role/${id}`)
}

export function saveRole(data) {
  return request.post('/sys-role', data)
}

export function updateRole(data) {
  return request.put('/sys-role', data)
}

export function deleteRole(id) {
  return request.delete(`/sys-role/${id}`)
}
