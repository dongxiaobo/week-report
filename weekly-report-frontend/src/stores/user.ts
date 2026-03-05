import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface User {
  id: number
  username: string
  realName?: string
  email?: string
  status?: number
}

export interface Role {
  id: number
  code: string
  name: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const user = ref<User | null>(null)
  const roles = ref<Role[]>([])
  const permissions = ref<string[]>([])

  function setAuth(t: string, u: User, r: Role[] = [], p: string[] = []) {
    token.value = t
    user.value = u
    roles.value = r
    permissions.value = p
    localStorage.setItem('token', t)
    localStorage.setItem('user', JSON.stringify(u))
    localStorage.setItem('roles', JSON.stringify(r))
    localStorage.setItem('permissions', JSON.stringify(p))
  }

  function loadFromStorage() {
    const u = localStorage.getItem('user')
    if (u) user.value = JSON.parse(u)
    const r = localStorage.getItem('roles')
    if (r) roles.value = JSON.parse(r)
    const p = localStorage.getItem('permissions')
    if (p) permissions.value = JSON.parse(p)
  }

  function hasPermission(code: string): boolean {
    return permissions.value.includes(code) || permissions.value.includes('*')
  }

  function logout() {
    token.value = null
    user.value = null
    roles.value = []
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('roles')
    localStorage.removeItem('permissions')
  }

  loadFromStorage()
  return { token, user, roles, permissions, setAuth, hasPermission, logout }
})
