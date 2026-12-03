<template>
  <div class="setting-page">
    <el-card style="max-width: 520px">
      <template #header>修改密码</template>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirm">
          <el-input v-model="form.confirm" type="password" show-password />
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存密码</el-button>
      </el-form>
    </el-card>

    <el-card style="max-width: 520px; margin-top: 20px">
      <template #header>账号操作</template>
      <el-button type="danger" @click="onLogout">退出登录</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { updatePassword, logout } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const saving = ref(false)
const form = ref({ oldPassword: '', newPassword: '', confirm: '' })

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码不少于 6 位', trigger: 'blur' }],
  confirm: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (_, v, cb) => v === form.value.newPassword ? cb() : cb(new Error('两次密码不一致')), trigger: 'blur' }
  ]
}

const save = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await updatePassword({ oldPassword: form.value.oldPassword, newPassword: form.value.newPassword })
    ElMessage.success('密码已修改，请重新登录')
    onLogout()
  } finally {
    saving.value = false
  }
}

const onLogout = async () => {
  await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
  try { await logout() } catch (e) { /* 忽略 */ }
  userStore.logout()
  router.push('/login')
}
</script>
