// src/api/notice.ts
import { http } from '@/http/http'

/** 公告 */
export interface INotice {
  id: number
  title: string
  content: string
  publisherId: number
  publisherName: string
  publisherDept: string
  publishTime: string
  status: string
  isTop: number
  viewCount: number
  createTime: string
  updateTime: string
}

/** 获取最新公告 */
export function getLatestNotices() {
  return http.get<INotice[]>('/notice/latest')
}

/** 获取公告分页 */
export function getNoticePage(query: { current?: number; pageSize?: number; keyword?: string }) {
  return http.get('/notice/page', query)
}
