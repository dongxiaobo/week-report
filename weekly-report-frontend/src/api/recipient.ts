import request from './request'

export interface EmailRecipient {
  id?: number
  name?: string
  email: string
  groupId?: number
  groupName?: string
  isDefault?: number
}

export function getRecipientList() {
  return request.get<{ code: number; data: EmailRecipient[] }>('/email-recipient/list')
}

export function getRecipientGroups() {
  return request.get<{ code: number; data: string[] }>('/email-recipient/groups')
}

export function saveRecipient(r: EmailRecipient) {
  return request.post<{ code: number; data: EmailRecipient }>('/email-recipient/save', r)
}

export function deleteRecipient(id: number) {
  return request.delete<{ code: number }>(`/email-recipient/${id}`)
}
