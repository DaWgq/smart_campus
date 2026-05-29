import request from './request'

export function getStudentPage(params) {
  return request.get('/student/page', { params })
}

export function getStudentList() {
  return request.get('/student/list')
}

export function getStudentById(id) {
  return request.get(`/student/${id}`)
}

export function saveStudent(data) {
  return request.post('/student', data)
}

export function updateStudent(data) {
  return request.put('/student', data)
}

export function deleteStudent(id) {
  return request.delete(`/student/${id}`)
}
