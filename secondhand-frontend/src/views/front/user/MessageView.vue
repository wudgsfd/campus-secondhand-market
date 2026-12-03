<template>
  <div class="message-page card">
    <aside class="sessions">
      <div class="sessions-title">私信会话</div>
      <div
        v-for="s in sessions"
        :key="s.peerId"
        class="session-item"
        :class="{ active: currentPeer === s.peerId }"
        @click="select(s.peerId)"
      >
        <img :src="resolveImage(s.peerAvatar)" class="avatar" />
        <div class="session-body">
          <div class="session-name">{{ s.peerNickname }}</div>
          <div class="session-last">{{ s.lastContent }}</div>
        </div>
        <span v-if="s.unreadCount > 0" class="badge">{{ s.unreadCount }}</span>
      </div>
      <div v-if="!sessions.length" class="empty">暂无会话</div>
    </aside>

    <section class="chat">
      <template v-if="currentPeer">
        <div class="chat-header">{{ currentNickname }}</div>
        <div class="chat-body" ref="chatBody">
          <div v-for="m in records" :key="m.id" class="msg" :class="{ mine: m.isFromMe }">
            <div class="bubble">{{ m.content }}</div>
            <div class="time">{{ formatTime(m.createTime) }}</div>
          </div>
        </div>
        <div class="chat-input">
          <el-input v-model="draft" type="textarea" :rows="2" placeholder="输入消息…" @keyup.enter.exact.prevent="send" />
          <el-button type="primary" @click="send">发送</el-button>
        </div>
      </template>
      <div v-else class="chat-empty">选择左侧会话开始聊天</div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { getPrivateSessions, getPrivateMessages, sendPrivateMessage } from '@/api/message'
import { resolveImage, formatTime } from '@/utils/format'

const route = useRoute()
const sessions = ref([])
const records = ref([])
const currentPeer = ref(null)
const currentNickname = ref('')
const draft = ref('')
const chatBody = ref(null)

const loadSessions = async () => {
  const res = await getPrivateSessions()
  sessions.value = res.data || []
}

const select = async (peerId) => {
  currentPeer.value = peerId
  const session = sessions.value.find((s) => s.peerId === peerId)
  currentNickname.value = session ? session.peerNickname : ''
  await loadRecords()
}

const loadRecords = async () => {
  const res = await getPrivateMessages(currentPeer.value)
  records.value = res.data || []
  await nextTick()
  if (chatBody.value) chatBody.value.scrollTop = chatBody.value.scrollHeight
}

const send = async () => {
  if (!draft.value.trim() || !currentPeer.value) return
  await sendPrivateMessage({ toId: currentPeer.value, content: draft.value.trim() })
  draft.value = ''
  await loadRecords()
  loadSessions()
}

onMounted(async () => {
  await loadSessions()
  const peer = route.query.peer ? Number(route.query.peer) : null
  if (peer) select(peer)
})
</script>

<style scoped>
.message-page { display: flex; height: calc(100vh - 140px); overflow: hidden; }
.sessions { width: 260px; border-right: 1px solid var(--border); overflow-y: auto; }
.sessions-title { padding: 14px 16px; font-weight: 600; }
.session-item { display: flex; align-items: center; gap: 10px; padding: 12px 16px; cursor: pointer; }
.session-item.active, .session-item:hover { background: #f1f4fb; }
.avatar { width: 38px; height: 38px; border-radius: 50%; object-fit: cover; }
.session-body { flex: 1; min-width: 0; }
.session-name { font-size: 14px; font-weight: 500; }
.session-last { font-size: 12px; color: var(--text-light); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.badge { background: #e63946; color: #fff; font-size: 12px; border-radius: 10px; padding: 1px 7px; }
.chat { flex: 1; display: flex; flex-direction: column; }
.chat-header { padding: 14px 20px; border-bottom: 1px solid var(--border); font-weight: 600; }
.chat-body { flex: 1; overflow-y: auto; padding: 20px; }
.msg { margin-bottom: 16px; display: flex; flex-direction: column; }
.msg.mine { align-items: flex-end; }
.bubble { max-width: 60%; padding: 10px 14px; border-radius: 12px; background: #f1f4fb; }
.msg.mine .bubble { background: var(--primary); color: #fff; }
.time { font-size: 12px; color: var(--text-light); margin-top: 4px; }
.chat-input { display: flex; gap: 12px; padding: 16px; border-top: 1px solid var(--border); }
.chat-input .el-textarea { flex: 1; }
.chat-empty { flex: 1; display: flex; align-items: center; justify-content: center; color: var(--text-light); }
.empty { text-align: center; color: var(--text-light); padding: 30px 0; }
</style>
