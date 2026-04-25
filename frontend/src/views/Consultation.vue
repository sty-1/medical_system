<template>
  <div class="consultation-container">
    <el-card>
      <div slot="header" class="card-header">
        <span>在线问诊</span>
        <div class="header-right">
          <el-tag v-if="wsConnected" type="success" size="small">已连接</el-tag>
          <el-tag v-else type="danger" size="small">未连接</el-tag>
          <el-button
            v-if="userInfo.role === 2"
            :type="doctorOnline ? 'success' : 'info'"
            size="small"
            @click="toggleOnlineStatus"
          >
            {{ doctorOnline ? '在线接诊中' : '离线' }}
          </el-button>
        </div>
      </div>

      <div class="consultation-content">
        <div class="consultation-list">
          <template v-if="userInfo.role === 3">
            <div class="list-title">选择医生发起问诊</div>
            <div
              v-for="doctor in doctorList"
              :key="doctor.id"
              class="doctor-item"
              @click="showConsultationDialog(doctor)"
            >
              <div class="doctor-avatar">
                <el-icon :size="30"><User /></el-icon>
              </div>
              <div class="doctor-info">
                <div class="doctor-name">
                  {{ doctor.name || '医生' }}
                  <el-tag v-if="doctor.onlineStatus === 1" type="success" size="small" class="online-tag">在线</el-tag>
                  <el-tag v-else type="info" size="small" class="online-tag">离线</el-tag>
                </div>
                <div class="doctor-dept">{{ doctor.department }} - {{ doctor.title }}</div>
              </div>
            </div>

            <el-divider />

            <div class="list-title">我的问诊</div>
            <div
              v-for="item in myConsultations"
              :key="item.id"
              class="consultation-item"
              :class="{ active: currentConsultation?.id === item.id }"
              @click="selectConsultation(item)"
            >
              <div class="item-header">
                <span class="doctor-name-small">{{ item.doctorName || '医生' }}</span>
                <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusText(item.status) }}</el-tag>
              </div>
              <div class="item-content">{{ item.symptoms || '暂无症状描述' }}</div>
              <div class="item-time">{{ formatTime(item.createTime) }}</div>
            </div>
            <el-empty v-if="myConsultations.length === 0" description="暂无问诊记录" />
          </template>

          <template v-else-if="userInfo.role === 2">
            <div class="list-title">待处理问诊</div>
            <div
              v-for="item in pendingConsultations"
              :key="item.id"
              class="consultation-item pending-item"
              :class="{ active: currentConsultation?.id === item.id }"
              @click="selectConsultation(item)"
            >
              <div class="item-header">
                <span class="patient-name">{{ item.patientName || '患者' }}</span>
                <el-tag type="warning" size="small">待接诊</el-tag>
              </div>
              <div class="item-content">{{ item.symptoms || '暂无症状描述' }}</div>
              <div class="item-time">{{ formatTime(item.createTime) }}</div>
            </div>

            <el-divider v-if="activeConsultations.length > 0" />

            <div class="list-title" v-if="activeConsultations.length > 0">进行中的问诊</div>
            <div
              v-for="item in activeConsultations"
              :key="item.id"
              class="consultation-item"
              :class="{ active: currentConsultation?.id === item.id }"
              @click="selectConsultation(item)"
            >
              <div class="item-header">
                <span class="patient-name">{{ item.patientName || '患者' }}</span>
                <el-tag type="primary" size="small">进行中</el-tag>
              </div>
              <div class="item-content">{{ item.symptoms || '暂无症状描述' }}</div>
              <div class="item-time">{{ formatTime(item.createTime) }}</div>
            </div>

            <el-empty v-if="pendingConsultations.length === 0 && activeConsultations.length === 0" description="暂无问诊" />
          </template>

          <template v-else>
            <div class="list-title">所有问诊记录</div>
            <div
              v-for="item in allConsultations"
              :key="item.id"
              class="consultation-item"
              :class="{ active: currentConsultation?.id === item.id }"
              @click="selectConsultation(item)"
            >
              <div class="item-header">
                <span class="patient-name">{{ item.patientName || '患者' }}</span>
                <span class="doctor-name-small">{{ item.doctorName || '医生' }}</span>
                <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusText(item.status) }}</el-tag>
              </div>
              <div class="item-content">{{ item.symptoms || '暂无症状描述' }}</div>
              <div class="item-time">{{ formatTime(item.createTime) }}</div>
            </div>
            <el-empty v-if="allConsultations.length === 0" description="暂无问诊记录" />
          </template>
        </div>

        <div class="chat-area" v-if="currentConsultation">
          <div class="chat-header">
            <div class="chat-header-left">
              <span class="chat-target-name">
                {{ userInfo.role === 2 ? (currentConsultation.patientName || '患者') : (currentConsultation.doctorName || '医生') }}
              </span>
              <el-tag :type="getStatusType(currentConsultation.status)" size="small">
                {{ getStatusText(currentConsultation.status) }}
              </el-tag>
            </div>
            <div class="chat-header-right">
              <template v-if="userInfo.role === 2">
                <el-button
                  v-if="currentConsultation.status === '0'"
                  type="primary"
                  size="small"
                  @click="acceptConsultation"
                >
                  接诊
                </el-button>
                <el-button
                  v-if="currentConsultation.status === '0'"
                  type="danger"
                  size="small"
                  @click="rejectConsultation"
                >
                  拒绝
                </el-button>
                <el-button
                  v-if="currentConsultation.status === '1'"
                  type="warning"
                  size="small"
                  @click="finishDialogVisible = true"
                >
                  结束问诊
                </el-button>
              </template>
              <template v-else-if="userInfo.role === 3">
                <el-button
                  v-if="currentConsultation.status === '0'"
                  type="danger"
                  size="small"
                  @click="cancelConsultation"
                >
                  取消问诊
                </el-button>
                <el-button
                  v-if="currentConsultation.status === '1'"
                  type="warning"
                  size="small"
                  @click="patientFinishDialogVisible = true"
                >
                  结束问诊
                </el-button>
                <el-button
                  v-if="currentConsultation.status === '2' && !currentConsultation.hasRating"
                  type="primary"
                  size="small"
                  @click="rateDialogVisible = true"
                >
                  评价医生
                </el-button>
              </template>
            </div>
          </div>

          <div class="chat-messages" ref="messagesRef">
            <div class="system-notice" v-if="currentConsultation.status === '0' && userInfo.role === 3">
              <el-alert title="已发送问诊请求，等待医生接诊..." type="info" :closable="false" show-icon />
            </div>
            <div class="system-notice" v-if="currentConsultation.status === '0' && userInfo.role === 2">
              <el-alert title="患者发来问诊请求，请选择接诊或拒绝" type="warning" :closable="false" show-icon />
            </div>

            <div
              v-for="msg in messages"
              :key="msg.id || msg.tempId"
              class="message"
              :class="{ 'message-self': msg.senderId === userInfo.id }"
            >
              <div class="message-sender">{{ msg.senderName || (msg.senderRole === 2 ? '医生' : '患者') }}</div>
              <div class="message-content">{{ msg.content }}</div>
              <div class="message-time">{{ formatTime(msg.createTime) }}</div>
            </div>
          </div>

          <div class="consultation-info" v-if="currentConsultation.status === '2'">
            <el-divider content-position="left">问诊结果</el-divider>
            <div class="info-item" v-if="currentConsultation.diagnosis">
              <span class="info-label">诊断：</span>
              <span class="info-value">{{ currentConsultation.diagnosis }}</span>
            </div>
            <div class="info-item" v-if="currentConsultation.prescription">
              <span class="info-label">处方：</span>
              <span class="info-value">{{ currentConsultation.prescription }}</span>
            </div>
            <div class="info-item" v-if="currentConsultation.rating">
              <span class="info-label">评分：</span>
              <el-rate v-model="currentConsultation.rating" disabled />
            </div>
            <div class="info-item" v-if="currentConsultation.comment">
              <span class="info-label">评价：</span>
              <span class="info-value">{{ currentConsultation.comment }}</span>
            </div>
          </div>

          <div class="chat-input" v-if="currentConsultation.status === '1'">
            <el-input
              v-model="messageContent"
              placeholder="请输入消息内容，按 Enter 发送"
              @keyup.enter="sendMessage"
              :disabled="sending"
            >
              <template #append>
                <el-button @click="sendMessage" :loading="sending">发送</el-button>
              </template>
            </el-input>
          </div>

          <div class="chat-input" v-else-if="currentConsultation.status === '3'">
            <el-alert
              :title="currentConsultation.cancelledByPatient ? '问诊已取消' : '问诊已拒绝'"
              type="warning"
              :closable="false"
            />
          </div>

          <div class="chat-input" v-else-if="currentConsultation.status === '2'">
            <el-alert title="问诊已结束" type="success" :closable="false" />
          </div>
        </div>

        <el-empty v-else description="请选择问诊记录或发起问诊" />
      </div>
    </el-card>

    <el-dialog v-model="consultationDialogVisible" title="发起问诊" width="500px">
      <el-form :model="consultationForm" label-width="80px">
        <el-form-item label="医生">
          <el-input v-model="consultationForm.doctorName" disabled />
        </el-form-item>
        <el-form-item label="症状描述">
          <el-input v-model="consultationForm.symptoms" type="textarea" rows="4" placeholder="请描述您的症状" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="consultationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConsultation" :loading="submitting">提交问诊</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="finishDialogVisible" title="结束问诊" width="500px">
      <el-form :model="finishForm" label-width="80px">
        <el-form-item label="诊断">
          <el-input v-model="finishForm.diagnosis" type="textarea" rows="3" placeholder="请输入诊断结果" />
        </el-form-item>
        <el-form-item label="处方">
          <el-input v-model="finishForm.prescription" type="textarea" rows="3" placeholder="请输入处方建议" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="finishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="finishConsultation">确定结束</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="patientFinishDialogVisible" title="结束问诊" width="400px">
      <p>确定要结束本次问诊吗？</p>
      <div slot="footer">
        <el-button @click="patientFinishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="patientFinishConsultation">确定结束</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="rateDialogVisible" title="评价医生" width="500px">
      <el-form :model="rateForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="rateForm.rating" size="large" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input v-model="rateForm.comment" type="textarea" rows="3" placeholder="请输入对医生的评价" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRating">提交评价</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import { ElMessage, ElNotification } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'Consultation',
  components: { User },
  setup() {
    const myConsultations = ref([])
    const pendingConsultations = ref([])
    const activeConsultations = ref([])
    const allConsultations = ref([])
    const doctorList = ref([])
    const currentConsultation = ref(null)
    const messages = ref([])
    const messageContent = ref('')
    const messagesRef = ref(null)
    const userInfo = ref({})
    const wsConnected = ref(false)
    const doctorOnline = ref(false)
    const sending = ref(false)
    const submitting = ref(false)

    const consultationDialogVisible = ref(false)
    const finishDialogVisible = ref(false)
    const patientFinishDialogVisible = ref(false)
    const rateDialogVisible = ref(false)

    const consultationForm = ref({
      doctorId: null,
      doctorName: '',
      symptoms: ''
    })
    const finishForm = ref({
      diagnosis: '',
      prescription: ''
    })
    const rateForm = ref({
      rating: 5,
      comment: ''
    })

    let ws = null
    let pingInterval = null
    let reconnectTimer = null
    let pollingInterval = null
    let lastMessageId = 0

    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    }

    const initWebSocket = () => {
      const token = localStorage.getItem('token')
      if (!token) return

      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      const host = window.location.host
      const wsUrl = `${protocol}//${host}/ws/consultation?token=${token}`

      console.log('[WebSocket] 正在连接:', wsUrl.replace(/token=.+/, 'token=***'))

      try {
        ws = new WebSocket(wsUrl)
      } catch (e) {
        console.error('[WebSocket] 创建连接失败:', e)
        startPolling()
        return
      }

      ws.onopen = () => {
        wsConnected.value = true
        console.log('[WebSocket] 连接已建立')
        startPing()
        stopPolling()
      }

      ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          console.log('[WebSocket] 收到消息:', data.type, data.consultationId || '')
          handleWebSocketMessage(data)
        } catch (e) {
          console.error('[WebSocket] 解析消息失败:', e)
        }
      }

      ws.onclose = (event) => {
        wsConnected.value = false
        console.log('[WebSocket] 连接关闭, code:', event.code, 'reason:', event.reason)
        stopPing()
        scheduleReconnect()
        startPolling()
      }

      ws.onerror = (error) => {
        console.error('[WebSocket] 连接错误')
        wsConnected.value = false
      }
    }

    const startPing = () => {
      stopPing()
      pingInterval = setInterval(() => {
        if (ws && ws.readyState === WebSocket.OPEN) {
          ws.send(JSON.stringify({ type: 'PING' }))
        }
      }, 30000)
    }

    const stopPing = () => {
      if (pingInterval) {
        clearInterval(pingInterval)
        pingInterval = null
      }
    }

    const scheduleReconnect = () => {
      if (reconnectTimer) clearTimeout(reconnectTimer)
      reconnectTimer = setTimeout(() => {
        console.log('[WebSocket] 尝试重新连接...')
        initWebSocket()
      }, 5000)
    }

    const startPolling = () => {
      stopPolling()
      if (currentConsultation.value && currentConsultation.value.status === '1') {
        pollingInterval = setInterval(() => {
          if (!wsConnected.value && currentConsultation.value && currentConsultation.value.status === '1') {
            pollNewMessages()
          }
        }, 3000)
      }
    }

    const stopPolling = () => {
      if (pollingInterval) {
        clearInterval(pollingInterval)
        pollingInterval = null
      }
    }

    const pollNewMessages = async () => {
      if (!currentConsultation.value) return
      try {
        const res = await request.get(`/consultation/${currentConsultation.value.id}/messages`)
        const serverMessages = res.data || []
        if (serverMessages.length > messages.value.length) {
          messages.value = serverMessages
          if (serverMessages.length > 0) {
            lastMessageId = Math.max(lastMessageId, serverMessages[serverMessages.length - 1].id || 0)
          }
          scrollToBottom()
        }
      } catch (error) {
        console.error('[Polling] 轮询消息失败:', error)
      }
    }

    const handleWebSocketMessage = (data) => {
      switch (data.type) {
        case 'CHAT':
          handleChatMessage(data)
          break
        case 'CONSULTATION_REQUEST':
          handleConsultationRequest(data)
          break
        case 'CONSULTATION_CREATED':
          handleConsultationCreated(data)
          break
        case 'CONSULTATION_ACCEPTED':
          handleConsultationAccepted(data)
          break
        case 'CONSULTATION_REJECTED':
          handleConsultationRejected(data)
          break
        case 'CONSULTATION_FINISHED':
          handleConsultationFinished(data)
          break
        case 'CONSULTATION_CANCELLED':
          handleConsultationCancelled(data)
          break
        case 'ERROR':
          ElMessage.error(data.message)
          break
        case 'PONG':
          break
      }
    }

    const handleChatMessage = (data) => {
      if (!currentConsultation.value) return
      const wsConsultationId = Number(data.consultationId)
      const currentId = Number(currentConsultation.value.id)
      if (wsConsultationId !== currentId) return

      const existingIdx = messages.value.findIndex(m => {
        if (m.id && Number(m.id) === Number(data.messageId)) return true
        if (m.tempId && m.senderId === data.senderId && m.content === data.content && !m.id) return true
        return false
      })

      if (existingIdx >= 0) {
        messages.value[existingIdx] = {
          ...messages.value[existingIdx],
          id: data.messageId,
          senderName: data.senderName,
          createTime: data.createTime
        }
      } else {
        messages.value.push({
          id: data.messageId,
          consultationId: wsConsultationId,
          senderId: data.senderId,
          senderRole: data.senderRole,
          senderName: data.senderName,
          content: data.content,
          messageType: data.messageType,
          createTime: data.createTime
        })
      }

      lastMessageId = Math.max(lastMessageId, data.messageId || 0)
      scrollToBottom()
    }

    const handleConsultationRequest = (data) => {
      ElNotification({
        title: '新的问诊请求',
        message: `患者 ${data.patientName} 请求问诊，症状：${data.symptoms}`,
        type: 'warning',
        duration: 0
      })
      loadPendingConsultations()
      loadActiveConsultations()
    }

    const handleConsultationCreated = (data) => {
      ElMessage.success('问诊请求已发送，等待医生接诊')
      loadMyConsultations()
      if (!currentConsultation.value) {
        const newConsultation = {
          id: data.consultationId,
          doctorId: data.doctorId,
          symptoms: data.symptoms,
          status: data.status,
          createTime: data.createTime
        }
        selectConsultation(newConsultation)
      }
    }

    const handleConsultationAccepted = (data) => {
      ElMessage.success('医生已接诊，可以开始对话了')
      if (currentConsultation.value && Number(data.consultationId) === Number(currentConsultation.value.id)) {
        currentConsultation.value.status = '1'
      }
      loadMyConsultations()
      loadPendingConsultations()
      loadActiveConsultations()
    }

    const handleConsultationRejected = (data) => {
      ElMessage.warning('医生拒绝了您的问诊请求')
      if (currentConsultation.value && Number(data.consultationId) === Number(currentConsultation.value.id)) {
        currentConsultation.value.status = '3'
      }
      loadMyConsultations()
      loadPendingConsultations()
      loadActiveConsultations()
    }

    const handleConsultationFinished = (data) => {
      const finishText = data.finishBy === '医生' ? '医生已结束问诊' : '患者已结束问诊'
      ElMessage.info(finishText)
      if (currentConsultation.value && Number(data.consultationId) === Number(currentConsultation.value.id)) {
        currentConsultation.value.status = '2'
        currentConsultation.value.diagnosis = data.diagnosis
        currentConsultation.value.prescription = data.prescription
      }
      loadMyConsultations()
      loadActiveConsultations()
    }

    const handleConsultationCancelled = (data) => {
      ElMessage.info('问诊已取消')
      if (currentConsultation.value && Number(data.consultationId) === Number(currentConsultation.value.id)) {
        currentConsultation.value.status = '3'
        currentConsultation.value.cancelledByPatient = true
      }
      loadMyConsultations()
      loadPendingConsultations()
      loadActiveConsultations()
    }

    const loadDoctors = async () => {
      try {
        const res = await request.get('/consultation/doctors')
        doctorList.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const loadMyConsultations = async () => {
      if (userInfo.value.role !== 3) return
      try {
        const res = await request.get('/consultation/list')
        myConsultations.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const loadPendingConsultations = async () => {
      if (userInfo.value.role !== 2) return
      try {
        const res = await request.get('/consultation/pending')
        pendingConsultations.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const loadActiveConsultations = async () => {
      if (userInfo.value.role !== 2) return
      try {
        const res = await request.get('/consultation/active')
        activeConsultations.value = (res.data || []).filter(c => c.status === '1')
      } catch (error) {
        console.error(error)
      }
    }

    const loadAllConsultations = async () => {
      if (userInfo.value.role !== 1) return
      try {
        const res = await request.get('/consultation/list')
        allConsultations.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const showConsultationDialog = (doctor) => {
      consultationForm.value = {
        doctorId: doctor.id,
        doctorName: doctor.name || doctor.department + '医生',
        symptoms: ''
      }
      consultationDialogVisible.value = true
    }

    const submitConsultation = async () => {
      if (!consultationForm.value.symptoms.trim()) {
        ElMessage.warning('请描述症状')
        return
      }
      submitting.value = true
      try {
        if (ws && ws.readyState === WebSocket.OPEN) {
          ws.send(JSON.stringify({
            type: 'CONSULTATION_REQUEST',
            doctorId: consultationForm.value.doctorId,
            symptoms: consultationForm.value.symptoms
          }))
          consultationDialogVisible.value = false
        } else {
          ElMessage.error('WebSocket未连接，请刷新页面重试')
        }
      } catch (error) {
        console.error(error)
        ElMessage.error('发起问诊失败')
      } finally {
        submitting.value = false
      }
    }

    const selectConsultation = async (item) => {
      stopPolling()
      currentConsultation.value = { ...item }
      messages.value = []
      await loadMessages(item.id)
      if (userInfo.value.role === 3 && item.status === '2') {
        await checkRatingStatus(item.id)
      }
      if (item.status === '1' && !wsConnected.value) {
        startPolling()
      }
    }

    const loadMessages = async (consultationId) => {
      try {
        const res = await request.get(`/consultation/${consultationId}/messages`)
        messages.value = res.data || []
        if (messages.value.length > 0) {
          const lastMsg = messages.value[messages.value.length - 1]
          lastMessageId = Math.max(lastMessageId, lastMsg.id || 0)
        }
        scrollToBottom()
      } catch (error) {
        console.error(error)
      }
    }

    const checkRatingStatus = async (consultationId) => {
      try {
        const res = await request.get(`/consultation/${consultationId}`)
        if (res.data) {
          currentConsultation.value.hasRating = res.data.rating && res.data.rating > 0
          currentConsultation.value.diagnosis = res.data.diagnosis
          currentConsultation.value.prescription = res.data.prescription
          currentConsultation.value.rating = res.data.rating
          currentConsultation.value.comment = res.data.comment
        }
      } catch (error) {
        console.error(error)
      }
    }

    const sendMessage = async () => {
      if (!messageContent.value.trim()) return
      if (!currentConsultation.value || currentConsultation.value.status !== '1') return
      if (!ws || ws.readyState !== WebSocket.OPEN) {
        ElMessage.error('连接已断开，请刷新页面')
        return
      }

      const content = messageContent.value.trim()
      messageContent.value = ''
      sending.value = true

      const tempId = 'temp_' + Date.now()
      messages.value.push({
        tempId,
        consultationId: currentConsultation.value.id,
        senderId: userInfo.value.id,
        senderRole: userInfo.value.role,
        senderName: userInfo.value.name || '我',
        content,
        messageType: 'text',
        createTime: new Date().toLocaleString()
      })
      scrollToBottom()

      try {
        ws.send(JSON.stringify({
          type: 'CHAT',
          consultationId: currentConsultation.value.id,
          content
        }))
      } catch (error) {
        console.error(error)
        ElMessage.error('消息发送失败')
      } finally {
        sending.value = false
      }
    }

    const acceptConsultation = () => {
      if (!ws || ws.readyState !== WebSocket.OPEN) {
        ElMessage.error('连接已断开，请刷新页面')
        return
      }
      ws.send(JSON.stringify({
        type: 'CONSULTATION_ACCEPT',
        consultationId: currentConsultation.value.id
      }))
    }

    const rejectConsultation = () => {
      if (!ws || ws.readyState !== WebSocket.OPEN) {
        ElMessage.error('连接已断开，请刷新页面')
        return
      }
      ws.send(JSON.stringify({
        type: 'CONSULTATION_REJECT',
        consultationId: currentConsultation.value.id
      }))
    }

    const cancelConsultation = () => {
      if (!ws || ws.readyState !== WebSocket.OPEN) {
        ElMessage.error('连接已断开，请刷新页面')
        return
      }
      ws.send(JSON.stringify({
        type: 'CONSULTATION_CANCEL',
        consultationId: currentConsultation.value.id
      }))
    }

    const finishConsultation = async () => {
      if (!ws || ws.readyState !== WebSocket.OPEN) {
        ElMessage.error('连接已断开，请刷新页面')
        return
      }
      ws.send(JSON.stringify({
        type: 'CONSULTATION_FINISH',
        consultationId: currentConsultation.value.id,
        diagnosis: finishForm.value.diagnosis,
        prescription: finishForm.value.prescription
      }))
      finishDialogVisible.value = false
      finishForm.value = { diagnosis: '', prescription: '' }
    }

    const patientFinishConsultation = () => {
      if (!ws || ws.readyState !== WebSocket.OPEN) {
        ElMessage.error('连接已断开，请刷新页面')
        return
      }
      ws.send(JSON.stringify({
        type: 'CONSULTATION_FINISH',
        consultationId: currentConsultation.value.id,
        diagnosis: '',
        prescription: ''
      }))
      patientFinishDialogVisible.value = false
    }

    const submitRating = async () => {
      try {
        await request.post('/consultation/rate', {
          id: currentConsultation.value.id,
          rating: rateForm.value.rating,
          comment: rateForm.value.comment
        })
        ElMessage.success('评价成功')
        rateDialogVisible.value = false
        currentConsultation.value.hasRating = true
        currentConsultation.value.rating = rateForm.value.rating
        currentConsultation.value.comment = rateForm.value.comment
      } catch (error) {
        console.error(error)
      }
    }

    const toggleOnlineStatus = async () => {
      try {
        const newStatus = doctorOnline.value ? 0 : 1
        await request.post('/consultation/online', { onlineStatus: newStatus })
        doctorOnline.value = !doctorOnline.value
        ElMessage.success(doctorOnline.value ? '已上线' : '已离线')
      } catch (error) {
        console.error(error)
      }
    }

    const scrollToBottom = () => {
      nextTick(() => {
        if (messagesRef.value) {
          messagesRef.value.scrollTop = messagesRef.value.scrollHeight
        }
      })
    }

    const getStatusType = (status) => {
      const types = { '0': 'warning', '1': 'primary', '2': 'success', '3': 'info' }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = { '0': '待接诊', '1': '进行中', '2': '已完成', '3': '已取消' }
      return texts[status] || '未知'
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString()
    }

    const loadDoctorOnlineStatus = async () => {
      if (userInfo.value.role !== 2) return
      try {
        const res = await request.get('/consultation/doctors')
        const doctors = res.data || []
        const currentDoctor = doctors.find(d => d.userId === userInfo.value.id)
        if (currentDoctor) {
          doctorOnline.value = currentDoctor.onlineStatus === 1
        }
      } catch (error) {
        console.error(error)
      }
    }

    onMounted(() => {
      getUserInfo()
      initWebSocket()

      if (userInfo.value.role === 3) {
        loadDoctors()
        loadMyConsultations()
      } else if (userInfo.value.role === 2) {
        loadPendingConsultations()
        loadActiveConsultations()
        loadDoctorOnlineStatus()
      } else {
        loadAllConsultations()
      }
    })

    onBeforeUnmount(() => {
      stopPing()
      stopPolling()
      if (reconnectTimer) clearTimeout(reconnectTimer)
      if (ws) {
        ws.close()
        ws = null
      }
    })

    return {
      myConsultations,
      pendingConsultations,
      activeConsultations,
      allConsultations,
      doctorList,
      currentConsultation,
      messages,
      messageContent,
      messagesRef,
      userInfo,
      wsConnected,
      doctorOnline,
      sending,
      submitting,
      consultationDialogVisible,
      finishDialogVisible,
      patientFinishDialogVisible,
      rateDialogVisible,
      consultationForm,
      finishForm,
      rateForm,
      showConsultationDialog,
      submitConsultation,
      selectConsultation,
      sendMessage,
      acceptConsultation,
      rejectConsultation,
      cancelConsultation,
      finishConsultation,
      patientFinishConsultation,
      submitRating,
      toggleOnlineStatus,
      getStatusType,
      getStatusText,
      formatTime
    }
  }
}
</script>

<style scoped>
.consultation-container {
  height: calc(100vh - 100px);
}

.consultation-content {
  display: flex;
  height: calc(100vh - 180px);
}

.consultation-list {
  width: 320px;
  border-right: 1px solid #e6e6e6;
  overflow-y: auto;
  padding: 10px;
}

.list-title {
  font-weight: bold;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.doctor-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.doctor-item:hover {
  border-color: #2e8b57;
  background-color: #f0f7f4;
}

.doctor-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #2e8b57;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.doctor-info {
  flex: 1;
}

.doctor-name {
  font-weight: bold;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.online-tag {
  transform: scale(0.85);
}

.doctor-dept {
  color: #666;
  font-size: 12px;
}

.consultation-item {
  padding: 12px;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.consultation-item:hover {
  border-color: #2e8b57;
}

.consultation-item.active {
  border-color: #2e8b57;
  background-color: #f0f7f4;
}

.pending-item {
  border-left: 3px solid #e6a23c;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  flex-wrap: wrap;
  gap: 4px;
}

.patient-name {
  font-weight: bold;
}

.doctor-name-small {
  font-size: 12px;
  color: #666;
}

.item-content {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-time {
  color: #999;
  font-size: 12px;
}

.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  padding: 15px;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chat-target-name {
  font-weight: bold;
  font-size: 16px;
}

.chat-header-right {
  display: flex;
  gap: 8px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
}

.system-notice {
  margin-bottom: 15px;
}

.message {
  margin-bottom: 15px;
  max-width: 70%;
}

.message-self {
  margin-left: auto;
}

.message-sender {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.message-self .message-sender {
  text-align: right;
}

.message-content {
  padding: 10px 14px;
  background-color: #f0f0f0;
  border-radius: 12px;
  line-height: 1.5;
  word-break: break-word;
}

.message-self .message-content {
  background-color: #2e8b57;
  color: #fff;
  border-radius: 12px 12px 4px 12px;
}

.message-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 4px;
}

.message-self .message-time {
  text-align: right;
}

.consultation-info {
  padding: 15px;
  background-color: #f0f7f4;
  border-top: 1px solid #c8e6c9;
}

.info-item {
  margin-bottom: 10px;
}

.info-label {
  font-weight: bold;
  color: #2e8b57;
}

.info-value {
  color: #333;
}

.chat-input {
  padding: 15px;
  border-top: 1px solid #e6e6e6;
}
</style>
