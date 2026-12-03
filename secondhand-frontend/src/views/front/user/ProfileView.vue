<template>
  <div class="profile-page">
    <el-card style="max-width: 640px">
      <template #header>个人资料</template>
      <el-form :model="form" label-position="top">
        <div class="avatar-row">
          <img :src="resolveImage(form.avatar)" class="avatar" />
          <el-button size="small" @click="avatarInput.click()">更换头像</el-button>
          <input ref="avatarInput" type="file" accept="image/*" hidden @change="onAvatar" />
        </div>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="0">未知</el-radio>
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="学号"><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item label="学院/专业"><el-input v-model="form.college" /></el-form-item>
        <el-form-item label="个人简介"><el-input v-model="form.intro" type="textarea" :rows="3" /></el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存资料</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMe, updateProfile, uploadImage } from '@/api/auth'
import { useUserStore } from '@/store/user'
import { resolveImage } from '@/utils/format'

const userStore = useUserStore()
const avatarInput = ref(null)
const saving = ref(false)
const form = ref({})

const load = async () => {
  const res = await getMe()
  form.value = res.data
}

const onAvatar = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  const res = await uploadImage(file)
  form.value.avatar = res.data
}

const save = async () => {
  saving.value = true
  try {
    const res = await updateProfile(form.value)
    userStore.setUser(res.data)
    ElMessage.success('资料已保存')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.avatar-row { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.avatar { width: 64px; height: 64px; border-radius: 50%; object-fit: cover; }
</style>
