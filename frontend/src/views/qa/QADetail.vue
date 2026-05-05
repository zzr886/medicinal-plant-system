<template>
  <div class="qa-detail-page page-container">
    <el-card v-loading="loading">
      <template v-if="question">
        <el-button :icon="Back" @click="$router.back()" class="back-btn">返回</el-button>

        <!-- 问题详情 -->
        <div class="question-section">
          <h1 class="question-title">{{ question.title }}</h1>
          <div class="question-meta">
            <el-tag :type="question.status === 'open' ? 'success' : 'info'" size="small">
              {{ question.status === 'open' ? '待回答' : '已解决' }}
            </el-tag>
            <span class="create-time">发布时间：{{ formatTime(question.createTime) }}</span>
          </div>
          <div class="question-content">
            <p>{{ question.content }}</p>
          </div>

          <!-- AI 助手入口 -->
          <div class="ai-helper">
            <el-button type="primary" :icon="ChatDotRound" @click="openAiDialog">
              <el-icon><MagicStick /></el-icon>
              让 AI 帮你回答
            </el-button>
          </div>
        </div>

        <el-divider>
          <span>回答 ({{ answers.length }})</span>
        </el-divider>

        <!-- 回答列表 -->
        <div class="answer-list">
          <el-card
            v-for="answer in answers"
            :key="answer.id"
            class="answer-card"
            shadow="hover"
          >
            <div class="answer-content">
              <p>{{ answer.content }}</p>
            </div>
            <div class="answer-meta">
              <span class="create-time">{{ formatTime(answer.createTime) }}</span>
            </div>
          </el-card>
        </div>

        <el-empty v-if="answers.length === 0" description="暂无回答" />

        <!-- 发布回答 -->
        <div class="publish-answer">
          <h3>我要回答</h3>
          <el-input
            v-model="answerContent"
            type="textarea"
            :rows="4"
            placeholder="请输入您的回答..."
          />
          <el-button type="primary" @click="handlePublishAnswer" :loading="publishLoading" style="margin-top: 15px">
            提交回答
          </el-button>
        </div>
      </template>

      <el-empty v-else description="未找到该问题" />
    </el-card>

    <!-- AI 助手对话框 -->
    <el-dialog
      v-model="aiDialogVisible"
      title="AI 药用植物助手"
      width="700px"
      :close-on-click-modal="false"
      class="ai-dialog"
    >
      <div class="ai-chat-container">
        <!-- 欢迎提示 -->
        <div v-if="aiMessages.length === 0" class="ai-welcome">
          <div class="ai-welcome-icon">
            <el-icon :size="48" color="#667eea"><MagicStick /></el-icon>
          </div>
          <h3>您好，我是 AI 药用植物助手</h3>
          <p>我可以根据系统知识库和专业知识，为您生成该问题的参考回答。</p>
          <p class="ai-welcome-tip">请注意：AI 回答仅供参考，不作为医疗建议。</p>
          <el-button type="primary" @click="generateAiAnswer" :loading="aiLoading">
            <el-icon><MagicStick /></el-icon>
            开始生成回答
          </el-button>
        </div>

        <!-- AI 对话记录 -->
        <div v-else class="ai-messages">
          <div
            v-for="(msg, index) in aiMessages"
            :key="index"
            class="ai-message"
            :class="msg.role"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'ai'" :size="24" color="#667eea"><MagicStick /></el-icon>
              <el-icon v-else :size="24" color="#67c23a"><User /></el-icon>
            </div>
            <div class="message-body">
              <div class="message-role">{{ msg.role === 'ai' ? 'AI 助手' : '您' }}</div>
              <div class="message-content" v-html="formatMessage(msg.content)"></div>
            </div>
          </div>

          <!-- AI 正在生成 -->
          <div v-if="aiLoading" class="ai-message ai typing">
            <div class="message-avatar">
              <el-icon :size="24" color="#667eea"><MagicStick /></el-icon>
            </div>
            <div class="message-body">
              <div class="message-role">AI 助手</div>
              <div class="message-content typing-content">
                <span class="dot">·</span><span class="dot">·</span><span class="dot">·</span>
                正在思考中...
              </div>
            </div>
          </div>
        </div>
      </div>

      <template #footer v-if="aiMessages.length > 0 && !aiLoading">
        <div class="ai-footer">
          <el-button @click="generateAiAnswer" :loading="aiLoading" type="primary">
            继续追问
          </el-button>
          <el-button @click="useAiAnswer" type="success">
            采纳此回答
          </el-button>
          <el-button @click="aiDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Back, ChatDotRound, MagicStick, User } from '@element-plus/icons-vue'
import { questionAPI, answerAPI, aiAPI } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const question = ref(null)
const answers = ref([])
const answerContent = ref('')
const publishLoading = ref(false)

