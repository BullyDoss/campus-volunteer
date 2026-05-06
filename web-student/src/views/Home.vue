<template>
  <div class="home-page">
    <van-nav-bar title="校园志愿" />

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <!-- 搜索栏 -->
      <van-search v-model="keyword" placeholder="搜索活动..." @search="onSearch" />

      <!-- 活动列表 -->
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <div class="activity-list">
          <van-card
            v-for="item in activities"
            :key="item.id"
            :title="item.title"
            :desc="item.description ? item.description.substring(0, 50) + '...' : ''"
            :thumb="item.coverImage || ''"
            @click="goDetail(item.id)"
          >
            <template #tags>
              <van-tag plain type="primary">{{ item.category || '志愿活动' }}</van-tag>
              <van-tag 
                :type="getStatusType(item.status)" 
                plain
                style="margin-left: 4px;"
              >
                {{ getStatusText(item.status) }}
              </van-tag>
            </template>
            <template #footer>
              <div class="activity-info">
                <span>{{ item.location }}</span>
                <span>{{ formatTime(item.startTime) }}</span>
                <span class="participants">
                  {{ item.currentParticipants }}/{{ item.maxParticipants === 0 ? '不限' : item.maxParticipants }}
                </span>
              </div>
              <van-button 
                size="small" 
                type="primary" 
                @click.stop="handleEnroll(item)"
                :disabled="isEnrollable(item)"
              >
                {{ isEnrolled(item) ? '已报名' : '立即报名' }}
              </van-button>
            </template>
          </van-card>
        </div>
      </van-list>
    </van-pull-refresh>

    <!-- 底部导航 -->
    <van-tabbar v-model="activeTab" route>
      <van-tabbar-item to="/" icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item to="/my/enrollments" icon="orders-o">我的报名</van-tabbar-item>
      <van-tabbar-item to="/my/attendances" icon="clock-o">签到记录</van-tabbar-item>
      <van-tabbar-item to="/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { getActivityList } from '../api/activity'
import { enroll as enrollApi } from '../api/enrollment'

const router = useRouter()
const activities = ref([])
const keyword = ref('')
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const activeTab = ref(0)
const pageNum = ref(1)

onMounted(() => {
  onLoad()
})

const onLoad = async () => {
  try {
    const res = await getActivityList({
      pageNum: pageNum.value,
      pageSize: 10,
      keyword: keyword.value,
      status: 1
    })
    
    if (pageNum.value === 1) {
      activities.value = res.data.records
    } else {
      activities.value.push(...res.data.records)
    }

    if (activities.value.length >= res.data.total) {
      finished.value = true
    } else {
      pageNum.value++
    }
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const onRefresh = () => {
  pageNum.value = 1
  finished.value = false
  onLoad()
}

const onSearch = () => {
  pageNum.value = 1
  finished.value = false
  activities.value = []
  onLoad()
}

const goDetail = (id) => {
  router.push(`/activity/${id}`)
}

const handleEnroll = async (item) => {
  try {
    await enrollApi(item.id)
    showSuccessToast('报名成功')
    onRefresh()
  } catch (error) {
    console.error('报名失败:', error)
  }
}

const isEnrolled = (item) => {
  return item.enrolled
}

const isEnrollable = (item) => {
  return item.status !== 1 || 
         (item.maxParticipants > 0 && item.currentParticipants >= item.maxParticipants)
}

const getStatusType = (status) => {
  const map = { 0: 'default', 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || 'default'
}

const getStatusText = (status) => {
  const map = { 0: '草稿', 1: '进行中', 2: '已结束', 3: '已取消' }
  return map[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.home-page {
  padding-bottom: 50px;
}

.activity-list {
  padding: 12px;
}

.activity-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.participants {
  color: #1989fa;
}
</style>