<template>
  <div class="doctors">
    <el-card>
      <div slot="header" class="card-header">
        <span>医生列表</span>
      </div>
      <el-table :data="doctors" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="department" label="科室" width="120" />
        <el-table-column prop="title" label="职称" width="120" />
        <el-table-column prop="specialty" label="专长" />
        <el-table-column prop="description" label="简介" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleBook(scope.row)">预约</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="预约挂号" width="500px">
      <el-form :model="appointmentForm" label-width="100px">
        <el-form-item label="医生">
          <el-input v-model="appointmentForm.doctorName" disabled />
        </el-form-item>
        <el-form-item label="预约时间">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预约原因">
          <el-input
            v-model="appointmentForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入预约原因"
          />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'Doctors',
  setup() {
    const doctors = ref([])
    const dialogVisible = ref(false)
    const appointmentForm = ref({
      doctorId: null,
      doctorName: '',
      patientId: null,
      appointmentTime: '',
      reason: ''
    })

    const loadDoctors = async () => {
      try {
        const res = await request.get('/doctor/list')
        doctors.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const handleBook = async (doctor) => {
      try {
        const user = JSON.parse(localStorage.getItem('user') || '{}')
        const patientRes = await request.get('/patient/info')
        const patientId = patientRes.data ? patientRes.data.id : null
        
        if (!patientId) {
          ElMessage.error('请先完善患者信息')
          return
        }
        
        appointmentForm.value = {
          doctorId: doctor.id,
          doctorName: doctor.name,
          patientId: patientId,
          appointmentTime: '',
          reason: ''
        }
        dialogVisible.value = true
      } catch (error) {
        console.error(error)
        ElMessage.error('获取患者信息失败')
      }
    }

    const handleSubmit = async () => {
      if (!appointmentForm.value.appointmentTime) {
        ElMessage.warning('请选择预约时间')
        return
      }
      if (!appointmentForm.value.reason) {
        ElMessage.warning('请输入预约原因')
        return
      }
      try {
        await request.post('/appointment/create', appointmentForm.value)
        ElMessage.success('预约成功')
        dialogVisible.value = false
      } catch (error) {
        console.error(error)
      }
    }

    onMounted(() => {
      loadDoctors()
    })

    return {
      doctors,
      dialogVisible,
      appointmentForm,
      handleBook,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.doctors {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
