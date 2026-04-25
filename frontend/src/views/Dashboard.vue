<template>
  <div class="dashboard">
    <el-row :gutter="20" v-if="userInfo.role === 3">
      <el-col :span="8" v-for="(item, index) in quickActions" :key="index">
        <el-card class="quick-card" @click="handleQuickAction(item.path)" :body-style="{ padding: '0' }">
          <div class="quick-content">
            <div class="quick-icon" :style="{ background: item.color }">
              <el-icon :size="36"><component :is="item.icon" /></el-icon>
            </div>
            <div class="quick-text">
              <div class="quick-title">{{ item.title }}</div>
              <div class="quick-desc">{{ item.desc }}</div>
            </div>
            <el-icon class="quick-arrow"><ArrowRight /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" v-if="userInfo.role === 2">
      <el-col :span="6" v-for="(stat, index) in doctorStats" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="28"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
          <div class="stat-trend" v-if="stat.trend">
            <el-icon :class="stat.trend > 0 ? 'trend-up' : 'trend-down'">
              <component :is="stat.trend > 0 ? 'ArrowUp' : 'ArrowDown'" />
            </el-icon>
            <span>{{ Math.abs(stat.trend) }}%</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" v-if="userInfo.role === 1">
      <el-col :span="6" v-for="(stat, index) in adminStats" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="28"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
          <div class="stat-trend" v-if="stat.trend">
            <el-icon :class="stat.trend > 0 ? 'trend-up' : 'trend-down'">
              <component :is="stat.trend > 0 ? 'ArrowUp' : 'ArrowDown'" />
            </el-icon>
            <span>{{ Math.abs(stat.trend) }}%</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card" :body-style="{ padding: '24px' }">
      <div class="welcome-content">
        <div class="welcome-left">
          <el-icon class="welcome-icon"><Sunny /></el-icon>
          <div class="welcome-text">
            <h3>欢迎回来，{{ userInfo.name }} {{ getRoleText(userInfo.role) }}</h3>
            <p>{{ welcomeMessage }}</p>
          </div>
        </div>
        <div class="welcome-right">
          <el-tag type="info" effect="plain" round>
            <el-icon><Calendar /></el-icon>
            {{ currentDate }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card class="info-card" :body-style="{ padding: '0' }">
          <template #header>
            <div class="card-header-custom">
              <el-icon><FirstAidKit /></el-icon>
              <span>推荐医生</span>
            </div>
          </template>
          <div class="doctor-list">
            <div v-for="doctor in recommendedDoctors" :key="doctor.id" class="doctor-item">
              <el-avatar :size="56" :src="doctor.avatar" class="doctor-avatar">
                {{ doctor.name?.charAt(0) }}
              </el-avatar>
              <div class="doctor-info">
                <div class="doctor-name">{{ doctor.name }}</div>
                <div class="doctor-dept">
                  <el-tag size="small" type="success" effect="plain">{{ doctor.department }}</el-tag>
                  <span class="doctor-title">{{ doctor.title }}</span>
                </div>
                <div class="doctor-specialty">
                  <el-icon><Aim /></el-icon>
                  {{ doctor.specialty }}
                </div>
              </div>
              <el-button type="primary" size="small" round @click="handleBookDoctor(doctor)">
                预约
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="info-card" :body-style="{ padding: '0' }">
          <template #header>
            <div class="card-header-custom">
              <el-icon><List /></el-icon>
              <span>最近预约</span>
            </div>
          </template>
          <el-table :data="recentAppointments" stripe style="width: 100%">
            <el-table-column prop="patientName" label="患者" min-width="80" />
            <el-table-column prop="department" label="科室" min-width="80" />
            <el-table-column prop="appointmentTime" label="时间" min-width="100">
              <template #default="{ row }">
                {{ formatTime(row.appointmentTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" min-width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small" effect="dark">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  User, ChatDotRound, Document, Calendar, Bell, UserFilled, FirstAidKit,
  ArrowRight, ArrowUp, ArrowDown, Sunny, Aim, List
} from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'Dashboard',
  components: { 
    User, ChatDotRound, Document, Calendar, Bell, UserFilled, FirstAidKit,
    ArrowRight, ArrowUp, ArrowDown, Sunny, Aim, List
  },
  setup() {
    const router = useRouter()
    const userInfo = ref({})
    const currentDate = ref('')
    const todayAppointments = ref(0)
    const pendingConsultations = ref(0)
    const pendingRecords = ref(0)
    const pendingPrescriptions = ref(0)
    const totalUsers = ref(0)
    const totalDoctors = ref(0)
    const totalAppointments = ref(0)
    const totalMedicines = ref(0)
    const recommendedDoctors = ref([])
    const recentAppointments = ref([])
    let timer = null

    const quickActions = [
      { title: '预约挂号', desc: '选择医生，快速挂号', icon: 'User', color: 'linear-gradient(135deg, #409eff 0%, #53a8ff 100%)', path: '/doctors' },
      { title: '在线问诊', desc: '足不出户，在线问诊', icon: 'ChatDotRound', color: 'linear-gradient(135deg, #67c23a 0%, #85ce61 100%)', path: '/consultation' },
      { title: '电子病历', desc: '查看历史病历记录', icon: 'Document', color: 'linear-gradient(135deg, #e6a23c 0%, #ebb563 100%)', path: '/records' }
    ]

    const doctorStats = computed(() => [
      { value: todayAppointments.value, label: '今日预约', icon: 'Calendar', color: 'linear-gradient(135deg, #409eff 0%, #53a8ff 100%)', trend: 12 },
      { value: pendingConsultations.value, label: '待处理问诊', icon: 'ChatDotRound', color: 'linear-gradient(135deg, #e6a23c 0%, #ebb563 100%)', trend: -5 },
      { value: pendingRecords.value, label: '待完成病历', icon: 'Document', color: 'linear-gradient(135deg, #67c23a 0%, #85ce61 100%)', trend: 8 },
      { value: pendingPrescriptions.value, label: '待审核处方', icon: 'Bell', color: 'linear-gradient(135deg, #f56c6c 0%, #f78989 100%)', trend: -3 }
    ])

    const adminStats = computed(() => [
      { value: totalUsers.value, label: '总用户', icon: 'User', color: 'linear-gradient(135deg, #409eff 0%, #53a8ff 100%)', trend: 15 },
      { value: totalDoctors.value, label: '医生', icon: 'UserFilled', color: 'linear-gradient(135deg, #67c23a 0%, #85ce61 100%)', trend: 10 },
      { value: totalAppointments.value, label: '预约量', icon: 'Calendar', color: 'linear-gradient(135deg, #e6a23c 0%, #ebb563 100%)', trend: 22 },
      { value: totalMedicines.value, label: '药品', icon: 'FirstAidKit', color: 'linear-gradient(135deg, #f56c6c 0%, #f78989 100%)', trend: 5 }
    ])

    const welcomeMessage = computed(() => {
      const hour = new Date().getHours()
      if (hour < 6) return '夜深了，注意休息'
      if (hour < 12) return '早上好，祝您工作顺利'
      if (hour < 14) return '中午好，记得午休'
      if (hour < 18) return '下午好，保持专注'
      return '晚上好，辛苦了'
    })

    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    }

    const getRoleText = (role) => {
      const roles = { 1: '管理员', 2: '医生', 3: '患者' }
      return roles[role] || ''
    }

    const updateDate = () => {
      const now = new Date()
      currentDate.value = now.toLocaleDateString('zh-CN', { 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric',
        weekday: 'long'
      })
    }

    const loadStatistics = async () => {
      try {
        if (userInfo.value.role === 3) {
          const res = await request.get('/appointment/list')
          recentAppointments.value = (res.data || []).slice(0, 5)
        } else if (userInfo.value.role === 2) {
          const apptRes = await request.get('/appointment/list')
          const today = new Date().toDateString()
          todayAppointments.value = (apptRes.data || []).filter(a => 
            new Date(a.appointmentTime).toDateString() === today
          ).length
          recentAppointments.value = (apptRes.data || []).slice(0, 5)
          
          const consRes = await request.get('/consultation/list')
          pendingConsultations.value = (consRes.data || []).filter(c => c.status === '0').length
          
          const recordsRes = await request.get('/record/list')
          pendingRecords.value = (recordsRes.data || []).filter(r => r.status === 0 || r.status === 1).length
          
          const presRes = await request.get('/prescription/list')
          pendingPrescriptions.value = (presRes.data || []).filter(p => p.reviewStatus === 0).length
        } else if (userInfo.value.role === 1) {
          const userRes = await request.get('/user/list')
          totalUsers.value = (userRes.data || []).length
          
          const doctorRes = await request.get('/doctor/list')
          totalDoctors.value = (doctorRes.data || []).length
          
          const apptRes = await request.get('/appointment/list')
          totalAppointments.value = (apptRes.data || []).length
          recentAppointments.value = (apptRes.data || []).slice(0, 5)
          
          const medRes = await request.get('/medicine/list')
          totalMedicines.value = (medRes.data || []).length
        }
        
        const doctorRes = await request.get('/doctor/list')
        recommendedDoctors.value = (doctorRes.data || []).slice(0, 4)
      } catch (error) {
        console.error(error)
      }
    }

    const handleQuickAction = (path) => {
      router.push(path)
    }

    const handleBookDoctor = (doctor) => {
      router.push({ path: '/doctors', query: { doctorId: doctor.id } })
    }

    const getStatusType = (status) => {
      const types = { '0': 'warning', '1': 'primary', '2': 'success', '3': 'info' }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = { '0': '待确认', '1': '已确认', '2': '已完成', '3': '已取消' }
      return texts[status] || '未知'
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleDateString()
    }

    onMounted(() => {
      getUserInfo()
      updateDate()
      timer = setInterval(updateDate, 60000)
      loadStatistics()
    })

    onUnmounted(() => {
      if (timer) clearInterval(timer)
    })

    return {
      userInfo,
      currentDate,
      todayAppointments,
      pendingConsultations,
      pendingRecords,
      pendingPrescriptions,
      totalUsers,
      totalDoctors,
      totalAppointments,
      totalMedicines,
      recommendedDoctors,
      recentAppointments,
      quickActions,
      doctorStats,
      adminStats,
      welcomeMessage,
      getRoleText,
      getStatusType,
      getStatusText,
      formatTime,
      handleQuickAction,
      handleBookDoctor
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
  border-radius: 12px;
  transition: all 0.3s ease;
  border: none;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin-top: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  font-size: 13px;
}

.trend-up {
  color: #67c23a;
}

.trend-down {
  color: #f56c6c;
}

.quick-card {
  margin-bottom: 20px;
  border: none;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.quick-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

.quick-card:hover .quick-arrow {
  transform: translateX(4px);
}

.quick-content {
  display: flex;
  align-items: center;
  padding: 24px;
  gap: 16px;
}

.quick-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.quick-text {
  flex: 1;
}

.quick-title {
  font-size: 17px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.quick-desc {
  font-size: 13px;
  color: #6b7280;
}

.quick-arrow {
  color: #d1d5db;
  font-size: 18px;
  transition: all 0.3s ease;
}

.welcome-card {
  margin-top: 20px;
  border: none;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.welcome-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.welcome-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.welcome-icon {
  font-size: 40px;
  color: #fbbf24;
}

.welcome-text h3 {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.welcome-text p {
  margin: 0;
  color: #6b7280;
  font-size: 14px;
}

.welcome-right {
  display: flex;
  align-items: center;
}

.info-card {
  border: none;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.card-header-custom {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.card-header-custom .el-icon {
  color: #2e8b57;
  font-size: 18px;
}

.doctor-list {
  padding: 8px 0;
}

.doctor-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid #f3f4f6;
  transition: all 0.2s ease;
}

.doctor-item:last-child {
  border-bottom: none;
}

.doctor-item:hover {
  background: rgba(46, 139, 87, 0.04);
}

.doctor-avatar {
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  flex-shrink: 0;
}

.doctor-info {
  flex: 1;
  min-width: 0;
}

.doctor-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 15px;
  margin-bottom: 4px;
}

.doctor-dept {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.doctor-title {
  color: #6b7280;
  font-size: 13px;
}

.doctor-specialty {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #9ca3af;
  font-size: 12px;
}

.doctor-specialty .el-icon {
  font-size: 12px;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background: #f9fafb !important;
  font-weight: 600;
  color: #374151;
}

:deep(.el-table td) {
  padding: 14px 0;
}

:deep(.el-table--stripe .el-table__body tr.el-table__row--striped td) {
  background: #fafbfc;
}

:deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #f3f4f6;
}

:deep(.el-card__body) {
  padding: 20px;
}

@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .welcome-left {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .quick-content {
    padding: 16px;
  }
  
  .quick-icon {
    width: 48px;
    height: 48px;
  }
}
</style>
