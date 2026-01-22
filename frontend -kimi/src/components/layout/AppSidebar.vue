<template>
  <el-menu
    :default-active="activeMenu"
    class="el-menu-vertical-demo"
    background-color="#304156"
    text-color="#bfcbd9"
    active-text-color="#409eff"
    @select="handleMenuSelect"
  >
    <div class="logo">
      <h2>铁路购票系统</h2>
    </div>
    <el-menu-item index="/home/ticket-query">
      <el-icon><Search /></el-icon>
      <span>车票查询</span>
    </el-menu-item>
    <el-menu-item index="/home/personal-info">
      <el-icon><User /></el-icon>
      <span>个人信息</span>
    </el-menu-item>
    <el-menu-item index="/home/passenger-manage">
      <el-icon><UserFilled /></el-icon>
      <span>乘车人</span>
    </el-menu-item>
    <el-menu-item index="/home/order-list">
      <el-icon><Document /></el-icon>
      <span>车票订单</span>
    </el-menu-item>
    <el-menu-item index="/home/my-tickets">
      <el-icon><Ticket /></el-icon>
      <span>我的车票</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Search,
  User,
  UserFilled,
  Document,
  Ticket
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const activeMenu = ref('')

// 监听路由变化，设置激活菜单
watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = newPath
  },
  { immediate: true }
)

// 处理菜单选择
const handleMenuSelect = (index) => {
  // 如果当前路由和目标路由相同，则不进行跳转
  if (route.path !== index) {
    router.push(index)
  }
}
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b2f3a;
  color: #fff;
  margin-bottom: 10px;
}

.logo h2 {
  font-size: 18px;
  font-weight: 600;
}

.el-menu {
  border-right: none;
  height: 100%;
}

.el-menu-item {
  height: 56px;
  line-height: 56px;
}

.el-menu-item.is-active {
  background-color: #409eff !important;
}

.el-icon {
  margin-right: 8px;
}
</style>