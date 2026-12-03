<template>
  <div class="notice-page">
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">发布公告</el-button>
      </div>
      <el-table :data="notices" stripe>
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公告' : '发布公告'" width="520px">
      <el-form :model="form" label-position="top">
        <el-form-item label="标题"><el-input v-model="form.title" maxlength="100" /></el-form-item>
        <el-form-item label="正文"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">发布</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNoticePage, createNotice, updateNotice, deleteNotice } from '@/api/notice'
import Pagination from '@/components/Pagination.vue'
import { formatTime } from '@/utils/format'

const notices = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const form = ref({ id: null, title: '', content: '', status: 1 })

const load = async () => {
  const res = await getNoticePage({ pageNum: pageNum.value, pageSize: pageSize.value })
  notices.value = res.data.records || []
  total.value = res.data.total || 0
}
const onPage = (page) => { pageNum.value = page; load() }

const openCreate = () => {
  form.value = { id: null, title: '', content: '', status: 1 }
  dialogVisible.value = true
}
const openEdit = (row) => {
  form.value = { id: row.id, title: row.title, content: row.content, status: row.status }
  dialogVisible.value = true
}

const submit = async () => {
  if (!form.value.title || !form.value.content) { ElMessage.warning('标题和正文不能为空'); return }
  if (form.value.id) {
    await updateNotice(form.value)
  } else {
    await createNotice(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该公告？', '提示', { type: 'warning' })
  await deleteNotice(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
</style>
