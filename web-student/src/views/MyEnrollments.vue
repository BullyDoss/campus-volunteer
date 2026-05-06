<template>
  <div class="enrollments-page">
    <van-nav-bar title="我的报名" left-arrow @click-left="$router.back()" />

    <van-tabs v-model="activeTab" @change="onChangeTab">
      <van-tab title="全部" name="" />
      <van-tab title="待审核" name="0" />
      <van-tab title="已通过" name="1" />
      <van-tab title="已取消" name="3" />
    </van-tabs>

    <van-list
      v-model:loading="loading"
      :finished="finished"
      finished-text="没有更多了"
      @load="onLoad"
    >
      <van-cell-group inset v-for="item in list" :key="item.id" style="margin-bottom: 12px;">
        <van-cell :title="item.activityTitle" :label="'报名时间: ' + formatTime(item.createTime)">
          <template #right-icon>
            <van-tag :type="getStatusType(item.status)" plain>
              {{ getStatusText(item.status) }}
            </van-tag>
          </template>
        </van-cell>
        <van-cell v-if="item.auditRemark" title="审核备注" :value="item.auditRemark" />
        <van-cell v-if="item.cancelReason" title="取消原因" :value="item.cancelReason" />
        
        <div v-if="item.status === 0 || item.status === 1" style="padding: 8px 16px;">
          <van-button 
            size="small" 
            type="danger" 
            plain
            :loading="cancelingId === item.id"
            @click="handleCancel(item.id)"
          >
            取消报名
          </van-button>
        </div>
      </van-cell-group>
    </van-list>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { showToast, showConfirmDialog, showSuccessToast } from 'vant'
import { getMyEnrollments, cancelEnrollment } from '../api/enrollment'

const list = ref([])
const activeTab = ref('')
const loading = ref(false)
const finished = ref(false)
const cancelingId = ref(null)
const pageNum = ref(1)

onMounted(() => {
  onLoad()
})

const onChangeTab = () => {
  pageNum.value = 1
  finished.value = false
  list.value = []
  onLoad()
}

const onLoad = async () => {
  try {
    const params = { pageNum: pageNum.value, pageSize: 10 }
    if (activeTab.value !== '') {
      params.status = parseInt(activeTab.value)
    }
    
    const res = await getMyEnrollments(params)
    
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

const handleCancel = async (id) => {
  try {
    await showConfirmDialog({ title: '确认取消', message: '确定要取消该活动的报名吗？' })
    cancelingId.value = id
    await cancelEnrollment(id)
    showSuccessToast('取消成功')
    onChangeTab()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
    }
  } finally {
    cancelingId.value = null
  }
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'default' }
  return map[status] || 'default'
}

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已取消' }
  return map[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.enrollments-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}
</style>