<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="brand">
        <el-icon :size="20"><Goods /></el-icon>
        <span>后台管理</span>
      </div>
      <el-menu :default-active="activeMenu" router background-color="#1f2937" text-color="#cbd5e1" active-text-color="#fff">
        <el-menu-item index="/admin/dashboard"><el-icon><Odometer /></el-icon><span>仪表盘</span></el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/admin/products"><el-icon><Goods /></el-icon><span>商品审核</span></el-menu-item>
        <el-menu-item index="/admin/reports"><el-icon><Warning /></el-icon><span>举报管理</span></el-menu-item>
        <el-menu-item index="/admin/notices"><el-icon><Bell /></el-icon><span>公告管理</span></el-menu-item>
        <el-menu-item index="/admin/categories"><el-icon><Menu /></el-icon><span>分类管理</span></el-menu-item>
      </el-menu>
    </aside>
    <div class="admin-main">
      <header class="admin-header">
        <span class="title">校园二手交易平台 · 管理端</span>
        <div class="right">
          <span>{{ userStore.nickname || '管理员' }}</span>
          <el-button size="small" @click="onLogout">退出</el-button>
        </div>
      </header>
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { logout } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)

const onLogout = async () => {
  try { await logout() } catch (e) { /* 忽略 */ }
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 220px; background: #1f2937; color: #fff; flex-shrink: 0;
}
.brand {
  height: 60px; display: flex; align-items: center; gap: 8px;
  padding: 0 20px; font-weight: 700; font-size: 16px;
}
.sidebar .el-menu { border-right: none; }
.admin-main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.admin-header {
  height: 60px; background: #fff; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex; align-items: center; justify-content: space-between; padding: 0 24px;
}
.admin-header .title { font-weight: 600; }
.right { display: flex; align-items: center; gap: 12px; }
.admin-content { padding: 24px; flex: 1; min-width: 0; height: calc(100vh - 60px); overflow-y: auto; box-sizing: border-box; }
</style>