// AI 对话相关
const aiDialogVisible = ref(false)
const aiLoading = ref(false)
const aiMessages = ref([])
const lastAiContent = ref('')

const loadQuestionDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const [questionRes, answerRes] = await Promise.all([
      questionAPI.getQuestionDetail(id),
      answerAPI.getAnswersByQuestionId(id)
    ])
    question.value = questionRes.data
    answers.value = answerRes.data || []
  } catch (error) {
    console.error('加载问题详情失败:', error)
  } finally {
    loading.value = false
  }
}

const handlePublishAnswer = async () => {
  if (!answerContent.value.trim()) {
    ElMessage.warning('请输入回答内容')
    return
  }

  publishLoading.value = true
  try {
    await answerAPI.publishAnswer({
      questionId: question.value.id,
      content: answerContent.value,
      userId: JSON.parse(localStorage.getItem('user') || '{}').id || null
    })
    ElMessage.success('回答成功')
    answerContent.value = ''
    const answerRes = await answerAPI.getAnswersByQuestionId(question.value.id)
    answers.value = answerRes.data || []
  } catch (error) {
    console.error('发布回答失败:', error)
  } finally {
    publishLoading.value = false
  }
}

const openAiDialog = () => {
  aiMessages.value = []
  lastAiContent.value = ''
  aiDialogVisible.value = true
}

const generateAiAnswer = async () => {
  if (!question.value) return

  aiLoading.value = true
  aiMessages.value.push({
    role: 'user',
    content: question.value.title + '\n' + question.value.content
  })

  try {
    const res = await aiAPI.chat(question.value.title + ' ' + question.value.content)
    const content = res.data || 'AI 暂时无法回答，请稍后再试。'
    lastAiContent.value = content
    aiMessages.value.push({
      role: 'ai',
      content: content
    })
  } catch (e) {
    const msg = e?.response?.data?.message || e?.message || '网络异常，请稍后再试'
    aiMessages.value.push({
      role: 'ai',
      content: '抱歉，AI 服务暂时不可用：' + msg
    })
  } finally {
    aiLoading.value = false
  }
}

const useAiAnswer = () => {
  if (lastAiContent.value) {
    answerContent.value = lastAiContent.value
    aiDialogVisible.value = false
    ElMessage.success('已采纳 AI 回答，请检查后提交')
  }
}

const formatMessage = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  loadQuestionDetail()
})
</script>

<style scoped>
.qa-detail-page {
  min-height: calc(100vh - 200px);
}

.back-btn {
  margin-bottom: 20px;
}

.question-section {
  margin-bottom: 30px;
}

.question-title {
  font-size: 24px;
  margin-bottom: 15px;
}

.question-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.create-time {
  color: #999;
  font-size: 14px;
}

.question-content {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  line-height: 1.8;
}

.ai-helper {
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px dashed #e4e7ed;
}

.answer-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
}

.answer-card {
  background: #fff;
}

.answer-content {
  margin-bottom: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
}

.answer-meta {
  text-align: right;
}

.publish-answer {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.publish-answer h3 {
  margin-bottom: 15px;
  font-size: 16px;
}

/* AI 对话样式 */
.ai-chat-container {
  min-height: 300px;
  max-height: 500px;
  overflow-y: auto;
}

.ai-welcome {
  text-align: center;
  padding: 40px 20px;
}

.ai-welcome-icon {
  margin-bottom: 16px;
}

.ai-welcome h3 {
  margin-bottom: 12px;
  font-size: 18px;
  color: #333;
}

.ai-welcome p {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}

.ai-welcome-tip {
  color: #e6a23c !important;
  font-size: 13px !important;
  margin-bottom: 24px !important;
}

.ai-messages {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 10px 0;
}

.ai-message {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.ai-message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ai-message.user .message-avatar {
  background: #e8f7e8;
}

.message-body {
  max-width: 80%;
}

.message-role {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.ai-message.user .message-role {
  text-align: right;
}

.message-content {
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.8;
  font-size: 14px;
  color: #333;
  white-space: pre-wrap;
}

.ai-message.user .message-content {
  background: #667eea;
  color: white;
}

.ai-message.ai .message-content {
  background: #f0f2f5;
}

.ai-message.ai .message-body {
  flex: 1;
}

.typing-content {
  color: #999;
  font-style: italic;
}

.typing-content .dot {
  animation: bounce 1.4s infinite ease-in-out;
  font-size: 20px;
}

.typing-content .dot:nth-child(1) { animation-delay: 0s; }
.typing-content .dot:nth-child(2) { animation-delay: 0.2s; }
.typing-content .dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 80%, 100% { opacity: 0.3; }
  40% { opacity: 1; }
}

.ai-footer {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

:deep(.ai-dialog .el-dialog__header) {
  border-bottom: 1px solid #eee;
}

:deep(.ai-dialog .el-dialog__body) {
  padding: 20px;
}
</style>
