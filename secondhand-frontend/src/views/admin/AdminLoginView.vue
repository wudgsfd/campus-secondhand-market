<template>
  <div class="admin-login">
    <div class="login-card card">
      <h2>后台管理登录</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="管理员账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password @keyup.enter="onSubmit" />
        </el-form-item>
        <el-button type="primary" class="btn" :loading="loading" @click="onSubmit">登录</el-button>
      </el-form>
      <div class="back"><router-link to="/login">返回前台登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const onSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await login(form.value)
    if (res.data.user.role !== 'ADMIN') {
      ElMessage.error('该账号无管理员权限')
      return
    }
    userStore.setLogin(res.data.token, res.data.user)
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login { display: flex; justify-content: center; padding: 80px 16px; }
.login-card { width: 380px; padding: 32px; }
h2 { text-align: center; margin-bottom: 24px; }
.btn { width: 100%; }
.back { text-align: center; margin-top: 16px; }
.back a { color: var(--primary); }
</style>
