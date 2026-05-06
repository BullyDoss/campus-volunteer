<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="(item, index) in statCards" :key="index">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-value">{{ item.value }}</p>
              <p class="stat-label">{{ item.label }}</p>
            </div>
            <el-icon :size="48" :color="item.color">
              <component :is="item.icon" />
            </el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>活动趋势（近7天）</span>
          </template>
          <div ref="trendChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>活动分类统计</span>
          </template>
          <div ref="categoryChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 志愿者排行 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>志愿者时长 TOP 10</span>
          </template>
          <el-table :data="dashboardData.topVolunteers || []" stripe>
            <el-table-column prop="userName" label="姓名" />
            <el-table-column prop="hours" label="总时长(小时)">
              <template #default="{ row }">
                {{ row.hours?.toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getDashboardData } from '../api/statistics'

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
const dashboardData = ref({})

const statCards = ref([
  { label: '活动总数', value: 0, icon: 'Calendar', color: '#409EFF' },
  { label: '学生总数', value: 0, icon: 'User', color: '#67C23A' },
  { label: '总志愿时长', value: 0, icon: 'Timer', color: '#E6A23C' },
  { label: '今日报名', value: 0, icon: 'DocumentAdd', color: '#F56C6C' }
])

onMounted(async () => {
  try {
    const res = await getDashboardData()
    dashboardData.value = res.data
    
    statCards.value[0].value = res.data.totalActivities
    statCards.value[1].value = res.data.totalStudents
    statCards.value[2].value = res.data.totalHours?.toFixed(1)
    statCards.value[3].value = res.data.todayEnrollments

    await nextTick()
    initCharts()
  } catch (error) {
    console.error('获取数据失败:', error)
  }
})

const initCharts = () => {
  // 活动趋势图
  if (trendChartRef.value) {
    const trendChart = echarts.init(trendChartRef.value)
    const trendData = dashboardData.value.activityTrend || []
    
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: trendData.map(item => item.date)
      },
      yAxis: { type: 'value' },
      series: [{
        name: '新增活动',
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.3 },
        data: trendData.map(item => item.count),
        itemStyle: { color: '#409EFF' }
      }]
    })

    window.addEventListener('resize', () => trendChart.resize())
  }

  // 分类饼图
  if (categoryChartRef.value) {
    const categoryChart = echarts.init(categoryChartRef.value)
    const categoryData = dashboardData.value.categoryStats || []
    
    categoryChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', right: 10, top: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        data: categoryData.map(item => ({ name: item.name, value: item.value }))
      }]
    })

    window.addEventListener('resize', () => categoryChart.resize())
  }
}
</script>

<style scoped>
.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.charts-row .el-card {
  min-height: 420px;
}
</style>