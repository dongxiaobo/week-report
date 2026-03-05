import request from './request'

export interface SysRole {
  id?: number
  code: string
  name: string
  description?: string
  permissionIds?: number[]
}

export function getRoleList() {
  return request.get<{ code: number; data: SysRole[] }>('/system/role/list')
}

export function getRole(id: number) {
  return request.get<{ code: number; data: SysRole }>(`/system/role/${id}`)
}

export function saveRole(role: SysRole) {
  return request.post<{ code: number; data: SysRole }>('/system/role/save', role)
}

export function deleteRole(id: number) {
  return request.delete<{ code: number }>(`/system/role/${id}`)
}
