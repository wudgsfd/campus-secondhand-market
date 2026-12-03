<template>
  <div class="category-page">
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openCreate">新增分类</el-button>
      </div>
      <el-table :data="categories" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图标" width="90">
          <template #default="{ row }">
            <img :src="resolveImage(row.icon)" class="cat-icon" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="分类名" width="160" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="440px">
      <el-form :model="form" label-position="top">
        <el-form-item label="分类名"><el-input v-model="form.name" maxlength="50" /></el-form-item>
        <el-form-item label="图标 URL"><el-input v-model="form.icon" placeholder="选填" /></el-form-item>
        <el-form-item label="排序号"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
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
import { getCategoryPage, createCategory, updateCategory, deleteCategory } from '@/api/category'
import Pagination from '@/components/Pagination.vue'
import { resolveImage } from '@/utils/format'

const categories = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const form = ref({ id: null, name: '', icon: '', sort: 0, status: 1 })

const load = async () => {
  const res = await getCategoryPage({ pageNum: pageNum.value, pageSize: pageSize.value })
  categories.value = res.data.records || []
  total.value = res.data.total || 0
}
const onPage = (page) => { pageNum.value = page; load() }

const openCreate = () => {
  form.value = { id: null, name: '', icon: '', sort: 0, status: 1 }
  dialogVisible.value = true
}
const openEdit = (row) => {
  form.value = { id: row.id, name: row.name, icon: row.icon, sort: row.sort, status: row.status }
  dialogVisible.value = true
}

const submit = async () => {
  if (!form.value.name) { ElMessage.warning('请输入分类名'); return }
  if (form.value.id) {
    await updateCategory(form.value)
  } else {
    await createCategory(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该分类？', '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.cat-icon { width: 36px; height: 36px; border-radius: 8px; background: #f1f4fb; }
</style>
