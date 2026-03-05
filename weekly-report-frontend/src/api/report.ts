import request from './request'

export interface WeeklyReportInfo {
  id?: number
  projectId: number
  reportYear?: number
  reportWeek?: number
  content?: string
  projectName?: string
}

export function getReportList(year?: number, week?: number) {
  const params: Record<string, number> = {}
  if (year) params.year = year
  if (week) params.week = week
  return request.get<{ code: number; data: WeeklyReportInfo[] }>('/weekly-report/list', { params })
}

export function getReportByProject(projectId: number, year?: number, week?: number) {
  const params: Record<string, number> = {}
  if (year) params.year = year
  if (week) params.week = week
  return request.get<{ code: number; data: WeeklyReportInfo }>(`/weekly-report/project/${projectId}`, { params })
}

export function saveReport(info: WeeklyReportInfo) {
  return request.post<{ code: number; data: WeeklyReportInfo }>('/weekly-report/save', info)
}
