<template>
  <div class="medicines-container">
    <el-card>
      <div slot="header" class="card-header">
        <span>药品管理</span>
        <el-button type="primary" @click="handleAdd">新增药品</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.keyword" placeholder="请输入药品名称或编码" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadMedicines">搜索</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="medicinesList" border stripe>
        <el-table-column label="药品图片" width="100">
          <template #default="{ row }">
            <el-image 
              v-if="row.image" 
              :src="row.image" 
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 6px;"
            />
            <el-tag v-else type="info" size="small">暂无</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="药品编码" width="120" />
        <el-table-column prop="name" label="药品名称" width="150" />
        <el-table-column prop="specification" label="规格" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="{ row }">
            <span :class="{ 'stock-warning': row.stock <= row.warningStock, 'stock-danger': row.stock === 0 }">
              {{ row.stock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="supplier" label="供应商" width="150" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" @click="handleStock(row)">入库</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="药品编码" prop="code">
          <el-input v-model="form.code" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="药品名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="药品图片" prop="image">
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
              <span>上传图片</span>
            </div>
          </el-upload>
          <div class="upload-tip">支持 JPG、PNG 格式，建议尺寸 200x200</div>
        </el-form-item>
        <el-form-item label="规格" prop="specification">
          <el-input v-model="form.specification" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="预警库存" prop="warningStock">
          <el-input-number v-model="form.warningStock" :min="0" />
        </el-form-item>
        <el-form-item label="药品类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择">
            <el-option label="处方药" value="处方药" />
            <el-option label="OTC" value="OTC" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商" @change="handleSupplierChange">
            <el-option
              v-for="supplier in suppliersList"
              :key="supplier.id"
              :label="supplier.name"
              :value="supplier.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
    
    <el-dialog v-model="stockDialogVisible" title="药品入库" width="400px">
      <el-form :model="stockForm" label-width="80px">
        <el-form-item label="药品">
          <el-input v-model="stockForm.name" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input v-model="stockForm.currentStock" disabled />
        </el-form-item>
        <el-form-item label="入库数量">
          <el-input-number v-model="stockForm.addStock" :min="1" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStockSubmit">确定入库</el-button>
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
  name: 'Medicines',
  components: { Plus },
  setup() {
    const medicinesList = ref([])
    const suppliersList = ref([])
    const searchForm = ref({ keyword: '' })
    const dialogVisible = ref(false)
    const dialogType = ref('add')
    const dialogTitle = ref('新增药品')
    const formRef = ref(null)
    const form = ref({
      id: null,
      code: '',
      name: '',
      image: '',
      specification: '',
      unit: '',
      price: 0,
      stock: 0,
      warningStock: 10,
      type: '',
      supplierId: null,
      supplier: ''
    })
    const rules = {
      code: [{ required: true, message: '请输入药品编码', trigger: 'blur' }],
      name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }]
    }
    
    const stockDialogVisible = ref(false)
    const stockForm = ref({
      id: null,
      name: '',
      currentStock: 0,
      addStock: 1
    })

    const uploadUrl = ref('/api/upload/image')
    const token = localStorage.getItem('token')
    const uploadHeaders = ref({
      token: token || ''
    })

    const loadSuppliers = async () => {
      try {
        const res = await request.get('/supplier/list')
        suppliersList.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const handleSupplierChange = (supplierId) => {
      const supplier = suppliersList.value.find(s => s.id === supplierId)
      if (supplier) {
        form.value.supplier = supplier.name
      }
    }

    const loadMedicines = async () => {
      try {
        const res = searchForm.value.keyword
          ? await request.get('/medicine/search', { params: { keyword: searchForm.value.keyword } })
          : await request.get('/medicine/list')
        medicinesList.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const handleAdd = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增药品'
      form.value = {
        id: null,
        code: '',
        name: '',
        image: '',
        specification: '',
        unit: '',
        price: 0,
        stock: 0,
        warningStock: 10,
        type: '',
        supplierId: null,
        supplier: ''
      }
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑药品'
      form.value = { ...row }
      const supplier = suppliersList.value.find(s => s.name === row.supplier)
      if (supplier) {
        form.value.supplierId = supplier.id
      }
      dialogVisible.value = true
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

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        if (dialogType.value === 'add') {
          await request.post('/medicine/create', form.value)
          ElMessage.success('创建成功')
        } else {
          await request.put('/medicine/update', form.value)
          ElMessage.success('更新成功')
        }
        dialogVisible.value = false
        loadMedicines()
      } catch (error) {
        console.error(error)
      }
    }

    const handleStock = (row) => {
      stockForm.value = {
        id: row.id,
        name: row.name,
        currentStock: row.stock,
        addStock: 1
      }
      stockDialogVisible.value = true
    }

    const handleStockSubmit = async () => {
      try {
        const newStock = stockForm.value.currentStock + stockForm.value.addStock
        await request.put('/medicine/stock', { id: stockForm.value.id, stock: newStock })
        ElMessage.success('入库成功')
        stockDialogVisible.value = false
        loadMedicines()
      } catch (error) {
        console.error(error)
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该药品吗？', '提示', { type: 'warning' })
        await request.delete(`/medicine/${row.id}`)
        ElMessage.success('删除成功')
        loadMedicines()
      } catch (error) {
        console.error(error)
      }
    }

    onMounted(() => {
      loadMedicines()
      loadSuppliers()
    })

    return {
      medicinesList,
      suppliersList,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      formRef,
      form,
      rules,
      stockDialogVisible,
      stockForm,
      uploadUrl,
      uploadHeaders,
      loadMedicines,
      loadSuppliers,
      handleSupplierChange,
      handleAdd,
      handleEdit,
      handleSubmit,
      beforeUpload,
      handleUploadSuccess,
      handleUploadError,
      handleStock,
      handleStockSubmit,
      handleDelete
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

.stock-warning {
  color: #e6a23c;
}

.stock-danger {
  color: #f56c6c;
  font-weight: bold;
}

.image-uploader {
  width: 120px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s;
}

.image-uploader:hover {
  border-color: #409eff;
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
  font-size: 28px;
  margin-bottom: 4px;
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
