import request from './request'

export function getScorePage(params) {
  return request.get('/score/page', { params })
}

export function saveScore(data) {
  return request.post('/score', data)
}

export function updateScore(data) {
  return request.put('/score', data)
}

export function deleteScore(id) {
  return request.delete(`/score/${id}`)
}
