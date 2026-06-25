<template>
  <div class="ai-chat-container">
    <div class="chat-trigger glow-btn" @click="toggleChat" :class="{ 'is-active': isOpen }">
      <el-icon size="24"><ChatDotRound /></el-icon>
      <span class="trigger-text">AI 助手</span>
    </div>

    <transition name="slide-fade">
      <div v-show="isOpen" class="chat-panel glass-panel">
        <div class="panel-header">
          <div class="header-title">
            <span class="pulse-dot"></span> AI 智能终端
          </div>
          <el-icon class="close-icon" @click="toggleChat"><Close /></el-icon>
        </div>

        <div class="chat-body" ref="chatBody">
          <div 
            v-for="(msg, index) in messages" 
            :key="index" 
            :class="['msg-wrapper', msg.role === 'user' ? 'is-user' : 'is-ai']"
          >
            <div class="msg-bubble">{{ msg.content }}</div>
          </div>
          <div v-if="isTyping" class="msg-wrapper is-ai">
            <div class="msg-bubble typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>

        <div class="panel-footer">
          <el-input 
            v-model="inputMsg" 
            placeholder="输入指令..." 
            class="dark-input"
            @keyup.enter="sendMessage"
          >
            <template #append>
              <el-button type="primary" class="send-btn" :icon="Position" @click="sendMessage" />
            </template>
          </el-input>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import axios from 'axios'
import { ChatDotRound, Close, Position } from '@element-plus/icons-vue'

const isOpen = ref(false)
const inputMsg = ref('')
const isTyping = ref(false)
const chatBody = ref(null)

const messages = ref([
  { role: 'ai', content: '您好，我是商城的 AI 助理，请问有什么可以帮您？' }
])

const toggleChat = () => { isOpen.value = !isOpen.value }

const scrollToBottom = async () => {
  await nextTick()
  if (chatBody.value) chatBody.value.scrollTop = chatBody.value.scrollHeight
}

const sendMessage = async () => {
  if (!inputMsg.value.trim()) return
  
  const userText = inputMsg.value
  messages.value.push({ role: 'user', content: userText })
  inputMsg.value = ''
  isTyping.value = true
  scrollToBottom()

  try {
    
    const res = await axios.post('http://localhost:8080/ai/chat', { message: userText })
    isTyping.value = false
    if (res.data.code === 200) {
      messages.value.push({ role: 'ai', content: res.data.data })
    } else {
      messages.value.push({ role: 'ai', content: '连接核心网络失败...' })
    }
    scrollToBottom()
  
  } catch (error) {
    isTyping.value = false
    messages.value.push({ role: 'ai', content: '网络异常，请重试。' })
    scrollToBottom()
  }
}
</script>

<style scoped>
.ai-chat-container { position: fixed; bottom: 30px; right: 30px; z-index: 2000; display: flex; flex-direction: column; align-items: flex-end; }

/* 悬浮按钮 */
.chat-trigger { display: flex; align-items: center; gap: 8px; padding: 12px 20px; border-radius: 30px; cursor: pointer; color: white; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); box-shadow: 0 10px 25px rgba(139, 92, 246, 0.4); }
.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: 1px solid rgba(255,255,255,0.2); backdrop-filter: blur(10px); }
.chat-trigger:hover { transform: translateY(-5px); box-shadow: 0 15px 35px rgba(139, 92, 246, 0.6); }
.chat-trigger.is-active { transform: scale(0); opacity: 0; pointer-events: none; }
.trigger-text { font-weight: bold; font-size: 15px; letter-spacing: 1px; }

/* 聊天面板 */
.glass-panel { width: 350px; height: 500px; background: rgba(15, 23, 42, 0.85); backdrop-filter: blur(25px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 20px; box-shadow: 0 20px 50px rgba(0,0,0,0.5); display: flex; flex-direction: column; overflow: hidden; margin-bottom: 20px; transform-origin: bottom right; }

.panel-header { padding: 15px 20px; background: rgba(255, 255, 255, 0.05); border-bottom: 1px solid rgba(255, 255, 255, 0.08); display: flex; justify-content: space-between; align-items: center; }
.header-title { display: flex; align-items: center; gap: 10px; color: #fff; font-weight: bold; font-size: 16px; letter-spacing: 1px; }
.pulse-dot { width: 8px; height: 8px; background-color: #10b981; border-radius: 50%; box-shadow: 0 0 10px #10b981; animation: pulse 2s infinite; }
@keyframes pulse { 0% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.7); } 70% { box-shadow: 0 0 0 6px rgba(16, 185, 129, 0); } 100% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); } }
.close-icon { color: #94a3b8; font-size: 20px; cursor: pointer; transition: 0.3s; }
.close-icon:hover { color: #ef4444; transform: rotate(90deg); }

.chat-body { flex: 1; padding: 20px; overflow-y: auto; display: flex; flex-direction: column; gap: 15px; }
.chat-body::-webkit-scrollbar { width: 4px; }
.chat-body::-webkit-scrollbar-thumb { background: rgba(255,255,255,0.1); border-radius: 4px; }

.msg-wrapper { display: flex; width: 100%; }
.msg-wrapper.is-user { justify-content: flex-end; }
.msg-wrapper.is-ai { justify-content: flex-start; }

.msg-bubble { max-width: 80%; padding: 10px 15px; border-radius: 12px; font-size: 14px; line-height: 1.5; word-wrap: break-word; }
.is-user .msg-bubble { background: linear-gradient(135deg, #3b82f6, #2563eb); color: #fff; border-bottom-right-radius: 2px; box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3); }
.is-ai .msg-bubble { background: rgba(255,255,255,0.08); border: 1px solid rgba(255,255,255,0.1); color: #e2e8f0; border-bottom-left-radius: 2px; }

/* 输入区 */
.panel-footer { padding: 15px; background: rgba(0, 0, 0, 0.2); border-top: 1px solid rgba(255,255,255,0.05); }
:deep(.dark-input .el-input__wrapper) { background: rgba(255,255,255,0.05); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 20px 0 0 20px; }
:deep(.dark-input .el-input__inner) { color: #fff; }
:deep(.dark-input .el-input-group__append) { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; border-radius: 0 20px 20px 0; color: #fff; cursor: pointer; }
.send-btn { border: none !important; background: transparent !important; color: white !important; font-size: 18px; }

/* 动画 */
.slide-fade-enter-active, .slide-fade-leave-active { transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); }
.slide-fade-enter-from, .slide-fade-leave-to { opacity: 0; transform: translateY(20px) scale(0.9); }

/* 打字机动画 */
.typing-indicator span { display: inline-block; width: 6px; height: 6px; background-color: #94a3b8; border-radius: 50%; margin: 0 2px; animation: bounce 1.4s infinite ease-in-out both; }
.typing-indicator span:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator span:nth-child(2) { animation-delay: -0.16s; }
@keyframes bounce { 0%, 80%, 100% { transform: scale(0); } 40% { transform: scale(1); } }
</style>