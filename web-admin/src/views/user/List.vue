<template>
  <div class="user-list-page">
    <el-card>
      <template #header>
        <span>用户管理</span>
      </template>

      <el-input
        v-model="keyword"
        placeholder="搜索用户名/学号/姓名"
        style="width: 300px; margin-bottom: 16px;"
        clearable
        @input="handleSearch"
      />

      <el-table :data="tableData" stripe v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="studentId" label="学号" width="140" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="roles" label="角色" width="200">
          <template #default="{ row }">
            <el-tag 
              v-for="role in (row.roles || [])" 
              :key="role" 
              :type="getRoleType(role)"
              size="small"
              style="margin-right: 4px;"
            >
              {{ getRoleName(role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              size="small" 
              :type="row.status === 1 ? 'warning' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pageNum"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const keyword = ref('')
const pageNum = ref(1)
const total = ref(0)

onMounted(() => loadData())

// TODO: 接入实际的用户列表接口
const loadData = async () => {
  loading.value = true
  try {
    // 模拟数据，实际应调用 API
    tableData.value = [
      { id: 1, username: 'admin', realName: '管理员', studentId: 'ADMIN001', phone: '13800138000', roles: ['ADMIN'], status: 1, createTime: '2024-01-01 00:00:00' },
      { id: 2, username: 'zhangsan', realName: '张三', studentId: '2024001', phone: '13900139000', roles: ['STUDENT'], status: 1, createTime: '2024-03-15 10:30:00' },
      { id: 3, username: 'lisi', realName: '李四', studentId: '2024002', phone: '13700137000', roles: ['ORGANIZER'], status: 1, createTime: '2024-02-20 14:20:00' }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const toggleStatus = async (row) => {
  const action = row.status === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户 ${row.realName} 吗？`, '确认操作')
    // TODO: 调用接口更新状态
    row.status = row.status === 1 ? 0 : 1
    ElMessage.success(`${action}成功`)
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

const getRoleType = (role) => {
  const map = { STUDENT: '', ORGANIZER: 'success', ADMIN: 'danger' }
  return map[role] || ''
}

const getRoleName = (role) => {
  const map = { STUDENT: '学生', ORGANIZER: '组织者', ADMIN: '管理员' }
  return map[role] || role
}

const formatTime = (time) => time ? new Date(time).toLocaleString('zh-CN') : ''
</script>

<style scoped>
.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>