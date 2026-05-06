<template>
  <div class="detail-page">
    <van-nav-bar 
      :title="activity.title || '活动详情'" 
      left-arrow 
      @click-left="$router.back()" 
    />

    <div v-if="activity.id" class="detail-content">
      <!-- 封面图 -->
      <img v-if="activity.coverImage" :src="activity.coverImage" class="cover-image" />

      <!-- 基本信息 -->
      <van-cell-group inset>
        <van-cell title="活动名称" :value="activity.title" />
        <van-cell title="活动分类" :value="activity.category || '志愿活动'" />
        <van-cell title="活动地点" :value="activity.location" />
        <van-cell title="开始时间" :value="formatTime(activity.startTime)" />
        <van-cell title="结束时间" :value="formatTime(activity.endTime)" />
        <van-cell title="签到时间" :value="${formatTime(activity.signInStart)} - ${formatTime(activity.signInEnd)}" />
        <van-cell title="志愿时长" :value="${activity.hoursPerSession} 小时" />
        <van-cell title="参与人数" :value="${activity.currentParticipants}/${activity.maxParticipants === 0 ? '不限' : activity.maxParticipants}" />
        <van-cell title="组织者" :value="activity.organizerName" />
      </van-cell-group>

      <!-- 活动描述 -->
      <van-cell-group inset style="margin-top: 12px;">
        <van-cell title="活动详情" />
        <div class="description">
          {{ activity.description || '暂无描述' }}
        </div>
      </van-cell-group>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <van-button 
          type="primary" 
          block 
          size="large"
          :loading="enrolling"
          :disabled="!canEnroll"
          @click="handleEnroll"
        >
          {{ getButtonText() }}
        </van-button>
        
        <van-button 
          v-if="hasAttendanceAccess"
          type="success" 
          block 
          size="large"
          style="margin-top: 10px;"
          @click="goSignIn"
        >
          签到/签退
        </van-button>
      </div>
    </div>

    <van-skeleton v-else :row="5" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { getActivityDetail } from '../api/activity'
import { enroll as enrollApi } from '../api/enrollment'

const route = useRoute()
const router = useRouter()
const activity = ref({})
const enrolling = ref(false)

onMounted(async () => {
  try {
    const res = await getActivityDetail(route.params.id)
    activity.value = res.data
  } catch (error) {
    console.error('获取详情失败:', error)
  }
})

const canEnroll = computed(() => {
  return activity.value.status === 1 && !activity.value.enrolled
})

const hasAttendanceAccess = computed(() => {
  return activity.value.status === 1 || activity.value.status === 2
})

const handleEnroll = async () => {
  enrolling.value = true
  try {
    await enrollApi(activity.value.id)
    showSuccessToast('报名成功')
    activity.value.enrolled = true
    activity.value.currentParticipants++
  } catch (error) {
    console.error('报名失败:', error)
  } finally {
    enrolling.value = false
  }
}

const goSignIn = () => {
  router.push(`/attendance/${activity.value.id}`)
}

const getButtonText = () => {
  if (activity.value.enrolled) return '已报名'
  if (activity.value.maxParticipants > 0 && 
      activity.value.currentParticipants >= activity.value.maxParticipants) {
    return '名额已满'
  }
  return '立即报名'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.detail-content {
  padding-bottom: 80px;
}

.cover-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.description {
  padding: 16px;
  line-height: 1.6;
  color: #666;
}

.action-buttons {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
}
</style>