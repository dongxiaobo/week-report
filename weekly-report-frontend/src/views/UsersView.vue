<template>
  <div class="users-page">
    <h1 class="page-title">用户管理</h1>
    <div class="toolbar">
      <input v-model="searchUsername" class="input search-input" placeholder="搜索用户名" @keyup.enter="load" />
      <button class="btn btn-ghost" @click="load">查询</button>
      <button class="btn btn-primary" @click="openEdit()">+ 新建用户</button>
    </div>
    <div class="table-wrap card">
      <table>
        <thead>
          <tr>
            <th>用户名</th>
            <th>姓名</th>
            <th>邮箱</th>
            <th>状态</th>
            <th>角色</th>
            <th width="140">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in list" :key="u.id">
            <td>{{ u.username }}</td>
            <td>{{ u.realName || '-' }}</td>
            <td>{{ u.email || '-' }}</td>
            <td>
              <span :class="['status', u.status === 1 ? 'status-ok' : 'status-off']">
                {{ u.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ (u.roles || []).map((r: any) => r.name).join('、') || '-' }}</td>
            <td>
              <button class="btn btn-ghost btn-sm" @click="openEdit(u)">编辑</button>
              <button class="btn btn-ghost btn-sm" style="color: var(--danger)" @click="doDelete(u.id!)">删除</button>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="6" style="text-align: center; color: var(--text-muted)">暂无用户</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal card">
        <h2 class="section-title">{{ editing?.id ? '编辑用户' : '新建用户' }}</h2>
        <form @submit.prevent="save">
          <div class="form-group">
            <label>用户名 *</label>
            <input v-model="form.username" class="input" required placeholder="登录用户名" :disabled="!!editing?.id" />
          </div>
          <div class="form-group" v-if="!editing?.id">
            <label>密码</label>
            <input v-model="form.password" class="input" type="password" placeholder="不填则默认 123456" />
          </div>
          <div class="form-group" v-if="editing?.id">
            <label>新密码</label>
            <input v-model="form.password" class="input" type="password" placeholder="不修改请留空" />
          </div>
          <div class="form-group">
            <label>姓名</label>
            <input v-model="form.realName" class="input" placeholder="真实姓名" />
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input v-model="form.email" class="input" type="email" placeholder="邮箱" />
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model.number="form.status" class="input">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
          </div>
          <div class="form-group">
            <label>角色</label>
            <div class="checkbox-group">
              <label v-for="r in roleList" :key="r.id" class="checkbox-label">
                <input type="checkbox" :value="r.id" v-model="form.roleIds" />
                {{ r.name }}
              </label>
            </div>
          </div>
          <div class="modal-actions">
            <button type="button" class="btn btn-ghost" @click="showModal = false">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUserList, saveUser, deleteUser, type SysUser } from '@/api/user'
import { getRoleList, type SysRole } from '@/api/role'

const list = ref<SysUser[]>([])
const roleList = ref<SysRole[]>([])
const searchUsername = ref('')
const showModal = ref(false)
const editing = ref<SysUser | null>(null)
const form = ref<SysUser & { roleIds?: number[] }>({
  username: '',
  password: '',
  realName: '',
  email: '',
  status: 1,
  roleIds: []
})

function openEdit(u?: SysUser) {
  editing.value = u || null
  if (u) {
    form.value = {
      id: u.id,
      username: u.username,
      password: '',
      realName: u.realName || '',
      email: u.email || '',
      status: u.status ?? 1,
      roleIds: (u.roles || []).map((r: any) => r.id) || []
    }
  } else {
    form.value = { username: '', password: '', realName: '', email: '', status: 1, roleIds: [] }
  }
  showModal.value = true
}

async function save() {
  try {
    const payload: any = {
      id: form.value.id,
      username: form.value.username,
      realName: form.value.realName || null,
      email: form.value.email || null,
      status: form.value.status,
      roleIds: form.value.roleIds || []
    }
    if (form.value.password) payload.password = form.value.password
    await saveUser(payload)
    showModal.value = false
    load()
  } catch (e: any) {
    alert(e?.message || '保存失败')
  }
}

async function doDelete(id: number) {
  if (!confirm('确定删除该用户？')) return
  try {
    await deleteUser(id)
    load()
  } catch (e: any) {
    alert(e?.message || '删除失败')
  }
}

async function load() {
  const res: any = await getUserList(searchUsername.value || undefined)
  list.value = res?.data || []
}

async function loadRoles() {
  const res: any = await getRoleList()
  roleList.value = res?.data || []
}

onMounted(() => {
  load()
  loadRoles()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1rem;
  align-items: center;
}
.search-input {
  width: 200px;
}
.status { font-size: 0.85rem; }
.status-ok { color: var(--accent); }
.status-off { color: var(--text-muted); }
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.modal {
  min-width: 400px;
  max-width: 90vw;
  max-height: 90vh;
  overflow-y: auto;
}
.modal .section-title {
  margin-bottom: 1rem;
}
.modal-actions {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 1rem;
}
.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem 1.5rem;
}
.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  font-weight: normal;
  cursor: pointer;
}
</style>
