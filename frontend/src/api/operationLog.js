import request from './request'

export function getLogPage(params) {
  return request.get('/operation-log/page', { params })
}
