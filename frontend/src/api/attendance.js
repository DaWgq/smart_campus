import request from './request'

export function getAttendancePage(params) {
  return request.get('/attendance/page', { params })
}

export function saveAttendance(data) {
  return request.post('/attendance', data)
}

export function updateAttendance(data) {
  return request.put('/attendance', data)
}

export function deleteAttendance(id) {
  return request.delete(`/attendance/${id}`)
}
