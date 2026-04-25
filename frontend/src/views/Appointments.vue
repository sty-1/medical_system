<template>
  <div class="appointments">
    <el-card>
      <div slot="header" class="card-header">
        <span>{{ pageTitle }}</span>
      </div>
      <el-table :data="appointments" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="patientName" label="患者" width="100" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="department" label="科室" width="100" />
        <el-table-column prop="appointmentTime" label="预约时间" width="180" />
        <el-table-column prop="reason" label="预约原因" show-overflow-tooltip />
        <el-table-column prop="fee" label="费用" width="100">
          <template #default="scope">
            <span v-if="canEditFee">¥{{ scope.row.fee }}</span>
            <span v-else>¥{{ scope.row.fee }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              v-if="canConfirm && scope.row.status === '0'"
              type="primary"
              size="small"
              @click="handleConfirm(scope.row)"
            >
              确认
            </el-button>
            <el-button
              v-if="canComplete && scope.row.status === '1'"
              type="success"
              size="small"
              @click="handleComplete(scope.row)"
            >
              完成
            </el-button>
            <el-button
              v-if="canCancel && scope.row.status !== '2' && scope.row.status !== '3'"
              type="danger"
              size="small"
              @click="handleCancel(scope.row)"
            >
              取消
            </el-button>
            <el-button
              v-if="canEditFee"
              type="warning"
              size="small"
              @click="handleEditFee(scope.row)"
            >
              修改费用
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="feeDialogVisible" title="修改费用" width="400px">
      <el-form :model="feeForm" label-width="80px">
        <el-form-item label="预约ID">
          <el-input v-model="feeForm.id" disabled />
        </el-form-item>
        <el-form-item label="费用">
          <el-input-number v-model="feeForm.fee" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="feeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFee">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'Appointments',
  setup() {
    const appointments = ref([])
    const userInfo = ref({})
    const feeDialogVisible = ref(false)
    const feeForm = ref({ id: null, fee: 0 })

    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    }

    const pageTitle = computed(() => {
      if (userInfo.value.role === 1) return '预约管理'
      if (userInfo.value.role === 2) return '预约管理'
      return '我的预约'
    })

    const canConfirm = computed(() => {
      return userInfo.value.role === 1 || userInfo.value.role === 2
    })

    const canComplete = computed(() => {
      return userInfo.value.role === 1 || userInfo.value.role === 2
    })

    const canCancel = computed(() => {
      return true
    })

    const canEditFee = computed(() => {
      return userInfo.value.role === 1
    })

    const loadAppointments = async () => {
      try {
        const res = await request.get('/appointment/list')
        appointments.value = (res.data || []).map(item => ({
          ...item,
          doctorName: item.doctorName || '医生',
          patientName: item.patientName || '患者'
        }))
      } catch (error) {
        console.error(error)
      }
    }

    const getStatusType = (status) => {
      const map = { '0': 'warning', '1': 'primary', '2': 'success', '3': 'info' }
      return map[status] || 'info'
    }

    const getStatusText = (status) => {
      const map = { '0': '待确认', '1': '已确认', '2': '已完成', '3': '已取消' }
      return map[status] || '未知'
    }

    const handleConfirm = (row) => {
      ElMessageBox.confirm('确定要确认该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          await request.put(`/appointment/${row.id}/confirm`)
          ElMessage.success('确认成功')
          loadAppointments()
        } catch (error) {
          console.error(error)
        }
      }).catch(() => {})
    }

    const handleComplete = (row) => {
      ElMessageBox.confirm('确定要完成该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }).then(async () => {
        try {
          await request.put(`/appointment/${row.id}/complete`)
          ElMessage.success('已完成')
          loadAppointments()
        } catch (error) {
          console.error(error)
        }
      }).catch(() => {})
    }

    const handleCancel = (row) => {
      ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.put(`/appointment/${row.id}/cancel`)
          ElMessage.success('取消成功')
          loadAppointments()
        } catch (error) {
          console.error(error)
        }
      }).catch(() => {})
    }

    const handleEditFee = (row) => {
      feeForm.value = { id: row.id, fee: row.fee }
      feeDialogVisible.value = true
    }

    const submitFee = async () => {
      try {
        await request.put('/appointment/fee', feeForm.value)
        ElMessage.success('费用修改成功')
        feeDialogVisible.value = false
        loadAppointments()
      } catch (error) {
        console.error(error)
      }
    }

    onMounted(() => {
      getUserInfo()
      loadAppointments()
    })

    return {
      appointments,
      userInfo,
      pageTitle,
      canConfirm,
      canComplete,
      canCancel,
      canEditFee,
      feeDialogVisible,
      feeForm,
      loadAppointments,
      getStatusType,
      getStatusText,
      handleConfirm,
      handleComplete,
      handleCancel,
      handleEditFee,
      submitFee
    }
  }
}
</script>

<style scoped>
.appointments {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
