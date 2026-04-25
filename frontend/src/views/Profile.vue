<template>
  <div class="profile">
    <el-card>
      <div slot="header" class="card-header">
        <span>个人信息</span>
      </div>
      <el-form :model="userInfo" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="userInfo.username" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="userInfo.name" disabled />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userInfo.phone" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-tag :type="userInfo.role === 1 ? 'danger' : userInfo.role === 2 ? 'primary' : 'success'">
            {{ getRoleText(userInfo.role) }}
          </el-tag>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'

export default {
  name: 'Profile',
  setup() {
    const userInfo = ref({})

    const getRoleText = (role) => {
      const map = {
        1: '管理员',
        2: '医生',
        3: '患者'
      }
      return map[role] || '未知'
    }

    onMounted(() => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    })

    return {
      userInfo,
      getRoleText
    }
  }
}
</script>

<style scoped>
.profile {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
