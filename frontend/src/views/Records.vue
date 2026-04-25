<template>
  <div class="records">
    <el-card>
      <div slot="header" class="card-header">
        <span>{{ pageTitle }}</span>
        <el-button type="primary" @click="handleAdd" v-if="userInfo.role === 2">新增病历</el-button>
      </div>
      
      <el-table :data="records" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="doctorName" label="医生" width="120" />
        <el-table-column prop="diagnosis" label="诊断结果" show-overflow-tooltip />
        <el-table-column prop="prescription" label="处方" show-overflow-tooltip />
        <el-table-column prop="advice" label="医嘱" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              v-if="userInfo.role === 2 || userInfo.role === 1" 
              type="danger" 
              size="small" 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="患者" prop="patientId" v-if="userInfo.role === 2">
          <el-select v-model="form.patientId" placeholder="请选择患者" filterable style="width: 100%">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="诊断结果" prop="diagnosis">
          <el-input v-model="form.diagnosis" type="textarea" rows="2" placeholder="请输入诊断结果" />
        </el-form-item>
        
        <el-form-item label="处方">
          <el-input v-model="form.prescription" type="textarea" rows="2" placeholder="请输入处方" />
        </el-form-item>
        
        <el-form-item label="医嘱">
          <el-input v-model="form.advice" type="textarea" rows="2" placeholder="请输入医嘱" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="病历详情" width="700px">
      <el-descriptions :column="2" border v-if="currentRecord">
        <el-descriptions-item label="ID">{{ currentRecord.id }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ currentRecord.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="诊断结果" :span="2">{{ currentRecord.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="处方" :span="2">{{ currentRecord.prescription }}</el-descriptions-item>
        <el-descriptions-item label="医嘱" :span="2">{{ currentRecord.advice }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentRecord.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer">
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'Records',
  setup() {
    const records = ref([])
    const patients = ref([])
    const dialogVisible = ref(false)
    const viewDialogVisible = ref(false)
    const dialogTitle = ref('新增病历')
    const currentRecord = ref(null)
    const formRef = ref(null)
    const userInfo = ref({})
    const form = ref({
      id: null,
      patientId: null,
      diagnosis: '',
      prescription: '',
      advice: ''
    })
    const rules = {
      patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
      diagnosis: [{ required: true, message: '请输入诊断结果', trigger: 'blur' }]
    }

    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    }

    const pageTitle = computed(() => {
      if (userInfo.value.role === 1) return '病历管理'
      if (userInfo.value.role === 2) return '病历管理'
      return '我的病历'
    })

    const loadPatients = async () => {
      try {
        const res = await request.get('/patient/list')
        patients.value = (res.data || []).map(p => ({
          id: p.id,
          name: p.name
        }))
      } catch (error) {
        console.error(error)
      }
    }

    const loadRecords = async () => {
      try {
        const res = await request.get('/record/list')
        records.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const handleView = (row) => {
      currentRecord.value = row
      viewDialogVisible.value = true
    }

    const handleAdd = () => {
      form.value = {
        id: null,
        patientId: null,
        diagnosis: '',
        prescription: '',
        advice: ''
      }
      dialogTitle.value = '新增病历'
      dialogVisible.value = true
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        if (form.value.id) {
          await request.put('/record/update', form.value)
          ElMessage.success('更新成功')
        } else {
          await request.post('/record/create', form.value)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadRecords()
      } catch (error) {
        console.error(error)
      }
    }

    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该病历吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/record/${row.id}`)
          ElMessage.success('删除成功')
          loadRecords()
        } catch (error) {
          console.error(error)
        }
      }).catch(() => {})
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString()
    }

    onMounted(() => {
      getUserInfo()
      loadPatients()
      loadRecords()
    })

    return {
      records,
      patients,
      dialogVisible,
      viewDialogVisible,
      dialogTitle,
      currentRecord,
      formRef,
      form,
      rules,
      userInfo,
      pageTitle,
      loadRecords,
      handleView,
      handleAdd,
      handleSubmit,
      handleDelete,
      formatTime
    }
  }
}
</script>

<style scoped>
.records {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
