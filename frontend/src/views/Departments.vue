<template>
  <div class="departments-admin">
    <el-card>
      <div slot="header" class="card-header">
        <span>科室管理</span>
        <el-button type="primary" @click="handleAdd">新增科室</el-button>
      </div>
      <el-table :data="departments" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="科室图片" width="120">
          <template #default="scope">
            <el-image 
              v-if="scope.row.image" 
              :src="scope.row.image" 
              fit="cover"
              style="width: 80px; height: 60px; border-radius: 6px;"
            />
            <el-tag v-else type="info">暂无图片</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="科室名称" width="150" />
        <el-table-column prop="description" label="科室介绍" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="科室名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入科室名称" />
        </el-form-item>
        <el-form-item label="科室介绍" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入科室介绍" />
        </el-form-item>
        <el-form-item label="科室图片" prop="image">
          <el-upload
            class="image-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <img v-if="form.image" :src="form.image" class="uploaded-image" />
            <div v-else class="upload-placeholder">
              <el-icon class="upload-icon"><Plus /></el-icon>
              <span>点击上传图片</span>
            </div>
          </el-upload>
          <div class="upload-tip">建议尺寸: 400x300 像素，支持 JPG、PNG 格式</div>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number v-model="form.sortOrder" :min="0" :max="999" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-switch 
                v-model="form.status" 
                :active-value="1" 
                :inactive-value="0"
                active-text="启用"
                inactive-text="禁用"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'Departments',
  components: { Plus },
  setup() {
    const departments = ref([])
    const loading = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增科室')
    const isEdit = ref(false)
    const formRef = ref(null)
    const submitLoading = ref(false)
    const uploadUrl = ref('/api/upload/image')
    const token = localStorage.getItem('token')
    const uploadHeaders = ref({
      token: token || ''
    })

    const form = ref({
      id: null,
      name: '',
      description: '',
      image: '',
      sortOrder: 0,
      status: 1
    })

    const rules = {
      name: [{ required: true, message: '请输入科室名称', trigger: 'blur' }],
      description: [{ required: true, message: '请输入科室介绍', trigger: 'blur' }]
    }

    const loadDepartments = async () => {
      loading.value = true
      try {
        const res = await request.get('/department/list')
        departments.value = res.data || []
      } catch (error) {
        console.error(error)
        ElMessage.error('加载科室列表失败')
      } finally {
        loading.value = false
      }
    }

    const handleAdd = () => {
      isEdit.value = false
      dialogTitle.value = '新增科室'
      form.value = {
        id: null,
        name: '',
        description: '',
        image: '',
        sortOrder: 0,
        status: 1
      }
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      isEdit.value = true
      dialogTitle.value = '编辑科室'
      form.value = { ...row }
      dialogVisible.value = true
    }

    const handleDelete = (row) => {
      ElMessageBox.confirm(`确定要删除科室"${row.name}"吗？`, '提示', {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(async () => {
        try {
          await request.delete(`/department/${row.id}`)
          ElMessage.success('删除成功')
          loadDepartments()
        } catch (error) {
          console.error(error)
          ElMessage.error(error.message || '删除失败')
        }
      }).catch(() => {})
    }

    const handleSubmit = async () => {
      const valid = await formRef.value.validate().catch(() => false)
      if (!valid) return

      submitLoading.value = true
      try {
        if (isEdit.value) {
          await request.put('/department/update', form.value)
          ElMessage.success('更新成功')
        } else {
          await request.post('/department/create', form.value)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadDepartments()
      } catch (error) {
        console.error(error)
        ElMessage.error(error.message || '操作失败')
      } finally {
        submitLoading.value = false
      }
    }

    const beforeUpload = (file) => {
      const isImage = file.type.startsWith('image/')
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        ElMessage.error('只能上传图片文件')
        return false
      }
      if (!isLt2M) {
        ElMessage.error('图片大小不能超过 2MB')
        return false
      }
      return true
    }

    const handleUploadSuccess = (response) => {
      if (response.code === 200) {
        form.value.image = response.data
        ElMessage.success('上传成功')
      } else {
        ElMessage.error(response.message || '上传失败')
      }
    }

    const handleUploadError = (error) => {
      console.error(error)
      ElMessage.error('上传失败，请重试')
    }

    onMounted(() => {
      loadDepartments()
    })

    return {
      departments,
      loading,
      dialogVisible,
      dialogTitle,
      isEdit,
      formRef,
      form,
      rules,
      submitLoading,
      uploadUrl,
      uploadHeaders,
      loadDepartments,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit,
      beforeUpload,
      handleUploadSuccess,
      handleUploadError
    }
  }
}
</script>

<style scoped>
.departments-admin {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #2e8b57;
}

.image-uploader {
  width: 200px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s;
}

.image-uploader:hover {
  border-color: #2e8b57;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
}

.upload-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
</style>
