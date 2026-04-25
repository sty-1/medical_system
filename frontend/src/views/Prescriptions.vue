<template>
  <div class="prescriptions-container">
    <el-card>
      <div slot="header" class="card-header">
        <span>处方管理</span>
        <el-button type="primary" @click="handleAdd" v-if="userInfo.role === 2">新增处方</el-button>
      </div>
      
      <el-tabs v-model="activeTab" @tab-change="loadPrescriptions">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审核" name="pending" v-if="userInfo.role === 1" />
        <el-tab-pane label="已审核" name="reviewed" v-if="userInfo.role === 1" />
      </el-tabs>
      
      <el-table :data="prescriptionsList" border stripe>
        <el-table-column prop="prescriptionNo" label="处方编号" width="180" />
        <el-table-column prop="patientName" label="患者" width="100" />
        <el-table-column prop="doctorName" label="医生" width="100" />
        <el-table-column prop="diagnosis" label="诊断" width="150" />
        <el-table-column prop="medicines" label="药品" width="200">
          <template #default="{ row }">
            <el-tooltip :content="row.medicines" placement="top">
              <span class="medicine-text">{{ row.medicines }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="usage" label="用法" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getReviewStatusType(row.reviewStatus)">
              {{ getReviewStatusText(row.reviewStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              v-if="userInfo.role === 2 && row.status === 1" 
              type="warning" 
              size="small" 
              @click="handleSubmitReview(row)"
            >
              提交审核
            </el-button>
            <el-button 
              v-if="userInfo.role === 1 && row.reviewStatus === 0" 
              type="success" 
              size="small" 
              @click="handleReview(row)"
            >
              审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="患者" prop="patientId">
              <el-select v-model="form.patientId" placeholder="请选择患者" filterable style="width: 100%">
                <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="诊断" prop="diagnosis">
              <el-input v-model="form.diagnosis" placeholder="请输入诊断" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="药品选择">
          <el-select v-model="selectedMedicines" multiple placeholder="请选择药品" filterable style="width: 100%" @remove-tag="updateMedicines">
            <el-option v-for="m in medicines" :key="m.id" :label="`${m.name} (${m.specification}) - ¥${m.price}`" :value="m.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="用法">
          <el-input v-model="form.usage" type="textarea" rows="2" placeholder="如：每日3次，每次1片，饭后服用" />
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存为草稿</el-button>
        <el-button type="success" @click="handleSubmitAndReview">保存并提交审核</el-button>
      </div>
    </el-dialog>
    
    <el-dialog v-model="viewDialogVisible" title="处方详情" width="700px">
      <el-descriptions :column="2" border v-if="currentPrescription">
        <el-descriptions-item label="处方编号">{{ currentPrescription.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item label="患者">{{ currentPrescription.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ currentPrescription.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="诊断">{{ currentPrescription.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="药品" :span="2">{{ currentPrescription.medicines }}</el-descriptions-item>
        <el-descriptions-item label="用法" :span="2">{{ currentPrescription.usage }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentPrescription.remark }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getReviewStatusType(currentPrescription.reviewStatus)">
            {{ getReviewStatusText(currentPrescription.reviewStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核备注">{{ currentPrescription.reviewRemark }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer">
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
    
    <el-dialog v-model="reviewDialogVisible" title="处方审核" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.reviewStatus">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input v-model="reviewForm.reviewRemark" type="textarea" rows="3" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'Prescriptions',
  setup() {
    const prescriptionsList = ref([])
    const patients = ref([])
    const medicines = ref([])
    const selectedMedicines = ref([])
    const activeTab = ref('all')
    const dialogVisible = ref(false)
    const viewDialogVisible = ref(false)
    const dialogTitle = ref('新增处方')
    const currentPrescription = ref(null)
    const reviewDialogVisible = ref(false)
    const formRef = ref(null)
    const form = ref({
      id: null,
      patientId: null,
      diagnosis: '',
      medicines: '',
      usage: '',
      remark: ''
    })
    const rules = {
      patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
      diagnosis: [{ required: true, message: '请输入诊断', trigger: 'blur' }]
    }
    const reviewForm = ref({
      id: null,
      reviewStatus: 1,
      reviewRemark: ''
    })
    const userInfo = ref({})

    const getUserInfo = () => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        userInfo.value = JSON.parse(userStr)
      }
    }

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

    const loadMedicines = async () => {
      try {
        const res = await request.get('/medicine/list')
        medicines.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const loadPrescriptions = async () => {
      try {
        const res = await request.get('/prescription/list')
        let list = res.data || []
        
        if (activeTab.value === 'pending') {
          list = list.filter(p => p.reviewStatus === 0)
        } else if (activeTab.value === 'reviewed') {
          list = list.filter(p => p.reviewStatus !== 0)
        }
        
        prescriptionsList.value = list
      } catch (error) {
        console.error(error)
      }
    }

    const updateMedicines = () => {
      const selected = medicines.value.filter(m => selectedMedicines.value.includes(m.id))
      form.value.medicines = selected.map(m => `${m.name} ${m.specification}`).join(', ')
    }

    const handleView = (row) => {
      currentPrescription.value = row
      viewDialogVisible.value = true
    }

    const handleAdd = () => {
      form.value = {
        id: null,
        patientId: null,
        diagnosis: '',
        medicines: '',
        usage: '',
        remark: ''
      }
      selectedMedicines.value = []
      dialogTitle.value = '新增处方'
      dialogVisible.value = true
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        updateMedicines()
        await request.post('/prescription/create', form.value)
        ElMessage.success('保存成功')
        dialogVisible.value = false
        loadPrescriptions()
      } catch (error) {
        console.error(error)
      }
    }

    const handleSubmitAndReview = async () => {
      try {
        await formRef.value.validate()
        updateMedicines()
        await request.post('/prescription/create', form.value)
        const res = await request.get('/prescription/list')
        const newPrescription = (res.data || []).find(p => 
          p.patientId === form.value.patientId && 
          p.diagnosis === form.value.diagnosis &&
          p.status === 1
        )
        if (newPrescription) {
          await request.post(`/prescription/submit/${newPrescription.id}`)
          ElMessage.success('保存并提交审核成功')
        }
        dialogVisible.value = false
        loadPrescriptions()
      } catch (error) {
        console.error(error)
      }
    }

    const handleSubmitReview = async (row) => {
      try {
        await request.post(`/prescription/submit/${row.id}`)
        ElMessage.success('提交审核成功')
        loadPrescriptions()
      } catch (error) {
        console.error(error)
      }
    }

    const handleReview = (row) => {
      reviewForm.value = {
        id: row.id,
        reviewStatus: 1,
        reviewRemark: ''
      }
      reviewDialogVisible.value = true
    }

    const submitReview = async () => {
      try {
        await request.post('/prescription/review', reviewForm.value)
        ElMessage.success('审核成功')
        reviewDialogVisible.value = false
        loadPrescriptions()
      } catch (error) {
        console.error(error)
      }
    }

    const getStatusType = (status) => {
      const types = { 1: 'info', 2: 'warning', 3: 'success' }
      return types[status] || 'info'
    }

    const getStatusText = (status) => {
      const texts = { 1: '草稿', 2: '待审核', 3: '已完成' }
      return texts[status] || '未知'
    }

    const getReviewStatusType = (status) => {
      const types = { 0: 'warning', 1: 'success', 2: 'danger' }
      return types[status] || 'info'
    }

    const getReviewStatusText = (status) => {
      const texts = { 0: '待审核', 1: '已通过', 2: '已驳回' }
      return texts[status] || '未知'
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString()
    }

    onMounted(() => {
      getUserInfo()
      loadPatients()
      loadMedicines()
      loadPrescriptions()
    })

    return {
      prescriptionsList,
      patients,
      medicines,
      selectedMedicines,
      activeTab,
      dialogVisible,
      viewDialogVisible,
      dialogTitle,
      currentPrescription,
      reviewDialogVisible,
      formRef,
      form,
      rules,
      reviewForm,
      userInfo,
      loadPrescriptions,
      updateMedicines,
      handleView,
      handleAdd,
      handleSubmit,
      handleSubmitAndReview,
      handleSubmitReview,
      handleReview,
      submitReview,
      getStatusType,
      getStatusText,
      getReviewStatusType,
      getReviewStatusText,
      formatTime
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.medicine-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
