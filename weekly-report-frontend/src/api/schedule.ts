import request from './request'

export interface ScheduleTask {
  id?: number
  taskName: string
  cronExpression: string
   senderId?: number
  recipientIds?: string
  subject?: string
  content?: string
  enabled?: number
}

export function getScheduleList() {
  return request.get<{ code: number; data: ScheduleTask[] }>('/schedule-task/list')
}

export function saveSchedule(task: ScheduleTask) {
  return request.post<{ code: number; data: ScheduleTask }>('/schedule-task/save', task)
}

export function deleteSchedule(id: number) {
  return request.delete<{ code: number }>(`/schedule-task/${id}`)
}
