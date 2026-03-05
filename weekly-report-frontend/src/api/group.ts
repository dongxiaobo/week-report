import request from './request'

export interface EmailGroup {
  id?: number
  name: string
  sortOrder?: number
}

export function getGroupList() {
  return request.get<{ code: number; data: EmailGroup[] }>('/email-group/list')
}

export function saveGroup(group: EmailGroup) {
  return request.post<{ code: number; data: EmailGroup }>('/email-group/save', group)
}

export function deleteGroup(id: number) {
  return request.delete<{ code: number }>(`/email-group/${id}`)
}

