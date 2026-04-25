<template>
  <div class="login-container">
    <el-card class="login-card">
      <div class="card-header">
        <div class="logo-wrapper">
          <el-icon :size="36" class="logo-icon"><FirstAidKit /></el-icon>
        </div>
        <h2 class="title">数字医疗系统</h2>
        <p class="subtitle">Digital Medical System</p>
      </div>
      <el-form 
        :model="loginForm" 
        :rules="rules" 
        ref="loginFormRef" 
        label-position="top"
        @keyup.enter="handleLogin"
        class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
            clearable
            :focus="true"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            show-password
            prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item class="form-actions">
          <el-button 
            type="primary" 
            @click="handleLogin" 
            :loading="loading"
            class="login-button"
            round
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="register-link">
        <span>还没有账号？</span>
        <el-link type="primary" @click="goToRegister" class="register-btn">立即注册</el-link>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, FirstAidKit } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'Login',
  components: { User, Lock, FirstAidKit },
  setup() {
    const router = useRouter()
    const loginFormRef = ref(null)
    const loading = ref(false)
    const loginForm = ref({
      username: '',
      password: ''
    })
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 2, max: 20, message: '用户名长度为 2-20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度为 6-20 个字符', trigger: 'blur' }
      ]
    }

    const handleLogin = async () => {
      if (!loginFormRef.value) return
      
      await loginFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            const res = await request.post('/user/login', loginForm.value)
            localStorage.setItem('token', res.data.token)
            localStorage.setItem('user', JSON.stringify(res.data.user))
            ElMessage.success('登录成功，欢迎回来！')
            router.push('/app')
          } catch (error) {
            console.error(error)
            ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
          } finally {
            loading.value = false
          }
        }
      })
    }

    const goToRegister = () => {
      router.push('/register')
    }

    return {
      loginFormRef,
      loginForm,
      loading,
      rules,
      handleLogin,
      goToRegister
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background: url('@/images/A5A5B58DE6738338EBC08B94F629DAFA.jpg') no-repeat center center;
  background-size: cover;
  padding: 20px;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(46, 139, 87, 0.85) 0%, rgba(60, 179, 113, 0.75) 100%);
  z-index: 0;
}

.login-card {
  width: 420px;
  max-width: 100%;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.card-header {
  text-align: center;
  padding: 30px 20px 20px;
}

.logo-wrapper {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(46, 139, 87, 0.35);
}

.logo-icon {
  color: #fff;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.title {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  letter-spacing: 2px;
}

.subtitle {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.login-form {
  padding: 0 30px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
  padding-bottom: 6px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 12px;
  box-shadow: 0 0 0 1px #e5e7eb inset;
  transition: all 0.3s ease;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #3cb371 inset;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(46, 139, 87, 0.2), 0 0 0 1px #2e8b57 inset;
}

.login-form :deep(.el-input__inner) {
  height: 42px;
}

.form-actions {
  margin-top: 28px;
  margin-bottom: 16px;
}

.login-button {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #2e8b57 0%, #3cb371 100%);
  border: none;
  border-radius: 22px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(46, 139, 87, 0.35);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(46, 139, 87, 0.45);
  background: linear-gradient(135deg, #228b22 0%, #2e8b57 100%);
}

.login-button:active {
  transform: translateY(0);
}

.login-button:focus {
  outline: none;
}

.register-link {
  text-align: center;
  padding: 16px 20px 24px;
  color: #6b7280;
  font-size: 14px;
}

.register-link span {
  margin-right: 6px;
}

.register-btn {
  font-weight: 600;
  transition: all 0.3s ease;
}

.register-btn:hover {
  text-decoration: none;
  transform: scale(1.05);
}

@media (max-width: 480px) {
  .login-card {
    width: 100%;
    margin: 10px;
    border-radius: 12px;
  }
  
  .title {
    font-size: 20px;
  }
  
  .login-form {
    padding: 0 20px;
  }
}
</style>
