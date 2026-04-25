<template>
  <div class="suppliers-container">
    <el-card>
      <div slot="header" class="card-header">
        <span>供应商管理</span>
        <div>
          <el-button type="success" @click="handleOverview">供应商总览</el-button>
          <el-button type="primary" @click="handleAdd">新增供应商</el-button>
        </div>
      </div>

      <el-form :inline="true" :model="searchForm">
        <el-form-item label="供应商名称">
          <el-input v-model="searchForm.keyword" placeholder="请输入供应商名称或地址" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadSuppliers">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="suppliersList" border stripe>
        <el-table-column prop="name" label="供应商名称" width="150" />
        <el-table-column prop="address" label="地址" width="200" />
        <el-table-column prop="contact" label="联系人" width="100" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column label="位置" width="150">
          <template #default="{ row }">
            <span v-if="row.latitude && row.longitude">
              {{ row.latitude.toFixed(4) }}, {{ row.longitude.toFixed(4) }}
            </span>
            <span v-else class="no-location">未定位</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @closed="handleDialogClosed">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="供应商名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="form.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="供应商地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入供应商地址" />
        </el-form-item>
        <el-form-item label="地图定位" prop="location">
          <div class="map-container">
            <div class="location-input-row">
              <el-input
                v-model="form.latitude"
                placeholder="纬度"
                style="width: 150px;"
                @input="handleLocationInput"
              >
                <template #prepend>纬度</template>
              </el-input>
              <el-input
                v-model="form.longitude"
                placeholder="经度"
                style="width: 150px; margin-left: 10px;"
                @input="handleLocationInput"
              >
                <template #prepend>经度</template>
              </el-input>
              <el-button type="primary" style="margin-left: 10px;" @click="centerOnLocation">定位</el-button>
            </div>
            <div class="tips-text" style="margin-top: 10px;">请在地图上点击选择位置，或手动输入坐标后点击定位按钮</div>
            <div id="supplierMap" class="map"></div>
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="overviewDialogVisible" title="供应商总览" width="90%" top="5vh">
      <div id="overviewMap" class="overview-map"></div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

