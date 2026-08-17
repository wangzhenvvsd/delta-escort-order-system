<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="aside">
      <div class="logo">
        <span class="logo-icon">🛡️</span>
        <span class="logo-text">管理后台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#1a1a2e"
        text-color="#a0a0b8"
        active-text-color="#fff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/services">
          <el-icon><Grid /></el-icon>
          <span>服务管理</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/pay-settings">
          <el-icon><CreditCard /></el-icon>
          <span>支付设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-left">
          <span class="header-title">{{ route.meta?.title || '' }}</span>
        </div>
        <div class="header-right">
          <span class="header-user">{{ authStore.username }}</span>
          <el-button text @click="handleLogout" style="color: #999;">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { DataAnalysis, UserFilled, Grid, Document, SwitchButton, CreditCard } from '@element-plus/icons-vue'
import { logout } from '../api/index'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    try { await logout() } catch (e) { /* ignore */ }
    authStore.clearAuth()
    router.push('/login')
  } catch { /* 取消 */ }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: #1a1a2e;
  overflow: hidden;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.logo-icon {
  font-size: 22px;
}

.logo-text {
  font-size: 17px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 2px;
}

.el-menu {
  border-right: none;
}

.el-menu-item {
  font-size: 14px;
  height: 48px;
  line-height: 48px;
}

.el-menu-item.is-active {
  background: linear-gradient(90deg, rgba(48, 43, 99, 0.6), transparent) !important;
  border-right: 3px solid #7c6ff7;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 56px;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-user {
  font-size: 14px;
  color: #666;
}

.main {
  background: #f0f2f5;
  padding: 24px;
  overflow-y: auto;
}
</style>
