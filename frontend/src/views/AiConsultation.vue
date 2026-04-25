<template>
  <div class="ai-consultation-container">
    <el-card>
      <div slot="header" class="card-header">
        <div class="header-content">
          <div class="header-left">
            <el-icon class="ai-icon"><MagicStick /></el-icon>
            <span>AI智能问诊</span>
          </div>
          <div class="header-right">
            <el-button link @click="clearHistory">
              <el-icon><Delete /></el-icon>
              清空对话
            </el-button>
          </div>
        </div>
      </div>
      
      <div class="ai-consultation-content">
        <div class="chat-area">
          <div class="welcome-message" v-if="messages.length === 0">
            <div class="welcome-icon">
              <el-icon :size="60"><MagicStick /></el-icon>
            </div>
            <div class="welcome-title">欢迎使用AI智能问诊</div>
            <div class="welcome-desc">
              我是您的AI医疗助手，可以为您提供初步的健康咨询和建议。
              请描述您的症状或健康问题，我会尽力为您提供帮助。
            </div>
            <div class="quick-questions">
              <div class="quick-title">常见问题：</div>
              <div class="quick-list">
                <el-tag 
                  v-for="(q, index) in quickQuestions" 
                  :key="index"
                  class="quick-tag"
                  @click="sendQuickQuestion(q)"
                >
                  {{ q }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <div class="chat-messages" ref="messagesRef" v-else>
            <div
              v-for="(msg, index) in messages"
              :key="index"
              class="message"
              :class="{ 'message-ai': msg.role === 'assistant', 'message-user': msg.role === 'user' }"
            >
              <div class="message-avatar">
                <el-icon v-if="msg.role === 'assistant'" :size="24"><MagicStick /></el-icon>
                <el-icon v-else :size="24"><User /></el-icon>
              </div>
              <div class="message-body">
                <div class="message-content" v-html="formatContent(msg.content)"></div>
                <div class="message-time">{{ formatTime(msg.createTime) }}</div>
              </div>
            </div>
            <div v-if="isLoading" class="loading-indicator">
              <el-icon class="loading-icon"><Loading /></el-icon>
              <span>AI正在思考中...</span>
            </div>
          </div>
          
          <div class="chat-input">
            <div class="input-wrapper">
              <el-input
                v-model="userInput"
                type="textarea"
                :rows="2"
                placeholder="请描述您的症状或健康问题..."
                @keydown.enter.ctrl="sendMessage"
                :disabled="isLoading"
              />
              <el-button 
                type="primary" 
                :loading="isLoading"
                @click="sendMessage"
                :disabled="!userInput.trim() || isLoading"
              >
                <el-icon v-if="!isLoading"><Promotion /></el-icon>
                发送
              </el-button>
            </div>
            <div class="input-tip">按 Ctrl + Enter 发送</div>
          </div>
        </div>
        
        <div class="sidebar">
          <el-card class="history-card">
            <div slot="header" class="sidebar-header">
              <span>历史记录</span>
            </div>
            <div class="history-list" v-if="historyList.length > 0">
              <div
                v-for="(item, index) in historyList"
                :key="index"
                class="history-item"
                @click="loadHistory(item)"
              >
                <div class="history-title">{{ item.title }}</div>
                <div class="history-time">{{ formatDate(item.createTime) }}</div>
              </div>
            </div>
            <el-empty v-else description="暂无历史记录" :image-size="60" />
          </el-card>
          
          <el-card class="tips-card">
            <div slot="header" class="sidebar-header">
              <span>使用提示</span>
            </div>
            <div class="tips-content">
              <div class="tip-item">
                <el-icon><InfoFilled /></el-icon>
                <span>AI问诊仅供参考，不能替代专业医疗诊断</span>
              </div>
              <div class="tip-item">
                <el-icon><WarningFilled /></el-icon>
                <span>如症状严重，请立即就医</span>
              </div>
              <div class="tip-item">
                <el-icon><FirstAidKit /></el-icon>
                <span>请尽可能详细描述症状</span>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, User, Delete, Promotion, Loading, InfoFilled, WarningFilled, FirstAidKit } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'AiConsultation',
  components: { MagicStick, User, Delete, Promotion, Loading, InfoFilled, WarningFilled, FirstAidKit },
  setup() {
    const messages = ref([])
    const historyList = ref([])
    const userInput = ref('')
    const isLoading = ref(false)
    const messagesRef = ref(null)
    
    const quickQuestions = [
      '头痛怎么办？',
      '感冒了吃什么药？',
      '胃痛是什么原因？',
      '如何预防感冒？',
      '高血压饮食注意什么？',
      '儿童发烧怎么办？'
    ]

    const sendQuickQuestion = (question) => {
      userInput.value = question
      sendMessage()
    }

    const sendMessage = async () => {
      if (!userInput.value.trim() || isLoading.value) return
      
      const userMessage = {
        role: 'user',
        content: userInput.value.trim(),
        createTime: new Date()
      }
      messages.value.push(userMessage)
      
      const query = userInput.value
      userInput.value = ''
      isLoading.value = true
      
      await nextTick()
      scrollToBottom()
      
      try {
        const res = await request.post('/ai/consult', {
          message: query,
          history: messages.value.slice(-10).map(m => ({
            role: m.role,
            content: m.content
          }))
        })
        
        const aiMessage = {
          role: 'assistant',
          content: res.data?.content || '抱歉，我暂时无法回答您的问题，请稍后再试。',
          createTime: new Date()
        }
        messages.value.push(aiMessage)
        
        saveToHistory(query, aiMessage.content)
      } catch (error) {
        console.error(error)
        ElMessage.error('AI响应失败，请稍后重试')
        
        const errorMessage = {
          role: 'assistant',
          content: '抱歉，服务暂时不可用。请您稍后再试，或联系人工客服。',
          createTime: new Date()
        }
        messages.value.push(errorMessage)
      } finally {
        isLoading.value = false
        await nextTick()
        scrollToBottom()
      }
    }

    const saveToHistory = (question, answer) => {
      const history = JSON.parse(localStorage.getItem('aiConsultHistory') || '[]')
      const newItem = {
        title: question.substring(0, 20) + (question.length > 20 ? '...' : ''),
        question,
        answer,
        createTime: new Date().getTime()
      }
      history.unshift(newItem)
      if (history.length > 10) history.pop()
      localStorage.setItem('aiConsultHistory', JSON.stringify(history))
      loadHistoryList()
    }

    const loadHistoryList = () => {
      const history = JSON.parse(localStorage.getItem('aiConsultHistory') || '[]')
      historyList.value = history
    }

    const loadHistory = (item) => {
      messages.value = [
        {
          role: 'user',
          content: item.question,
          createTime: item.createTime
        },
        {
          role: 'assistant',
          content: item.answer,
          createTime: item.createTime
        }
      ]
      nextTick(() => scrollToBottom())
    }

    const clearHistory = () => {
      messages.value = []
      localStorage.removeItem('aiConsultHistory')
      historyList.value = []
      ElMessage.success('对话已清空')
    }

    const formatContent = (content) => {
      if (!content) return ''
      return content
        .replace(/\n/g, '<br>')
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.*?)\*/g, '<em>$1</em>')
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    }

    const formatDate = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleDateString('zh-CN')
    }

    const scrollToBottom = () => {
      nextTick(() => {
        if (messagesRef.value) {
          messagesRef.value.scrollTop = messagesRef.value.scrollHeight
        }
      })
    }

    onMounted(() => {
      loadHistoryList()
    })

    return {
      messages,
      historyList,
      userInput,
      isLoading,
      messagesRef,
      quickQuestions,
      sendQuickQuestion,
      sendMessage,
      loadHistory,
      clearHistory,
      formatContent,
      formatTime,
      formatDate
    }
  }
}
</script>

