import request from './request'

export interface Project {
  id?: number
  name: string
  code?: string
  description?: string
}

export function getProjectList() {
  return request.get<{ code: number; data: Project[] }>('/project/list')
}

export function getProject(id: number) {
  return request.get<{ code: number; data: Project }>(`/project/${id}`)
}

export function saveProject(project: Project) {
  return request.post<{ code: number; data: Project }>('/project/save', project)
}

export function deleteProject(id: number) {
  return request.delete<{ code: number }>(`/project/${id}`)
}
