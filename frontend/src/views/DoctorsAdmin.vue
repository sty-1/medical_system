<template>
  <div class="doctors-admin">
    <el-card>
      <div slot="header" class="card-header">
        <span>医生管理</span>
        <el-button type="primary" @click="handleAdd">新增医生</el-button>
      </div>
      <el-table :data="doctors" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="department" label="科室" width="120" />
        <el-table-column prop="title" label="职称" width="120" />
        <el-table-column prop="specialty" label="专长" show-overflow-tooltip />
        <el-table-column prop="onlineStatus" label="在线状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.onlineStatus === 1 ? 'success' : 'info'">
              {{ scope.row.onlineStatus === 1 ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="账号状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="科室" prop="department">
          <el-select v-model="form.department" placeholder="请选择科室">
            <el-option label="内科" value="内科" />
            <el-option label="外科" value="外科" />
            <el-option label="儿科" value="儿科" />
            <el-option label="妇科" value="妇科" />
            <el-option label="骨科" value="骨科" />
            <el-option label="心内科" value="心内科" />
            <el-option label="神经内科" value="神经内科" />
            <el-option label="呼吸内科" value="呼吸内科" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-input v-model="form.title" placeholder="请输入职称" />
        </el-form-item>
        <el-form-item label="专长" prop="specialty">
          <el-input v-model="form.specialty" placeholder="请输入专长" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="在线状态" prop="onlineStatus">
              <el-switch 
                v-model="form.onlineStatus" 
                :active-value="1" 
                :inactive-value="0"
                active-text="在线"
                inactive-text="离线"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账号状态" prop="status">
              <el-switch 
                v-model="form.status" 
                :active-value="1" 
                :inactive-value="0"
                active-text="正常"
                inactive-text="禁用"
              />
            </el-form-item>
          </el-col>
        </el-row>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'DoctorsAdmin',
  setup() {
    const doctors = ref([])
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增医生')
    const isEdit = ref(false)
    const formRef = ref(null)
    const form = ref({
      id: null,
      userId: null,
      username: '',
      password: '',
      name: '',
      phone: '',
      department: '内科',
      title: '',
      specialty: '',
      description: '',
      status: 1,
      onlineStatus: 0
    })
    const rules = {
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
      name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
      phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
      department: [{ required: true, message: '请选择科室', trigger: 'change' }],
      title: [{ required: true, message: '请输入职称', trigger: 'blur' }],
      specialty: [{ required: true, message: '请输入专长', trigger: 'blur' }]
    }

    const loadDoctors = async () => {
      try {
        const res = await request.get('/doctor/list')
        doctors.value = res.data || []
      } catch (error) {
        console.error(error)
        ElMessage.error('加载医生列表失败')
      }
    }

    const handleAdd = () => {
      dialogTitle.value = '新增医生'
      isEdit.value = false
      form.value = {
        id: null,
        userId: null,
        username: '',
        password: 'doctor123',
        name: '',
        phone: '',
        department: '内科',
        title: '',
        specialty: '',
        description: '',
        status: 1,
        onlineStatus: 0
      }
      dialogVisible.value = true
    }

    const handleEdit = async (row) => {
      dialogTitle.value = '编辑医生'
      isEdit.value = true
      try {
        const userRes = await request.get(`/user/${row.userId}`)
        const userData = userRes.data || {}
        form.value = {
          id: row.id,
          userId: row.userId,
          username: userData.username || '',
          password: '',
          name: userData.name || '',
          phone: userData.phone || '',
          department: row.department || '内科',
          title: row.title || '',
          specialty: row.specialty || '',
          description: row.description || '',
          status: row.status || 1,
          onlineStatus: row.onlineStatus || 0
        }
      } catch (error) {
        console.error(error)
        form.value = { ...row }
      }
      dialogVisible.value = true
    }

    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该医生吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/doctor/${row.id}`)
          ElMessage.success('删除成功')
          loadDoctors()
        } catch (error) {
          console.error(error)
          ElMessage.error('删除失败')
        }
      }).catch(() => {})
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        
        if (isEdit.value) {
          await request.put('/user/update', {
            id: form.value.userId,
            name: form.value.name,
            phone: form.value.phone,
            status: 1
          })
          await request.put('/doctor/update', {
            id: form.value.id,
            userId: form.value.userId,
            department: form.value.department,
            title: form.value.title,
            specialty: form.value.specialty,
            description: form.value.description,
            status: form.value.status,
            onlineStatus: form.value.onlineStatus
          })
          ElMessage.success('更新成功')
        } else {
          const createUserRes = await request.post('/user/create', {
            username: form.value.username,
            password: form.value.password,
            name: form.value.name,
            phone: form.value.phone,
            role: 2,
            status: 1
          })
          
          if (createUserRes.data) {
            await request.post('/doctor/create', {
              userId: createUserRes.data.id || createUserRes.data,
              department: form.value.department,
              title: form.value.title,
              specialty: form.value.specialty,
              description: form.value.description,
              status: form.value.status,
              onlineStatus: form.value.onlineStatus
            })
          }
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadDoctors()
      } catch (error) {
        console.error(error)
        ElMessage.error('操作失败')
      }
    }

    onMounted(() => {
      loadDoctors()
    })

    return {
      doctors,
      dialogVisible,
      dialogTitle,
      isEdit,
      formRef,
      form,
      rules,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.doctors-admin {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
