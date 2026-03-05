<template>
  <div class="dashboard">
    <h1 class="page-title">工作台</h1>
    <div class="grid-dash">
      <div class="card stat-card">
        <div class="stat-icon">✉</div>
        <div class="stat-value">{{ recipientCount }}</div>
        <div class="stat-label">收件人管理</div>
      </div>
      <div class="card stat-card">
        <div class="stat-icon">⏱</div>
        <div class="stat-value">{{ scheduleCount }}</div>
        <div class="stat-label">定时发送管理</div>
      </div>
    </div>
    <div class="card quick-actions">
      <h2 class="section-title">快捷操作</h2>
      <div class="actions">
        <router-link to="/schedule" class="action-btn">配置定时发送</router-link>
        <router-link to="/recipients" class="action-btn">管理收件人</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getRecipientList } from '@/api/recipient'
import { getScheduleList } from '@/api/schedule'

const recipientCount = ref(0)
const scheduleCount = ref(0)

onMounted(async () => {
  try {
    const [rec, s]: any[] = await Promise.all([getRecipientList(), getScheduleList()])
    if (rec?.data) recipientCount.value = rec.data.length
    if (s?.data) scheduleCount.value = s.data.length
  } catch (_) {}
})
</script>

<style scoped>
.stat-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.5rem;
}

.stat-icon {
  font-size: 1.5rem;
  color: var(--accent);
  opacity: 0.9;
}

.stat-value {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 700;
  color: var(--text);
}

.stat-label {
  font-size: 0.85rem;
  color: var(--text-muted);
}

.quick-actions {
  margin-top: 2rem;
}

.section-title {
  font-family: var(--font-display);
  font-size: 1rem;
  color: var(--accent);
  margin-bottom: 1rem;
  letter-spacing: 0.05em;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.action-btn {
  padding: 0.75rem 1.25rem;
  background: var(--bg-elevated);
  border: 1px solid var(--border);
  border-radius: 8px;
  color: var(--accent);
  text-decoration: none;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.action-btn:hover {
  border-color: var(--accent);
  box-shadow: 0 0 16px var(--accent-glow);
}
</style>
