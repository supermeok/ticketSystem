<template>
  <el-container class="layout-container">
    <el-aside width="200px">
      <AppSidebar />
    </el-aside>
    <el-container>
      <el-header height="60px">
        <div class="header-content">
          <div class="user-info">
            <el-avatar :size="36" :src="avatarUrl" />
            <div class="user-detail">
              <div class="user-name">{{ userStore.userInfo?.passenger_name || '用户名' }}</div>
              <div class="user-level">{{ userStore.userInfo?.passenger_level || '普通会员' }}</div>
            </div>
          </div>
          <el-button type="text" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出登录
          </el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import AppSidebar from '../components/layout/AppSidebar.vue'
import { SwitchButton } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

const avatarUrl = ref('https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')

const handleLogout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '确认退出',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 清除token和用户状态
    localStorage.removeItem('token')
    userStore.isAuthenticated = false
    router.push('/login')
  })
}

// 页面加载时获取用户信息
onMounted(() => {
  userStore.fetchUserInfo().then(res => {
    if (res.code === 200) {
      // 如果后端返回的数据字段名不同，可能需要在这里转换
      userStore.userInfo = res.data
    }
  }).catch(error => {
    console.error('获取用户信息失败:', error)
  })
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 500;
  color: #303133;
}

.user-level {
  font-size: 12px;
  color: #909399;
}

.el-main {
  padding: 20px;
  overflow-y: auto;
}
</style>