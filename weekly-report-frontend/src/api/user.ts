import request from './request'

export interface SysUser {
  id?: number
  username: string
  realName?: string
  email?: string
  status?: number
  roleIds?: number[]
  roles?: { id: number; code: string; name: string }[]
}

export function getUserList(username?: string) {
  return request.get<{ code: number; data: SysUser[] }>('/system/user/list', {
    params: username ? { username } : {}
  })
}

export function getUser(id: number) {
  return request.get<{ code: number; data: SysUser }>(`/system/user/${id}`)
}

export function saveUser(user: SysUser) {
  return request.post<{ code: number; data: SysUser }>('/system/user/save', user)
}

export function deleteUser(id: number) {
  return request.delete<{ code: number }>(`/system/user/${id}`)
}
