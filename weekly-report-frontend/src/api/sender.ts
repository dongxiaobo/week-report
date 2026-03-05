import request from './request'

export interface EmailSender {
  id?: number
  name?: string
  email: string
  groupId?: number
  groupName?: string
  password?: string
  isDefault?: number
}

export function getSenderList() {
  return request.get<{ code: number; data: EmailSender[] }>('/email-sender/list')
}

export function saveSender(sender: EmailSender) {
  return request.post<{ code: number; data: EmailSender }>('/email-sender/save', sender)
}

export function deleteSender(id: number) {
  return request.delete<{ code: number }>(`/email-sender/${id}`)
}

