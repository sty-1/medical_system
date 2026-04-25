<template>
  <div class="statistics-container">
    <el-card class="header-card">
      <div class="card-header">
        <span class="header-title">数据统计中心</span>
        <el-radio-group v-model="dateType" @change="loadAllData" size="small">
          <el-radio-button label="day">今日</el-radio-button>
          <el-radio-button label="week">本周</el-radio-button>
          <el-radio-button label="month">本月</el-radio-button>
          <el-radio-button label="year">本年</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <div class="section-title">
      <span class="title-bar"></span>
      <span>总览数据</span>
    </div>
    <el-row :gutter="16" class="stats-cards">
      <el-col :span="6" v-for="item in overviewCards" :key="item.key">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: item.color }">
              <i :class="item.icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats[item.key] || 0 }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="section-title">
      <span class="title-bar"></span>
      <span>周期数据</span>
      <span class="period-hint">{{ periodLabel }}</span>
    </div>
    <el-row :gutter="16" class="stats-cards">
      <el-col :span="4" v-for="item in periodCards" :key="item.key">
        <el-card class="stat-card period-card" :body-style="{ padding: '16px' }">
          <div class="period-value">{{ stats[item.key] || 0 }}</div>
          <div class="period-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 20px">
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>预约趋势</span>
          </div>
          <div ref="appointmentChartRef" style="height: 320px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>问诊趋势</span>
          </div>
          <div ref="consultationChartRef" style="height: 320px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="8">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>预约状态分布</span>
          </div>
          <div ref="appointmentStatusChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>科室医生分布</span>
          </div>
          <div ref="departmentChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>处方审核统计</span>
          </div>
          <div ref="prescriptionChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="8">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>患者性别分布</span>
          </div>
          <div ref="patientGenderChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>药品类型分布</span>
          </div>
          <div ref="medicineTypeChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <div slot="header" class="chart-header">
            <span>药品库存预警</span>
            <el-tag v-if="stockWarningTotal > 0" type="danger" size="small" effect="dark">
              {{ stockWarningTotal }}项预警
            </el-tag>
          </div>
          <div ref="medicineStockChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted, reactive, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

