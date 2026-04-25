<template>
  <div class="schedules-container">
    <el-card>
      <div slot="header" class="card-header">
        <span>排班管理</span>
        <el-button type="primary" @click="handleAdd">新增排班</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="医生">
          <el-select v-model="searchForm.doctorId" placeholder="请选择医生" clearable @change="loadSchedules">
            <el-option v-for="doc in doctorsList" :key="doc.id" :label="doc.name" :value="doc.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="loadSchedules"
          />
        </el-form-item>
      </el-form>
      
      <el-table :data="schedulesList" border stripe>
        <el-table-column prop="doctorName" label="医生" width="100" />
        <el-table-column prop="scheduleDate" label="日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.scheduleDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="timeSlot" label="时段" width="150" />
        <el-table-column prop="totalSlots" label="总号源" width="80" />
        <el-table-column prop="usedSlots" label="已用" width="80" />
        <el-table-column prop="remainSlots" label="剩余" width="80">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.remainSlots === 0 }">
              {{ row.remainSlots }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" placeholder="请选择医生">
            <el-option v-for="doc in doctorsList" :key="doc.id" :label="doc.name" :value="doc.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="scheduleDate">
          <el-date-picker
            v-model="form.scheduleDate"
            type="date"
            placeholder="请选择日期"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="时段" prop="timeSlot">
          <el-select v-model="form.timeSlot" placeholder="请选择时段">
            <el-option label="上午 8:00-12:00" value="上午 8:00-12:00" />
            <el-option label="下午 14:00-18:00" value="下午 14:00-18:00" />
            <el-option label="晚上 18:00-21:00" value="晚上 18:00-21:00" />
          </el-select>
        </el-form-item>
        <el-form-item label="总号源" prop="totalSlots">
          <el-input-number v-model="form.totalSlots" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'Schedules',
  setup() {
    const schedulesList = ref([])
    const doctorsList = ref([])
    const searchForm = ref({
      doctorId: null,
      dateRange: []
    })
    const dialogVisible = ref(false)
    const dialogType = ref('add')
    const dialogTitle = ref('新增排班')
    const formRef = ref(null)
    const form = ref({
      id: null,
      doctorId: null,
      scheduleDate: null,
      timeSlot: '',
      totalSlots: 20,
      status: 1
    })
    const rules = {
      doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
      scheduleDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
      timeSlot: [{ required: true, message: '请选择时段', trigger: 'change' }],
      totalSlots: [{ required: true, message: '请输入总号源', trigger: 'blur' }]
    }

    const loadDoctors = async () => {
      try {
        const res = await request.get('/doctor/list')
        doctorsList.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const loadSchedules = async () => {
      try {
        let url = '/schedule/list'
        const params = {}
        
        if (searchForm.value.doctorId) {
          params.doctorId = searchForm.value.doctorId
        }
        
        if (searchForm.value.dateRange && searchForm.value.dateRange.length === 2) {
          params.startDate = searchForm.value.dateRange[0]
          params.endDate = searchForm.value.dateRange[1]
        }
        
        const res = await request.get(url, { params })
        let list = res.data || []
        
        list = list.map(item => ({
          ...item,
          remainSlots: item.totalSlots - item.usedSlots
        }))
        
        if (searchForm.value.doctorId) {
          list = list.filter(item => item.doctorId === searchForm.value.doctorId)
        }
        
        schedulesList.value = list
      } catch (error) {
        console.error(error)
      }
    }

    const handleAdd = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增排班'
      form.value = {
        id: null,
        doctorId: searchForm.value.doctorId,
        scheduleDate: null,
        timeSlot: '',
        totalSlots: 20,
        status: 1
      }
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑排班'
      form.value = {
        id: row.id,
        doctorId: row.doctorId,
        scheduleDate: new Date(row.scheduleDate),
        timeSlot: row.timeSlot,
        totalSlots: row.totalSlots,
        status: row.status
      }
      dialogVisible.value = true
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        const data = {
          ...form.value,
          scheduleDate: form.value.scheduleDate ? new Date(form.value.scheduleDate).toISOString().split('T')[0] : null
        }
        
        const url = dialogType.value === 'add' ? '/schedule/create' : '/schedule/update'
        await request.post(url, data)
        ElMessage.success(dialogType.value === 'add' ? '创建成功' : '更新成功')
        dialogVisible.value = false
        loadSchedules()
      } catch (error) {
        console.error(error)
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该排班吗？', '提示', { type: 'warning' })
        await request.delete(`/schedule/${row.id}`)
        ElMessage.success('删除成功')
        loadSchedules()
      } catch (error) {
        console.error(error)
      }
    }

    const disabledDate = (time) => {
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      const maxDate = new Date()
      maxDate.setDate(maxDate.getDate() + 30)
      return time.getTime() < today.getTime() || time.getTime() > maxDate.getTime()
    }

    const formatDate = (date) => {
      if (!date) return ''
      return new Date(date).toLocaleDateString()
    }

    const formatTime = (time) => {
      if (!time) return ''
      return new Date(time).toLocaleString()
    }

    onMounted(() => {
      loadDoctors()
      loadSchedules()
    })

    return {
      schedulesList,
      doctorsList,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      formRef,
      form,
      rules,
      loadSchedules,
      handleAdd,
      handleEdit,
      handleSubmit,
      handleDelete,
      disabledDate,
      formatDate,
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

.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
</style>
