<template>
  <div class="report-page">
    <el-card>
      <div class="toolbar">
        <el-select v-model="status" placeholder="处理状态" clearable style="width: 150px" @change="search">
          <el-option label="待处理" :value="0" />
          <el-option label="已处理" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
      </div>

      <el-table :data="reports" stripe>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">{{ row.productTitle }}</template>
        </el-table-column>
        <el-table-column prop="reporterNickname" label="举报人" width="120" />
        <el-table-column prop="reason" label="理由" width="110" />
        <el-table-column prop="description" label="补充说明" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : row.status === 1 ? 'success' : 'info'">
              {{ REPORT_STATUS[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" size="small" type="primary" @click="openHandle(row)">处理</el-button>
            <span v-else class="text-muted">{{ row.handleNote || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
    </el-card>

    <el-dialog v-model="handleVisible" title="处理举报" width="440px">
      <el-form label-position="top">
        <el-form-item label="处理结论">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">已处理</el-radio>
            <el-radio :value="2">已驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.status === 1" label="联动下架商品">
          <el-switch v-model="form.offShelfProduct" />
        </el-form-item>
        <el-form-item label="处理备注">
          <el-input v-model="form.handleNote" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getReportPage, handleReport } from '@/api/report'
import Pagination from '@/components/Pagination.vue'
import { REPORT_STATUS, formatTime } from '@/utils/format'

const reports = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const status = ref(null)

const handleVisible = ref(false)
const currentId = ref(null)
const form = ref({ status: 1, handleNote: '', offShelfProduct: false })

const load = async () => {
  const res = await getReportPage({ status: status.value, pageNum: pageNum.value, pageSize: pageSize.value })
  reports.value = res.data.records || []
  total.value = res.data.total || 0
}
const search = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }

const openHandle = (row) => {
  currentId.value = row.id
  form.value = { status: 1, handleNote: '', offShelfProduct: false }
  handleVisible.value = true
}

const submitHandle = async () => {
  await handleReport(currentId.value, form.value)
  ElMessage.success('处理完成')
  handleVisible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
</style>
