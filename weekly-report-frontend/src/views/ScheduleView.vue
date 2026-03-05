<template>
  <div class="schedule-page">
    <h1 class="page-title">定时发送管理</h1>
    <div class="toolbar">
      <button class="btn btn-primary" @click="openEdit()">+ 新建任务</button>
    </div>
    <div class="table-wrap card">
      <table>
        <thead>
          <tr>
            <th>任务名称</th>
            <th>Cron 表达式</th>
            <th>收件人</th>
            <th>主题</th>
            <th>状态</th>
            <th width="140">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="t in list" :key="t.id">
            <td>{{ t.taskName }}</td>
            <td><code>{{ t.cronExpression }}</code></td>
            <td>{{ renderRecipients(t.recipientIds) }}</td>
            <td>{{ t.subject || '-' }}</td>
            <td>{{ t.enabled ? '启用' : '禁用' }}</td>
            <td>
              <button class="btn btn-ghost btn-sm" @click="openEdit(t)">编辑</button>
              <button class="btn btn-ghost btn-sm" style="color: var(--danger)" @click="doDelete(t.id!)">删除</button>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="5" style="text-align: center; color: var(--text-muted)">暂无定时任务</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="card cron-tip">
      <h3 class="section-title">Cron 说明</h3>
      <p>本系统使用 Spring/Quartz 格式：<strong>秒 分 时 日 月 周</strong>（共 6 位）。</p>
      <p>常用示例：</p>
      <ul>
        <li><code>0 0 9 * * ?</code>：每天 09:00 执行</li>
        <li><code>0 0 18 ? * FRI</code>：每周五 18:00 执行</li>
        <li><code>0 0/5 * * * ?</code>：每 5 分钟执行一次</li>
        <li><code>0 0 9 ? * MON-FRI</code>：周一到周五每天 09:00 执行</li>
      </ul>
      <p>
        字段含义依次为：秒(0-59)、分(0-59)、时(0-23)、日(1-31)、月(1-12)、周(1-7 或 SUN-SAT)，其中
        <code>*</code> 表示任意值，<code>?</code> 表示不指定该字段。
      </p>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal card">
        <h2 class="section-title">{{ editing?.id ? '编辑任务' : '新建任务' }}</h2>
        <form @submit.prevent="save">
          <div class="form-group">
            <label>任务名称 *</label>
            <input v-model="form.taskName" class="input" required placeholder="如：每周五发送周报" />
          </div>
          <div class="form-group">
            <label>Cron 表达式 *</label>
            <input v-model="form.cronExpression" class="input" required placeholder="0 0 18 ? * FRI" />
          </div>
          <div class="form-group">
            <label>发件人（可选）</label>
            <div class="recipient-select">
              <select v-model="selectedSenderGroupId" class="input">
                <option value="">全部组别</option>
                <option v-for="g in groups" :key="g.id" :value="g.id">{{ g.name }}</option>
              </select>
              <select v-model="form.senderId" class="input">
                <option :value="undefined">使用默认发件人</option>
                <option
                  v-for="s in filteredSenders"
                  :key="s.id"
                  :value="s.id"
                >
                  {{ s.groupName || '-' }} - {{ s.name || '-' }}
                </option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label>收件人 *</label>
            <div class="recipient-select">
              <select v-model="selectedGroupId" class="input">
                <option value="">全部组别</option>
                <option v-for="g in groups" :key="g.id" :value="g.id">{{ g.name }}</option>
              </select>
              <select v-model="selectedRecipientId" class="input">
                <option disabled value="">请选择用户名</option>
                <option
                  v-for="r in filteredRecipients"
                  :key="r.id"
                  :value="String(r.id)"
                >
                  {{ r.groupName }} - {{ r.name }}
                </option>
              </select>
              <button
                type="button"
                class="btn btn-ghost btn-sm"
                @click="addRecipient()"
              >
                添加
              </button>
            </div>
            <div class="selected-list" v-if="selectedRecipientList.length">
              <span
                v-for="r in selectedRecipientList"
                :key="r.id"
                class="tag"
              >
                {{ r.groupName }} - {{ r.name }}
                <span class="tag-close" @click="removeRecipient(r.id!)">×</span>
              </span>
            </div>
          </div>
          <div class="form-group">
            <label>邮件主题 *</label>
            <input v-model="form.subject" class="input" required placeholder="邮件主题" />
          </div>
          <div class="form-group">
            <label>邮件正文 *</label>
            <textarea
              v-model="form.content"
              class="input"
              rows="4"
              required
              placeholder="邮件正文内容"
            ></textarea>
          </div>
          <div class="form-group">
            <label class="checkbox-label">
              <input v-model="form.enabled" type="checkbox" :true-value="1" :false-value="0" />
              启用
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
import { computed, ref, onMounted } from 'vue'
import { getScheduleList, saveSchedule, deleteSchedule, type ScheduleTask } from '@/api/schedule'
import { getRecipientList, type EmailRecipient } from '@/api/recipient'
import { getGroupList, type EmailGroup } from '@/api/group'
import { getSenderList, type EmailSender } from '@/api/sender'

