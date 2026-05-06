<template>
  <div class="profile-page">
    <van-nav-bar title="个人中心" />

    <div class="user-info">
      <van-image
        round
        width="64px"
        height="64px"
        :src="userStore.userInfo?.avatar || 'https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg'"
      />
      <div class="info-text">
        <h3>{{ userStore.userInfo?.realName || '未登录' }}</h3>
        <p>{{ userStore.userInfo?.studentId || '' }}</p>
      </div>
    </div>

    <van-cell-group inset>
      <van-cell title="用户名" :value="userStore.userInfo?.username" />
      <van-cell title="手机号" :value="userStore.userInfo?.phone || '未绑定'" />
      <van-cell title="角色">
        <template #value>
          <van-tag v-for="role in userStore.userInfo?.roles" :key="role" type="primary" plain>
            {{ role === 'STUDENT' ? '学生' : role === 'ORGANIZER' ? '组织者' : '管理员' }}
          </van-tag>
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group inset style="margin-top: 12px;">
      <van-cell title="修改密码" is-link />
      <van-cell title="关于我们" is-link />
    </van-cell-group>

    <div style="padding: 20px;">
      <van-button block type="danger" @click="handleLogout">退出登录</van-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { showConfirmDialog, showSuccessToast } from 'vant'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = async () => {
  try {
    await showConfirmDialog({ title: '提示', message: '确定要退出登录吗？' })
    await userStore.logout()
    showSuccessToast('退出成功')
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.user-info {
  display: flex;
  align-items: center;
  padding: 24px 16px;
  background: linear-gradient(135deg, #1989fa 0%, #07c160 100%);
  margin-bottom: 12px;
}

.user-info .info-text {
  margin-left: 16px;
  color: #fff;
}

.user-info h3 {
  font-size: 18px;
  margin-bottom: 4px;
}

.user-info p {
  opacity: 0.8;
  font-size: 14px;
}
</style>