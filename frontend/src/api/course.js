import request from './request'

export function getCoursePage(params) {
  return request.get('/course/page', { params })
}

export function getCourseList() {
  return request.get('/course/list')
}

export function getCourseById(id) {
  return request.get(`/course/${id}`)
}

export function saveCourse(data) {
  return request.post('/course', data)
}

export function updateCourse(data) {
  return request.put('/course', data)
}

export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}
