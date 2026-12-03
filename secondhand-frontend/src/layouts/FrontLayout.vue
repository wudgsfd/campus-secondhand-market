<template>
  <div class="front-layout">
    <header class="header">
      <div class="container header-inner">
        <div class="logo" @click="router.push('/')">
          <el-icon :size="22"><Goods /></el-icon>
          <span>校园二手集市</span>
        </div>
        <div class="search-box">
          <el-input v-model="keyword" placeholder="搜索闲置好物…" clearable @keyup.enter="doSearch">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
        <nav class="nav">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/category" class="nav-link">分类</router-link>
          <template v-if="!userStore.isLogin">
            <router-link to="/login" class="btn-plain">登录</router-link>
            <router-link to="/register" class="btn-primary">注册</router-link>
          </template>
          <template v-else>
            <el-dropdown @command="onCommand">
              <span class="user-entry">
                <img :src="resolveImage(userStore.avatar)" class="avatar" />
                <span>{{ userStore.nickname }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="my-publish">我的发布</el-dropdown-item>
                  <el-dropdown-item command="my-buy">我的买入</el-dropdown-item>
                  <el-dropdown-item command="my-sell">我的卖出</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="messages">消息中心</el-dropdown-item>
                  <el-dropdown-item command="setting">账号设置</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <router-link to="/publish" class="btn-primary publish-btn">
              <el-icon><Plus /></el-icon> 发布闲置
            </router-link>
          </template>
        </nav>
      </div>
    </header>

    <main class="container page">
      <router-view />
    </main>

    <footer class="footer">
      <div class="container">校园二手交易平台 · 毕业实训项目 · 仅供学习交流</div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { logout } from '@/api/auth'
import { resolveImage } from '@/utils/format'

const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')

const doSearch = () => {
  router.push({ path: '/search', query: { keyword: keyword.value } })
}

const onCommand = async (cmd) => {
  if (cmd === 'logout') {
    try { await logout() } catch (e) { /* 忽略 */ }
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
    return
  }
  const map = {
    profile: '/user/profile',
    'my-publish': '/user/my-publish',
    'my-buy': '/user/my-buy',
    'my-sell': '/user/my-sell',
    favorites: '/user/favorites',
    messages: '/user/messages',
    setting: '/user/setting'
  }
  if (map[cmd]) router.push(map[cmd])
}
</script>

<style scoped>
.header {
  background: #fff; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky; top: 0; z-index: 100;
}
.header-inner { display: flex; align-items: center; gap: 24px; height: 60px; }
.logo { display: flex; align-items: center; gap: 6px; font-weight: 700; font-size: 18px; cursor: pointer; color: var(--primary); }
.search-box { flex: 1; max-width: 420px; }
.nav { display: flex; align-items: center; gap: 16px; margin-left: auto; }
.nav-link { font-size: 14px; color: var(--text); }
.nav-link:hover { color: var(--primary); }
.user-entry { display: flex; align-items: center; gap: 6px; cursor: pointer; font-size: 14px; }
.avatar { width: 28px; height: 28px; border-radius: 50%; object-fit: cover; }
.btn-primary {
  background: var(--primary); color: #fff; padding: 8px 16px; border-radius: 8px;
  font-size: 14px; display: inline-flex; align-items: center; gap: 4px;
}
.btn-primary:hover { background: var(--primary-dark); color: #fff; }
.btn-plain {
  border: 1px solid var(--primary); color: var(--primary); padding: 7px 16px; border-radius: 8px; font-size: 14px;
}
.publish-btn { padding: 8px 14px; }
.footer { text-align: center; color: var(--text-light); font-size: 12px; padding: 24px 0; }
</style>
