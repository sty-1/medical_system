<template>
  <div class="register-container">
    <el-card class="register-card">
      <div slot="header" class="card-header">
        <h2>用户注册</h2>
      </div>
      
      <el-steps :active="activeStep" finish-status="success" align-center>
        <el-step title="选择角色" />
        <el-step title="填写信息" />
        <el-step title="注册成功" />
      </el-steps>
      
      <div class="step-content">
        <div v-if="activeStep === 0" class="role-selection">
          <div class="role-title">请选择注册身份</div>
          
          <div class="role-cards">
            <div 
              class="role-card" 
              :class="{ active: registerForm.role === 3 }"
              @click="selectRole(3)"
            >
              <div class="role-icon patient-icon">
                <User />
              </div>
              <div class="role-info">
                <div class="role-name">患者</div>
                <div class="role-desc">预约挂号、在线问诊、查看病历</div>
              </div>
              <el-icon v-if="registerForm.role === 3" class="check-icon"><Check /></el-icon>
            </div>
            
            <div 
              class="role-card"
              :class="{ active: registerForm.role === 2 }"
              @click="selectRole(2)"
            >
              <div class="role-icon doctor-icon">
                <FirstAidKit />
              </div>
              <div class="role-info">
                <div class="role-name">医生</div>
                <div class="role-desc">接诊患者、开具处方、管理病历</div>
              </div>
              <el-icon v-if="registerForm.role === 2" class="check-icon"><Check /></el-icon>
            </div>
            
            <div 
              class="role-card"
              :class="{ active: registerForm.role === 1 }"
              @click="selectRole(1)"
            >
              <div class="role-icon admin-icon">
                <Setting />
              </div>
              <div class="role-info">
                <div class="role-name">管理员</div>
                <div class="role-desc">系统管理、数据统计、用户管理</div>
              </div>
              <el-icon v-if="registerForm.role === 1" class="check-icon"><Check /></el-icon>
            </div>
          </div>
          
          <el-button type="primary" @click="nextStep" :disabled="!registerForm.role" size="large" class="next-btn">
            下一步 <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
        
        <div v-else-if="activeStep === 1" class="form-content">
          <el-form :model="registerForm" :rules="rules" ref="registerFormRef" label-width="100px">
            <el-divider content-position="left">基本信息</el-divider>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="registerForm.username" placeholder="请输入用户名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="registerForm.name" placeholder="请输入姓名" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="密码" prop="password">
                  <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            
            <template v-if="registerForm.role === 2">
              <el-divider content-position="left">医生信息</el-divider>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="科室" prop="department">
                    <el-select v-model="registerForm.department" placeholder="请选择科室" style="width: 100%">
                      <el-option v-for="dept in departments" :key="dept" :label="dept" :value="dept" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="职称" prop="title">
                    <el-input v-model="registerForm.title" placeholder="如：主任医师" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="专长" prop="specialty">
                <el-input v-model="registerForm.specialty" placeholder="请输入专长领域" />
              </el-form-item>
              
              <el-form-item label="简介" prop="description">
                <el-input v-model="registerForm.description" type="textarea" rows="3" placeholder="请输入个人简介" />
              </el-form-item>
            </template>
            
            <template v-if="registerForm.role === 3">
              <el-divider content-position="left">患者信息</el-divider>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="身份证号" prop="idCard">
                    <el-input v-model="registerForm.idCard" placeholder="请输入身份证号" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="年龄" prop="age">
                    <el-input-number v-model="registerForm.age" :min="1" :max="150" style="width: 100%" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="性别" prop="gender">
                    <el-radio-group v-model="registerForm.gender">
                      <el-radio label="男">男</el-radio>
                      <el-radio label="女">女</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="地址" prop="address">
                    <el-input v-model="registerForm.address" placeholder="请输入住址" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="紧急联系人" prop="emergencyContact">
                    <el-input v-model="registerForm.emergencyContact" placeholder="请输入紧急联系人" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="紧急联系电话" prop="emergencyPhone">
                    <el-input v-model="registerForm.emergencyPhone" placeholder="请输入紧急联系电话" />
                  </el-form-item>
                </el-col>
              </el-row>
            </template>
            
            <template v-if="registerForm.role === 1">
              <el-divider content-position="left">管理员验证</el-divider>
              <el-alert
                title="管理员注册需要系统管理员审核，请联系系统管理员获取注册码"
                type="warning"
                :closable="false"
                style="margin-bottom: 20px"
              />
              <el-form-item label="注册码" prop="registerCode">
                <el-input v-model="registerForm.registerCode" placeholder="请输入管理员注册码" />
              </el-form-item>
            </template>
          </el-form>
          
          <div class="form-buttons">
            <el-button @click="prevStep" size="large">
              <el-icon><ArrowLeft /></el-icon> 上一步
            </el-button>
            <el-button type="primary" @click="handleRegister" :loading="loading" size="large">
              立即注册
            </el-button>
          </div>
        </div>
        
        <div v-else-if="activeStep === 2" class="success-content">
          <div class="success-icon">
            <el-icon :size="80" color="#67c23a"><CircleCheckFilled /></el-icon>
          </div>
          <h2 class="success-title">注册成功</h2>
          <p class="success-desc">欢迎 {{ registerForm.name }} 加入数字医疗系统</p>
          <el-button type="primary" size="large" @click="goToLogin">返回登录</el-button>
        </div>
      </div>
      
      <div class="login-link" v-if="activeStep !== 2">
        已有账号？<el-link type="primary" @click="goToLogin">立即登录</el-link>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, FirstAidKit, Setting, Check, ArrowLeft, ArrowRight, CircleCheckFilled } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'Register',
  components: { User, FirstAidKit, Setting, Check, ArrowLeft, ArrowRight, CircleCheckFilled },
  setup() {
    const router = useRouter()
    const registerFormRef = ref(null)
    const activeStep = ref(0)
    const loading = ref(false)
    
    const departments = [
      '心内科', '神经内科', '呼吸内科', '消化内科', '内分泌科',
      '外科', '骨科', '神经外科', '泌尿外科', '儿科',
      '妇产科', '眼科', '耳鼻喉科', '口腔科', '皮肤科',
      '中医科', '康复科', '急诊科', '麻醉科'
    ]
    
    const registerForm = reactive({
      role: null,
      username: '',
      password: '',
      confirmPassword: '',
      name: '',
      phone: '',
      department: '',
      title: '',
      specialty: '',
      description: '',
      idCard: '',
      age: 18,
      gender: '男',
      address: '',
      emergencyContact: '',
      emergencyPhone: '',
      registerCode: ''
    })
    
    const validatePassword = (rule, value, callback) => {
      if (value !== registerForm.password) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        { validator: validatePassword, trigger: 'blur' }
      ],
      name: [
        { required: true, message: '请输入姓名', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ],
      department: [
        { required: true, message: '请选择科室', trigger: 'change' }
      ],
      title: [
        { required: true, message: '请输入职称', trigger: 'blur' }
      ],
      specialty: [
        { required: true, message: '请输入专长', trigger: 'blur' }
      ],
      idCard: [
        { required: true, message: '请输入身份证号', trigger: 'blur' },
        { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
      ],
      age: [
        { required: true, message: '请输入年龄', trigger: 'blur' }
      ],
      gender: [
        { required: true, message: '请选择性别', trigger: 'change' }
      ],
      registerCode: [
        { required: true, message: '请输入注册码', trigger: 'blur' },
        { validator: (rule, value, callback) => {
          if (value !== 'admin2024') {
            callback(new Error('注册码错误'))
          } else {
            callback()
          }
        }, trigger: 'blur' }
      ]
    }
    
    const selectRole = (role) => {
      registerForm.role = role
    }
    
    const nextStep = () => {
      if (!registerForm.role) {
        ElMessage.warning('请选择注册身份')
        return
      }
      activeStep.value = 1
    }
    
    const prevStep = () => {
      activeStep.value = 0
    }
    
    const handleRegister = async () => {
      try {
        await registerFormRef.value.validate()
        loading.value = true
        
        const params = {
          username: registerForm.username,
          password: registerForm.password,
          name: registerForm.name,
          phone: registerForm.phone,
          role: registerForm.role
        }
        
        if (registerForm.role === 2) {
          params.department = registerForm.department
          params.title = registerForm.title
          params.specialty = registerForm.specialty
          params.description = registerForm.description
        } else if (registerForm.role === 3) {
          params.idCard = registerForm.idCard
          params.age = registerForm.age
          params.gender = registerForm.gender
          params.address = registerForm.address
          params.emergencyContact = registerForm.emergencyContact
          params.emergencyPhone = registerForm.emergencyPhone
        } else if (registerForm.role === 1) {
          params.registerCode = registerForm.registerCode
        }
        
        await request.post('/user/register', params)
        ElMessage.success('注册成功')
        activeStep.value = 2
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
    
    const goToLogin = () => {
      router.push('/login')
    }
    
    return {
      registerFormRef,
      activeStep,
      loading,
      departments,
      registerForm,
      rules,
      selectRole,
      nextStep,
      prevStep,
      handleRegister,
      goToLogin
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: url('@/images/A5A5B58DE6738338EBC08B94F629DAFA.jpg') no-repeat center center;
  background-size: cover;
  padding: 20px;
}

.register-card {
  width: 800px;
  max-width: 100%;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0;
  color: #333;
}

.step-content {
  margin-top: 30px;
  min-height: 450px;
}

.role-selection {
  text-align: center;
}

.role-title {
  font-size: 18px;
  margin-bottom: 25px;
  color: #333;
  font-weight: 500;
}

.role-cards {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 30px;
}

.role-card {
  position: relative;
  width: 200px;
  padding: 25px 20px;
  border: 2px solid #e4e7ed;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
}

.role-card:hover {
  border-color: #409eff;
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.role-card.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
}

.role-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  font-size: 32px;
}

.patient-icon {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  color: white;
}

.doctor-icon {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
}

.admin-icon {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  color: white;
}

.role-info {
  text-align: center;
}

.role-name {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}

.role-desc {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}

.check-icon {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 20px;
  color: #409eff;
}

.next-btn {
  width: 200px;
  height: 45px;
  font-size: 16px;
}

.form-content {
  max-width: 700px;
  margin: 0 auto;
}

.form-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.success-content {
  text-align: center;
  padding: 60px 0;
}

.success-icon {
  margin-bottom: 20px;
}

.success-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 10px;
}

.success-desc {
  font-size: 16px;
  color: #606266;
  margin-bottom: 30px;
}

.login-link {
  text-align: center;
  margin-top: 25px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  color: #606266;
}

:deep(.el-divider__text) {
  font-weight: bold;
  color: #409eff;
}
</style>