<style scoped>
.ai-consultation-container {
  height: calc(100vh - 100px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  color: #2e8b57;
}

.ai-icon {
  font-size: 20px;
  color: #2e8b57;
}

.header-right {
  display: flex;
  align-items: center;
}

.ai-consultation-content {
  display: flex;
  height: calc(100vh - 180px);
  gap: 20px;
}

.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e6e6e6;
  overflow: hidden;
}

.welcome-message {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  text-align: center;
}

.welcome-icon {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 20px;
}

.welcome-title {
  font-size: 24px;
  font-weight: bold;
  color: #2e8b57;
  margin-bottom: 10px;
}

.welcome-desc {
  color: #666;
  max-width: 500px;
  line-height: 1.6;
  margin-bottom: 30px;
}

.quick-questions {
  width: 100%;
  max-width: 600px;
}

.quick-title {
  font-weight: bold;
  margin-bottom: 15px;
  color: #333;
}

.quick-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-tag:hover {
  background-color: #2e8b57;
  color: white;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  display: flex;
  margin-bottom: 20px;
  gap: 12px;
}

.message-user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message-ai .message-avatar {
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  color: white;
}

.message-user .message-avatar {
  background: #f0f0f0;
  color: #666;
}

.message-body {
  max-width: 70%;
}

.message-user .message-body {
  text-align: right;
}

.message-content {
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.6;
  word-break: break-word;
}

.message-ai .message-content {
  background-color: #f0f7f4;
  color: #333;
  border: 1px solid #c8e6c9;
}

.message-user .message-content {
  background-color: #2e8b57;
  color: white;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.loading-indicator {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  color: #999;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.chat-input {
  padding: 15px;
  border-top: 1px solid #e6e6e6;
  background: #fafafa;
}

.input-wrapper {
  display: flex;
  gap: 10px;
}

.input-wrapper .el-textarea {
  flex: 1;
}

.input-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

.sidebar {
  width: 280px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.history-card,
.tips-card {
  height: fit-content;
}

.sidebar-header {
  font-weight: bold;
  color: #333;
}

.history-list {
  max-height: 300px;
  overflow-y: auto;
}

.history-item {
  padding: 10px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  transition: all 0.3s;
}

.history-item:hover {
  background-color: #f0f7f4;
}

.history-item:last-child {
  border-bottom: none;
}

.history-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-time {
  font-size: 12px;
  color: #999;
}

.tips-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

.tip-item .el-icon {
  color: #2e8b57;
  flex-shrink: 0;
  margin-top: 2px;
}
</style>
