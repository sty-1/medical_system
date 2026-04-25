<template>
  <el-container class="layout-container">
    <el-aside width="240px">
      <div class="logo">
        <div class="logo-icon">
          <el-icon :size="30"><FirstAidKit /></el-icon>
        </div>
        <div class="logo-text">
          <span class="logo-title">数字医疗</span>
          <span class="logo-subtitle">管理系统</span>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="transparent"
        text-color="#3d5a45"
        active-text-color="#2e8b57"
        class="hospital-menu"
        :ellipsis="false"
      >
        <el-menu-item index="/app/dashboard" class="menu-item">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <el-sub-menu index="/app/patient" v-if="userInfo.role === 3" class="sub-menu">
          <template #title>
            <el-icon><User /></el-icon>
            <span>患者服务</span>
          </template>
          <el-menu-item index="/app/doctors">医生列表</el-menu-item>
          <el-menu-item index="/app/appointments">预约挂号</el-menu-item>
          <el-menu-item index="/app/consultation">在线问诊</el-menu-item>
          <el-menu-item index="/app/ai-consultation">AI问诊</el-menu-item>
          <el-menu-item index="/app/records">我的病历</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="/app/doctor" v-if="userInfo.role === 2" class="sub-menu">
          <template #title>
            <el-icon><FirstAidKit /></el-icon>
            <span>医生工作台</span>
          </template>
          <el-menu-item index="/app/appointments">预约管理</el-menu-item>
          <el-menu-item index="/app/consultation">问诊管理</el-menu-item>
          <el-menu-item index="/app/records">病历管理</el-menu-item>
          <el-menu-item index="/app/prescriptions">处方管理</el-menu-item>
          <el-menu-item index="/app/schedules">排班管理</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="/app/admin" v-if="userInfo.role === 1" class="sub-menu">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/app/doctors-admin">医生管理</el-menu-item>
          <el-menu-item index="/app/departments">科室管理</el-menu-item>
          <el-menu-item index="/app/patients">患者管理</el-menu-item>
          <el-menu-item index="/app/appointments">预约管理</el-menu-item>
          <el-menu-item index="/app/consultation">问诊管理</el-menu-item>
          <el-menu-item index="/app/records">病历管理</el-menu-item>
          <el-menu-item index="/app/prescriptions">处方审核</el-menu-item>
          <el-menu-item index="/app/medicines">药品管理</el-menu-item>
          <el-menu-item index="/app/suppliers">供应商管理</el-menu-item>
          <el-menu-item index="/app/schedules">排班管理</el-menu-item>
          <el-menu-item index="/app/statistics">数据统计</el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/app/profile" class="menu-item">
          <el-icon><UserFilled /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
      
      <div class="slogan-footer">
        <div class="slogan-container">
          <transition name="slide-fade" mode="out-in">
            <div class="slogan-item" :key="currentSloganIndex">
              <el-icon class="slogan-icon"><Promotion /></el-icon>
              <span>{{ slogans[currentSloganIndex] }}</span>
            </div>
          </transition>
        </div>
        <div class="slogan-dots">
          <span 
            v-for="(slogan, index) in slogans" 
            :key="index" 
            class="slogan-dot"
            :class="{ active: index === currentSloganIndex }"
            @click="currentSloganIndex = index"
          ></span>
        </div>
      </div>
    </el-aside>
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="header-title">
            <el-icon class="header-icon"><Sunrise /></el-icon>
            <span>欢迎使用数字医疗系统</span>
          </div>
          <div class="header-user">
            <el-dropdown @command="handleCommand" trigger="click">
              <div class="user-dropdown">
                <el-avatar :size="36" class="user-avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <span class="user-name">{{ userInfo.name }}</span>
                  <el-tag size="small" :type="getRoleTagType(userInfo.role)" effect="dark">
                    {{ getRoleText(userInfo.role) }}
                  </el-tag>
                </div>
                <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><UserFilled /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { HomeFilled, User, FirstAidKit, Setting, UserFilled, Promotion, Sunrise, ArrowDown, SwitchButton } from '@element-plus/icons-vue'

