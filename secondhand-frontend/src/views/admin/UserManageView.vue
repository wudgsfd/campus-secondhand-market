<template>
  <div class="user-manage">
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable style="width: 200px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
          <el-option label="正常" :value="1" />
          <el-option label="封禁" :value="0" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>

      <el-table :data="users" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="college" label="学院" width="160" />
        <el-table-column label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">{{ row.role === 'ADMIN' ? '管理员' : '用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '封禁' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.role !== 'ADMIN'" size="small" :type="row.status === 1 ? 'danger' : 'success'" @click="onToggle(row)">
              {{ row.status === 1 ? '封禁' : '解封' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserPage, changeUserStatus } from '@/api/admin'
import Pagination from '@/components/Pagination.vue'
import { formatTime } from '@/utils/format'

const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = ref({ keyword: '', status: null })

const load = async () => {
  const res = await getUserPage({ ...query.value, pageNum: pageNum.value, pageSize: pageSize.value })
  users.value = res.data.records || []
  total.value = res.data.total || 0
}
const search = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }

const onToggle = async (row) => {
  const next = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(next === 0 ? `确认封禁用户 ${row.username}？` : `确认解封用户 ${row.username}？`, '提示', { type: 'warning' })
  await changeUserStatus(row.id, next)
  ElMessage.success('操作成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 12px; margin-bottom: 16px; }
</style>
