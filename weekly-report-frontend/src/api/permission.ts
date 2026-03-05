import request from './request'

export interface SysPermission {
  id: number
  parentId: number
  code: string
  name: string
  type: string
  sortOrder?: number
  children?: SysPermission[]
}

export function getPermissionTree() {
  return request.get<{ code: number; data: SysPermission[] }>('/system/permission/tree')
}

export function getPermissionList() {
  return request.get<{ code: number; data: SysPermission[] }>('/system/permission/list')
}