export default {
  name: 'Layout',
  components: { HomeFilled, User, FirstAidKit, Setting, UserFilled, Promotion, Sunrise, ArrowDown, SwitchButton },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userInfo = ref({})
    const currentSloganIndex = ref(0)
    let sloganTimer = null
    
    const slogans = [
      '心系病患，情暖万家',
      '医者仁心，守护安康',
      '以爱为医，以诚相待',
      '用心呵护，用爱守护',
      '治病有温度，服务有态度',
      '健康所系，性命相托',
      '悬壶济世，杏林春暖',
      '医德为先，医术为本',
      '守护健康，传递温暖',
      '仁心仁术，大爱无疆'
    ]

    const activeMenu = computed(() => route.path)

    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    }

    const getRoleText = (role) => {
      const roles = { 1: '管理员', 2: '医生', 3: '患者' }
      return roles[role] || '未知'
    }

    const getRoleTagType = (role) => {
      const types = { 1: 'danger', 2: 'warning', 3: 'success' }
      return types[role] || 'info'
    }

    const handleCommand = (command) => {
      if (command === 'logout') {
        handleLogout()
      } else if (command === 'profile') {
        router.push('/app/profile')
      }
    }

    const handleLogout = () => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.success('退出成功，欢迎下次光临')
      router.push('/')
    }

    onMounted(() => {
      getUserInfo()
      sloganTimer = setInterval(() => {
        currentSloganIndex.value = (currentSloganIndex.value + 1) % slogans.length
      }, 4000)
    })

    onUnmounted(() => {
      if (sloganTimer) {
        clearInterval(sloganTimer)
      }
    })

    return {
      userInfo,
      activeMenu,
      getRoleText,
      getRoleTagType,
      handleCommand,
      handleLogout,
      slogans,
      currentSloganIndex
    }
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.el-aside {
  background: linear-gradient(180deg, #e8f5e9 0%, #c8e6c9 100%);
  color: #2c3e50;
  box-shadow: 2px 0 12px rgba(46, 139, 87, 0.15);
  position: relative;
  overflow: hidden;
}

.el-aside::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 200px;
  background: linear-gradient(180deg, rgba(46, 139, 87, 0.08) 0%, transparent 100%);
  pointer-events: none;
}

.logo {
  height: 90px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  border-bottom: none;
  padding: 0 15px;
  position: relative;
  z-index: 1;
}

.logo-icon {
  width: 52px;
  height: 52px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #2e8b57;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.logo-text {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.logo-title {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.logo-subtitle {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 3px;
  text-transform: uppercase;
}

.hospital-menu {
  border-right: none;
  padding: 16px 0 140px;
}

.hospital-menu :deep(.el-menu-item),
.hospital-menu :deep(.el-sub-menu__title) {
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 10px;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 500;
}

.hospital-menu :deep(.el-menu-item:hover),
.hospital-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(46, 139, 87, 0.1) !important;
  transform: translateX(4px);
}

.hospital-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(46, 139, 87, 0.15) 0%, rgba(60, 179, 113, 0.1) 100%) !important;
  color: #2e8b57 !important;
  font-weight: 600;
}

.hospital-menu :deep(.el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: linear-gradient(180deg, #2e8b57 0%, #3cb371 100%);
  border-radius: 0 4px 4px 0;
  box-shadow: 0 2px 8px rgba(46, 139, 87, 0.4);
}

.hospital-menu :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
  color: #2e8b57 !important;
  font-weight: 600;
}

.hospital-menu :deep(.el-sub-menu .el-menu-item) {
  height: 42px;
  line-height: 42px;
  margin: 2px 8px;
  border-radius: 8px;
  padding-left: 40px !important;
}

.hospital-menu :deep(.el-sub-menu .el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(46, 139, 87, 0.12) 0%, transparent 100%) !important;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid rgba(46, 139, 87, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: #2e8b57;
  font-weight: 500;
}

.header-icon {
  font-size: 20px;
  animation: rotate 10s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.header-user {
  display: flex;
  align-items: center;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s ease;
}

.user-dropdown:hover {
  background: rgba(46, 139, 87, 0.08);
}

.user-avatar {
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  box-shadow: 0 2px 8px rgba(46, 139, 87, 0.3);
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.user-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
  line-height: 1.3;
}

.dropdown-arrow {
  color: #9ca3af;
  font-size: 14px;
  transition: transform 0.3s ease;
}

.user-dropdown:hover .dropdown-arrow {
  transform: translateY(2px);
}

.el-main {
  background-color: #f8faf9;
  padding: 20px;
}

.slogan-footer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20px 15px;
  background: linear-gradient(180deg, rgba(200, 230, 201, 0.5) 0%, rgba(200, 230, 201, 0.9) 100%);
  border-top: 1px solid rgba(46, 139, 87, 0.15);
}

.slogan-container {
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.slogan-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #2e8b57;
  font-size: 13px;
  font-weight: 500;
  text-align: center;
  padding: 0 5px;
}

.slogan-icon {
  font-size: 16px;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.1); }
}

.slogan-dots {
  display: flex;
  justify-content: center;
  gap: 6px;
  margin-top: 10px;
}

.slogan-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: rgba(46, 139, 87, 0.25);
  cursor: pointer;
  transition: all 0.3s ease;
}

.slogan-dot:hover {
  background-color: rgba(46, 139, 87, 0.5);
  transform: scale(1.2);
}

.slogan-dot.active {
  background-color: #2e8b57;
  width: 20px;
  border-radius: 3px;
}

.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.4s ease;
}

.slide-fade-enter-from {
  opacity: 0;
  transform: translateY(15px);
}

.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-15px);
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateX(10px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>
