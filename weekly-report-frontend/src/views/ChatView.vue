<template>
  <div class="chat-page">
    <h1 class="page-title">AI 对话</h1>
    <div class="card chat-card">
      <div class="messages" ref="messagesEl">
        <div v-if="messages.length === 0" class="empty-hint">
          <span class="empty-icon">◇</span>
          <p>输入消息与 AI 对话，对接 Spring AI 接口。</p>
        </div>
        <div
          v-for="(msg, i) in messages"
          :key="i"
          :class="['message-row', msg.role]"
        >
          <div class="message-bubble">
            <span class="message-label">{{ msg.role === 'user' ? '你' : 'AI' }}</span>
            <div class="message-content">{{ msg.content }}</div>
          </div>
        </div>
        <div v-if="loading" class="message-row assistant">
          <div class="message-bubble typing">
            <span class="message-label">AI</span>
            <div class="message-content"><span class="dots">...</span></div>
          </div>
        </div>
      </div>
      <div class="input-row">
        <input
          v-model="inputText"
          type="text"
          class="input chat-input"
          placeholder="输入消息发送..."
          :disabled="loading"
          @keydown.enter.prevent="send"
        />
        <button
          class="btn btn-primary send-btn"
          :disabled="loading || !inputText.trim()"
          @click="send"
        >
          {{ loading ? '发送中' : '发送' }}
        </button>
      </div>
      <p v-if="error" class="error-msg">{{ error }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { sendChatMessage } from '@/api/chat'

interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
}

const messages = ref<ChatMessage[]>([])
const inputText = ref('')
const loading = ref(false)
const error = ref('')
const messagesEl = ref<HTMLElement | null>(null)

async function send() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  error.value = ''
  loading.value = true

  try {
    const res: any = await sendChatMessage(text)
    if (res?.code === 200 && res?.data?.reply != null) {
      messages.value.push({ role: 'assistant', content: res.data.reply })
    } else {
      error.value = res?.message || '请求失败'
    }
  } catch (e: any) {
    error.value = typeof e === 'string' ? e : e?.message || '网络错误'
  } finally {
    loading.value = false
  }

  await nextTick()
  messagesEl.value?.scrollTo({ top: messagesEl.value.scrollHeight, behavior: 'smooth' })
}
</script>

<style scoped>
.chat-page {
  max-width: 720px;
  margin: 0 auto;
}

.chat-card {
  display: flex;
  flex-direction: column;
  min-height: 420px;
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 1rem;
  min-height: 320px;
  max-height: 60vh;
}

.empty-hint {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 280px;
  color: var(--text-muted);
  gap: 0.75rem;
}

.empty-icon {
  font-size: 2rem;
  color: var(--accent);
  opacity: 0.6;
}

.message-row {
  display: flex;
  margin-bottom: 1rem;
}

.message-row.user {
  justify-content: flex-end;
}

.message-row.assistant {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 85%;
  padding: 0.75rem 1rem;
  border-radius: 12px;
  border: 1px solid var(--border);
}

.message-row.user .message-bubble {
  background: rgba(0, 212, 170, 0.12);
  border-color: var(--accent-dim);
}

.message-row.assistant .message-bubble {
  background: var(--bg-elevated);
}

.message-bubble.typing .message-content {
  min-height: 1.2em;
}

.dots {
  animation: blink 0.8s ease-in-out infinite;
}

@keyframes blink {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

.message-label {
  display: block;
  font-size: 0.75rem;
  color: var(--accent);
  margin-bottom: 0.35rem;
  font-family: var(--font-display);
}

.message-content {
  font-size: 0.95rem;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
}

.input-row {
  display: flex;
  gap: 0.75rem;
  padding: 1rem;
  border-top: 1px solid var(--border);
}

.chat-input {
  flex: 1;
}

.send-btn {
  flex-shrink: 0;
}

.error-msg {
  padding: 0 1rem 0.75rem;
  font-size: 0.85rem;
  color: var(--danger);
}
</style>
