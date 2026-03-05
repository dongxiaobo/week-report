<template>
  <div class="senders-page">
    <h1 class="page-title">发件人管理</h1>
    <div class="toolbar">
      <button class="btn btn-primary" @click="openEdit()">+ 添加发件人</button>
    </div>
    <div class="table-wrap card">
      <table>
        <thead>
          <tr>
            <th>名称</th>
            <th>发件邮箱</th>
            <th>所属组别</th>
            <th>默认</th>
            <th width="160">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="s in list" :key="s.id">
            <td>{{ s.name || '-' }}</td>
            <td>{{ s.email }}</td>
            <td>{{ s.groupName || '-' }}</td>
            <td>{{ s.isDefault ? '是' : '否' }}</td>
            <td>
              <button class="btn btn-ghost btn-sm" @click="openEdit(s)">编辑</button>
              <button
                class="btn btn-ghost btn-sm"
                style="color: var(--danger)"
                @click="doDelete(s.id!)"
              >
                删除
              </button>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="4" style="text-align: center; color: var(--text-muted)">暂无发件人</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal card">
        <h2 class="section-title">{{ editing?.id ? '编辑发件人' : '添加发件人' }}</h2>
        <form @submit.prevent="save">
          <div class="form-group">
            <label>名称</label>
            <input v-model="form.name" class="input" placeholder="如：默认发件人 / 周报机器人" />
          </div>
          <div class="form-group">
            <label>所属组别 *</label>
            <select v-model="form.groupId" class="input" required>
              <option disabled :value="undefined">请选择组别</option>
              <option v-for="g in groups" :key="g.id" :value="g.id">{{ g.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>发件邮箱 *</label>
            <input
              v-model="form.email"
              class="input"
              type="email"
              required
              placeholder="sender@example.com"
            />
          </div>
          <div class="form-group">
            <label>发件邮箱密码 *</label>
            <input
              v-model="form.password"
              class="input"
              type="password"
              :required="!editing?.id"
              placeholder="邮箱登录密码或授权码"
            />
            <small v-if="editing?.id" class="hint-text">留空则不修改当前发件邮箱密码</small>
          </div>
          <div class="form-group">
            <label class="checkbox-label">
              <input v-model="form.isDefault" type="checkbox" :true-value="1" :false-value="0" />
              设为默认发件人
            </label>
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
import { getSenderList, saveSender, deleteSender, type EmailSender } from '@/api/sender'
import { getGroupList, type EmailGroup } from '@/api/group'

const list = ref<EmailSender[]>([])
const showModal = ref(false)
const editing = ref<EmailSender | null>(null)
const form = ref<EmailSender>({
  email: '',
  name: '',
  groupId: undefined,
  password: '',
  isDefault: 0
})

const groups = ref<EmailGroup[]>([])

function openEdit(s?: EmailSender) {
  editing.value = s || null
  form.value = s
    ? { ...s, password: '' }
    : {
        email: '',
        name: '',
        groupId: undefined,
        password: '',
        isDefault: 0
      }
  showModal.value = true
}

async function save() {
  try {
    await saveSender(form.value)
    showModal.value = false
    load()
  } catch (e: any) {
    alert(e?.message || '保存失败')
  }
}

async function doDelete(id: number) {
  if (!confirm('确定删除该发件人？')) return
  try {
    await deleteSender(id)
    load()
  } catch (e: any) {
    alert(e?.message || '删除失败')
  }
}

async function load() {
  const [senderRes, groupRes]: any[] = await Promise.all([getSenderList(), getGroupList()])
  list.value = senderRes?.data || []
  groups.value = groupRes?.data || []
}

onMounted(load)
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
  min-width: 380px;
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
.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}
.checkbox-label input {
  width: auto;
}
.hint-text {
  display: block;
  margin-top: 0.25rem;
  font-size: 12px;
  color: var(--text-muted);
}
</style>

