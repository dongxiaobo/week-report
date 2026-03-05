<template>
  <div class="main-layout">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-icon">◈</span>
        <span class="brand-text">周报助手</span>
      </div>
      <nav class="nav">
        <router-link v-if="userStore.hasPermission('dashboard')" to="/" class="nav-item" active-class="active">
          <span class="nav-icon">▣</span>
          <span>工作台</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('recipient')" to="/recipients" class="nav-item" active-class="active">
          <span class="nav-icon">✉</span>
          <span>收件人管理</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('sender')" to="/senders" class="nav-item" active-class="active">
          <span class="nav-icon">✉</span>
          <span>发件人管理</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('group')" to="/groups" class="nav-item" active-class="active">
          <span class="nav-icon">⚙</span>
          <span>组别管理</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('schedule')" to="/schedule" class="nav-item" active-class="active">
          <span class="nav-icon">⏱</span>
          <span>定时发送管理</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('dashboard')" to="/chat" class="nav-item" active-class="active">
          <span class="nav-icon">◆</span>
          <span>AI 对话</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('user:list')" to="/system/users" class="nav-item" active-class="active">
          <span class="nav-icon">👤</span>
          <span>用户管理</span>
        </router-link>
        <router-link v-if="userStore.hasPermission('role:list')" to="/system/roles" class="nav-item" active-class="active">
          <span class="nav-icon">🔐</span>
          <span>角色管理</span>
        </router-link>
      </nav>
      <div class="user-bar">
        <span class="user-name">{{ userStore.user?.realName || userStore.user?.username }}</span>
        <button class="btn btn-ghost btn-sm" @click="logout">退出</button>
      </div>
    </aside>
    <main class="content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.main-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 240px;
  background: var(--bg-card);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
}

.brand {
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  border-bottom: 1px solid var(--border);
}

.brand-icon {
  color: var(--accent);
  font-size: 1.25rem;
}

.brand-text {
  font-family: var(--font-display);
  font-weight: 700;
  letter-spacing: 0.1em;
  color: var(--text);
}

.nav {
  flex: 1;
  padding: 1rem 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.85rem 1.5rem;
  color: var(--text-muted);
  text-decoration: none;
  transition: all 0.2s;
  border-left: 3px solid transparent;
}

.nav-item:hover {
  color: var(--accent);
  background: rgba(0, 212, 170, 0.06);
}

.nav-item.active {
  color: var(--accent);
  background: rgba(0, 212, 170, 0.1);
  border-left-color: var(--accent);
}

.nav-icon {
  font-size: 0.9rem;
  opacity: 0.9;
}

.nav-group {
  padding: 0.5rem 1.5rem 0.25rem;
  font-size: 0.7rem;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

.user-bar {
  padding: 1rem 1.5rem;
  border-top: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.user-name {
  font-size: 0.85rem;
  color: var(--text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
}

.btn-sm {
  padding: 0.4rem 0.8rem;
  font-size: 0.8rem;
}

.content {
  flex: 1;
  padding: 2rem;
  overflow-x: hidden;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
