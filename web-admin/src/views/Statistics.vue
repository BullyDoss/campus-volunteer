<template>
  <div class="statistics-page">
    <el-row :gutter="20">
      <!-- 导出功能 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>数据导出</span>
          </template>

          <el-form :inline="true" :model="exportForm" label-width="80px">
            <el-form-item label="学生">
              <el-select v-model="exportForm.userId" placeholder="选择学生" clearable filterable>
                <el-option 
                  v-for="item in studentList" 
                  :key="item.id" 
                  :label="`${item.realName}(${item.studentId})`" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
            <el-form-item label="活动">
              <el-select v-model="exportForm.activityId" placeholder="选择活动" clearable filterable>
                <el-option 
                  v-for="item in activityList" 
                  :key="item.id" 
                  :label="item.title" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
            <el-form-item label="开始日期">
              <el-date-picker 
                v-model="exportForm.startDate" 
                type="date" 
                placeholder="选择开始日期"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item label="结束日期">
              <el-date-picker 
                v-model="exportForm.endDate" 
                type="date" 
                placeholder="选择结束日期"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="exporting" @click="handleExport">
                <el-icon><Download /></el-icon>
                导出 Excel
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 时长统计图表 -->
      <el-col :span="24" style="margin-top: 20px;">
        <el-card>
          <template #header>
            <span>志愿时长趋势分析</span>
          </template>
          <div ref="chartRef" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { exportHours, getDashboardData } from '../../api/statistics'

const chartRef = ref(null)
const exporting = ref(false)

const exportForm = ref({
  userId: null,
  activityId: null,
  startDate: '',
  endDate: ''
})

// 模拟数据，实际应从后端获取
const studentList = ref([
  { id: 1, realName: '张三', studentId: '2024001' },
  { id: 2, realName: '李四', studentId: '2024002' },
  { id: 3, realName: '王五', studentId: '2024003' }
])

const activityList = ref([
  { id: 1, title: '校园环保活动' },
  { id: 2, title: '图书馆志愿服务' },
  { id: 3, title: '社区敬老院慰问' }
])

onMounted(async () => {
  try {
    const res = await getDashboardData()
    await nextTick()
    initChart(res.data)
  } catch (error) {
    console.error('获取数据失败:', error)
  }
})

const initChart = (data) => {
  if (!chartRef.value) return
  
  const chart = echarts.init(chartRef.value)
  
  chart.setOption({
    title: { text: '月度志愿时长统计', left: 'center' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['志愿时长', '参与人数'], top: 30 },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: [
      { type: 'value', name: '小时', position: 'left' },
      { type: 'value', name: '人数', position: 'right' }
    ],
    series: [
      {
        name: '志愿时长',
        type: 'bar',
        data: [120, 200, 150, 280, 250, 320],
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '参与人数',
        type: 'line',
        yAxisIndex: 1,
        data: [45, 67, 52, 89, 78, 95],
        itemStyle: { color: '#67C23A' }
      }
    ]
  })

  window.addEventListener('resize', () => chart.resize())
}

const handleExport = async () => {
  exporting.value = true
  try {
    const response = await exportHours(exportForm.value)
    
    const blob = new Blob([response], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `志愿时长明细_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    exporting.value = false
  }
}
</script>

<style scoped>
.statistics-page {
  padding: 0;
}
</style>