const list = ref<ScheduleTask[]>([])
const showModal = ref(false)
const editing = ref<ScheduleTask | null>(null)
const form = ref<ScheduleTask>({
  taskName: '',
  cronExpression: '',
  senderId: undefined,
  recipientIds: '',
  subject: '',
  content: '',
  enabled: 1
})

const recipients = ref<EmailRecipient[]>([])
const selectedGroupId = ref<number | ''>('')
const selectedRecipientId = ref('')
const groups = ref<EmailGroup[]>([])
const senders = ref<EmailSender[]>([])

const filteredRecipients = computed(() =>
  recipients.value.filter(r => !selectedGroupId.value || r.groupId === selectedGroupId.value)
)

const selectedSenderGroupId = ref<number | ''>('')
const filteredSenders = computed(() =>
  senders.value.filter(s => !selectedSenderGroupId.value || s.groupId === selectedSenderGroupId.value)
)

const selectedRecipientList = computed(() => {
  if (!form.value.recipientIds) return []
  const ids = form.value.recipientIds.split(',').filter(Boolean).map(id => Number(id))
  return recipients.value.filter(r => r.id && ids.includes(r.id))
})

function openEdit(t?: ScheduleTask) {
  editing.value = t || null
  form.value = t
    ? { ...t }
    : { taskName: '', cronExpression: '', senderId: undefined, recipientIds: '', subject: '', content: '', enabled: 1 }
  selectedGroupId.value = ''
  selectedRecipientId.value = ''
  selectedSenderGroupId.value = ''
  showModal.value = true
}

function addRecipient() {
  if (!selectedRecipientId.value) return
  const ids = new Set((form.value.recipientIds || '').split(',').filter(Boolean))
  ids.add(selectedRecipientId.value)
  form.value.recipientIds = Array.from(ids).join(',')
  selectedRecipientId.value = ''
}

function removeRecipient(id: number) {
  const ids = (form.value.recipientIds || '').split(',').filter(Boolean)
  form.value.recipientIds = ids.filter(v => Number(v) !== id).join(',')
}

function renderRecipients(recipientIds?: string) {
  if (!recipientIds) return '-'
  const ids = recipientIds.split(',').filter(Boolean).map(id => Number(id))
  const names = recipients.value
    .filter(r => r.id && ids.includes(r.id))
    .map(r => `${r.groupName || ''}-${r.name || ''}`)
  return names.join('，') || '-'
}

async function save() {
  try {
    await saveSchedule(form.value)
    showModal.value = false
    load()
  } catch (e: any) {
    alert(e?.message || '保存失败')
  }
}

async function doDelete(id: number) {
  if (!confirm('确定删除该任务？')) return
  try {
    await deleteSchedule(id)
    load()
  } catch (e: any) {
    alert(e?.message || '删除失败')
  }
}

async function load() {
  const [res, recRes, groupRes, senderRes]: any[] = await Promise.all([
    getScheduleList(),
    getRecipientList(),
    getGroupList(),
    getSenderList()
  ])
  list.value = res?.data || []
  recipients.value = recRes?.data || []
  groups.value = groupRes?.data || []
  senders.value = senderRes?.data || []
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 1rem; }
code { font-size: 0.85rem; color: var(--accent); }
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.modal { min-width: 400px; }
.modal .section-title { margin-bottom: 1rem; }
.modal-actions { display: flex; gap: 0.75rem; justify-content: flex-end; margin-top: 1rem; }
.checkbox-label { display: flex; align-items: center; gap: 0.5rem; cursor: pointer; }
.checkbox-label input { width: auto; }
.cron-tip { margin-top: 1.5rem; }
.cron-tip p { font-size: 0.85rem; color: var(--text-muted); }
.recipient-select {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
.recipient-select .input {
  flex: 1;
}
.selected-list {
  margin-top: 0.5rem;
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}
.tag {
  display: inline-flex;
  align-items: center;
  padding: 0.1rem 0.5rem;
  border-radius: 999px;
  background: rgba(0, 212, 170, 0.08);
  color: var(--text);
  font-size: 0.8rem;
}
.tag-close {
  margin-left: 0.25rem;
  cursor: pointer;
}
</style>
