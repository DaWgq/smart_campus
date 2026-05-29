// src/api/dashboard.ts
import { http } from '@/http/http'

/** 仪表盘统计数据 */
export interface IDashboardStats {
  studentCount: number
  teacherCount: number
  classCount: number
  courseCount: number
}

/** 性别分布 */
export interface IGenderItem {
  name: string
  value: number
}

/** 班级分布 */
export interface IClassItem {
  name: string
  value: number
}

/** 图表数据 */
export interface IDashboardCharts {
  genderData: IGenderItem[]
  classData: IClassItem[]
  courseData: { name: string; selected: number; max: number }[]
  attendTrend: { date: string; normal: number; late: number; absent: number; leave: number }[]
}

/** 获取仪表盘统计 */
export function getDashboardStats() {
  return http.get<IDashboardStats>('/dashboard/stats')
}

/** 获取仪表盘图表 */
export function getDashboardCharts() {
  return http.get<IDashboardCharts>('/dashboard/charts')
}
