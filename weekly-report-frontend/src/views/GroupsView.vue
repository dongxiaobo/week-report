<template>
  <div class="groups-page">
    <h1 class="page-title">组别管理</h1>
    <div class="toolbar">
      <button class="btn btn-primary" @click="openEdit()">+ 新增组别</button>
    </div>
    <div class="table-wrap card">
      <table>
        <thead>
          <tr>
            <th>组别名称</th>
            <th width="120">排序</th>
            <th width="160">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="g in list" :key="g.id">
            <td>{{ g.name }}</td>
            <td>{{ g.sortOrder ?? '-' }}</td>
            <td>
              <button class="btn btn-ghost btn-sm" @click="openEdit(g)">编辑</button>
              <button class="btn btn-ghost btn-sm" style="color: var(--danger)" @click="doDelete(g.id!)">删除</button>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="3" style="text-align: center; color: var(--text-muted)">暂无组别</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal card">
        <h2 class="section-title">{{ editing?.id ? '编辑组别' : '新增组别' }}</h2>
        <form @submit.prevent="save">
          <div class="form-group">
            <label>组别名称 *</label>
            <input v-model="form.name" class="input" required placeholder="如：服务端开发组" />
          </div>
          <div class="form-group">
            <label>排序</label>
            <input v-model.number="form.sortOrder" class="input" type="number" min="0" placeholder="数字越小越靠前" />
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
import { getGroupList, saveGroup, deleteGroup, type EmailGroup } from '@/api/group'

const list = ref<EmailGroup[]>([])
const showModal = ref(false)
const editing = ref<EmailGroup | null>(null)
const form = ref<EmailGroup>({ name: '', sortOrder: 0 })

function openEdit(g?: EmailGroup) {
  editing.value = g || null
  form.value = g ? { ...g } : { name: '', sortOrder: 0 }
  showModal.value = true
}

async function save() {
  try {
    await saveGroup(form.value)
    showModal.value = false
    load()
  } catch (e: any) {
    alert(e?.message || '保存失败')
  }
}

async function doDelete(id: number) {
  if (!confirm('确定删除该组别？')) return
  try {
    await deleteGroup(id)
    load()
  } catch (e: any) {
    alert(e?.message || '删除失败')
  }
}

async function load() {
  const res: any = await getGroupList()
  list.value = res?.data || []
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 1rem; }
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.modal { min-width: 380px; }
.modal .section-title { margin-bottom: 1rem; }
.modal-actions { display: flex; gap: 0.75rem; justify-content: flex-end; margin-top: 1rem; }
</style>