export default {
  name: 'Suppliers',
  setup() {
    const suppliersList = ref([])
    const searchForm = ref({ keyword: '' })
    const dialogVisible = ref(false)
    const dialogType = ref('add')
    const dialogTitle = ref('新增供应商')
    const formRef = ref(null)
    const overviewDialogVisible = ref(false)
    let map = null
    let marker = null
    let overviewMap = null
    let overviewMarkers = []

    const form = ref({
      id: null,
      name: '',
      address: '',
      latitude: null,
      longitude: null,
      contact: '',
      phone: '',
      status: 1
    })

    const rules = {
      name: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
      contact: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
      phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
    }

    const initMap = () => {
      nextTick(() => {
        const mapContainer = document.getElementById('supplierMap')
        if (!mapContainer) return

        if (map) {
          map.remove()
          map = null
        }

        const defaultCenter = [39.9042, 116.4074]
        const defaultZoom = 12

        map = L.map('supplierMap').setView(defaultCenter, defaultZoom)

        L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
          subdomains: '1234',
          attribution: '&copy; 高德地图'
        }).addTo(map)

        if (form.value.latitude && form.value.longitude) {
          addMarker(form.value.latitude, form.value.longitude)
        }

        map.on('click', (e) => {
          form.value.latitude = e.latlng.lat
          form.value.longitude = e.latlng.lng
          addMarker(e.latlng.lat, e.latlng.lng)
        })
      })
    }

    const addMarker = (lat, lng) => {
      if (marker) {
        map.removeLayer(marker)
      }
      marker = L.marker([lat, lng]).addTo(map)
      marker.bindPopup(`位置: ${lat.toFixed(6)}, ${lng.toFixed(6)}`).openPopup()
    }

    const handleLocationInput = () => {
      const lat = parseFloat(form.value.latitude)
      const lng = parseFloat(form.value.longitude)
      if (!isNaN(lat) && !isNaN(lng) && map) {
        map.setView([lat, lng], 15)
        addMarker(lat, lng)
      }
    }

    const centerOnLocation = () => {
      const lat = parseFloat(form.value.latitude)
      const lng = parseFloat(form.value.longitude)
      if (isNaN(lat) || isNaN(lng)) {
        ElMessage.warning('请输入有效的经纬度坐标')
        return
      }
      if (lat < -90 || lat > 90) {
        ElMessage.warning('纬度必须在 -90 到 90 之间')
        return
      }
      if (lng < -180 || lng > 180) {
        ElMessage.warning('经度必须在 -180 到 180 之间')
        return
      }
      map.setView([lat, lng], 15)
      addMarker(lat, lng)
      ElMessage.success('定位成功')
    }

    const loadSuppliers = async () => {
      try {
        const res = searchForm.value.keyword
          ? await request.get('/supplier/search', { params: { keyword: searchForm.value.keyword } })
          : await request.get('/supplier/list')
        suppliersList.value = res.data || []
      } catch (error) {
        console.error(error)
      }
    }

    const handleOverview = async () => {
      await loadSuppliers()
      overviewDialogVisible.value = true
      nextTick(() => {
        initOverviewMap()
      })
    }

    const initOverviewMap = () => {
      const mapContainer = document.getElementById('overviewMap')
      if (!mapContainer) return

      if (overviewMap) {
        overviewMap.remove()
        overviewMap = null
      }

      const bounds = []
      overviewMarkers.forEach(m => overviewMap.removeLayer(m))
      overviewMarkers = []

      overviewMap = L.map('overviewMap').setView([39.9042, 116.4074], 4)

      L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
        subdomains: '1234',
        attribution: '&copy; 高德地图'
      }).addTo(overviewMap)

      suppliersList.value.forEach(supplier => {
        if (supplier.latitude && supplier.longitude) {
          const marker = L.marker([supplier.latitude, supplier.longitude])
            .bindPopup(`
              <div style="min-width: 150px;">
                <h4 style="margin: 0 0 10px 0;">${supplier.name}</h4>
                <p style="margin: 5px 0;"><strong>地址：</strong>${supplier.address || '未填写'}</p>
                <p style="margin: 5px 0;"><strong>联系人：</strong>${supplier.contact || '未填写'}</p>
                <p style="margin: 5px 0;"><strong>电话：</strong>${supplier.phone || '未填写'}</p>
              </div>
            `)
            .addTo(overviewMap)
          overviewMarkers.push(marker)
          bounds.push([supplier.latitude, supplier.longitude])
        }
      })

      if (bounds.length > 0) {
        overviewMap.fitBounds(bounds, { padding: [50, 50] })
      }
    }

    const handleAdd = () => {
      dialogType.value = 'add'
      dialogTitle.value = '新增供应商'
      form.value = {
        id: null,
        name: '',
        address: '',
        latitude: null,
        longitude: null,
        contact: '',
        phone: '',
        status: 1
      }
      dialogVisible.value = true
      nextTick(() => {
        initMap()
      })
    }

    const handleEdit = (row) => {
      dialogType.value = 'edit'
      dialogTitle.value = '编辑供应商'
      form.value = { ...row }
      dialogVisible.value = true
      nextTick(() => {
        initMap()
        if (row.latitude && row.longitude) {
          map.setView([row.latitude, row.longitude], 15)
        }
      })
    }

    const handleDialogClosed = () => {
      if (map) {
        map.remove()
        map = null
      }
      marker = null
    }

    const handleSubmit = async () => {
      try {
        await formRef.value.validate()
        if (dialogType.value === 'add') {
          await request.post('/supplier/create', form.value)
          ElMessage.success('创建成功')
        } else {
          await request.put('/supplier/update', form.value)
          ElMessage.success('更新成功')
        }
        dialogVisible.value = false
        loadSuppliers()
      } catch (error) {
        console.error(error)
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该供应商吗？', '提示', { type: 'warning' })
        await request.delete(`/supplier/${row.id}`)
        ElMessage.success('删除成功')
        loadSuppliers()
      } catch (error) {
        console.error(error)
      }
    }

    onMounted(() => {
      loadSuppliers()
    })

    return {
      suppliersList,
      searchForm,
      dialogVisible,
      dialogType,
      dialogTitle,
      formRef,
      form,
      rules,
      overviewDialogVisible,
      loadSuppliers,
      handleAdd,
      handleEdit,
      handleOverview,
      handleDialogClosed,
      handleSubmit,
      handleDelete,
      handleLocationInput,
      centerOnLocation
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

.no-location {
  color: #909399;
  font-style: italic;
}

.map-container {
  width: 100%;
}

.location-input-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.tips-text {
  color: #909399;
  font-size: 12px;
}

.map {
  width: 100%;
  height: 300px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.overview-map {
  width: 100%;
  height: 60vh;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
</style>
