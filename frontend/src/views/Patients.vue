<template>
  <div class="patients">
    <el-card>
      <div slot="header" class="card-header">
        <span>患者管理</span>
        <el-button type="primary" @click="handleAdd">新增患者</el-button>
      </div>
      <el-table :data="patients" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="emergencyContact" label="紧急联系人" width="100" />
        <el-table-column prop="emergencyPhone" label="紧急电话" width="120" />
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
        <el-form-item label="用户名" prop="username" v-if="!isEdit">
          <el-input v-model="form.username" placeholder="请输入用户名" />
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
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="0" :max="150" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择性别">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="紧急联系人" prop="emergencyContact">
          <el-input v-model="form.emergencyContact" placeholder="请输入紧急联系人" />
        </el-form-item>
        <el-form-item label="紧急电话" prop="emergencyPhone">
          <el-input v-model="form.emergencyPhone" placeholder="请输入紧急电话" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'Patients',
  setup() {
    const patients = ref([])
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增患者')
    const isEdit = ref(false)
    const formRef = ref(null)
    const form = ref({
      id: null,
      userId: null,
      username: '',
      password: '',
      name: '',
      phone: '',
      idCard: '',
      age: null,
      gender: '男',
      address: '',
      emergencyContact: '',
      emergencyPhone: ''
    })
    const rules = {
      name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
      phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
      idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
      age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
      gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
      address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
      emergencyContact: [{ required: true, message: '请输入紧急联系人', trigger: 'blur' }],
      emergencyPhone: [{ required: true, message: '请输入紧急电话', trigger: 'blur' }]
    }

    const loadPatients = async () => {
      try {
        const res = await request.get('/patient/list')
        patients.value = res.data || []
      } catch (error) {
        console.error(error)
        ElMessage.error('加载患者列表失败')
      }
    }

    const handleAdd = () => {
      dialogTitle.value = '新增患者'
      isEdit.value = false
      form.value = {
        id: null,
        userId: null,
        username: '',
        password: 'patient123',
        name: '',
        phone: '',
        idCard: '',
        age: null,
        gender: '男',
        address: '',
        emergencyContact: '',
        emergencyPhone: ''
      }
      dialogVisible.value = true
    }

    const handleEdit = async (row) => {
      dialogTitle.value = '编辑患者'
      isEdit.value = true
      form.value = { ...row }
      dialogVisible.value = true
    }

    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该患者吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/patient/${row.id}`)
          ElMessage.success('删除成功')
          loadPatients()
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
          await request.put('/patient/update', {
            id: form.value.id,
            idCard: form.value.idCard,
            age: form.value.age,
            gender: form.value.gender,
            address: form.value.address,
            emergencyContact: form.value.emergencyContact,
            emergencyPhone: form.value.emergencyPhone
          })
          ElMessage.success('更新成功')
        } else {
          const createUserRes = await request.post('/user/create', {
            username: form.value.username,
            password: form.value.password,
            name: form.value.name,
            phone: form.value.phone,
            role: 3,
            status: 1
          })
          
          if (createUserRes.data) {
            await request.post('/patient/create', {
              userId: createUserRes.data.id || createUserRes.data,
              idCard: form.value.idCard,
              age: form.value.age,
              gender: form.value.gender,
              address: form.value.address,
              emergencyContact: form.value.emergencyContact,
              emergencyPhone: form.value.emergencyPhone
            })
          }
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadPatients()
      } catch (error) {
        console.error(error)
        ElMessage.error('操作失败')
      }
    }

    onMounted(() => {
      loadPatients()
    })

    return {
      patients,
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
.patients {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
