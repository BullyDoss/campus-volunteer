<template>
  <div class="attendances-page">
    <van-nav-bar title="签到记录" left-arrow @click-left="$router.back()" />

    <van-list
      v-model:loading="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="onLoad"
    >
      <van-cell-group inset v-for="item in list" :key="item.id" style="margin-bottom: 12px;">
        <van-cell :title="item.activityTitle">
          <template #right-icon>
            <van-tag :type="getStatusType(item.status)" plain>
              {{ getStatusText(item.status) }}
            </van-tag>
          </template>
        </van-cell>
        
        <van-cell title="签到时间" :value="formatTime(item.signInTime)" v-if="item.signInTime" />
        <van-cell title="签退时间" :value="formatTime(item.signOutTime)" v-if="item.signOutTime" />
        <van-cell title="实际时长" :value="(item.actualHours || 0) + ' 小时'" v-if="item.actualHours" />
      </van-cell-group>
    </van-list>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyAttendances } from '../api/attendance'

const list = ref([])
const loading = ref(false)
const finished = ref(false)
const pageNum = ref(1)

onMounted(() => {
  onLoad()
})

const onLoad = async () => {
  try {
    const res = await getMyAttendances({ pageNum: pageNum.value, pageSize: 10 })
    
    if (pageNum.value === 1) {
      list.value = res.data.records
    } else {
      list.value.push(...res.data.records)
    }

    if (list.value.length >= res.data.total) {
      finished.value = true
    } else {
      pageNum.value++
    }
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = { 0: 'default', 1: 'warning', 2: 'success' }
  return map[status] || 'default'
}

const getStatusText = (status) => {
  const map = { 0: '未签到', 1: '已签到', 2: '已签退' }
  return map[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.attendances-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}
</style>