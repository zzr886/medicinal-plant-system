<template>
  <div class="ai-chat-panel" v-show="visible">
    <div class="panel-header">
      <div class="panel-title">
        <el-icon color="#667eea" :size="20"><MagicStick /></el-icon>
        <span>AI 知识助手</span>
      </div>
      <el-button :icon="Close" circle size="small" @click="visible = false" />
    </div>

    <div class="panel-tip">
      <el-icon color="#e6a23c" :size="14"><Warning /></el-icon>
      AI 回答仅供参考，不作为医疗建议
    </div>

    <div class="panel-messages" ref="messageContainer">
      <!-- 欢迎消息 -->
      <div v-if="messages.length === 0" class="welcome-hint">
        <div class="welcome-icon">
          <el-icon color="#667eea" :size="40"><MagicStick /></el-icon>
        </div>
        <h4>您好，我是 AI 药用植物助手</h4>
        <p>我可以帮您了解中药材的名称、功效、用法、禁忌等知识。</p>
        <div class="quick-questions">
          <el-tag
            v-for="q in quickQuestions"
            :key="q"
            class="quick-tag"
            @click="sendQuickQuestion(q)"
          >
            {{ q }}
          </el-tag>
        </div>
      </div>

      <!-- 对话记录 -->
      <div
        v-for="(msg, index) in messages"
        :key="index"
        class="msg-item"
        :class="msg.role"
      >
        <div class="msg-avatar">
          <el-icon v-if="msg.role === 'ai'" color="#667eea" :size="18"><MagicStick /></el-icon>
          <el-icon v-else color="#67c23a" :size="18"><User /></el-icon>
        </div>
        <div class="msg-body">
          <div class="msg-role">{{ msg.role === 'ai' ? 'AI 助手' : '您' }}</div>
          <div class="msg-content" v-html="formatContent(msg.content)"></div>
        </div>
      </div>

      <!-- 加载中 -->
      <div v-if="loading" class="msg-item ai">
        <div class="msg-avatar">
          <el-icon color="#667eea" :size="18"><MagicStick /></el-icon>
        </div>
        <div class="msg-body">
          <div class="msg-role">AI 助手</div>
          <div class="msg-content typing-content">
            <span class="dot">·</span><span class="dot">·</span><span class="dot">·</span>
            正在思考中...
          </div>
        </div>
      </div>
    </div>

    <div class="panel-input">
      <el-input
        v-model="inputText"
        type="textarea"
        :rows="2"
        resize="none"
        placeholder="请输入您的问题..."
        @keydown.ctrl.enter="handleSend"
        @keydown.meta.enter="handleSend"
      />
      <div class="input-actions">
        <span class="input-hint">Ctrl+Enter 发送</span>
        <el-button
          type="primary"
          size="small"
          :loading="loading"
          :disabled="!inputText.trim() || loading"
          @click="handleSend"
        >
          <el-icon><Promotion /></el-icon>
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { MagicStick, User, Close, Promotion, Warning } from '@element-plus/icons-vue'
import { aiAPI } from '@/api'
import { ElMessage } from 'element-plus'

const visible = ref(false)
const inputText = ref('')
const loading = ref(false)
const messages = ref([])
const messageContainer = ref(null)

const quickQuestions = [
  '人参有哪些功效？',
  '枸杞子如何食用？',
  '黄芪的禁忌人群',
  '金银花的药用部位',
  '如何辨别优质三七？'
]

const toggle = () => {
  visible.value = !visible.value
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageContainer.value) {
      messageContainer.value.scrollTop = messageContainer.value.scrollHeight
    }
  })
}

const formatContent = (content) => {
  if (!content) return ''
  return content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/`(.*?)`/g, '<code>$1</code>')
}

const handleSend = async () => {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  scrollToBottom()

  loading.value = true
  try {
    const res = await aiAPI.chat(text)
    messages.value.push({ role: 'ai', content: res.data || '抱歉，AI 暂时无法回答，请稍后再试。' })
  } catch (e) {
    console.error('AI chat error:', e)
    let errMsg = '网络异常，请稍后再试'
    if (e.code === 'ECONNABORTED' || (e.message && e.message.includes('timeout'))) {
      errMsg = '请求超时，AI 服务响应太慢，请稍后再试'
    } else if (e.response?.data?.message) {
      errMsg = e.response.data.message
    } else if (e.message) {
      errMsg = e.message
    }
    messages.value.push({ role: 'ai', content: '抱歉，AI 服务暂时不可用：' + errMsg })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const sendQuickQuestion = (question) => {
  inputText.value = question
  handleSend()
}

const clearChat = () => {
  messages.value = []
  inputText.value = ''
}

defineExpose({ toggle, visible })
</script>

<style scoped>
.ai-chat-panel {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  width: 420px;
  max-height: 580px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  border: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow: hidden;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
  color: #333;
}

.panel-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 6px 16px;
  background: #fdf6ec;
  font-size: 12px;
  color: #e6a23c;
}

.panel-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
  min-height: 200px;
  max-height: 340px;
}

.welcome-hint {
  text-align: center;
  padding: 24px 16px;
}

.welcome-icon {
  margin-bottom: 12px;
}

.welcome-hint h4 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #333;
}

.welcome-hint p {
  margin: 0 0 16px;
  font-size: 13px;
  color: #888;
  line-height: 1.6;
}

.quick-questions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.quick-tag {
  cursor: pointer;
  font-size: 12px;
}

.msg-item {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  align-items: flex-start;
}

.msg-item.user {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.msg-item.user .msg-avatar {
  background: #e8f7e8;
}

.msg-body {
  max-width: 78%;
}

.msg-role {
  font-size: 11px;
  color: #aaa;
  margin-bottom: 3px;
}

.msg-item.user .msg-role {
  text-align: right;
}

.msg-content {
  background: #f5f7fa;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  line-height: 1.7;
  color: #333;
  word-break: break-word;
}

.msg-item.user .msg-content {
  background: #667eea;
  color: #fff;
}

.typing-content {
  color: #aaa;
  font-style: italic;
}

.typing-content .dot {
  animation: bounce 1.4s infinite ease-in-out;
  font-size: 20px;
  line-height: 1;
}

.typing-content .dot:nth-child(1) { animation-delay: 0s; }
.typing-content .dot:nth-child(2) { animation-delay: 0.2s; }
.typing-content .dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 80%, 100% { opacity: 0.3; }
  40% { opacity: 1; }
}

.panel-input {
  padding: 12px 16px;
  border-top: 1px solid #f0f0f0;
  background: #fafafa;
}

.input-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.input-hint {
  font-size: 11px;
  color: #bbb;
}
</style>