export default {
  name: 'Statistics',
  setup() {
    const dateType = ref('week')
    const stockWarningTotal = ref(0)
    const stats = reactive({
      totalUsers: 0,
      totalPatients: 0,
      totalDoctors: 0,
      totalAppointments: 0,
      totalConsultations: 0,
      totalPrescriptions: 0,
      totalMedicines: 0,
      totalRecords: 0,
      newUsers: 0,
      newPatients: 0,
      appointmentCount: 0,
      consultationCount: 0,
      prescriptionCount: 0,
      recordCount: 0
    })

    const overviewCards = [
      { key: 'totalUsers', label: '总用户', icon: 'el-icon-user', color: 'linear-gradient(135deg, #409eff, #53a8ff)' },
      { key: 'totalPatients', label: '患者总数', icon: 'el-icon-user-solid', color: 'linear-gradient(135deg, #67c23a, #85ce61)' },
      { key: 'totalDoctors', label: '医生总数', icon: 'el-icon-first-aid-kit', color: 'linear-gradient(135deg, #e6a23c, #ebb563)' },
      { key: 'totalAppointments', label: '挂号总量', icon: 'el-icon-calendar', color: 'linear-gradient(135deg, #f56c6c, #f78989)' },
      { key: 'totalConsultations', label: '问诊总量', icon: 'el-icon-chat-dot-round', color: 'linear-gradient(135deg, #909399, #a6a9ad)' },
      { key: 'totalPrescriptions', label: '处方总量', icon: 'el-icon-document', color: 'linear-gradient(135deg, #c71585, #e0409a)' },
      { key: 'totalMedicines', label: '药品种类', icon: 'el-icon-medicine-box', color: 'linear-gradient(135deg, #20b2aa, #3cb371)' },
      { key: 'totalRecords', label: '病历总量', icon: 'el-icon-data-analysis', color: 'linear-gradient(135deg, #ff8c00, #ffa500)' }
    ]

    const periodCards = [
      { key: 'newUsers', label: '新增用户' },
      { key: 'newPatients', label: '新增患者' },
      { key: 'appointmentCount', label: '预约数量' },
      { key: 'consultationCount', label: '问诊数量' },
      { key: 'prescriptionCount', label: '处方数量' },
      { key: 'recordCount', label: '病历数量' }
    ]

    const periodLabel = computed(() => {
      const map = { day: '今日', week: '近7天', month: '近30天', year: '近一年' }
      return map[dateType.value] || '近7天'
    })

    const appointmentChartRef = ref(null)
    const consultationChartRef = ref(null)
    const appointmentStatusChartRef = ref(null)
    const departmentChartRef = ref(null)
    const prescriptionChartRef = ref(null)
    const patientGenderChartRef = ref(null)
    const medicineTypeChartRef = ref(null)
    const medicineStockChartRef = ref(null)

    let charts = []

    const appointmentStatusMap = {
      '0': '待确认',
      '1': '已确认',
      '2': '已完成',
      '3': '已取消',
      '4': '已过期'
    }
    const appointmentStatusColors = {
      '0': '#e6a23c',
      '1': '#409eff',
      '2': '#67c23a',
      '3': '#909399',
      '4': '#f56c6c'
    }

    const loadAllData = async () => {
      await loadStatistics()
      await loadChartsData()
    }

    const loadStatistics = async () => {
      try {
        const res = await request.get('/statistics', { params: { type: dateType.value } })
        if (res.data) {
          Object.assign(stats, res.data)
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    }

    const loadChartsData = async () => {
      try {
        const [
          appointmentRes,
          consultationRes,
          appointmentStatusRes,
          departmentRes,
          prescriptionRes,
          patientGenderRes,
          medicineTypeRes,
          medicineStockRes
        ] = await Promise.all([
          request.get('/statistics/appointment-trend', { params: { type: dateType.value } }),
          request.get('/statistics/consultation-trend', { params: { type: dateType.value } }),
          request.get('/statistics/appointment-status'),
          request.get('/statistics/department-distribution'),
          request.get('/statistics/prescription-statistics', { params: { type: dateType.value } }),
          request.get('/statistics/patient-gender'),
          request.get('/statistics/medicine-type'),
          request.get('/statistics/medicine-stock-warning')
        ])

        updateAppointmentChart(appointmentRes.data?.data || [])
        updateConsultationChart(consultationRes.data?.data || [])
        updateAppointmentStatusChart(appointmentStatusRes.data?.data || [])
        updateDepartmentChart(departmentRes.data?.data || [])
        updatePrescriptionChart(prescriptionRes.data || {})
        updatePatientGenderChart(patientGenderRes.data?.data || [])
        updateMedicineTypeChart(medicineTypeRes.data?.data || [])
        updateMedicineStockChart(medicineStockRes.data?.data || [])

        stockWarningTotal.value = medicineStockRes.data?.total || 0
      } catch (error) {
        console.error('加载图表数据失败:', error)
      }
    }

    const updateAppointmentChart = (data) => {
      const chart = charts[0]
      if (!chart) return
      const dates = data.map(item => item.date)
      const counts = data.map(item => item.count)
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: dates.length > 0 ? dates : ['暂无数据'], axisLabel: { rotate: 30 } },
        yAxis: { type: 'value', minInterval: 1 },
        series: [{
          name: '预约数',
          data: counts.length > 0 ? counts : [0],
          type: 'line',
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64,158,255,0.4)' },
              { offset: 1, color: 'rgba(64,158,255,0.05)' }
            ])
          },
          itemStyle: { color: '#409eff' },
          lineStyle: { width: 3 }
        }]
      })
    }

    const updateConsultationChart = (data) => {
      const chart = charts[1]
      if (!chart) return
      const dates = data.map(item => item.date)
      const counts = data.map(item => item.count)
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: dates.length > 0 ? dates : ['暂无数据'], axisLabel: { rotate: 30 } },
        yAxis: { type: 'value', minInterval: 1 },
        series: [{
          name: '问诊数',
          data: counts.length > 0 ? counts : [0],
          type: 'bar',
          barWidth: '50%',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#67c23a' },
              { offset: 1, color: '#b3e19d' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        }]
      })
    }

    const updateAppointmentStatusChart = (data) => {
      const chart = charts[2]
      if (!chart) return
      const chartData = data.map(item => ({
        name: appointmentStatusMap[item.name] || item.name,
        value: item.value,
        itemStyle: { color: appointmentStatusColors[item.name] || '#909399' }
      }))
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        series: [{
          type: 'pie',
          radius: ['35%', '65%'],
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}\n{c}件' },
          data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1, itemStyle: { color: '#dcdfe6' } }]
        }]
      })
    }

    const updateDepartmentChart = (data) => {
      const chart = charts[3]
      if (!chart) return
      const chartData = data.map(item => ({
        name: item.name,
        value: item.value
      }))
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#c71585', '#20b2aa', '#ff8c00'],
        series: [{
          type: 'pie',
          radius: ['35%', '65%'],
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}\n{c}人' },
          data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1, itemStyle: { color: '#dcdfe6' } }]
        }]
      })
    }

    const updatePrescriptionChart = (data) => {
      const chart = charts[4]
      if (!chart) return
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: ['待审核', '已通过', '已驳回'] },
        yAxis: { type: 'value', minInterval: 1 },
        series: [{
          name: '处方数',
          data: [
            { value: data.pending || 0, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#e6a23c' }, { offset: 1, color: '#f5da81' }]) } },
            { value: data.approved || 0, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#67c23a' }, { offset: 1, color: '#b3e19d' }]) } },
            { value: data.rejected || 0, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#f56c6c' }, { offset: 1, color: '#fab6b6' }]) } }
          ],
          type: 'bar',
          barWidth: '40%',
          itemStyle: { borderRadius: [4, 4, 0, 0] },
          label: { show: true, position: 'top', formatter: '{c}' }
        }]
      })
    }

    const updatePatientGenderChart = (data) => {
      const chart = charts[5]
      if (!chart) return
      const genderColors = { '男': '#409eff', '女': '#f56c6c' }
      const chartData = data.map(item => ({
        name: item.name,
        value: item.value,
        itemStyle: { color: genderColors[item.name] || '#909399' }
      }))
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        series: [{
          type: 'pie',
          radius: ['35%', '65%'],
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}\n{c}人' },
          data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1, itemStyle: { color: '#dcdfe6' } }]
        }]
      })
    }

    const updateMedicineTypeChart = (data) => {
      const chart = charts[6]
      if (!chart) return
      const typeColors = { '处方药': '#f56c6c', 'OTC': '#67c23a' }
      const chartData = data.map(item => ({
        name: item.name,
        value: item.value,
        itemStyle: { color: typeColors[item.name] || '#409eff' }
      }))
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c}种 ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        series: [{
          type: 'pie',
          radius: ['35%', '65%'],
          center: ['60%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}\n{c}种' },
          data: chartData.length > 0 ? chartData : [{ name: '暂无数据', value: 1, itemStyle: { color: '#dcdfe6' } }]
        }]
      })
    }

    const updateMedicineStockChart = (data) => {
      const chart = charts[7]
      if (!chart) return
      if (data.length === 0) {
        chart.setOption({
          title: {
            text: '暂无预警药品',
            left: 'center',
            top: 'center',
            textStyle: { color: '#67c23a', fontSize: 16, fontWeight: 'normal' }
          }
        })
        return
      }
      const names = data.map(item => item.name)
      const stocks = data.map(item => item.stock)
      const warnings = data.map(item => item.warningStock)
      chart.setOption({
        title: null,
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: ['当前库存', '预警值'], top: 0 },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: names, axisLabel: { rotate: 30, fontSize: 11 } },
        yAxis: { type: 'value', minInterval: 1 },
        series: [
          {
            name: '当前库存',
            type: 'bar',
            data: stocks,
            itemStyle: {
              color: (params) => params.value <= warnings[params.dataIndex] ? '#f56c6c' : '#67c23a',
              borderRadius: [4, 4, 0, 0]
            },
            label: { show: true, position: 'top', formatter: '{c}', fontSize: 11 }
          },
          {
            name: '预警值',
            type: 'line',
            data: warnings,
            lineStyle: { color: '#e6a23c', type: 'dashed', width: 2 },
            itemStyle: { color: '#e6a23c' },
            symbol: 'diamond',
            symbolSize: 8
          }
        ]
      })
    }

    const initCharts = () => {
      charts.forEach(c => { if (c) c.dispose() })
      charts = []

      const refs = [
        appointmentChartRef,
        consultationChartRef,
        appointmentStatusChartRef,
        departmentChartRef,
        prescriptionChartRef,
        patientGenderChartRef,
        medicineTypeChartRef,
        medicineStockChartRef
      ]

      refs.forEach(ref => {
        if (ref.value) {
          const chart = echarts.init(ref.value)
          chart.setOption({ tooltip: {}, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true } })
          charts.push(chart)
        }
      })
    }

    const handleResize = () => {
      charts.forEach(c => c?.resize())
    }

    onMounted(async () => {
      await nextTick()
      initCharts()
      await loadAllData()
      window.addEventListener('resize', handleResize)
    })

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize)
      charts.forEach(c => { if (c) c.dispose() })
      charts = []
    })

    return {
      dateType,
      stats,
      stockWarningTotal,
      overviewCards,
      periodCards,
      periodLabel,
      appointmentChartRef,
      consultationChartRef,
      appointmentStatusChartRef,
      departmentChartRef,
      prescriptionChartRef,
      patientGenderChartRef,
      medicineTypeChartRef,
      medicineStockChartRef,
      loadAllData
    }
  }
}
</script>

<style scoped>
.statistics-container {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 20px 0 12px;
}

.title-bar {
  display: inline-block;
  width: 4px;
  height: 18px;
  background: linear-gradient(135deg, #409eff, #53a8ff);
  border-radius: 2px;
}

.period-hint {
  font-size: 12px;
  font-weight: normal;
  color: #909399;
  margin-left: 4px;
}

.stats-cards {
  margin-bottom: 8px;
}

.stat-card {
  margin-bottom: 12px;
  border: none;
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 26px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.period-card {
  text-align: center;
  background: linear-gradient(135deg, #f0f9ff 0%, #ffffff 100%);
}

.period-value {
  font-size: 24px;
  font-weight: 700;
  color: #409eff;
  line-height: 1.3;
}

.period-label {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.chart-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

:deep(.el-card__header) {
  padding: 14px 20px;
  border-bottom: 1px solid #f3f4f6;
}

:deep(.el-card__body) {
  padding: 16px 20px;
}

:deep(.el-radio-button__inner) {
  font-size: 13px;
}
</style>
