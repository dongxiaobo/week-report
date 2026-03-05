import request from './request'

export function login(username: string, password: string) {
  return request.post<{ code: number; data: { user: any; token: string }; message: string }>('/auth/login', {
    username,
    password
  })
}
