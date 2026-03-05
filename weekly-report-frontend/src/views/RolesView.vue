<template>
  <div class="roles-page">
    <h1 class="page-title">角色管理</h1>
    <div class="toolbar">
      <button class="btn btn-primary" @click="openEdit()">+ 新建角色</button>
    </div>
    <div class="table-wrap card">
      <table>
        <thead>
          <tr>
            <th>角色编码</th>
            <th>角色名称</th>
            <th>描述</th>
            <th width="140">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in list" :key="r.id">
            <td>{{ r.code }}</td>
            <td>{{ r.name }}</td>
            <td>{{ r.description || '-' }}</td>
            <td>
              <button class="btn btn-ghost btn-sm" @click="openEdit(r)">编辑</button>
              <button class="btn btn-ghost btn-sm" style="color: var(--danger)" @click="doDelete(r.id!)">删除</button>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="4" style="text-align: center; color: var(--text-muted)">暂无角色</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal card">
        <h2 class="section-title">{{ editing?.id ? '编辑角色' : '新建角色' }}</h2>
        <form @submit.prevent="save">
          <div class="form-group">
            <label>角色编码 *</label>
            <input v-model="form.code" class="input" required placeholder="如 admin、user" :disabled="!!editing?.id" />
          </div>
          <div class="form-group">
            <label>角色名称 *</label>
            <input v-model="form.name" class="input" required placeholder="显示名称" />
          </div>
          <div class="form-group">
            <label>描述</label>
            <input v-model="form.description" class="input" placeholder="角色说明" />
          </div>
          <div class="form-group">
            <label>权限</label>
            <div class="permission-tree">
              <template v-for="p in permissionTree" :key="p.id">
                <div class="perm-node">
                  <label class="checkbox-label">
                    <input type="checkbox" :value="p.id" v-model="form.permissionIds" />
                    {{ p.name }} <span class="perm-code">({{ p.code }})</span>
                  </label>
                </div>
                <div v-if="p.children?.length" class="perm-children">
                  <label v-for="c in p.children" :key="c.id" class="checkbox-label perm-child">
                    <input type="checkbox" :value="c.id" v-model="form.permissionIds" />
                    {{ c.name }} <span class="perm-code">({{ c.code }})</span>
                  </label>
                </div>
              </template>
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
import { getRoleList, saveRole, deleteRole, type SysRole } from '@/api/role'
import { getPermissionTree, type SysPermission } from '@/api/permission'

const list = ref<SysRole[]>([])
const permissionTree = ref<SysPermission[]>([])
const showModal = ref(false)
const editing = ref<SysRole | null>(null)
const form = ref<SysRole>({ code: '', name: '', description: '', permissionIds: [] })

function openEdit(r?: SysRole) {
  editing.value = r || null
  if (r) {
    form.value = {
      id: r.id,
      code: r.code,
      name: r.name,
      description: r.description || '',
      permissionIds: r.permissionIds ? [...r.permissionIds] : []
    }
  } else {
    form.value = { code: '', name: '', description: '', permissionIds: [] }
  }
  showModal.value = true
}

async function save() {
  try {
    await saveRole(form.value)
    showModal.value = false
    load()
  } catch (e: any) {
    alert(e?.message || '保存失败')
  }
}

async function doDelete(id: number) {
  if (!confirm('确定删除该角色？')) return
  try {
    await deleteRole(id)
    load()
  } catch (e: any) {
    alert(e?.message || '删除失败')
  }
}

async function load() {
  const res: any = await getRoleList()
  list.value = res?.data || []
}

async function loadPermissions() {
  const res: any = await getPermissionTree()
  permissionTree.value = res?.data || []
}

onMounted(() => {
  load()
  loadPermissions()
})
</script>

<style scoped>
.toolbar {
  margin-bottom: 1rem;
}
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
  min-width: 420px;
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
.permission-tree {
  max-height: 280px;
  overflow-y: auto;
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 0.75rem;
}
.perm-node {
  margin-bottom: 0.25rem;
}
.perm-children {
  padding-left: 1.25rem;
  margin-bottom: 0.5rem;
}
.perm-child {
  display: block;
  margin: 0.25rem 0;
}
.checkbox-label {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  font-weight: normal;
  cursor: pointer;
}
.perm-code {
  font-size: 0.8rem;
  color: var(--text-muted);
}
</style>
