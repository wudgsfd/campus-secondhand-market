<template>
  <div class="audit-page">
    <el-card>
      <div class="toolbar">
        <el-select v-model="status" placeholder="商品状态" clearable style="width: 150px" @change="search">
          <el-option label="待审核" :value="0" />
          <el-option label="在售" :value="1" />
          <el-option label="已售出" :value="2" />
          <el-option label="已下架" :value="3" />
          <el-option label="审核驳回" :value="4" />
        </el-select>
      </div>

      <el-table :data="products" stripe>
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="product-cell">
              <img :src="resolveImage(row.images && row.images[0])" class="thumb" />
              <div>
                <div>{{ row.title }}</div>
                <div class="text-muted small">{{ row.categoryName }} · {{ CONDITION[row.condition] }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sellerNickname" label="卖家" width="120" />
        <el-table-column label="价格" width="100">
          <template #default="{ row }"><span class="price">¥{{ formatPrice(row.price) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ PRODUCT_STATUS[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button size="small" type="success" @click="onAudit(row, true)">通过</el-button>
              <el-button size="small" type="danger" @click="onReject(row)">驳回</el-button>
            </template>
            <el-button v-if="row.status === 1" size="small" type="warning" @click="onOffShelf(row)">强制下架</el-button>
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
import { getAuditPage, auditProduct, offShelfAdmin } from '@/api/admin'
import Pagination from '@/components/Pagination.vue'
import { PRODUCT_STATUS, CONDITION, formatPrice, formatTime, resolveImage } from '@/utils/format'

const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const status = ref(0)

const statusTag = (s) => ({ 0: 'warning', 1: 'success', 2: 'info', 3: 'info', 4: 'danger' }[s] || 'info')

const load = async () => {
  const res = await getAuditPage({ status: status.value, pageNum: pageNum.value, pageSize: pageSize.value })
  products.value = res.data.records || []
  total.value = res.data.total || 0
}
const search = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }

const onAudit = async (row, passed) => {
  await auditProduct(row.id, { passed })
  ElMessage.success(passed ? '已通过审核' : '已驳回')
  load()
}

const onReject = async (row) => {
  const { value: reason } = await ElMessageBox.prompt('请输入驳回原因（选填）', '驳回商品', { inputValue: '' })
  await auditProduct(row.id, { passed: false, reason })
  ElMessage.success('已驳回')
  load()
}

const onOffShelf = async (row) => {
  await ElMessageBox.confirm(`确认强制下架「${row.title}」？`, '提示', { type: 'warning' })
  await offShelfAdmin(row.id)
  ElMessage.success('已下架')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.product-cell { display: flex; gap: 10px; align-items: center; }
.thumb { width: 48px; height: 48px; border-radius: 8px; object-fit: cover; }
.small { font-size: 12px; }
</style>
